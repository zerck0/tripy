package com.example.tripy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.tripy.navigation.SessionState
import com.example.tripy.navigation.SessionViewModel
import com.example.tripy.navigation.TripyNavHost
import com.example.tripy.ui.theme.TripyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    // Même instance que celle de TripyNavHost (hiltViewModel() au niveau de l'activité).
    private val sessionViewModel: SessionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // L'écran de démarrage reste affiché tant que la session n'est pas lue.
        installSplashScreen().setKeepOnScreenCondition {
            sessionViewModel.sessionState.value == SessionState.LOADING
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripyTheme {
                TripyNavHost()
            }
        }
    }
}
