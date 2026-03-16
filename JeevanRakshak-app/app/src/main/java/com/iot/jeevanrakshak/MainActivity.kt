package com.iot.jeevanrakshak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.google.firebase.Firebase
import com.google.firebase.initialize
import com.iot.jeevanrakshak.ui.theme.JeevanRakshakTheme
import com.iot.jeevanrakshak.navigation.AppNavigation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iot.jeevanrakshak.viewmodel.AppViewModel
import com.iot.jeevanrakshak.viewmodel.ThemeMode
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.isSystemInDarkTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Firebase.initialize(this)
        enableEdgeToEdge()
        setContent {
            val vm: AppViewModel = viewModel()
            val authState by vm.authState.collectAsState()
            
            val darkTheme = when(authState.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            JeevanRakshakTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}
