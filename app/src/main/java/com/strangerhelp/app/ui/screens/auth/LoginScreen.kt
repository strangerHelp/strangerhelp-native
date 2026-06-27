package com.strangerhelp.app.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.strangerhelp.app.data.api.ApiClient
import com.strangerhelp.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("StrangerHelp", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Get tasks done by helpers near you", color = Muted, style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(48.dp))

        // Google Sign In button
        OutlinedButton(
            onClick = { /* Google Sign-In */ },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Continue with Google", fontWeight = FontWeight.Medium)
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Divider(Modifier.weight(1f))
            Text("  or  ", color = Muted, style = MaterialTheme.typography.bodySmall)
            Divider(Modifier.weight(1f))
        }

        error?.let {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text(it, Modifier.padding(12.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
        )
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                isLoading = true; error = null
                scope.launch {
                    try {
                        val res = ApiClient.api.login(mapOf("email" to email, "password" to password))
                        if (res.isSuccessful) onLoginSuccess()
                        else error = "Invalid credentials"
                    } catch (e: Exception) { error = "Network error" }
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(24.dp),
            enabled = email.isNotBlank() && password.isNotBlank() && !isLoading,
        ) {
            Text(if (isLoading) "Logging in..." else "Log In", fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { /* navigate to register */ }) {
            Text("Don't have an account? Sign Up", color = Link)
        }
    }
}
