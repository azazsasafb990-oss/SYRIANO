package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syriano.app.ui.theme.*

@Composable
fun LearningScreen() {
    val topics = listOf(
        "Cybersecurity Fundamentals",
        "Linux Learning",
        "Networking",
        "Web Security",
        "Android Security",
        "Digital Forensics",
        "Ethical Hacking Labs"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(16.dp)
    ) {
        Text(
            text = "LEARNING",
            style = MaterialTheme.typography.headlineMedium,
            color = Cyan
        )

        Text(
            text = "Your learning journey",
            color = Muted
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(topics) { topic ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardBlue
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = topic,
                        color = White,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
    }
}
