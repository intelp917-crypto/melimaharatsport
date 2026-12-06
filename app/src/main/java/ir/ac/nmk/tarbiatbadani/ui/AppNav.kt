package ir.ac.nmk.tarbiatbadani.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.screens.AboutScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AssessmentScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AthleteDetailScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AttendanceScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ExamScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ExerciseBankScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.GroupsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.HealthScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.HomeScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.LockScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ProfileFormScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ProgramDetailScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ProgramsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ReportsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.SettingsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.SetupScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.SplashScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.StandardsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.StudentsScreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange

@Composable
fun AppRoot(state: AppState, viewModel: AppViewModel) {
    when {
        state.loading -> SplashScreen()
        !state.setupDone -> SetupScreen(
            onDone = { name, school, pin -> viewModel.completeSetup(name, school, pin) },
        )
        state.locked -> LockScreen(pin = state.pin, onUnlock = viewModel::unlock)
        else -> MainNavigation(state = state, appViewModel = viewModel)
    }
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val coachTabs = listOf(
    TabItem("attendance", "حضور و غیاب", Icons.Default.Checklist),
    TabItem("students", "دانش‌آموزان", Icons.Default.Groups),
    TabItem("exam", "امتحان", Icons.Default.Assessment),
    TabItem("exercises", "حرکات", Icons.Default.FitnessCenter),
    TabItem("reports", "گزارش‌ها", Icons.Default.Insights),
)

@Composable
fun MainNavigation(state: AppState, appViewModel: AppViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val isTabRoute = coachTabs.any { it.route == route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isTabRoute) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    coachTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo("attendance") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(tab.label, style = MaterialTheme.typography.labelSmall)
                            },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "attendance",
            modifier = Modifier.padding(padding),
        ) {
            composable("attendance") {
                HomeScreen(
                    coachName = state.coachName,
                    onOpenSettings = { navController.navigate("settings") },
                    onOpenGroups = { navController.navigate("groups") },
                    onOpenExam = { navController.navigate("exam") },
                    onOpenReports = { navController.navigate("reports") },
                    onOpenHistory = { navController.navigate("attendanceHistory") },
                )
            }
            composable("students") {
                StudentsScreen(
                    onOpenStudent = { navController.navigate("athlete/$it") },
                    onAddStudent = { navController.navigate("athleteForm?profileId=0") },
                )
            }
            composable("exam") { ExamScreen() }
            composable("reports") { ReportsScreen() }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onThemeChange = appViewModel::setThemeMode,
                    onProfileChange = { name, school -> appViewModel.updateProfile(name, school) },
                    onOpenAbout = { navController.navigate("about") },
                    onOpenStandards = { navController.navigate("standards") },
                    onOpenGroups = { navController.navigate("groups") },
                    onOpenTools = { navController.navigate("tools") },
                )
            }
            composable("attendanceHistory") {
                AttendanceScreen(onBack = { navController.popBackStack() })
            }
            composable(
                "athlete/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                AthleteDetailScreen(
                    profileId = id,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate("athleteForm?profileId=$id") },
                    onAssessment = { navController.navigate("assessment/$id") },
                    onHealth = { navController.navigate("health/$id") },
                    onPrograms = { navController.navigate("programs") },
                    onAttendance = { navController.navigate("attendanceHistory") },
                )
            }
            composable(
                "athleteForm?profileId={profileId}",
                arguments = listOf(
                    navArgument("profileId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                ),
            ) { entry ->
                val profileId = entry.arguments?.getLong("profileId") ?: 0L
                ProfileFormScreen(
                    profileId = profileId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }
            composable(
                "assessment/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                AssessmentScreen(
                    profileId = id,
                    canEdit = true,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("exercises") {
                ExerciseBankScreen()
            }
            composable("programs") {
                ProgramsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenProgram = { navController.navigate("program/$it") },
                    onOpenExercises = { navController.navigate("exercises") },
                )
            }
            composable(
                "program/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                ProgramDetailScreen(
                    programId = entry.arguments?.getLong("id") ?: 0L,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("groups") {
                GroupsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenAttendance = { navController.navigate("attendanceHistory") },
                )
            }
            composable(
                "health/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                HealthScreen(
                    profileId = entry.arguments?.getLong("id") ?: 0L,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("standards") {
                StandardsScreen(onBack = { navController.popBackStack() })
            }
            composable("about") {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable("tools") {
                ToolsScreen(
                    onBack = { navController.popBackStack() },
                    onPrograms = { navController.navigate("programs") },
                    onExercises = { navController.navigate("exercises") },
                )
            }
        }
    }
}

/** ابزارهای جانبی: برنامه‌ی تمرین و بانک حرکات (از هدف اصلی اپ بیرون، ولی در دسترس) */
@Composable
private fun ToolsScreen(
    onBack: () -> Unit,
    onPrograms: () -> Unit,
    onExercises: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("ابزارهای بیشتر", onBack) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HubCard(
                title = "برنامه‌های تمرینی",
                description = "ساخت برنامه‌ی فردی و گروهی، ست و تکرار و شدت، و تولید برنامه با موتور آفلاین",
                icon = Icons.Default.FitnessCenter,
                onClick = onPrograms,
            )
            HubCard(
                title = "بانک حرکات",
                description = "جستجو در دسته‌بندی‌های گرم‌کردن، هوازی، قدرتی، سرعتی، استقامتی، انعطاف و تعادل",
                icon = Icons.Default.Bookmarks,
                onClick = onExercises,
            )
            HubCard(
                title = "کلاس‌ها",
                description = "ساخت و حذف کلاس، ظرفیت و زمان تمرین",
                icon = Icons.Default.Groups,
                onClick = onPrograms,
            )
        }
    }
}

@Composable
private fun HubCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(52.dp)
                .background(SportMint, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = SportGreen)
        }
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(Icons.Default.Insights, contentDescription = null, tint = SportOrange)
    }
}
