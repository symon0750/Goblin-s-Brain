package com.example.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.AppDatabase
import com.example.data.local.entity.ExecutionSessionEntity
import com.example.data.local.entity.RecurrenceRuleEntity
import com.example.data.local.entity.RecurrenceTemplateSubtaskEntity
import com.example.data.local.entity.SubtaskEntity
import com.example.data.local.entity.TaskEntity
import com.example.data.local.entity.TaskListEntity
import com.example.data.local.entity.TaskTemplateEntity
import com.example.data.local.entity.TaskTemplateItemEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppDatabaseConstraintsTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = AppDatabase.buildInMemory(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun foreignKeysPragmaIsEnabled() {
        val cursor = db.openHelper.readableDatabase.query("PRAGMA foreign_keys")
        cursor.use {
            assertTrue(it.moveToFirst())
            assertEquals(1, it.getInt(0))
        }
    }

    @Test(expected = SQLiteConstraintException::class)
    fun subtasksCompositeForeignKeyRejectsParentFromAnotherTask() = runTest {
        seedListAndTasks()
        db.subtaskDao().insert(
            SubtaskEntity(
                id = "sub-a1", taskId = "task-a", parentSubtaskId = null,
                title = "Sub A1", sortOrder = 0, createdAtMs = 1L, updatedAtMs = 1L
            )
        )
        // Must fail: parent sub-a1 belongs to task-a, not task-b
        db.subtaskDao().insert(
            SubtaskEntity(
                id = "sub-b1", taskId = "task-b", parentSubtaskId = "sub-a1",
                title = "Cross-task child", sortOrder = 0, createdAtMs = 1L, updatedAtMs = 1L
            )
        )
    }

    @Test(expected = SQLiteConstraintException::class)
    fun templateSubtasksCompositeForeignKeyRejectsParentFromAnotherRule() = runTest {
        seedList("list-1")
        db.recurrenceRuleDao().insert(sampleRule("rule-1", "list-1"))
        db.recurrenceRuleDao().insert(sampleRule("rule-2", "list-1"))
        db.recurrenceTemplateSubtaskDao().insert(
            RecurrenceTemplateSubtaskEntity(
                id = "ts-1", ruleId = "rule-1", parentTemplateSubtaskId = null,
                title = "Template A", sortOrder = 0, createdAtMs = 1L, updatedAtMs = 1L
            )
        )
        db.recurrenceTemplateSubtaskDao().insert(
            RecurrenceTemplateSubtaskEntity(
                id = "ts-2", ruleId = "rule-2", parentTemplateSubtaskId = "ts-1",
                title = "Invalid cross-rule child", sortOrder = 0, createdAtMs = 1L, updatedAtMs = 1L
            )
        )
    }

    @Test(expected = SQLiteConstraintException::class)
    fun taskTemplateItemsCompositeForeignKeyRejectsParentFromAnotherTemplate() = runTest {
        db.taskTemplateDao().insert(
            TaskTemplateEntity("tpl-1", "Tpl 1", "TASK", createdAtMs = 1L, updatedAtMs = 1L)
        )
        db.taskTemplateDao().insert(
            TaskTemplateEntity("tpl-2", "Tpl 2", "TASK", createdAtMs = 1L, updatedAtMs = 1L)
        )
        db.taskTemplateItemDao().insert(
            TaskTemplateItemEntity("ti-1", "tpl-1", null, "Root item", sortOrder = 0)
        )
        db.taskTemplateItemDao().insert(
            TaskTemplateItemEntity("ti-2", "tpl-2", "ti-1", "Cross-template item", sortOrder = 0)
        )
    }

    @Test(expected = SQLiteConstraintException::class)
    fun uniqueRuleAndOccurrenceDateRejectsDuplicateOccurrence() = runTest {
        seedList("list-1")
        db.recurrenceRuleDao().insert(sampleRule("rule-1", "list-1"))
        db.taskDao().insert(
            sampleTask("occ-1", "list-1").copy(
                recurrenceRuleId = "rule-1",
                occurrenceDate = "2026-05-01",
                occurrenceIndex = 1,
                dueDate = "2026-05-01"
            )
        )
        db.taskDao().insert(
            sampleTask("occ-2", "list-1").copy(
                recurrenceRuleId = "rule-1",
                occurrenceDate = "2026-05-01",
                occurrenceIndex = 1,
                dueDate = "2026-05-01"
            )
        )
    }

    @Test
    fun multipleStandaloneTasksWithNullRuleAreAllowed() = runTest {
        seedListAndTasks()
        assertNotNull(db.taskDao().findById("task-a"))
        assertNotNull(db.taskDao().findById("task-b"))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun deleteTaskListIsRestrictedWhenTasksExist() = runTest {
        seedListAndTasks()
        db.taskListDao().deleteById("list-1")
    }

    @Test
    fun deleteTaskSetsExecutionSessionTaskIdNullAndPreservesSnapshot() = runTest {
        seedListAndTasks()
        db.executionSessionDao().insert(
            ExecutionSessionEntity(
                id = "sess-1",
                taskId = "task-a",
                taskTitleSnapshot = "Tarefa A",
                taskListNameSnapshot = "Pessoal",
                state = "COMPLETED",
                plannedDurationSeconds = 600,
                accumulatedElapsedSeconds = 540,
                startedAtMs = 100L,
                endedAtMs = 640_000L
            )
        )
        db.taskDao().deleteById("task-a")

        val preserved = db.executionSessionDao().findById("sess-1")
        assertNotNull(preserved)
        assertNull(preserved?.taskId)
        assertEquals("Tarefa A", preserved?.taskTitleSnapshot)
    }

    @Test
    fun deleteRecurrenceRuleSetsTaskRuleIdNullAndPreservesHistory() = runTest {
        seedList("list-1")
        db.recurrenceRuleDao().insert(sampleRule("rule-1", "list-1"))
        db.taskDao().insert(
            sampleTask("occ-1", "list-1").copy(
                status = "COMPLETED",
                recurrenceRuleId = "rule-1",
                ruleSnapshotTitle = "Limpeza diária",
                occurrenceDate = "2026-05-01",
                occurrenceIndex = 1,
                dueDate = "2026-05-01",
                completedAtMs = 500L
            )
        )
        db.recurrenceRuleDao().deleteById("rule-1")

        val preserved = db.taskDao().findById("occ-1")
        assertNotNull(preserved)
        assertNull(preserved?.recurrenceRuleId)
        assertEquals("Limpeza diária", preserved?.ruleSnapshotTitle)
    }

    @Test(expected = SQLiteConstraintException::class)
    fun singleOpenSessionPartialUniqueIndexRejectsSecondOpenSession() = runTest {
        seedListAndTasks()
        db.executionSessionDao().insert(
            ExecutionSessionEntity(
                id = "sess-open-1", taskId = "task-a",
                taskTitleSnapshot = "Tarefa A", taskListNameSnapshot = "Pessoal",
                state = "RUNNING", plannedDurationSeconds = 300,
                accumulatedElapsedSeconds = 0, startedAtMs = 10L, lastResumedAtMs = 10L
            )
        )
        db.executionSessionDao().insert(
            ExecutionSessionEntity(
                id = "sess-open-2", taskId = "task-b",
                taskTitleSnapshot = "Tarefa B", taskListNameSnapshot = "Pessoal",
                state = "PAUSED", plannedDurationSeconds = 300,
                accumulatedElapsedSeconds = 60, startedAtMs = 20L, pausedAtMs = 80L
            )
        )
    }

    @Test
    fun multipleFinishedSessionsAreAllowed() = runTest {
        seedListAndTasks()
        db.executionSessionDao().insert(
            ExecutionSessionEntity(
                id = "sess-done-1", taskId = "task-a",
                taskTitleSnapshot = "Tarefa A", taskListNameSnapshot = "Pessoal",
                state = "COMPLETED", plannedDurationSeconds = 300,
                accumulatedElapsedSeconds = 300, startedAtMs = 10L, endedAtMs = 310L
            )
        )
        db.executionSessionDao().insert(
            ExecutionSessionEntity(
                id = "sess-done-2", taskId = "task-b",
                taskTitleSnapshot = "Tarefa B", taskListNameSnapshot = "Pessoal",
                state = "INTERRUPTED", plannedDurationSeconds = 300,
                accumulatedElapsedSeconds = 100, startedAtMs = 400L, endedAtMs = 500L
            )
        )
        assertNotNull(db.executionSessionDao().findById("sess-done-1"))
        assertNotNull(db.executionSessionDao().findById("sess-done-2"))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun checkTriggerRejectsRecurringTaskWithoutOccurrenceIdentity() = runTest {
        seedList("list-1")
        db.recurrenceRuleDao().insert(sampleRule("rule-1", "list-1"))
        db.taskDao().insert(
            sampleTask("invalid-occ", "list-1").copy(
                recurrenceRuleId = "rule-1",
                occurrenceDate = null,
                occurrenceIndex = null,
                dueDate = null
            )
        )
    }

    @Test(expected = SQLiteConstraintException::class)
    fun checkTriggerRejectsZeroEstimateMinutes() = runTest {
        seedList("list-1")
        db.taskDao().insert(sampleTask("bad-est", "list-1").copy(estimateMinutes = 0))
    }

    @Test
    fun ruleLineageSelfReferencesSupportSetNullOnDelete() = runTest {
        seedList("list-1")
        db.recurrenceRuleDao().insert(sampleRule("rule-old", "list-1").copy(isActive = 0))
        db.recurrenceRuleDao().insert(
            sampleRule("rule-new", "list-1").copy(previousRuleId = "rule-old")
        )
        db.recurrenceRuleDao().upsert(
            sampleRule("rule-old", "list-1").copy(isActive = 0, replacedByRuleId = "rule-new")
        )
        db.recurrenceRuleDao().deleteById("rule-old")
        val surviving = db.recurrenceRuleDao().findById("rule-new")
        assertNotNull(surviving)
        assertNull(surviving?.previousRuleId)
    }

    private suspend fun seedList(id: String) {
        db.taskListDao().insert(
            TaskListEntity(id = id, name = "Pessoal", sortOrder = 0, createdAtMs = 1L, updatedAtMs = 1L)
        )
    }

    private suspend fun seedListAndTasks() {
        seedList("list-1")
        db.taskDao().insert(sampleTask("task-a", "list-1"))
        db.taskDao().insert(sampleTask("task-b", "list-1"))
    }

    private fun sampleTask(id: String, listId: String) = TaskEntity(
        id = id,
        taskListId = listId,
        title = "Task $id",
        sortOrder = 0,
        createdAtMs = 1L,
        updatedAtMs = 1L
    )

    private fun sampleRule(id: String, listId: String) = RecurrenceRuleEntity(
        id = id,
        taskListId = listId,
        templateTitle = "Limpeza diária",
        frequency = "DAILY",
        startDate = "2026-05-01",
        timezoneId = "America/Sao_Paulo",
        createdAtMs = 1L,
        updatedAtMs = 1L
    )
}
