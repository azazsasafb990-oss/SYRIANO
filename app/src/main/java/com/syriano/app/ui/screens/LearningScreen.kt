
package com.syriano.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syriano.app.ui.theme.*

private data class LearningItem(
    val title: String,
    val description: String,
    val icon: String
)

@Composable
fun LearningScreen() {

    var selectedItem by remember {
        mutableStateOf<LearningItem?>(null)
    }

    val learningItems = listOf(
        LearningItem(
            "مسارات التعلّم",
            "خطط منظمة من الصفر إلى الاحتراف",
            "🗺️"
        ),
        LearningItem(
            "الدروس التعليمية",
            "شروحات ومفاهيم تقنية مفصلة",
            "📚"
        ),
        LearningItem(
            "الاختبارات والتدريب",
            "اختبر معلوماتك وطبّق ما تعلمته",
            "🎯"
        ),
        LearningItem(
            "قاموس المصطلحات",
            "مصطلحات تقنية مع الترجمة والشرح",
            "📖"
        ),
        LearningItem(
            "تقدمي التعليمي",
            "تابع إنجازاتك ومستوى تقدمك",
            "📊"
        ),
        LearningItem(
            "المساعد الذكي",
            "مساعدك لفهم الدروس وحل المشكلات",
            "🤖"
        )
    )

    val selected = selectedItem

    if (selected != null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(20.dp)
        ) {

            TextButton(
                onClick = { selectedItem = null }
            ) {
                Text(
                    text = "رجوع",
                    color = Cyan
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = selected.icon,
                fontSize = 52.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = selected.title,
                color = White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = selected.description,
                color = Muted,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "القسم قيد التجهيز",
                color = Cyan,
                style = MaterialTheme.typography.titleMedium
            )
        }

    } else {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Navy)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(
                top = 20.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "التعلّم",
                            color = White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "رحلتك نحو احتراف الأمن السيبراني",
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
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 12.dp
                            )
                        )
                    }
                }
            }

            item {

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
                            text = "مسيرتك التعليمية",
                            color = Cyan,
                            style = MaterialTheme.typography.labelLarge
                        )

                        Text(
                            text = "تعلّم بخطواتك الخاصة",
                            color = White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "ابدأ من الأساسيات وتقدّم تدريجياً نحو المهارات المتقدمة.",
                            color = Muted,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "تقدّمك التعليمي",
                                color = Muted,
                                style = MaterialTheme.typography.labelSmall
                            )

                            Text(
                                text = "0%",
                                color = Cyan,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        LinearProgressIndicator(
                            progress = { 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp),
                            color = Cyan,
                            trackColor = Navy
                        )
                    }
                }
            }

            item {
                Text(
                    text = "مركز التعلّم",
                    color = White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            items(learningItems.size) { index ->

                val item = learningItems[index]

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .clickable {
                            selectedItem = item
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = CardBlue
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = item.icon,
                            fontSize = 29.sp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = item.title,
                                color = White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.description,
                                color = Muted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "‹",
                            color = Cyan,
                            fontSize = 28.sp
                        )
                    }
                }
            }
        }
    }
}
