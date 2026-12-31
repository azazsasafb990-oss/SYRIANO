package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syriano.app.ui.theme.*

@Composable
fun HomeScreen() {
    val sections = listOf(
        "Linux",
        "Network",
        "Web Security",
        "Android",
        "Forensics",
        "OSINT",
        "Cryptography",
        "Reverse Engineering",
        "Wireless",
        "Programming",
        "Tools",
        "Labs",
        "AI Assistant"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(16.dp)
    ) {
        Text(
            "SYRIANO",
            style = MaterialTheme.typography.headlineMedium,
            color = Cyan
        )

        Text("Cybersecurity & Technology", color = Muted)

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sections) { section ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardBlue
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(section, color = White)
                    }
                }
            }
        }
    }
}
