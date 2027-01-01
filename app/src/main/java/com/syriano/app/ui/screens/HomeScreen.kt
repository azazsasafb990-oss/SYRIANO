
package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.syriano.app.ui.theme.*

private data class HomeSection(
    val name: String,
    val translation: String,
    val icon: String
)

@Composable
fun HomeScreen() {

    var selectedSection by remember {
        mutableStateOf<HomeSection?>(null)
    }

    val sections = listOf(
        HomeSection("Linux", "لينكس", "🐧"),
        HomeSection("Network", "الشبكات", "🌐"),
        HomeSection("Web Security", "أمن الويب", "🛡️"),
        HomeSection("Android", "أندرويد", "📱"),
        HomeSection("Forensics", "التحليل الجنائي الرقمي", "🔎"),
        HomeSection("Reverse", "الهندسة العكسية", "⚙️"),
        HomeSection("Malware", "البرمجيات الخبيثة", "🦠"),
        HomeSection("Crypto", "التشفير", "🔐"),
        HomeSection("OSINT", "استخبارات المصادر المفتوحة", "🕵️"),
        HomeSection("SysAdmin", "إدارة الأنظمة", "💻"),
        HomeSection("Cloud & IoT", "السحابة وإنترنت الأشياء", "☁️"),
        HomeSection("Development", "التطوير البرمجي", "⌨️"),
        HomeSection("Penetration Testing", "اختبار الاختراق", "🎯")
    )

    val selected = selectedSection

    if (selected != null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { selectedSection = null }
                ) {
                    Text("رجوع", color = Cyan)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                selected.icon,
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                selected.name,
                color = White,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                selected.translation,
                color = Muted,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "القسم قيد التجهيز",
                color = Cyan,
                style = MaterialTheme.typography.titleMedium
            )
        }

    } else {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "SYRIANO",
                style = MaterialTheme.typography.headlineMedium,
                color = White
            )

            Text(
                "منصة الأمن السيبراني والتقنية",
                color = Muted
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(sections) { section ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(135.dp)
                            .clickable {
                                selectedSection = section
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = CardBlue
                        ),
                        shape = MaterialTheme.shapes.large
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {

                            Text(
                                section.icon,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                section.name,
                                color = White,
                                style = MaterialTheme.typography.titleSmall,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                section.translation,
                                color = Muted,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
