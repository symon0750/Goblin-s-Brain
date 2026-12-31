package com.example.domain.service

/**
 * Architectural policy defaults consolidated in README v1.3 (ADR-008, ADR-011).
 * Domain scheduling and scoring algorithms are implemented in Stages 2, 4, and 5.
 */
object DomainPolicyDefaults {
    const val RECURRENCE_LOOKAHEAD_DAYS: Int = 0
    const val MAX_CATCHUP_OCCURRENCES: Int = 30
    const val UNDO_REDO_STACK_LIMIT: Int = 30
    const val HISTORY_PAGE_SIZE: Int = 50
}
