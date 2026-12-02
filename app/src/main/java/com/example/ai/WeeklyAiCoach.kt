package com.example.ai

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Loading : AiCoachUiState
    data class Streaming(val text: String) : AiCoachUiState
    data class Success(val text: String) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

class WeeklyAiCoach {
    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "أنت مدرب إنتاجية وتنظيم وقت ذكي تتحدث باللغة العربية الواضحة والودودة. " +
                        "تساعد المستخدم في موازنة وقته الأسبوعي بين رصيد الـ PC (الحد الأسبوعي 12 ساعة)، " +
                        "والمذاكرة (هدف أسبوعي 20 ساعة)، والمهام المنزلية. " +
                        "قدّم نصائح عملية ومختصرة ومنظمة بنقاط واضحة بناءً على الأرقام الفعلية للمستخدم."
                )
            },
        )
    }

    fun streamCoaching(prompt: String): Flow<String> {
        return model.generateContentStream(prompt).map { chunk -> chunk.text.orEmpty() }
    }
}
