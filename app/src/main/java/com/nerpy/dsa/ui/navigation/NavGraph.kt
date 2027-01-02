package com.nerpy.dsa.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nerpy.dsa.NerPySplash
import com.nerpy.dsa.NerpyApp
import com.nerpy.dsa.data.PlaygroundVerdict
import com.nerpy.dsa.runner.PythonRunnerClient
import com.nerpy.dsa.ui.screens.DailyChallengeDashboardScreen
import com.nerpy.dsa.ui.screens.DailyChallengeQuestionScreen
import com.nerpy.dsa.ui.screens.HomeScreen
import com.nerpy.dsa.ui.screens.OnboardingScreen
import com.nerpy.dsa.ui.screens.PatternDetailScreen
import com.nerpy.dsa.ui.screens.PatternsScreen
import com.nerpy.dsa.ui.screens.PlaygroundScreen
import com.nerpy.dsa.ui.screens.ProblemScreen
import com.nerpy.dsa.ui.screens.ProfileScreen
import com.nerpy.dsa.ui.screens.SettingsScreen

private const val DEFAULT_PLAYGROUND_CODE = """# Offline Python Playground
name = input().strip() or "Learner"
nums = [2, 7, 11, 15]
print(f"Hello, {name}!")
print("Two-pointer sum:", nums[0] + nums[1])
"""

class PlaygroundEditorState {
    val code = mutableStateOf(TextFieldValue(DEFAULT_PLAYGROUND_CODE))
    val stdin = mutableStateOf("Coder")
    val result = mutableStateOf<PlaygroundVerdict?>(null)
}

@Composable
fun NerpyNavGraph(runnerClient: PythonRunnerClient) {
    val app = LocalContext.current.applicationContext as NerpyApp
    val prefsState by app.preferences.userPreferencesFlow.collectAsState(initial = null)
    val playgroundState = remember { PlaygroundEditorState() }
    val navController = rememberNavController()

    var splashCompleted by rememberSaveable { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = if (splashCompleted) {
            val prefs = prefsState
            if (prefs != null && (!prefs.onboardingCompleted || prefs.userName.isBlank())) {
                "onboarding"
            } else {
                "home"
            }
        } else {
            "splash"
        },
        enterTransition = {
            fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = tween(220)) { it / 16 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(180)) +
                slideOutHorizontally(animationSpec = tween(200)) { it / 16 }
        }
    ) {
        composable(
            route = "splash",
            enterTransition = { fadeIn(animationSpec = tween(0)) },
            exitTransition = { fadeOut(animationSpec = tween(320)) }
        ) {
            var splashTimerDone by remember { mutableStateOf(false) }
            var navigated by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(splashTimerDone, prefsState, navigated) {
                val loadedPrefs = prefsState
                if (splashTimerDone && loadedPrefs != null && !navigated) {
                    navigated = true
                    splashCompleted = true
                    val target = if (!loadedPrefs.onboardingCompleted || loadedPrefs.userName.isBlank()) {
                        "onboarding"
                    } else {
                        "home"
                    }
                    navController.navigate(target) {
                        popUpTo("splash") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            NerPySplash(
                onFinished = {
                    splashTimerDone = true
                }
            )
        }
        composable("onboarding") {
            OnboardingScreen(
                onComplete = {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                onStartPracticing = { navController.navigate("patterns") },
                onOpenPlayground = { navController.navigate("playground") },
                onOpenProfile = { navController.navigate("profile") },
                onOpenDailyChallenge = { navController.navigate("daily_challenge") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
        composable("daily_challenge") {
            DailyChallengeDashboardScreen(
                onBack = { navController.popBackStack() },
                onOpenTodayChallenge = { navController.navigate("daily_challenge/today") },
                onOpenHistoryQuestion = { questionId ->
                    navController.navigate("daily_challenge/history/$questionId")
                }
            )
        }
        composable("daily_challenge/today") {
            DailyChallengeQuestionScreen(
                historyQuestionId = null,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "daily_challenge/history/{questionId}",
            arguments = listOf(navArgument("questionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val questionId = backStackEntry.arguments?.getString("questionId")
            DailyChallengeQuestionScreen(
                historyQuestionId = questionId,
                onBack = { navController.popBackStack() }
            )
        }
        composable("profile") {
            ProfileScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("patterns") {
            PatternsScreen(
                onBack = { navController.popBackStack() },
                onSelectPattern = { patternId ->
                    navController.navigate("pattern/$patternId")
                }
            )
        }
        composable(
            route = "pattern/{patternId}",
            arguments = listOf(navArgument("patternId") { type = NavType.StringType })
        ) { backStackEntry ->
            val patternId = backStackEntry.arguments?.getString("patternId").orEmpty()
            PatternDetailScreen(
                patternId = patternId,
                onBack = { navController.popBackStack() },
                onSelectProblem = { problemId ->
                    navController.navigate("problem/$problemId")
                }
            )
        }
        composable(
            route = "problem/{problemId}",
            arguments = listOf(navArgument("problemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val problemId = backStackEntry.arguments?.getString("problemId").orEmpty()
            ProblemScreen(
                problemId = problemId,
                runnerClient = runnerClient,
                onBack = { navController.popBackStack() }
            )
        }
        composable("playground") {
            PlaygroundScreen(
                runnerClient = runnerClient,
                editorState = playgroundState,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
