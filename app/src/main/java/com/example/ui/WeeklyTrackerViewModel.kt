package com.example.ui

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.ai.AiCoachUiState
import com.example.ai.WeeklyAiCoach
import com.example.data.WeeklyTrackerRepository
import com.example.model.GuestAvatar
import com.example.model.GuestProfile
import com.example.model.LiveTimerState
import com.example.model.TimeCategory
import com.example.model.TimeEntry
import com.example.model.TimeFormatting
import com.example.model.TrackerConstants
import com.example.model.TrackerPrefsState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlin.math.max
import kotlin.math.roundToLong

enum class CategoryFilter {
    ALL,
    PC,
    STUDY,
    HOME,
}

data class WeeklyTrackerUiState(
    val isReady: Boolean = false,
    val isDarkTheme: Boolean = true,
    val nowMs: Long = System.currentTimeMillis(),
    val profiles: List<GuestProfile> = emptyList(),
    val activeProfile: GuestProfile = GuestProfile(id = 1L, name = "ضيف 1"),
    val entriesByCategory: Map<TimeCategory, List<TimeEntry>> = emptyMap(),
    val totalsByCategory: Map<TimeCategory, Long> = emptyMap(),
    val selectedFilter: CategoryFilter = CategoryFilter.ALL,
) {
    val cycleStartMs: Long get() = activeProfile.cycleStartMs
    val timers: Map<TimeCategory, LiveTimerState> get() = activeProfile.timers
    val pcUsedSec: Long get() = totalsByCategory[TimeCategory.PC] ?: 0L
    val pcRemainingSec: Long get() = TrackerConstants.PC_LIMIT_SEC - pcUsedSec
    val studyUsedSec: Long get() = totalsByCategory[TimeCategory.STUDY] ?: 0L
    val homeUsedSec: Long get() = totalsByCategory[TimeCategory.HOME] ?: 0L
    val productiveUsedSec: Long get() = studyUsedSec + homeUsedSec
    val msUntilReset: Long
        get() = (cycleStartMs + TrackerConstants.SEVEN_DAYS_MS - nowMs).coerceAtLeast(0L)
    val dayNumber: Int
        get() = ((nowMs - cycleStartMs).coerceAtLeast(0L) / TrackerConstants.ONE_DAY_MS + 1L)
            .coerceIn(1L, 7L)
            .toInt()
}

sealed interface TrackerMessage {
    data class Resource(@StringRes val resId: Int, val arg: String? = null) : TrackerMessage
}

