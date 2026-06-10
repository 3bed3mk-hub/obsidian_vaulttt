package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.SecureSessionViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: SecureSessionViewModel = viewModel()
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }

        // Observe custom snackbar events from our ViewModel
        LaunchedEffect(Unit) {
          viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
          }
        }

        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(com.example.ui.theme.ObsidianBg)
        ) {
          NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(animationSpec = tween(400)) },
            exitTransition = { fadeOut(animationSpec = tween(400)) },
            popEnterTransition = { fadeIn(animationSpec = tween(400)) },
            popExitTransition = { fadeOut(animationSpec = tween(400)) }
          ) {
            composable("splash") {
              SplashScreen(onAnimationComplete = {
                navController.navigate("auth") {
                  popUpTo("splash") { inclusive = true }
                }
              })
            }
            composable("auth") {
              AuthScreen(
                viewModel = viewModel,
                onAuthSuccess = {
                  navController.navigate("dashboard") {
                    popUpTo("auth") { inclusive = true }
                  }
                }
              )
            }
            composable("dashboard") {
              DashboardScreen(
                viewModel = viewModel,
                onNavigateToEncryptText = {},
                onNavigateToDecryptText = {},
                onNavigateToEncryptFile = {},
                onNavigateToDecryptFile = {},
                onNavigateToAbout = {},
                onLogout = {
                  navController.navigate("auth") {
                    popUpTo("dashboard") { inclusive = true }
                  }
                }
              )
            }
          }

          SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 16.dp)
          )
        }
      }
    }
  }
}

