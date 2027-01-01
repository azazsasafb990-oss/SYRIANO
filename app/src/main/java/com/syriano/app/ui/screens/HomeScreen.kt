
package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                text = selected.icon,
                fontSize = 52.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = selected.name,
                color = White,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = selected.translation,
                color = Muted,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "القسم قيد التجهيز",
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

            // رأس الصفحة
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SYRIANO",
                        color = White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "منصة الأمن السيبراني والتقنية",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardBlue
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "SYR",
                        color = Cyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(
                            horizontal = 14.dp,
                            vertical = 12.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // بطاقة الترحيب
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardBlue
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "مرحباً بك في عالم التقنية",
                        color = Cyan,
                        style = MaterialTheme.typography.labelLarge
                    )

                    Text(
                        text = "اكتشف، تعلّم، وطبّق",
                        color = White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "استكشف مجالات الأمن السيبراني وأدواته من مكان واحد.",
                        color = Muted,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Navy,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "13 مجالاً",
                                color = Cyan,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        Surface(
                            color = Navy,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "تعلم وتطبيق",
                                color = Purple,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // عنوان الأقسام
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "استكشف المجالات",
                    color = White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "13 قسماً",
                    color = Cyan,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // شبكة الأقسام
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(sections) { section ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .clickable {
                                selectedSection = section
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = CardBlue
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = section.icon,
                                fontSize = 27.sp
                            )

                            Column {
                                Text(
                                    text = section.name,
                                    color = White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = section.translation,
                                    color = Muted,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    text = "←",
                                    color = Cyan,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
