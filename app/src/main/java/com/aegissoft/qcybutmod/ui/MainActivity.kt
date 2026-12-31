package com.aegissoft.qcybutmod.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.NavigationEvent
import com.aegissoft.qcybutmod.core.bluetooth.BleConnectionManager
import com.aegissoft.qcybutmod.core.service.QcyBackgroundService
import com.aegissoft.qcybutmod.ui.screens.*
import com.aegissoft.qcybutmod.ui.theme.AppShading
import com.aegissoft.qcybutmod.ui.theme.AppThemeColor
import com.aegissoft.qcybutmod.ui.theme.QcyTheme

class MainActivity : ComponentActivity() {

    private lateinit var bleManager: BleConnectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        bleManager = BleConnectionManager.getInstance(applicationContext)

        // Load saved theme preference
        val prefs = getSharedPreferences("qcy_settings", Context.MODE_PRIVATE)
        if (prefs.getString("selected_theme", null) == "oled_black") {
            prefs.edit().apply {
                putString("selected_theme", AppThemeColor.NEUTRAL.id)
                if (!prefs.contains("selected_shading")) {
                    putString("selected_shading", AppShading.BLACK.id)
                }
            }.apply()
        }
        val savedColor = AppThemeColor.fromId(prefs.getString("selected_theme", null))
        val savedShading = AppShading.fromId(prefs.getString("selected_shading", null))

        setContent {
            var currentColor by remember { mutableStateOf(savedColor) }
            var currentShading by remember { mutableStateOf(savedShading) }
            val dark = currentShading.isDark(isSystemInDarkTheme())
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }

            // BT-required izinler: bunlar olmadan bağlantı kurulamaz
            val btPermissions = remember {
                val list = mutableListOf<String>()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    list.add(Manifest.permission.BLUETOOTH_SCAN)
                    list.add(Manifest.permission.BLUETOOTH_CONNECT)
                }
                list.add(Manifest.permission.ACCESS_FINE_LOCATION)
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    list.add(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
                list.toTypedArray()
            }
            // Notifications are optional and do not block Bluetooth features.
            val optionalPermissions = remember {
                val list = mutableListOf<String>()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    list.add(Manifest.permission.POST_NOTIFICATIONS)
                }
                list.toTypedArray()
            }

            fun hasBtPermissions(): Boolean = btPermissions.all {
                ContextCompat.checkSelfPermission(this@MainActivity, it) == PackageManager.PERMISSION_GRANTED
            }

            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { perms ->
                // Start Bluetooth even if notification permission was denied.
                val btOk = btPermissions.all { perms[it] == true } || hasBtPermissions()
                if (btOk) {
                    QcyBackgroundService.startService(applicationContext)
                    bleManager.startScanning(autoConnect = true)
                }
            }

            LaunchedEffect(Unit) {
                val all = btPermissions + optionalPermissions
                val needRequest = all.any {
                    ContextCompat.checkSelfPermission(this@MainActivity, it) != PackageManager.PERMISSION_GRANTED
                }
                if (needRequest) {
                    permissionLauncher.launch(all)
                } else {
                    QcyBackgroundService.startService(applicationContext)
                    bleManager.startScanning(autoConnect = true)
                }
            }

            QcyTheme(shading = currentShading, color = currentColor) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val onBack: () -> Unit = {
                        if (navController.previousBackStackEntry != null) {
                            navController.popBackStack()
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        enterTransition = { fadeIn() + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start) },
                        exitTransition = { fadeOut() + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start) },
                        popEnterTransition = { fadeIn() + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End) },
                        popExitTransition = { fadeOut() + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End) },
                        predictivePopEnterTransition = { _ ->
                            fadeIn(initialAlpha = 0.8f)
                        },
                        predictivePopExitTransition = { swipeEdge ->
                            val direction = if (swipeEdge == NavigationEvent.EDGE_RIGHT) {
                                AnimatedContentTransitionScope.SlideDirection.Left
                            } else {
                                AnimatedContentTransitionScope.SlideDirection.Right
                            }
                            slideOutOfContainer(direction, targetOffset = { it / 8 }) +
                                scaleOut(targetScale = 0.92f) + fadeOut()
                        }
                    ) {
                        composable("home") {
                            HomeScreen(
                                bleManager = bleManager,
                                onNavigate = { route ->
                                    navController.navigate(route) { launchSingleTop = true }
                                }
                            )
                        }
                        composable("equalizer") {
                            EqualizerScreen(
                                bleManager = bleManager,
                                onBack = onBack
                            )
                        }
                        composable("gestures") {
                            GestureScreen(
                                bleManager = bleManager,
                                onBack = onBack
                            )
                        }
                        composable("fittest") {
                            FitTestScreen(
                                bleManager = bleManager,
                                onBack = onBack
                            )
                        }
                        composable("find") {
                            FindDeviceScreen(
                                bleManager = bleManager,
                                onBack = onBack
                            )
                        }
                        composable("multipoint") {
                            MultipointScreen(
                                bleManager = bleManager,
                                onBack = onBack
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                bleManager = bleManager,
                                shading = currentShading,
                                color = currentColor,
                                onShadingSelected = { newShading ->
                                    currentShading = newShading
                                    prefs.edit().putString("selected_shading", newShading.id).apply()
                                },
                                onColorSelected = { newColor ->
                                    currentColor = newColor
                                    prefs.edit().putString("selected_theme", newColor.id).apply()
                                },
                                onBack = onBack
                            )
                        }
                    }
                }
            }
        }
    }
}
