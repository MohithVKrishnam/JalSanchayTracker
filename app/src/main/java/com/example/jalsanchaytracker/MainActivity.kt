package com.example.jalsanchaytracker

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.jalsanchaytracker.ui.navigation.Screen
import com.example.jalsanchaytracker.ui.screens.*
import com.example.jalsanchaytracker.ui.screens.DeveloperProfileScreen
import com.example.jalsanchaytracker.ui.theme.JalSanchayTrackerTheme
import com.example.jalsanchaytracker.utils.WaterCalculationUtils
import com.example.jalsanchaytracker.viewmodel.AuthViewModel
import com.example.jalsanchaytracker.viewmodel.ChatViewModel
import com.example.jalsanchaytracker.viewmodel.MainViewModel
import com.example.jalsanchaytracker.viewmodel.TipsViewModel
import com.example.jalsanchaytracker.worker.ReminderWorker
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val splashScreen = installSplashScreen()
        
        // Add a smooth exit animation to the splash screen
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            val fadeOut = ObjectAnimator.ofFloat(
                splashScreenView.view,
                View.ALPHA,
                1f,
                0f
            )
            fadeOut.interpolator = AnticipateInterpolator()
            fadeOut.duration = 500L
            fadeOut.doOnEnd { splashScreenView.remove() }
            fadeOut.start()
        }

        enableEdgeToEdge()
        scheduleReminders()
        setContent {
            JalSanchayTrackerTheme {
                MainApp()
            }
        }
    }

    private fun scheduleReminders() {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "daily_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = hiltViewModel()
    val authViewModel: AuthViewModel = hiltViewModel()
    
    val userProfile by viewModel.userProfile.collectAsState()
    val isProfileLoading by viewModel.isProfileLoading.collectAsState()
    val allEntries by viewModel.allRainfallEntries.collectAsState()
    val firebaseUser by authViewModel.currentUser.collectAsState()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                var timerFinished by remember { mutableStateOf(false) }
                SplashScreen(onNext = { timerFinished = true })

                LaunchedEffect(timerFinished, isProfileLoading) {
                    if (timerFinished && !isProfileLoading) {
                        val nextScreen = when {
                            firebaseUser == null -> Screen.Login.route
                            userProfile == null -> Screen.Onboarding.route
                            else -> Screen.Dashboard.route
                        }
                        navController.navigate(nextScreen) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onLoginSuccess = {
                        // Navigation handled by watching firebaseUser and isProfileLoading
                    }
                )

                LaunchedEffect(firebaseUser, isProfileLoading) {
                    if (firebaseUser != null && !isProfileLoading) {
                        val nextScreen = if (userProfile == null) Screen.Onboarding.route else Screen.Dashboard.route
                        navController.navigate(nextScreen) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                }
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }
            
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    initialProfile = userProfile,
                    onSave = { name, roof, tank, runoff, members ->
                        viewModel.saveProfile(name, roof, tank, runoff, members)
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { route ->
                        try {
                            navController.navigate(route)
                        } catch (e: Exception) {
                            // Safe navigation
                        }
                    }
                )
            }

            composable(Screen.RainfallEntry.route) {
                RainfallEntryScreen(
                    onSave = { amount, date, notes ->
                        val harvested = WaterCalculationUtils.calculateHarvestedWater(
                            roofArea = userProfile?.roofArea ?: 0.0,
                            rainfallMm = amount,
                            runoffCoefficient = userProfile?.runoffCoefficient ?: 0.85
                        )
                        viewModel.addRainfallEntry(amount, date, notes, harvested)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    entries = allEntries,
                    onDelete = { viewModel.deleteEntry(it) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Reports.route) {
                ReportsScreen(
                    entries = allEntries,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AiTips.route) {
                val tipsViewModel: TipsViewModel = hiltViewModel()
                AiTipsScreen(
                    viewModel = tipsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.StaticTips.route) {
                StaticTipsScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = viewModel,
                    userProfile = userProfile,
                    onEditProfile = { navController.navigate(Screen.Onboarding.route) },
                    onAboutDeveloper = { navController.navigate(Screen.AboutDeveloper.route) },
                    onResetData = {
                        viewModel.clearAllData {
                            authViewModel.logout()
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AboutDeveloper.route) {
                DeveloperProfileScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.Chatbot.route) {
                val chatViewModel: ChatViewModel = hiltViewModel()
                ChatbotScreen(
                    viewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

