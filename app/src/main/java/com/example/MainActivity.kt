package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.SmsViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.IncomeTaxScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SettingsBackupScreen
import com.example.ui.screens.StudentDetailTcScreen
import com.example.ui.screens.StudentDirectoryScreen
import com.example.ui.screens.StudentFormScreen
import com.example.ui.theme.ModelSchoolSmsTheme
import kotlinx.serialization.Serializable

@Serializable object DashboardRoute
@Serializable object DirectoryRoute
@Serializable object IncomeTaxRoute
@Serializable object SettingsRoute
@Serializable data class StudentFormRoute(val studentId: Long = -1L)
@Serializable data class StudentDetailRoute(val studentId: Long, val openTcTab: Boolean = false)

private data class TopLevelDestination(
    val labelRes: Int,
    val icon: ImageVector,
    val route: Any,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ModelSchoolSmsApp()
        }
    }
}

@Composable
private fun ModelSchoolSmsApp(viewModel: SmsViewModel = viewModel()) {
    val themePreference by viewModel.themePreference.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val filteredStudents by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val registers by viewModel.allRegisters.collectAsStateWithLifecycle()
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val taxInput by viewModel.taxInput.collectAsStateWithLifecycle()
    val taxResult by viewModel.taxResult.collectAsStateWithLifecycle()

    ModelSchoolSmsTheme(themePreference = themePreference) {
        if (currentUser == null) {
            LoginScreen(
                loginError = loginError,
                onLogin = viewModel::login,
                onClearError = viewModel::clearLoginError
            )
            return@ModelSchoolSmsTheme
        }

        val activeUser = currentUser!!
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(statusMessage) {
            statusMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                viewModel.clearStatusMessage()
            }
        }

        val topDestinations = remember {
            listOf(
                TopLevelDestination(R.string.nav_dashboard, Icons.Default.Dashboard, DashboardRoute, "nav_dashboard"),
                TopLevelDestination(R.string.nav_directory, Icons.Default.Groups, DirectoryRoute, "nav_directory"),
                TopLevelDestination(R.string.nav_tax, Icons.Default.AccountBalance, IncomeTaxRoute, "nav_tax"),
                TopLevelDestination(R.string.nav_settings, Icons.Default.Settings, SettingsRoute, "nav_settings")
            )
        }

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val isTopLevel = currentDestination?.let { dest ->
            dest.hasRoute<DashboardRoute>() ||
                dest.hasRoute<DirectoryRoute>() ||
                dest.hasRoute<IncomeTaxRoute>() ||
                dest.hasRoute<SettingsRoute>()
        } ?: true

        fun navigateTopLevel(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (isTopLevel && !useNavigationRail) {
                        NavigationBar {
                            topDestinations.forEach { dest ->
                                val selected = when (dest.route) {
                                    is DashboardRoute -> currentDestination?.hasRoute<DashboardRoute>() == true
                                    is DirectoryRoute -> currentDestination?.hasRoute<DirectoryRoute>() == true
                                    is IncomeTaxRoute -> currentDestination?.hasRoute<IncomeTaxRoute>() == true
                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = { Icon(dest.icon, contentDescription = stringResource(dest.labelRes)) },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopLevel && useNavigationRail) {
                        NavigationRail {
                            topDestinations.forEach { dest ->
                                val selected = when (dest.route) {
                                    is DashboardRoute -> currentDestination?.hasRoute<DashboardRoute>() == true
                                    is DirectoryRoute -> currentDestination?.hasRoute<DirectoryRoute>() == true
                                    is IncomeTaxRoute -> currentDestination?.hasRoute<IncomeTaxRoute>() == true
                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                    else -> false
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = { Icon(dest.icon, contentDescription = stringResource(dest.labelRes)) },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = DashboardRoute
                        ) {
                            composable<DashboardRoute> {
                                DashboardScreen(
                                    user = activeUser,
                                    stats = stats,
                                    registers = registers,
                                    onOpenDirectory = { regId ->
                                        viewModel.selectRegisterAndFilter(regId)
                                        navigateTopLevel(DirectoryRoute)
                                    },
                                    onAddStudent = {
                                        navController.navigate(StudentFormRoute(-1L))
                                    },
                                    onOpenTax = { navigateTopLevel(IncomeTaxRoute) },
                                    onOpenSettings = { navigateTopLevel(SettingsRoute) }
                                )
                            }

                            composable<DirectoryRoute> {
                                StudentDirectoryScreen(
                                    user = activeUser,
                                    students = filteredStudents,
                                    registers = registers,
                                    filters = filters,
                                    onUpdateFilters = viewModel::updateFilters,
                                    onClearFilters = viewModel::clearFilters,
                                    onAddStudent = { navController.navigate(StudentFormRoute(-1L)) },
                                    onEditStudent = { s -> navController.navigate(StudentFormRoute(s.id)) },
                                    onOpenStudentDetail = { s, openTc ->
                                        navController.navigate(StudentDetailRoute(s.id, openTc))
                                    },
                                    onDeleteStudent = viewModel::deleteStudent
                                )
                            }

                            composable<IncomeTaxRoute> {
                                IncomeTaxScreen(
                                    input = taxInput,
                                    result = taxResult,
                                    onUpdateInput = viewModel::updateTaxInput
                                )
                            }

                            composable<SettingsRoute> {
                                SettingsBackupScreen(
                                    currentUser = activeUser,
                                    users = users,
                                    registers = registers,
                                    auditLogs = auditLogs,
                                    themePreference = themePreference,
                                    onSetTheme = viewModel::setThemePreference,
                                    onUpsertRegister = viewModel::upsertRegister,
                                    onBuildBackupJson = viewModel::buildBackupJson,
                                    onBuildCsvExport = viewModel::buildCsvExport,
                                    onRestoreBackupJson = viewModel::restoreBackupFromJson,
                                    onClearAuditLogs = viewModel::clearAuditLogs,
                                    onLogout = viewModel::logout
                                )
                            }

                            composable<StudentFormRoute> { entry ->
                                val args = entry.toRoute<StudentFormRoute>()
                                val existing = allStudents.firstOrNull { it.id == args.studentId }
                                StudentFormScreen(
                                    existingStudent = existing,
                                    onBack = { navController.popBackStack() },
                                    onSave = { entity ->
                                        viewModel.saveStudent(entity) {
                                            navController.popBackStack()
                                        }
                                    }
                                )
                            }

                            composable<StudentDetailRoute> { entry ->
                                val args = entry.toRoute<StudentDetailRoute>()
                                val student = allStudents.firstOrNull { it.id == args.studentId }
                                if (student != null) {
                                    StudentDetailTcScreen(
                                        student = student,
                                        initialTabTc = args.openTcTab,
                                        canEdit = activeUser.canEditStudent,
                                        canGenerateTc = activeUser.canGenerateTc,
                                        onBack = { navController.popBackStack() },
                                        onEditStudent = { navController.navigate(StudentFormRoute(student.id)) },
                                        onIssueTc = { date, reason, conduct ->
                                            viewModel.issueTransferCertificate(student, date, reason, conduct)
                                        }
                                    )
                                } else {
                                    LaunchedEffect(Unit) { navController.popBackStack() }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
