package com.example.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.application.usecase.backup.ObserveUserPreferencesUseCase
import com.example.application.usecase.backup.UpdateLastRouteUseCase
import com.example.application.usecase.backup.UpdateThemePreferenceUseCase
import com.example.application.usecase.recurrence.ObserveActiveRecurrenceRulesUseCase
import com.example.application.usecase.taskmaster.ObserveOpenExecutionSessionUseCase
import com.example.application.usecase.todo.ObserveTaskListsUseCase
import com.example.application.usecase.tools.ObserveToolHistoryUseCase
import com.example.core.common.Clock
import com.example.core.common.DispatchersProvider
import com.example.core.common.IdGenerator
import com.example.data.ai.AiGatewayImpl
import com.example.data.ai.DisabledOfflineAiProvider
import com.example.data.export.DeferredBackupStorage
import com.example.data.export.DeferredExportWriter
import com.example.data.local.db.AppDatabase
import com.example.data.local.prefs.UserPreferencesDataStore
import com.example.data.repository.DefaultDispatchersProvider
import com.example.data.repository.HistoryRepositoryImpl
import com.example.data.repository.PreferencesRepositoryImpl
import com.example.data.repository.RecurrenceRepositoryImpl
import com.example.data.repository.RoomTransactionRunner
import com.example.data.repository.SessionRepositoryImpl
import com.example.data.repository.SystemClock
import com.example.data.repository.TaskRepositoryImpl
import com.example.data.repository.TemplateRepositoryImpl
import com.example.data.repository.UuidIdGenerator
import com.example.data.speech.UnavailableSpeechTranscriber
import com.example.domain.port.AiGateway
import com.example.domain.port.AiProvider
import com.example.domain.port.BackupStorage
import com.example.domain.port.ExportWriter
import com.example.domain.port.SpeechTranscriber
import com.example.domain.port.TransactionRunner
import com.example.domain.repository.HistoryRepository
import com.example.domain.repository.PreferencesRepository
import com.example.domain.repository.RecurrenceRepository
import com.example.domain.repository.SessionRepository
import com.example.domain.repository.TaskRepository
import com.example.domain.repository.TemplateRepository
import com.example.feature.chef.ChefViewModel
import com.example.feature.compiler.CompilerViewModel
import com.example.feature.consultant.ConsultantViewModel
import com.example.feature.estimator.EstimatorViewModel
import com.example.feature.formalizer.FormalizerViewModel
import com.example.feature.judge.JudgeViewModel
import com.example.feature.magictodo.MagicToDoViewModel
import com.example.feature.professor.ProfessorViewModel
import com.example.feature.settings.SettingsViewModel
import com.example.feature.taskmaster.TaskmasterViewModel

/**
 * Sole Composition Root for Goblin's Brain (manual constructor DI, ADR-001).
 * Connects concrete Data implementations to Domain contracts, Application use cases,
 * and Presentation ViewModel factories.
 */
class AppContainer(
    private val appContext: Context,
    databaseOverride: AppDatabase? = null
) {
    val clock: Clock by lazy { SystemClock() }
    val idGenerator: IdGenerator by lazy { UuidIdGenerator() }
    val dispatchers: DispatchersProvider by lazy { DefaultDispatchersProvider() }

    val database: AppDatabase by lazy { databaseOverride ?: AppDatabase.build(appContext) }
    val preferencesDataStore: UserPreferencesDataStore by lazy {
        UserPreferencesDataStore(appContext)
    }

    // Domain ports
    val transactionRunner: TransactionRunner by lazy { RoomTransactionRunner(database) }
    val aiProvider: AiProvider by lazy { DisabledOfflineAiProvider() }
    val aiGateway: AiGateway by lazy { AiGatewayImpl(aiProvider) }
    val speechTranscriber: SpeechTranscriber by lazy { UnavailableSpeechTranscriber() }
    val exportWriter: ExportWriter by lazy { DeferredExportWriter() }
    val backupStorage: BackupStorage by lazy { DeferredBackupStorage() }

    // Domain repositories
    val taskRepository: TaskRepository by lazy {
        TaskRepositoryImpl(
            taskListDao = database.taskListDao(),
            taskDao = database.taskDao(),
            subtaskDao = database.subtaskDao()
        )
    }
    val recurrenceRepository: RecurrenceRepository by lazy {
        RecurrenceRepositoryImpl(
            recurrenceRuleDao = database.recurrenceRuleDao(),
            recurrenceTemplateSubtaskDao = database.recurrenceTemplateSubtaskDao()
        )
    }
    val sessionRepository: SessionRepository by lazy {
        SessionRepositoryImpl(executionSessionDao = database.executionSessionDao())
    }
    val templateRepository: TemplateRepository by lazy {
        TemplateRepositoryImpl(
            taskTemplateDao = database.taskTemplateDao(),
            taskTemplateItemDao = database.taskTemplateItemDao()
        )
    }
    val historyRepository: HistoryRepository by lazy {
        HistoryRepositoryImpl(
            toolHistoryDao = database.toolHistoryDao(),
            customToneDao = database.customToneDao(),
            appMetadataDao = database.appMetadataDao()
        )
    }
    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepositoryImpl(dataStore = preferencesDataStore)
    }

    // Application use cases
    val observeTaskListsUseCase: ObserveTaskListsUseCase by lazy {
        ObserveTaskListsUseCase(taskRepository)
    }
    val observeActiveRecurrenceRulesUseCase: ObserveActiveRecurrenceRulesUseCase by lazy {
        ObserveActiveRecurrenceRulesUseCase(recurrenceRepository)
    }
    val observeOpenExecutionSessionUseCase: ObserveOpenExecutionSessionUseCase by lazy {
        ObserveOpenExecutionSessionUseCase(sessionRepository)
    }
    val observeToolHistoryUseCase: ObserveToolHistoryUseCase by lazy {
        ObserveToolHistoryUseCase(historyRepository)
    }
    val observeUserPreferencesUseCase: ObserveUserPreferencesUseCase by lazy {
        ObserveUserPreferencesUseCase(preferencesRepository)
    }
    val updateThemePreferenceUseCase: UpdateThemePreferenceUseCase by lazy {
        UpdateThemePreferenceUseCase(preferencesRepository)
    }
    val updateLastRouteUseCase: UpdateLastRouteUseCase by lazy {
        UpdateLastRouteUseCase(preferencesRepository)
    }

    fun magicToDoViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        MagicToDoViewModel(
            observeTaskListsUseCase = observeTaskListsUseCase,
            observeActiveRecurrenceRulesUseCase = observeActiveRecurrenceRulesUseCase
        )
    }

    fun taskmasterViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        TaskmasterViewModel(observeOpenExecutionSessionUseCase = observeOpenExecutionSessionUseCase)
    }

    fun formalizerViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        FormalizerViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun judgeViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        JudgeViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun professorViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        ProfessorViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun consultantViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        ConsultantViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun estimatorViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        EstimatorViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun compilerViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        CompilerViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun chefViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        ChefViewModel(observeToolHistoryUseCase = observeToolHistoryUseCase)
    }

    fun settingsViewModelFactory(): ViewModelProvider.Factory = singleFactory {
        SettingsViewModel(
            observeUserPreferencesUseCase = observeUserPreferencesUseCase,
            updateThemePreferenceUseCase = updateThemePreferenceUseCase
        )
    }

    private inline fun <reified VM : ViewModel> singleFactory(
        crossinline create: () -> VM
    ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(VM::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return create() as T
        }
    }
}
