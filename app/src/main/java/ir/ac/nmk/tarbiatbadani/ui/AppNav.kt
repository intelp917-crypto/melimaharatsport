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
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ir.ac.nmk.tarbiatbadani.domain.model.Role
import ir.ac.nmk.tarbiatbadani.ui.components.AppTopBar
import ir.ac.nmk.tarbiatbadani.ui.screens.AboutScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AssessmentScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AthleteDetailScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AthletesScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AttendanceScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.AuthScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ExerciseBankScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.GroupsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.HealthScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.HomeScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.LockScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.OnboardingScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ProfileFormScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ProgramDetailScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ProgramsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.ReportsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.SettingsScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.SplashScreen
import ir.ac.nmk.tarbiatbadani.ui.screens.StandardsScreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportGreen
import ir.ac.nmk.tarbiatbadani.ui.theme.SportMint
import ir.ac.nmk.tarbiatbadani.ui.theme.SportOrange

@Composable
fun AppRoot(state: AppState, viewModel: AppViewModel) {
    when {
        state.loading -> SplashScreen()
        !state.onboardingDone -> OnboardingScreen(onFinish = viewModel::completeOnboarding)
        !state.loggedIn -> AuthScreen(onLoggedIn = { viewModel.refresh() })
        state.locked -> LockScreen(pin = state.pin, onUnlock = viewModel::unlock)
        else -> MainNavigation(state = state, appViewModel = viewModel)
    }
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private fun tabsForRole(role: Role): List<TabItem> = when (role) {
    Role.COACH -> listOf(
        TabItem("home", "خانه", Icons.Default.Home),
        TabItem("athletes", "ورزشکاران", Icons.Default.Groups),
        TabItem("training", "تمرین", Icons.Default.FitnessCenter),
        TabItem("reports", "گزارش‌ها", Icons.Default.Assessment),
    )
    Role.ATHLETE -> listOf(
        TabItem("home", "خانه", Icons.Default.Home),
        TabItem("myreport", "کارنامه", Icons.Default.Insights),
        TabItem("training", "تمرین", Icons.Default.FitnessCenter),
        TabItem("settings", "تنظیمات", Icons.Default.Settings),
    )
    Role.PARENT -> listOf(
        TabItem("home", "خانه", Icons.Default.Home),
        TabItem("myreport", "کارنامه فرزند", Icons.Default.Insights),
        TabItem("reports", "گزارش‌ها", Icons.Default.Assessment),
        TabItem("settings", "تنظیمات", Icons.Default.Settings),
    )
}

@Composable
fun MainNavigation(state: AppState, appViewModel: AppViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val tabs = tabsForRole(state.role)
    val isTabRoute = tabs.any { it.route == route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isTabRoute) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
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
            startDestination = "home",
            modifier = Modifier.padding(padding),
        ) {
            composable("home") {
                HomeScreen(
                    onOpenAthlete = { navController.navigate("athlete/$it") },
                    onAddAthlete = { navController.navigate("athleteForm?profileId=0") },
                    onOpenAssessment = { navController.navigate("assessment/$it") },
                    onOpenGroups = { navController.navigate("groups") },
                    onOpenReports = { navController.navigate("reports") },
                    onOpenTraining = { navController.navigate("training") },
                    onOpenSettings = { navController.navigate("settings") },
                    onOpenHealth = { navController.navigate("health/$it") },
                )
            }
            composable("athletes") {
                AthletesScreen(
                    onOpenAthlete = { navController.navigate("athlete/$it") },
                    onAddAthlete = { navController.navigate("athleteForm?profileId=0") },
                )
            }
            composable("myreport") {
                AssessmentScreen(profileId = state.linkedProfileId, canEdit = false)
            }
            composable("training") {
                TrainingHubScreen(
                    onPrograms = { navController.navigate("programs") },
                    onExercises = { navController.navigate("exercises") },
                )
            }
            composable("reports") { ReportsScreen() }
            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onLogout = { appViewModel.logout() },
                    onThemeChange = appViewModel::setThemeMode,
                    onOpenAbout = { navController.navigate("about") },
                    onOpenStandards = { navController.navigate("standards") },
                )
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
                    onAttendance = { navController.navigate("attendance/$it") },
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
                    canEdit = state.role == Role.COACH,
                    onBack = { navController.popBackStack() },
                )
            }
            composable("exercises") {
                ExerciseBankScreen(onBack = { navController.popBackStack() })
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
                    onOpenAttendance = { navController.navigate("attendance/$it") },
                )
            }
            composable(
                "attendance/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { entry ->
                AttendanceScreen(
                    groupId = entry.arguments?.getLong("id") ?: 0L,
                    onBack = { navController.popBackStack() },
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
        }
    }
}

/** صفحه‌ی میانی ماژول تمرین: بانک حرکات و برنامه‌ها */
@Composable
private fun TrainingHubScreen(onPrograms: () -> Unit, onExercises: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { AppTopBar("تمرین و برنامه‌ریزی") },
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
                description = "ساخت برنامه‌ی فردی و گروهی، ست و تکرار و شدت، کپی برنامه و " +
                    "تولید برنامه با هوش مصنوعی",
                icon = Icons.Default.FitnessCenter,
                onClick = onPrograms,
            )
            HubCard(
                title = "بانک حرکات",
                description = "جستجو در دسته‌بندی‌های گرم‌کردن، هوازی، قدرتی، سرعتی، " +
                    "استقامتی، انعطاف، تعادل و اصلاحی",
                icon = Icons.Default.Bookmarks,
                onClick = onExercises,
            )
            HubCard(
                title = "کلاس‌ها و حضور و غیاب",
                description = "گروه‌های ورزشی، ظرفیت، حضور و غیاب سریع و گزارش ماهانه",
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
