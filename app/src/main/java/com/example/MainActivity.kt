package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.authStateFlow
import com.example.data.AuthUserSummary
import com.example.data.EduMasterRepository
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.ui.EduMasterViewModel
import com.example.ui.components.EduMasterAdaptiveShell
import com.example.ui.components.NavDestinationItem
import com.example.ui.screens.AdminStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CatalogDiscoveryScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.HomeFolioScreen
import com.example.ui.screens.LessonContentScreen
import com.example.ui.screens.QuizAssessmentScreen
import com.example.ui.screens.ScholarProfileScreen
import com.example.ui.screens.StudyDeskScreen
import com.example.ui.theme.EduMasterTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_FOLIO = "folio"
const val ROUTE_DESK = "desk"
const val ROUTE_CATALOG = "catalog"
const val ROUTE_SCHOLAR = "scholar"
const val ROUTE_COURSE_DETAIL = "course/{courseId}"
const val ROUTE_LESSON_READER = "lesson/{courseId}/{lessonId}"
const val ROUTE_QUIZ = "quiz/{courseId}"
const val ROUTE_ADMIN = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduMasterAppRoot()
        }
    }
}

@Composable
fun EduMasterAppRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        EduMasterTheme {
            AuthScreen(
                onAuthSuccess = { }
            )
        }
    } else {
        val summary = AuthUserSummary(
            uid = user.uid,
            displayName = user.displayName ?: "EduMaster Scholar",
            email = user.email ?: "",
            isEmailVerified = user.isEmailVerified
        )
        key(user.uid) {
            AuthenticatedEduMasterApp(userSummary = summary)
        }
    }
}

