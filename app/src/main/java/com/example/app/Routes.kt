package com.example.app

/**
 * Structured string navigation routes coordinated exclusively by app/ (ADR-009).
 */
object Routes {
    const val MAGIC_TODO = "magic_todo"
    const val TASKMASTER = "taskmaster"
    const val FORMALIZER = "formalizer"
    const val JUDGE = "judge"
    const val PROFESSOR = "professor"
    const val CONSULTANT = "consultant"
    const val ESTIMATOR = "estimator"
    const val COMPILER = "compiler"
    const val CHEF = "chef"
    const val SETTINGS = "settings"

    val ALL: List<String> = listOf(
        MAGIC_TODO,
        TASKMASTER,
        FORMALIZER,
        JUDGE,
        PROFESSOR,
        CONSULTANT,
        ESTIMATOR,
        COMPILER,
        CHEF,
        SETTINGS
    )
}
