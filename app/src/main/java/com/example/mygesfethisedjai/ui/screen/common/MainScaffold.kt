package com.example.mygesfethisedjai.ui.screen.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mygesfethisedjai.R
import com.example.mygesfethisedjai.core.MyGesApp
import com.example.mygesfethisedjai.navigation.NavRoutes
import com.example.mygesfethisedjai.ui.screen.agenda.AgendaScreen
import com.example.mygesfethisedjai.ui.screen.agenda.AgendaViewModel
import com.example.mygesfethisedjai.ui.screen.classes.ClassStudentsScreen
import com.example.mygesfethisedjai.ui.screen.classes.ClassStudentsViewModel
import com.example.mygesfethisedjai.ui.screen.classes.ClassesScreen
import com.example.mygesfethisedjai.ui.screen.classes.ClassesViewModel
import com.example.mygesfethisedjai.ui.screen.courses.CoursesScreen
import com.example.mygesfethisedjai.ui.screen.courses.CoursesViewModel
import com.example.mygesfethisedjai.ui.screen.grades.GradesScreen
import com.example.mygesfethisedjai.ui.screen.grades.GradesViewModel
import com.example.mygesfethisedjai.ui.screen.home.HomeScreen
import com.example.mygesfethisedjai.ui.screen.home.HomeViewModel
import com.example.mygesfethisedjai.ui.screen.profile.ProfileScreen
import com.example.mygesfethisedjai.ui.screen.profile.ProfileViewModel
import com.example.mygesfethisedjai.ui.screen.student.StudentDetailsScreen
import com.example.mygesfethisedjai.ui.screen.student.StudentDetailsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState

data class BottomNavItem(
    val route: String,
    val labelRes: Int,
    val iconRes: Int
)

@Composable
fun MainScaffold(
    app: MyGesApp
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem(
            route = NavRoutes.HOME,
            labelRes = R.string.tab_home,
            iconRes = R.drawable.ic_home
        ),
        BottomNavItem(
            route = NavRoutes.AGENDA,
            labelRes = R.string.tab_agenda,
            iconRes = R.drawable.ic_agenda
        ),
        BottomNavItem(
            route = NavRoutes.GRADES,
            labelRes = R.string.tab_grades,
            iconRes = R.drawable.ic_grades
        ),
        BottomNavItem(
            route = NavRoutes.COURSES,
            labelRes = R.string.tab_courses,
            iconRes = R.drawable.ic_courses
        ),
        BottomNavItem(
            route = NavRoutes.PROFILE,
            labelRes = R.string.tab_profile,
            iconRes = R.drawable.ic_profile
        )
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route
                    items.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(NavRoutes.HOME) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    painter = painterResource(id = item.iconRes),
                                    contentDescription = stringResource(id = item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(id = item.labelRes),
                                    fontWeight = if (selected) FontWeight.SemiBold
                                                 else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoutes.HOME) {
                val vm: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(app.myGesRepository)
                )
                val state by vm.uiState.collectAsState()
                HomeScreen(
                    uiState = state,
                    onRefresh = { vm.load() }
                )
            }

            composable(NavRoutes.AGENDA) {
                val vm: AgendaViewModel = viewModel(
                    factory = AgendaViewModel.Factory(app.myGesRepository)
                )
                val state by vm.uiState.collectAsState()
                val loadedRange by vm.loadedRange.collectAsState()
                AgendaScreen(
                    uiState = state,
                    loadedRange = loadedRange,
                    onRefresh = { vm.load() }
                )
            }

            composable(NavRoutes.GRADES) {
                val vm: GradesViewModel = viewModel(
                    factory = GradesViewModel.Factory(app.myGesRepository)
                )
                val state by vm.uiState.collectAsState()
                GradesScreen(
                    uiState = state,
                    onYearSelected = { year ->
                        vm.load(year)
                    }
                )
            }

            composable(NavRoutes.COURSES) {
                val vm: CoursesViewModel = viewModel(
                    factory = CoursesViewModel.Factory(app.myGesRepository)
                )
                val state by vm.uiState.collectAsState()
                CoursesScreen(
                    uiState = state,
                    onYearSelected = { year ->
                        vm.load(year)
                    }
                )
            }

            composable(NavRoutes.PROFILE) {
                val vm: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.Factory(
                        myGesRepository = app.myGesRepository,
                        authRepository = app.authRepository
                    )
                )
                val state by vm.uiState.collectAsState()
                ProfileScreen(
                    uiState = state,
                    onLogout = { vm.onLogout() },
                    onRefresh = { vm.load() }
                )
            }

            composable(NavRoutes.CLASSES) {
                val vm: ClassesViewModel = viewModel(
                    factory = ClassesViewModel.Factory(app.myGesRepository)
                )
                val state by vm.uiState.collectAsState()
                ClassesScreen(
                    uiState = state,
                    onClassClick = { classItem ->
                        navController.navigate("${NavRoutes.CLASS_STUDENTS}/${classItem.puid}")
                    }
                )
            }

            composable("${NavRoutes.CLASS_STUDENTS}/{${NavRoutes.ARG_CLASS_ID}}") { backStack ->
                val classId = backStack.arguments?.getString(NavRoutes.ARG_CLASS_ID).orEmpty()
                val vm: ClassStudentsViewModel = viewModel(
                    factory = ClassStudentsViewModel.Factory(app.myGesRepository, classId)
                )
                val state by vm.uiState.collectAsState()
                ClassStudentsScreen(
                    uiState = state,
                    onStudentClick = { student ->
                        navController.navigate("${NavRoutes.STUDENT_DETAILS}/${student.id}")
                    }
                )
            }

            composable("${NavRoutes.STUDENT_DETAILS}/{${NavRoutes.ARG_STUDENT_ID}}") { backStack ->
                val studentId = backStack.arguments?.getString(NavRoutes.ARG_STUDENT_ID).orEmpty()
                val vm: StudentDetailsViewModel = viewModel(
                    factory = StudentDetailsViewModel.Factory(app.myGesRepository, studentId)
                )
                val state by vm.uiState.collectAsState()
                StudentDetailsScreen(uiState = state)
            }
        }
    }
}

