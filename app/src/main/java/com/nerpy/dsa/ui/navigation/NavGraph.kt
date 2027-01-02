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
import com.nerpy.dsa.firebase.FirebaseSyncManager
import com.nerpy.dsa.ui.screens.CompleteGoogleProfileScreen
import com.nerpy.dsa.ui.screens.CreateAccountScreen
import com.nerpy.dsa.ui.screens.DailyChallengeDashboardScreen
import com.nerpy.dsa.ui.screens.DailyChallengeQuestionScreen
import com.nerpy.dsa.ui.screens.HomeScreen
import com.nerpy.dsa.ui.screens.LoginScreen
import com.nerpy.dsa.ui.screens.OnboardingScreen
import com.nerpy.dsa.ui.screens.PatternDetailScreen
import com.nerpy.dsa.ui.screens.PatternsScreen
import com.nerpy.dsa.ui.screens.PlaygroundScreen
import com.nerpy.dsa.ui.screens.ProblemScreen
import com.nerpy.dsa.ui.screens.ProfileScreen
import com.nerpy.dsa.ui.screens.SettingsScreen
import com.nerpy.dsa.ui.screens.VerifyEmailScreen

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

    fun resolveStartTarget(loadedPrefs: com.nerpy.dsa.data.UserPreferences): String {
        val user = FirebaseSyncManager.auth.currentUser
        if (user != null) {
            val isPasswordAccount = user.providerData.any { it.providerId == "password" }
            if (isPasswordAccount && !user.isEmailVerified) {
                return "verify_email"
            }
            if (!loadedPrefs.profileCompleted) {
                return "complete_profile"
            }
            return "home"
        }
        return if (loadedPrefs.onboardingCompleted) "home" else "login"
    }

    NavHost(
        navController = navController,
        startDestination = if (splashCompleted && prefsState != null) {
            resolveStartTarget(prefsState!!)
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
                    val target = resolveStartTarget(loadedPrefs)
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
        composable("login") {
            LoginScreen(
                onAuthenticatedHome = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNeedsEmailVerification = {
                    navController.navigate("verify_email") {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNeedsGoogleProfile = {
                    navController.navigate("complete_profile") {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onCreateAccount = { navController.navigate("create_account") },
                onContinueAsGuest = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("create_account") {
            CreateAccountScreen(
                onBack = { navController.popBackStack() },
                onNeedsEmailVerification = {
                    navController.navigate("verify_email") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNeedsGoogleProfile = {
                    navController.navigate("complete_profile") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onAuthenticatedHome = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("complete_profile") {
            CompleteGoogleProfileScreen(
                onComplete = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable("verify_email") {
            VerifyEmailScreen(
                onVerified = {
                    navController.navigate("home") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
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
                onBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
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
