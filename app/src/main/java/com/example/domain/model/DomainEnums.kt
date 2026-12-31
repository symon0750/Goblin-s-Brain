package com.example.domain.model

enum class TaskPriority {
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

enum class TaskStatus {
    ACTIVE,
    COMPLETED,
    SKIPPED,
    DELETED
}

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    SPECIFIC_WEEKDAYS,
    MONTHLY,
    CUSTOM_DAYS,
    CUSTOM_WEEKS,
    CUSTOM_MONTHS
}

enum class ExecutionSessionState {
    RUNNING,
    PAUSED,
    COMPLETED,
    INTERRUPTED,
    ABANDONED
}

enum class TemplateType {
    TASK,
    LIST
}

enum class ToolType {
    FORMALIZER,
    JUDGE,
    PROFESSOR,
    CONSULTANT,
    ESTIMATOR,
    COMPILER,
    CHEF,
    MAGIC_TODO_AI
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

enum class ExportFormat {
    JSON,
    MARKDOWN,
    ICAL,
    TODOIST_CSV
}
