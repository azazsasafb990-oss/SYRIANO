package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syriano.app.ui.theme.*

@Composable
fun SettingsScreen() {
    val settings = listOf(
        "Appearance",
        "Language",
        "Security & Privacy",
        "Permissions",
        "Notifications",
        "Storage & Backup",
        "AI Assistant",
        "About SYRIANO"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(16.dp)
    ) {
        Text(
            text = "SETTINGS",
            style = MaterialTheme.typography.headlineMedium,
            color = Cyan
        )

        Spacer(modifier = Modifier.height(20.dp))

        settings.forEach { setting ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBlue
                )
            ) {
                Text(
                    text = setting,
                    color = White,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }
    }
}
