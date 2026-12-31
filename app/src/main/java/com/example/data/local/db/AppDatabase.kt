package com.example.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AppMetadataDao
import com.example.data.local.dao.CustomToneDao
import com.example.data.local.dao.ExecutionSessionDao
import com.example.data.local.dao.RecurrenceRuleDao
import com.example.data.local.dao.RecurrenceTemplateSubtaskDao
import com.example.data.local.dao.SubtaskDao
import com.example.data.local.dao.TaskDao
import com.example.data.local.dao.TaskListDao
import com.example.data.local.dao.TaskTemplateDao
import com.example.data.local.dao.TaskTemplateItemDao
import com.example.data.local.dao.ToolHistoryDao
import com.example.data.local.entity.AppMetadataEntity
import com.example.data.local.entity.CustomToneEntity
import com.example.data.local.entity.ExecutionSessionEntity
import com.example.data.local.entity.RecurrenceRuleEntity
import com.example.data.local.entity.RecurrenceTemplateSubtaskEntity
import com.example.data.local.entity.SubtaskEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TaskListEntity
import com.example.data.local.entity.TaskTemplateEntity
import com.example.data.local.entity.TaskTemplateItemEntity
import com.example.data.local.entity.ToolHistoryEntity

@Database(
    entities = [
        TaskListEntity::class,
        RecurrenceRuleEntity::class,
        RecurrenceTemplateSubtaskEntity::class,
        TaskEntity::class,
        SubtaskEntity::class,
        ExecutionSessionEntity::class,
        TaskTemplateEntity::class,
        TaskTemplateItemEntity::class,
        CustomToneEntity::class,
        ToolHistoryEntity::class,
        AppMetadataEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskListDao(): TaskListDao
    abstract fun recurrenceRuleDao(): RecurrenceRuleDao
    abstract fun recurrenceTemplateSubtaskDao(): RecurrenceTemplateSubtaskDao
    abstract fun taskDao(): TaskDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun executionSessionDao(): ExecutionSessionDao
    abstract fun taskTemplateDao(): TaskTemplateDao
    abstract fun taskTemplateItemDao(): TaskTemplateItemDao
    abstract fun customToneDao(): CustomToneDao
    abstract fun toolHistoryDao(): ToolHistoryDao
    abstract fun appMetadataDao(): AppMetadataDao

    companion object {
        const val DATABASE_NAME = "goblins_brain.db"

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .addCallback(IntegrityCallback)
                .build()

        fun buildInMemory(context: Context): AppDatabase =
            Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                AppDatabase::class.java
            )
                .addCallback(IntegrityCallback)
                .allowMainThreadQueries()
                .build()

        val IntegrityCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                DatabaseConstraints.applyOnCreate(db)
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.execSQL("PRAGMA foreign_keys = ON")
            }
        }
    }
}
