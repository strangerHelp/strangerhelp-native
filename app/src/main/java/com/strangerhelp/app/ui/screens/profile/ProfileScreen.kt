package com.strangerhelp.app.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.strangerhelp.app.data.api.ApiClient
import com.strangerhelp.app.data.model.User
import com.strangerhelp.app.ui.theme.*

@Composable
fun ProfileScreen(navController: NavController) {
    var user by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(Unit) {
        try {
            val res = ApiClient.api.getMe()
            if (res.isSuccessful) user = res.body()?.user
        } catch (_: Exception) {}
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))

        // Avatar
        Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text(
                    user?.name?.take(2)?.uppercase() ?: "?",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(user?.name ?: "Loading...", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        if (user?.verified == 1) {
            Text("✓ Verified", color = Link, style = MaterialTheme.typography.labelMedium)
        }
        Text(user?.city ?: "", color = Muted, style = MaterialTheme.typography.bodySmall)

        Spacer(Modifier.height(32.dp))

        // Menu items
        val menuItems = listOf(
            Triple(Icons.Outlined.Verified, "Verify Identity", "/verify"),
            Triple(Icons.Outlined.Star, "Karma & Reviews", "/karma"),
            Triple(Icons.Outlined.Settings, "Settings", "/settings"),
            Triple(Icons.Outlined.Help, "Help & Support", "/help"),
            Triple(Icons.Outlined.Info, "About StrangerHelp", "/about"),
        )

        menuItems.forEach { (icon, label, _) ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(12.dp))
                    Text(label, modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Logout
        OutlinedButton(
            onClick = { /* logout */ },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Log Out", color = Error)
        }
    }
}