@Composable
private fun AuthenticatedEduMasterApp(userSummary: AuthUserSummary) {
    val viewModel: EduMasterViewModel = viewModel(
        key = userSummary.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                EduMasterViewModel(
                    repository = EduMasterRepository(db),
                    userSummary = userSummary
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.enrollmentsState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val quizAttemptsState by viewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val allCourses by viewModel.allCourses.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminCatalogState by viewModel.adminCatalogState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    val themePreference = (profileState as? UiState.Success)?.data?.darkThemeMode
    val isDark = when (ThemeMode.fromCode(themePreference)) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    EduMasterTheme(darkTheme = isDark) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        val primaryDestinations = listOf(
            NavDestinationItem(
                route = ROUTE_FOLIO,
                label = stringResource(R.string.nav_folio),
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                testTag = "nav_tab_folio"
            ),
            NavDestinationItem(
                route = ROUTE_DESK,
                label = stringResource(R.string.nav_desk),
                selectedIcon = Icons.Filled.DashboardCustomize,
                unselectedIcon = Icons.Outlined.DashboardCustomize,
                testTag = "nav_tab_desk"
            ),
            NavDestinationItem(
                route = ROUTE_CATALOG,
                label = stringResource(R.string.nav_catalog),
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore,
                testTag = "nav_tab_catalog"
            ),
            NavDestinationItem(
                route = ROUTE_SCHOLAR,
                label = stringResource(R.string.nav_scholar),
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_tab_scholar"
            )
        )

        val showPrimaryChrome = currentRoute in setOf(ROUTE_FOLIO, ROUTE_DESK, ROUTE_CATALOG, ROUTE_SCHOLAR)

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { _ ->
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                val navHostContent: @Composable () -> Unit = {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_FOLIO
                    ) {
                        composable(ROUTE_FOLIO) {
                            HomeFolioScreen(
                                profileState = profileState,
                                enrollmentsState = enrollmentsState,
                                quizAttemptsState = quizAttemptsState,
                                courses = allCourses,
                                onSelectTrack = { viewModel.quickSelectTrack(it) },
                                onOpenCourse = { id -> navController.navigate("course/$id") },
                                onOpenQuiz = { id -> navController.navigate("quiz/$id") },
                                onOpenCatalog = {
                                    navController.navigate(ROUTE_CATALOG) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenDesk = {
                                    navController.navigate(ROUTE_DESK) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(ROUTE_DESK) {
                            StudyDeskScreen(
                                profileState = profileState,
                                enrollmentsState = enrollmentsState,
                                notesState = notesState,
                                quizAttemptsState = quizAttemptsState,
                                courses = allCourses,
                                onOpenCourse = { id -> navController.navigate("course/$id") },
                                onCreateNote = { cId, cTitle, title, body, tag ->
                                    viewModel.createStudyNote(cId, cTitle, title, body, tag, pinned = true)
                                },
                                onTogglePinNote = { viewModel.toggleNotePin(it) },
                                onDeleteNote = { viewModel.deleteNote(it) },
                                onOpenCatalog = {
                                    navController.navigate(ROUTE_CATALOG) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(ROUTE_CATALOG) {
                            CatalogDiscoveryScreen(
                                courses = allCourses,
                                enrollmentsState = enrollmentsState,
                                onOpenCourse = { id -> navController.navigate("course/$id") }
                            )
                        }

                        composable(ROUTE_SCHOLAR) {
                            ScholarProfileScreen(
                                userSummary = userSummary,
                                profileState = profileState,
                                isAdmin = isAdmin,
                                isMutating = isMutating,
                                onSaveSettings = { name, track, exam, goal, theme, notif ->
                                    viewModel.updateProfileSettings(name, track, exam, goal, theme, notif)
                                },
                                onOpenAdminStudio = { navController.navigate(ROUTE_ADMIN) },
                                onSignedOut = { }
                            )
                        }

                        composable(
                            route = ROUTE_COURSE_DETAIL,
                            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
                            val course = allCourses.firstOrNull { it.id == courseId }
                            val enrollments = (enrollmentsState as? UiState.Success)?.data.orEmpty()
                            val enrollment = enrollments.firstOrNull { it.courseId == courseId }
                            if (course != null) {
                                CourseDetailScreen(
                                    course = course,
                                    enrollment = enrollment,
                                    onBack = { navController.popBackStack() },
                                    onEnroll = { c, method -> viewModel.enrollInCourse(c, method) },
                                    onOpenLesson = { lessonId -> navController.navigate("lesson/$courseId/$lessonId") },
                                    onOpenQuiz = { navController.navigate("quiz/$courseId") }
                                )
                            } else {
                                Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                                    Text("Course folio not found.")
                                }
                            }
                        }

                        composable(
                            route = ROUTE_LESSON_READER,
                            arguments = listOf(
                                navArgument("courseId") { type = NavType.StringType },
                                navArgument("lessonId") { type = NavType.StringType }
                            )
                        ) { backStackEntry ->
                            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
                            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
                            val course = allCourses.firstOrNull { it.id == courseId }
                            val lesson = course?.lessons?.firstOrNull { it.id == lessonId }
                            val enrollments = (enrollmentsState as? UiState.Success)?.data.orEmpty()
                            val completed = enrollments.firstOrNull { it.courseId == courseId }
                                ?.completedLessonIds
                                ?.contains(lessonId) == true

                            if (course != null && lesson != null) {
                                LessonContentScreen(
                                    course = course,
                                    lesson = lesson,
                                    isCompleted = completed,
                                    onBack = { navController.popBackStack() },
                                    onToggleComplete = {
                                        viewModel.toggleLessonComplete(course, lesson.id, lesson.durationMinutes)
                                    },
                                    onSaveFormulaToNotes = {
                                        viewModel.createStudyNote(
                                            courseId = course.id,
                                            courseTitle = course.title,
                                            title = "${lesson.moduleNumber}: ${lesson.title}",
                                            body = "${lesson.formulaHighlight}\n\n${lesson.keyConcept}",
                                            tag = "Formula",
                                            pinned = true
                                        )
                                    }
                                )
                            }
                        }

                        composable(
                            route = ROUTE_QUIZ,
                            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
                            val course = allCourses.firstOrNull { it.id == courseId }
                            if (course != null) {
                                QuizAssessmentScreen(
                                    course = course,
                                    onBack = { navController.popBackStack() },
                                    onSubmitScore = { correct, total, secs ->
                                        viewModel.submitQuizAttempt(course, correct, total, secs)
                                    }
                                )
                            }
                        }

                        composable(ROUTE_ADMIN) {
                            AdminStudioScreen(
                                adminCatalogState = adminCatalogState,
                                isAdmin = isAdmin,
                                isMutating = isMutating,
                                onBack = { navController.popBackStack() },
                                onSaveCourse = { id, title, sub, disc, trk, inst, instTitle, fee, st, cnt, hrs, sum, onSaved ->
                                    viewModel.saveAdminCourse(
                                        id, title, sub, disc, trk, inst, instTitle, fee, st, cnt, hrs, sum, onSaved
                                    )
                                },
                                onDeleteCourse = { viewModel.deleteAdminCourse(it) }
                            )
                        }
                    }
                }

                if (showPrimaryChrome) {
                    EduMasterAdaptiveShell(
                        useRail = useRail,
                        destinations = primaryDestinations,
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        content = navHostContent
                    )
                } else {
                    navHostContent()
                }
            }
        }
    }
}
