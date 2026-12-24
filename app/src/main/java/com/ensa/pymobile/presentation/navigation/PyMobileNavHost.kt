package com.ensa.pymobile.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ensa.pymobile.presentation.screens.chapters.ChaptersScreen
import com.ensa.pymobile.presentation.screens.dashboard.DashboardScreen
import com.ensa.pymobile.presentation.screens.exercise.ExerciseScreen
import com.ensa.pymobile.presentation.screens.lesson.LessonScreen
import com.ensa.pymobile.presentation.screens.modules.ModulesScreen
import com.ensa.pymobile.presentation.screens.profile.ProfileScreen
import com.ensa.pymobile.presentation.screens.quiz.QuizScreen
import com.ensa.pymobile.presentation.screens.reward.RewardScreen
import com.ensa.pymobile.presentation.screens.sandbox.SandboxScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.ensa.pymobile.presentation.theme.PyMobileTheme

/** Graphe de navigation : 4 onglets + routes plein écran (leçon, défi, QCM, récompense). */
@Composable
fun PyMobileNavHost(isDark: Boolean, navController: NavHostController = rememberNavController()) {
    val backStack by navController.currentBackStackEntryAsState()
    val currentTab = backStack?.destination.topLevelTab()

    fun selectTab(tab: TopLevelTab) = navController.navigate(tab.route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Scaffold(bottomBar = { if (currentTab != null) PyBottomBar(currentTab, ::selectTab) }) { padding ->
        NavHost(navController, startDestination = Route.Dashboard, modifier = Modifier.padding(padding)) {
            composable<Route.Dashboard> {
                DashboardScreen(
                    isDark = isDark,
                    onContinue = { m, c -> navController.navigate(Route.Lesson(m, c)) },
                    onSeeAllBadges = { selectTab(TopLevelTab.PROFILE) },
                )
            }
            composable<Route.Modules> {
                ModulesScreen(onOpenModule = { navController.navigate(Route.Chapters(it)) })
            }
            composable<Route.Sandbox> {
                DarkEditorTheme { SandboxScreen() }
            }
            composable<Route.Profile> { ProfileScreen() }

            composable<Route.Chapters> {
                ChaptersScreen(
                    onBack = navController::popBackStack,
                    onOpenChapter = { m, c -> navController.navigate(Route.Lesson(m, c)) },
                )
            }
            composable<Route.Lesson> {
                LessonScreen(
                    onBack = navController::popBackStack,
                    onTryCode = { code ->
                        navController.navigate(Route.Sandbox(code)) {
                            popUpTo(navController.graph.findStartDestination().id)
                            launchSingleTop = false
                        }
                    },
                    onGoToExercise = { navController.navigate(Route.Exercise(it)) },
                    onGoToQuiz = { navController.navigate(Route.Quiz(it)) },
                )
            }
            composable<Route.Exercise> { entry ->
                val chapterId = entry.arguments?.getString("chapterId").orEmpty()
                DarkEditorTheme {
                    ExerciseScreen(
                        onBack = navController::popBackStack,
                        onGoToQuiz = { navController.navigate(Route.Quiz(chapterId)) },
                    )
                }
            }
            composable<Route.Quiz> {
                QuizScreen(
                    onClose = navController::popBackStack,
                    onPassed = { sub ->
                        navController.navigate(
                            Route.Reward(
                                chapterId = sub.result.chapterId,
                                correct = sub.result.correctCount,
                                total = sub.result.totalCount,
                                xpGained = sub.xpGained,
                                badgeIds = sub.newBadges.joinToString(",") { it.id },
                                unlockedChapterId = sub.unlockedChapter?.id,
                            ),
                        ) { popUpTo<Route.Chapters>() }
                    },
                    onReviewLesson = { m, c ->
                        navController.navigate(Route.Lesson(m, c)) { popUpTo<Route.Quiz> { inclusive = true } }
                    },
                )
            }
            composable<Route.Reward> {
                RewardScreen(
                    onNextChapter = { next ->
                        navController.navigate(Route.Lesson(next.moduleId, next.id)) { popUpTo<Route.Reward> { inclusive = true } }
                    },
                    onHome = { selectTab(TopLevelTab.HOME) },
                )
            }
        }
    }
}

/** Thème sombre de l'éditeur (maquettes Défi et Sandbox), avec Surface pour les couleurs de contenu. */
@Composable
private fun DarkEditorTheme(content: @Composable () -> Unit) = PyMobileTheme(darkTheme = true) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, content = content)
}
