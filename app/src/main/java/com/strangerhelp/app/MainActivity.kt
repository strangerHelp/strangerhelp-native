package com.strangerhelp.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.strangerhelp.app.data.api.ApiClient
import com.strangerhelp.app.navigation.AppNavigation
import com.strangerhelp.app.ui.theme.StrangerHelpTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StrangerHelpTheme {
                var isLoggedIn by remember { mutableStateOf(false) }
                var isLoading by remember { mutableStateOf(true) }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    try {
                        val res = ApiClient.api.getMe()
                        isLoggedIn = res.isSuccessful && res.body()?.user != null
                    } catch (_: Exception) {}
                    isLoading = false
                }

                if (!isLoading) {
                    AppNavigation(
                        isLoggedIn = isLoggedIn,
                        onLoginRequired = { isLoggedIn = true }
                    )
                }
            }
        }
    }
}