class WeeklyTrackerViewModel(
    private val repository: WeeklyTrackerRepository,
    private val aiCoach: WeeklyAiCoach = WeeklyAiCoach(),
) : ViewModel() {

    private companion object {
        const val TAG = "WeeklyTrackerVM"
        const val AI_TIMEOUT_MS = 60_000L
    }

    private val nowMsFlow = MutableStateFlow(System.currentTimeMillis())
    private val filterFlow = MutableStateFlow(CategoryFilter.ALL)

    private val _aiState = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    val aiState: StateFlow<AiCoachUiState> = _aiState.asStateFlow()
    private var aiJob: Job? = null

    private val _messages = MutableSharedFlow<TrackerMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<TrackerMessage> = _messages.asSharedFlow()

    val uiState: StateFlow<WeeklyTrackerUiState> = combine(
        repository.activeEntriesFlow,
        repository.profilesFlow,
        repository.prefsFlow,
        nowMsFlow,
        filterFlow,
    ) { entries: List<TimeEntry>, profiles: List<GuestProfile>, prefs: TrackerPrefsState, nowMs: Long, filter: CategoryFilter ->
        val activeProfile = profiles.firstOrNull { it.id == prefs.activeProfileId }
            ?: profiles.firstOrNull()
            ?: GuestProfile(id = 1L, name = "ضيف 1", cycleStartMs = TimeFormatting.startOfTodayMs(nowMs))

        val grouped = TimeCategory.entries.associateWith { cat ->
            entries.filter { it.category == cat }
        }
        val totals = TimeCategory.entries.associateWith { cat ->
            grouped[cat].orEmpty().sumOf { it.durationSec }
        }

        WeeklyTrackerUiState(
            isReady = profiles.isNotEmpty(),
            isDarkTheme = prefs.isDarkTheme,
            nowMs = nowMs,
            profiles = profiles,
            activeProfile = activeProfile,
            entriesByCategory = grouped,
            totalsByCategory = totals,
            selectedFilter = filter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = WeeklyTrackerUiState(),
    )

    init {
        viewModelScope.launch {
            val didAutoReset = repository.syncCycleAndTimers(System.currentTimeMillis())
            if (didAutoReset) {
                _messages.tryEmit(TrackerMessage.Resource(R.string.msg_auto_reset))
            }
            while (isActive) {
                delay(1000L)
                val now = System.currentTimeMillis()
                nowMsFlow.value = now
                val rolledOver = repository.syncCycleAndTimers(now)
                if (rolledOver) {
                    _messages.tryEmit(TrackerMessage.Resource(R.string.msg_auto_reset))
                } else {
                    repository.tickRunningTimers(now)
                }
            }
        }
    }

    fun onAppResumed() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            nowMsFlow.value = now
            val didAutoReset = repository.syncCycleAndTimers(now)
            if (didAutoReset) {
                _messages.tryEmit(TrackerMessage.Resource(R.string.msg_auto_reset))
            }
        }
    }

    fun setFilter(filter: CategoryFilter) {
        filterFlow.value = filter
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!uiState.value.isDarkTheme)
        }
    }

    fun switchGuestProfile(profile: GuestProfile) {
        if (profile.id == uiState.value.activeProfile.id) return
        viewModelScope.launch {
            repository.switchProfile(profile.id)
            _aiState.value = AiCoachUiState.Idle
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_switched, profile.name))
        }
    }

    fun createGuestProfile(name: String, avatar: GuestAvatar): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) {
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_name_required))
            return false
        }
        viewModelScope.launch {
            repository.createGuestProfile(clean, avatar, System.currentTimeMillis())
            _aiState.value = AiCoachUiState.Idle
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_created, clean))
        }
        return true
    }

    fun updateGuestProfile(profileId: Long, name: String, avatar: GuestAvatar): Boolean {
        val clean = name.trim()
        if (clean.isEmpty()) {
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_name_required))
            return false
        }
        viewModelScope.launch {
            repository.updateGuestProfile(profileId, clean, avatar)
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_updated, clean))
        }
        return true
    }

    fun deleteGuestProfile(profileId: Long) {
        viewModelScope.launch {
            val deleted = repository.deleteGuestProfile(profileId)
            if (deleted) {
                _aiState.value = AiCoachUiState.Idle
                _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_deleted))
            } else {
                _messages.tryEmit(TrackerMessage.Resource(R.string.msg_guest_last_one))
            }
        }
    }

    fun toggleTimer(category: TimeCategory) {
        val profileId = uiState.value.activeProfile.id
        viewModelScope.launch {
            val nowRunning = repository.toggleTimer(profileId, category, System.currentTimeMillis())
            _messages.tryEmit(
                TrackerMessage.Resource(
                    if (nowRunning) R.string.msg_timer_started else R.string.msg_timer_paused
                )
            )
        }
    }

    fun saveLiveTimer(category: TimeCategory, noteText: String) {
        val profileId = uiState.value.activeProfile.id
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val sec = repository.consumeLiveTimer(profileId, category, now)
            if (sec < 1L) {
                _messages.tryEmit(TrackerMessage.Resource(R.string.msg_timer_zero))
                return@launch
            }
            val mins = max(1L, (sec / 60.0).roundToLong())
            val durationSec = mins * 60L
            val resolvedNote = noteText.trim().ifEmpty { defaultNote(category, isLive = true) }
            repository.addEntry(profileId, category, durationSec, resolvedNote, now)
            _messages.tryEmit(
                TrackerMessage.Resource(R.string.msg_entry_added, TimeFormatting.formatHMText(durationSec))
            )
        }
    }

    fun addManualEntry(
        category: TimeCategory,
        hoursInput: String,
        minsInput: String,
        noteInput: String,
        isQuickChip: Boolean = false,
    ): Boolean {
        val h = hoursInput.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val m = minsInput.trim().toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val totalSec = h * 3600L + m * 60L
        if (totalSec <= 0L) {
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_enter_valid_time))
            return false
        }
        val profileId = uiState.value.activeProfile.id
        val resolvedNote = noteInput.trim().ifEmpty { defaultNote(category, isQuickChip = isQuickChip) }
        viewModelScope.launch {
            repository.addEntry(profileId, category, totalSec, resolvedNote, System.currentTimeMillis())
            _messages.tryEmit(
                TrackerMessage.Resource(R.string.msg_entry_added, TimeFormatting.formatHMText(totalSec))
            )
        }
        return true
    }

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteEntry(entryId)
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_entry_deleted))
        }
    }

    fun clearCategory(category: TimeCategory) {
        val profileId = uiState.value.activeProfile.id
        viewModelScope.launch {
            repository.clearCategory(profileId, category)
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_log_cleared))
        }
    }

    fun manualResetWeek() {
        val profileId = uiState.value.activeProfile.id
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            nowMsFlow.value = now
            repository.manualResetWeek(profileId, now)
            _messages.tryEmit(TrackerMessage.Resource(R.string.msg_manual_reset))
        }
    }

    fun askAiCoach(userPrompt: String) {
        val state = uiState.value
        val studyLogs = state.entriesByCategory[TimeCategory.STUDY].orEmpty()
            .take(5)
            .joinToString("، ") { "${it.note} (${TimeFormatting.formatHMText(it.durationSec)})" }
            .ifEmpty { "لا توجد جلسات مسجلة بعد" }
        val homeLogs = state.entriesByCategory[TimeCategory.HOME].orEmpty()
            .take(5)
            .joinToString("، ") { "${it.note} (${TimeFormatting.formatHMText(it.durationSec)})" }
            .ifEmpty { "لا توجد مهام مسجلة بعد" }
        val pcLogs = state.entriesByCategory[TimeCategory.PC].orEmpty()
            .take(5)
            .joinToString("، ") { "${it.note} (${TimeFormatting.formatHMText(it.durationSec)})" }
            .ifEmpty { "لا توجد جلسات مسجلة بعد" }

        val fullPrompt = buildString {
            appendLine("اسم الشخصية: ${state.activeProfile.name}")
            appendLine("اليوم الحالي من دورة الـ 7 أيام: اليوم ${state.dayNumber} من 7")
            appendLine("استهلاك الـ PC هذا الأسبوع: ${TimeFormatting.formatHMText(state.pcUsedSec)} من أصل 12 ساعة (المتبقي: ${TimeFormatting.formatHMS(state.pcRemainingSec)})")
            appendLine("إجمالي المذاكرة: ${TimeFormatting.formatHMText(state.studyUsedSec)} (الهدف الأسبوعي: 20 ساعة)")
            appendLine("إجمالي المهام المنزلية: ${TimeFormatting.formatHMText(state.homeUsedSec)} (${state.entriesByCategory[TimeCategory.HOME].orEmpty().size} مهام)")
            appendLine("أحدث جلسات الـ PC: $pcLogs")
            appendLine("أحدث جلسات المذاكرة: $studyLogs")
            appendLine("أحدث المهام المنزلية: $homeLogs")
            appendLine()
            append("طلب المستخدم: ${userPrompt.trim()}")
        }

        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiState.value = AiCoachUiState.Loading
            val accumulated = StringBuilder()
            try {
                withTimeout(AI_TIMEOUT_MS) {
                    aiCoach.streamCoaching(fullPrompt).collect { chunk ->
                        if (chunk.isNotEmpty()) {
                            accumulated.append(chunk)
                            _aiState.value = AiCoachUiState.Streaming(accumulated.toString())
                        }
                    }
                }
                if (accumulated.isNotBlank()) {
                    _aiState.value = AiCoachUiState.Success(accumulated.toString())
                } else {
                    _aiState.value = AiCoachUiState.Error("لم يرجع النموذج أي نص. حاول مرة أخرى.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini AI streaming timed out", e)
                _aiState.value = AiCoachUiState.Error("انتهت مهلة الاتصال بـ Gemini بعد 60 ثانية. حاول مرة أخرى.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI generation failed", e)
                _aiState.value = AiCoachUiState.Error(
                    e.localizedMessage ?: "تعذر الاتصال بـ Gemini حالياً."
                )
            }
        }
    }

    fun clearAiResponse() {
        aiJob?.cancel()
        _aiState.value = AiCoachUiState.Idle
    }

    fun buildExportSummary(): String {
        val state = uiState.value
        val studyCount = state.entriesByCategory[TimeCategory.STUDY].orEmpty().size
        val homeCount = state.entriesByCategory[TimeCategory.HOME].orEmpty().size
        val dateStr = TimeFormatting.formatArabicExportDate(state.nowMs)
        return buildString {
            appendLine("ملخص الأسبوع - ${state.activeProfile.name} ($dateStr)")
            appendLine("--------------------------------")
            appendLine(
                "الـ PC المستهلك: ${TimeFormatting.formatHMS(state.pcUsedSec)} | المتبقي من 12س: ${
                    TimeFormatting.formatHMS(state.pcRemainingSec)
                }"
            )
            appendLine("المذاكرة: ${TimeFormatting.formatHMS(state.studyUsedSec)} ($studyCount جلسات)")
            appendLine("المهام المنزلية: ${TimeFormatting.formatHMS(state.homeUsedSec)} ($homeCount مهام)")
            append("إجمالي الوقت المنتج: ${TimeFormatting.formatHMS(state.productiveUsedSec)}")
        }
    }

    private fun defaultNote(
        category: TimeCategory,
        isLive: Boolean = false,
        isQuickChip: Boolean = false,
    ): String {
        val base = when (category) {
            TimeCategory.PC -> "جلسة PC"
            TimeCategory.STUDY -> "جلسة مذاكرة"
            TimeCategory.HOME -> "مهمة منزلية"
        }
        val source = when {
            isLive -> "مؤقت مباشر"
            isQuickChip -> "إضافة سريعة"
            else -> "إدخال يدوي"
        }
        return "$base ($source)"
    }
}
