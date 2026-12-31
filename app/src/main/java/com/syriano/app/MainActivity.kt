package com.syriano.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syriano.app.ui.screens.HomeScreen
import com.syriano.app.ui.screens.LearningScreen
import com.syriano.app.ui.screens.SettingsScreen
import com.syriano.app.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SyrianoTheme {
                MainNavigation()
            }
        }
    }
}

@Composable
fun MainNavigation() {
    var currentScreen by remember {
        mutableStateOf("HOME")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        Box(
            modifier = Modifier.weight(1f)
        ) {
            when (currentScreen) {
                "HOME" -> HomeScreen()
                "LEARNING" -> LearningScreen()
                "SETTINGS" -> SettingsScreen()
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkBlue)
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("HOME", "LEARNING", "SETTINGS").forEach { screen ->
                Text(
                    text = screen,
                    color = if (currentScreen == screen) Cyan else Muted,
                    modifier = Modifier.clickable {
                        currentScreen = screen
                    }
                )
            }
        }
    }
}
