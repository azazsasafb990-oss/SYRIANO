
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

private data class SettingsItem(
    val title: String,
    val description: String,
    val icon: String
)

private data class SettingsGroup(
    val title: String,
    val items: List<SettingsItem>
)

@Composable
fun SettingsScreen() {

    var selectedItem by remember {
        mutableStateOf<SettingsItem?>(null)
    }

    val groups = listOf(

        SettingsGroup(
            "الحساب",
            listOf(
                SettingsItem(
                    "الحساب الشخصي",
                    "إدارة بيانات حسابك ومعلوماتك",
                    "👤"
                )
            )
        ),

        SettingsGroup(
            "التفضيلات",
            listOf(
                SettingsItem(
                    "اللغة",
                    "تحديد لغة التطبيق",
                    "🌐"
                ),
                SettingsItem(
                    "المظهر والسمات",
                    "الألوان والوضع المرئي",
                    "🎨"
                ),
                SettingsItem(
                    "الإشعارات",
                    "إدارة التنبيهات والتذكيرات",
                    "🔔"
                )
            )
        ),

        SettingsGroup(
            "الأمان والمساعد",
            listOf(
                SettingsItem(
                    "الخصوصية والأمان",
                    "حماية بياناتك وصلاحيات التطبيق",
                    "🔐"
                ),
                SettingsItem(
                    "إعدادات المساعد الذكي",
                    "تخصيص المساعد وطريقة عمله",
                    "🤖"
                )
            )
        ),

        SettingsGroup(
            "معلومات التطبيق",
            listOf(
                SettingsItem(
                    "التحديثات",
                    "التحقق من إصدار التطبيق",
                    "🔄"
                ),
                SettingsItem(
                    "حول التطبيق",
                    "معلومات وإصدار SYRIANO",
                    "ⓘ"
                )
            )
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
                text = "الإعداد قيد التجهيز",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column {
                        Text(
                            text = "الإعدادات",
                            color = White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "تحكّم بتجربتك داخل SYRIANO",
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

            items(groups.size) { groupIndex ->

                val group = groups[groupIndex]

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = group.title,
                        color = White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    group.items.forEach { item ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                                .clickable {
                                    selectedItem = item
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = CardBlue
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(
                                            color = Navy,
                                            shape = RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.icon,
                                        fontSize = 23.sp
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.width(12.dp)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = item.title,
                                        color = White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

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
    }
}
