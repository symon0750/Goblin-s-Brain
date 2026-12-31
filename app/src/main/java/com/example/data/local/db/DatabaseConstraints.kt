package com.example.data.local.db

import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Installs SQLite-level partial unique indexes and CHECK-equivalent triggers that Room @Entity
 * annotations cannot express natively, without altering Room's TableInfo validation hash.
 */
object DatabaseConstraints {

    const val SINGLE_OPEN_SESSION_INDEX_SQL =
        "CREATE UNIQUE INDEX IF NOT EXISTS idx_execution_sessions_single_open " +
            "ON execution_sessions((CASE WHEN state IN ('RUNNING', 'PAUSED') THEN 1 ELSE NULL END))"

    fun applyOnCreate(db: SupportSQLiteDatabase) {
        db.execSQL(SINGLE_OPEN_SESSION_INDEX_SQL)
        constraintTriggers.forEach(db::execSQL)
    }

    private val constraintTriggers: List<String> = listOf(
        // task_lists
        """
        CREATE TRIGGER IF NOT EXISTS trg_task_lists_check_insert
        BEFORE INSERT ON task_lists
        BEGIN
            SELECT CASE
                WHEN NEW.is_archived NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: task_lists.is_archived IN (0,1)')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_task_lists_check_update
        BEFORE UPDATE ON task_lists
        BEGIN
            SELECT CASE
                WHEN NEW.is_archived NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: task_lists.is_archived IN (0,1)')
            END;
        END
        """.trimIndent(),

        // recurrence_rules
        """
        CREATE TRIGGER IF NOT EXISTS trg_recurrence_rules_check_insert
        BEFORE INSERT ON recurrence_rules
        BEGIN
            SELECT CASE
                WHEN NEW.is_active NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.is_active IN (0,1)')
                WHEN NEW.interval_value < 1
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.interval_value >= 1')
                WHEN NEW.template_estimate_minutes IS NOT NULL AND NEW.template_estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.template_estimate_minutes > 0')
                WHEN NEW.max_occurrences IS NOT NULL AND NEW.max_occurrences < 1
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.max_occurrences >= 1')
                WHEN NEW.day_of_month IS NOT NULL AND (NEW.day_of_month < 1 OR NEW.day_of_month > 31)
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.day_of_month BETWEEN 1 AND 31')
                WHEN NEW.frequency NOT IN ('DAILY','WEEKLY','SPECIFIC_WEEKDAYS','MONTHLY','CUSTOM_DAYS','CUSTOM_WEEKS','CUSTOM_MONTHS')
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.frequency invalid')
                WHEN NEW.template_priority NOT IN ('NONE','LOW','MEDIUM','HIGH','URGENT')
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.template_priority invalid')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_recurrence_rules_check_update
        BEFORE UPDATE ON recurrence_rules
        BEGIN
            SELECT CASE
                WHEN NEW.is_active NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.is_active IN (0,1)')
                WHEN NEW.interval_value < 1
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.interval_value >= 1')
                WHEN NEW.template_estimate_minutes IS NOT NULL AND NEW.template_estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.template_estimate_minutes > 0')
                WHEN NEW.max_occurrences IS NOT NULL AND NEW.max_occurrences < 1
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.max_occurrences >= 1')
                WHEN NEW.day_of_month IS NOT NULL AND (NEW.day_of_month < 1 OR NEW.day_of_month > 31)
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.day_of_month BETWEEN 1 AND 31')
                WHEN NEW.frequency NOT IN ('DAILY','WEEKLY','SPECIFIC_WEEKDAYS','MONTHLY','CUSTOM_DAYS','CUSTOM_WEEKS','CUSTOM_MONTHS')
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.frequency invalid')
                WHEN NEW.template_priority NOT IN ('NONE','LOW','MEDIUM','HIGH','URGENT')
                THEN RAISE(ABORT, 'CHECK failed: recurrence_rules.template_priority invalid')
            END;
        END
        """.trimIndent(),

        // recurrence_template_subtasks
        """
        CREATE TRIGGER IF NOT EXISTS trg_rec_tpl_subtasks_check_insert
        BEFORE INSERT ON recurrence_template_subtasks
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: recurrence_template_subtasks.estimate_minutes > 0')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_rec_tpl_subtasks_check_update
        BEFORE UPDATE ON recurrence_template_subtasks
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: recurrence_template_subtasks.estimate_minutes > 0')
            END;
        END
        """.trimIndent(),

        // tasks
        """
        CREATE TRIGGER IF NOT EXISTS trg_tasks_check_insert
        BEFORE INSERT ON tasks
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: tasks.estimate_minutes > 0')
                WHEN NEW.priority NOT IN ('NONE','LOW','MEDIUM','HIGH','URGENT')
                THEN RAISE(ABORT, 'CHECK failed: tasks.priority invalid')
                WHEN NEW.status NOT IN ('ACTIVE','COMPLETED','SKIPPED','DELETED')
                THEN RAISE(ABORT, 'CHECK failed: tasks.status invalid')
                WHEN NEW.is_detached_override NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: tasks.is_detached_override IN (0,1)')
                WHEN NEW.recurrence_rule_id IS NOT NULL AND (NEW.occurrence_date IS NULL OR NEW.occurrence_index IS NULL OR NEW.due_date IS NULL)
                THEN RAISE(ABORT, 'CHECK failed: recurring task requires occurrence_date, occurrence_index and due_date')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_tasks_check_update
        BEFORE UPDATE ON tasks
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: tasks.estimate_minutes > 0')
                WHEN NEW.priority NOT IN ('NONE','LOW','MEDIUM','HIGH','URGENT')
                THEN RAISE(ABORT, 'CHECK failed: tasks.priority invalid')
                WHEN NEW.status NOT IN ('ACTIVE','COMPLETED','SKIPPED','DELETED')
                THEN RAISE(ABORT, 'CHECK failed: tasks.status invalid')
                WHEN NEW.is_detached_override NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: tasks.is_detached_override IN (0,1)')
                WHEN NEW.recurrence_rule_id IS NOT NULL AND (NEW.occurrence_date IS NULL OR NEW.occurrence_index IS NULL OR NEW.due_date IS NULL)
                THEN RAISE(ABORT, 'CHECK failed: recurring task requires occurrence_date, occurrence_index and due_date')
            END;
        END
        """.trimIndent(),

        // subtasks
        """
        CREATE TRIGGER IF NOT EXISTS trg_subtasks_check_insert
        BEFORE INSERT ON subtasks
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: subtasks.estimate_minutes > 0')
                WHEN NEW.is_completed NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: subtasks.is_completed IN (0,1)')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_subtasks_check_update
        BEFORE UPDATE ON subtasks
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: subtasks.estimate_minutes > 0')
                WHEN NEW.is_completed NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: subtasks.is_completed IN (0,1)')
            END;
        END
        """.trimIndent(),

        // execution_sessions
        """
        CREATE TRIGGER IF NOT EXISTS trg_exec_sessions_check_insert
        BEFORE INSERT ON execution_sessions
        BEGIN
            SELECT CASE
                WHEN NEW.state NOT IN ('RUNNING','PAUSED','COMPLETED','INTERRUPTED','ABANDONED')
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.state invalid')
                WHEN NEW.planned_duration_seconds < 0
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.planned_duration_seconds >= 0')
                WHEN NEW.accumulated_elapsed_seconds < 0
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.accumulated_elapsed_seconds >= 0')
                WHEN NEW.estimated_minutes_snapshot IS NOT NULL AND NEW.estimated_minutes_snapshot <= 0
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.estimated_minutes_snapshot > 0')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_exec_sessions_check_update
        BEFORE UPDATE ON execution_sessions
        BEGIN
            SELECT CASE
                WHEN NEW.state NOT IN ('RUNNING','PAUSED','COMPLETED','INTERRUPTED','ABANDONED')
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.state invalid')
                WHEN NEW.planned_duration_seconds < 0
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.planned_duration_seconds >= 0')
                WHEN NEW.accumulated_elapsed_seconds < 0
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.accumulated_elapsed_seconds >= 0')
                WHEN NEW.estimated_minutes_snapshot IS NOT NULL AND NEW.estimated_minutes_snapshot <= 0
                THEN RAISE(ABORT, 'CHECK failed: execution_sessions.estimated_minutes_snapshot > 0')
            END;
        END
        """.trimIndent(),

        // task_templates & task_template_items
        """
        CREATE TRIGGER IF NOT EXISTS trg_task_templates_check_insert
        BEFORE INSERT ON task_templates
        BEGIN
            SELECT CASE
                WHEN NEW.template_type NOT IN ('TASK','LIST')
                THEN RAISE(ABORT, 'CHECK failed: task_templates.template_type invalid')
                WHEN NEW.is_builtin NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: task_templates.is_builtin IN (0,1)')
                WHEN NEW.default_estimate_minutes IS NOT NULL AND NEW.default_estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: task_templates.default_estimate_minutes > 0')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_task_templates_check_update
        BEFORE UPDATE ON task_templates
        BEGIN
            SELECT CASE
                WHEN NEW.template_type NOT IN ('TASK','LIST')
                THEN RAISE(ABORT, 'CHECK failed: task_templates.template_type invalid')
                WHEN NEW.is_builtin NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: task_templates.is_builtin IN (0,1)')
                WHEN NEW.default_estimate_minutes IS NOT NULL AND NEW.default_estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: task_templates.default_estimate_minutes > 0')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_task_template_items_check_insert
        BEFORE INSERT ON task_template_items
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: task_template_items.estimate_minutes > 0')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_task_template_items_check_update
        BEFORE UPDATE ON task_template_items
        BEGIN
            SELECT CASE
                WHEN NEW.estimate_minutes IS NOT NULL AND NEW.estimate_minutes <= 0
                THEN RAISE(ABORT, 'CHECK failed: task_template_items.estimate_minutes > 0')
            END;
        END
        """.trimIndent(),

        // custom_tones
        """
        CREATE TRIGGER IF NOT EXISTS trg_custom_tones_check_insert
        BEFORE INSERT ON custom_tones
        BEGIN
            SELECT CASE
                WHEN NEW.is_builtin NOT IN (0, 1) OR NEW.is_favorite NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: custom_tones booleans IN (0,1)')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_custom_tones_check_update
        BEFORE UPDATE ON custom_tones
        BEGIN
            SELECT CASE
                WHEN NEW.is_builtin NOT IN (0, 1) OR NEW.is_favorite NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: custom_tones booleans IN (0,1)')
            END;
        END
        """.trimIndent(),

        // tool_history
        """
        CREATE TRIGGER IF NOT EXISTS trg_tool_history_check_insert
        BEFORE INSERT ON tool_history
        BEGIN
            SELECT CASE
                WHEN NEW.tool_type NOT IN ('FORMALIZER','JUDGE','PROFESSOR','CONSULTANT','ESTIMATOR','COMPILER','CHEF','MAGIC_TODO_AI')
                THEN RAISE(ABORT, 'CHECK failed: tool_history.tool_type invalid')
                WHEN NEW.is_pinned NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: tool_history.is_pinned IN (0,1)')
            END;
        END
        """.trimIndent(),
        """
        CREATE TRIGGER IF NOT EXISTS trg_tool_history_check_update
        BEFORE UPDATE ON tool_history
        BEGIN
            SELECT CASE
                WHEN NEW.tool_type NOT IN ('FORMALIZER','JUDGE','PROFESSOR','CONSULTANT','ESTIMATOR','COMPILER','CHEF','MAGIC_TODO_AI')
                THEN RAISE(ABORT, 'CHECK failed: tool_history.tool_type invalid')
                WHEN NEW.is_pinned NOT IN (0, 1)
                THEN RAISE(ABORT, 'CHECK failed: tool_history.is_pinned IN (0,1)')
            END;
        END
        """.trimIndent()
    )
}
