package com.example.studyhub.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.studyhub.data.local.dao.*
import com.example.studyhub.data.local.entity.*

@Database(
    entities = [
        TaskEntity::class,
        SubjectEntity::class,
        NoteEntity::class,
        UserEntity::class,
        CalendarEventEntity::class,
        StudySessionEntity::class,
        StudySpotEntity::class,
        BadgeEntity::class,
        StatsEntity::class,
        SettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subjectDao(): SubjectDao
    abstract fun noteDao(): NoteDao
    abstract fun userDao(): UserDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun studySpotDao(): StudySpotDao
    abstract fun badgeDao(): BadgeDao
    abstract fun statsDao(): StatsDao
    abstract fun settingsDao(): SettingsDao
}