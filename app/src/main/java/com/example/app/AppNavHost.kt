package com.example.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.ui.AdaptiveScaffold
import com.example.core.ui.NavDestinationItem
import com.example.feature.chef.ChefScreen
import com.example.feature.compiler.CompilerScreen
import com.example.feature.consultant.ConsultantScreen
import com.example.feature.estimator.EstimatorScreen
import com.example.feature.formalizer.FormalizerScreen
import com.example.feature.judge.JudgeScreen
import com.example.feature.magictodo.MagicToDoScreen
import com.example.feature.professor.ProfessorScreen
import com.example.feature.settings.SettingsScreen
import com.example.feature.taskmaster.TaskmasterScreen
import kotlinx.coroutines.launch

@Composable
fun GoblinsBrainApp(
    container: AppContainer,
    startDestination: String = Routes.MAGIC_TODO,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: startDestination
    val scope = rememberCoroutineScope()

    val destinations = listOf(
        NavDestinationItem(
            route = Routes.MAGIC_TODO,
            label = stringResource(R.string.tool_magic_todo),
            icon = Icons.Outlined.CheckBox,
            testTag = "magic_todo",
            isPrimaryCompact = true
        ),
        NavDestinationItem(
            route = Routes.TASKMASTER,
            label = stringResource(R.string.tool_taskmaster),
            icon = Icons.Outlined.Timer,
            testTag = "taskmaster",
            isPrimaryCompact = true
        ),
        NavDestinationItem(
            route = Routes.COMPILER,
            label = stringResource(R.string.tool_compiler),
            icon = Icons.Outlined.Lightbulb,
            testTag = "compiler",
            isPrimaryCompact = true
        ),
        NavDestinationItem(
            route = Routes.FORMALIZER,
            label = stringResource(R.string.tool_formalizer),
            icon = Icons.Outlined.AutoFixHigh,
            testTag = "formalizer"
        ),
        NavDestinationItem(
            route = Routes.JUDGE,
            label = stringResource(R.string.tool_judge),
            icon = Icons.Outlined.Balance,
            testTag = "judge"
        ),
        NavDestinationItem(
            route = Routes.PROFESSOR,
            label = stringResource(R.string.tool_professor),
            icon = Icons.Outlined.School,
            testTag = "professor"
        ),
        NavDestinationItem(
            route = Routes.CONSULTANT,
            label = stringResource(R.string.tool_consultant),
            icon = Icons.Outlined.Forum,
            testTag = "consultant"
        ),
        NavDestinationItem(
            route = Routes.ESTIMATOR,
            label = stringResource(R.string.tool_estimator),
            icon = Icons.Outlined.HourglassTop,
            testTag = "estimator"
        ),
        NavDestinationItem(
            route = Routes.CHEF,
            label = stringResource(R.string.tool_chef),
            icon = Icons.Outlined.Restaurant,
            testTag = "chef"
        ),
        NavDestinationItem(
            route = Routes.SETTINGS,
            label = stringResource(R.string.nav_settings),
            icon = Icons.Outlined.Settings,
            testTag = "settings"
        )
    )

    AdaptiveScaffold(
        destinations = destinations,
        currentRoute = currentRoute,
        toolsMenuLabel = stringResource(R.string.nav_tools_menu),
        toolsSheetTitle = stringResource(R.string.nav_tools_sheet_title),
        onNavigate = { targetRoute ->
            navController.navigate(targetRoute) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            scope.launch { container.updateLastRouteUseCase(targetRoute) }
        },
        modifier = modifier
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.MAGIC_TODO) {
                MagicToDoScreen(viewModel = viewModel(factory = container.magicToDoViewModelFactory()))
            }
            composable(Routes.TASKMASTER) {
                TaskmasterScreen(viewModel = viewModel(factory = container.taskmasterViewModelFactory()))
            }
            composable(Routes.FORMALIZER) {
                FormalizerScreen(viewModel = viewModel(factory = container.formalizerViewModelFactory()))
            }
            composable(Routes.JUDGE) {
                JudgeScreen(viewModel = viewModel(factory = container.judgeViewModelFactory()))
            }
            composable(Routes.PROFESSOR) {
                ProfessorScreen(viewModel = viewModel(factory = container.professorViewModelFactory()))
            }
            composable(Routes.CONSULTANT) {
                ConsultantScreen(viewModel = viewModel(factory = container.consultantViewModelFactory()))
            }
            composable(Routes.ESTIMATOR) {
                EstimatorScreen(viewModel = viewModel(factory = container.estimatorViewModelFactory()))
            }
            composable(Routes.COMPILER) {
                CompilerScreen(viewModel = viewModel(factory = container.compilerViewModelFactory()))
            }
            composable(Routes.CHEF) {
                ChefScreen(viewModel = viewModel(factory = container.chefViewModelFactory()))
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(viewModel = viewModel(factory = container.settingsViewModelFactory()))
            }
        }
    }
}
