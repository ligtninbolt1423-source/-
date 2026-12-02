package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.GuestAvatar
import com.example.model.TimeFormatting

@Database(
    entities = [TimeEntryEntity::class, GuestProfileEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun timeEntryDao(): TimeEntryDao
    abstract fun guestProfileDao(): GuestProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val nowMs = System.currentTimeMillis()
                val startOfDay = TimeFormatting.startOfTodayMs(nowMs)
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `guest_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `avatarKey` TEXT NOT NULL,
                        `cycleStartMs` INTEGER NOT NULL,
                        `pcRunning` INTEGER NOT NULL,
                        `pcElapsedSec` INTEGER NOT NULL,
                        `pcLastTickMs` INTEGER NOT NULL,
                        `studyRunning` INTEGER NOT NULL,
                        `studyElapsedSec` INTEGER NOT NULL,
                        `studyLastTickMs` INTEGER NOT NULL,
                        `homeRunning` INTEGER NOT NULL,
                        `homeElapsedSec` INTEGER NOT NULL,
                        `homeLastTickMs` INTEGER NOT NULL,
                        `createdAtMs` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `guest_profiles` (
                        `id`, `name`, `avatarKey`, `cycleStartMs`,
                        `pcRunning`, `pcElapsedSec`, `pcLastTickMs`,
                        `studyRunning`, `studyElapsedSec`, `studyLastTickMs`,
                        `homeRunning`, `homeElapsedSec`, `homeLastTickMs`,
                        `createdAtMs`
                    ) VALUES (
                        1, 'ضيف 1', '${GuestAvatar.PERSON.name}', $startOfDay,
                        0, 0, -1, 0, 0, -1, 0, 0, -1, $nowMs
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE `time_entries` ADD COLUMN `profileId` INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "weekly_time_tracker.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
