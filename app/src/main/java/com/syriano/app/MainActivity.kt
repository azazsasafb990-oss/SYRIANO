
package com.syriano.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syriano.app.ui.screens.HomeScreen
import com.syriano.app.ui.screens.LearningScreen
import com.syriano.app.ui.screens.SettingsScreen
import com.syriano.app.ui.theme.*
import kotlinx.coroutines.delay
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SyrianoTheme {
                var showSplash by remember {
                    mutableStateOf(true)
                }

                LaunchedEffect(Unit) {
                    delay(1500)
                    showSplash = false
                }

                if (showSplash) {
                    SplashScreen()
                } else {
                    MainNavigation()
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "SYR",
            color = Color(0xFFE8E8E8),
            fontSize = 52.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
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
                "CONNECT" -> ConnectionSetupScreen()
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkBlue)
                .padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(
                "HOME",
                "LEARNING",
                "CONNECT",
                "SETTINGS"
            ).forEach { screen ->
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

@Composable
fun ConnectionSetupScreen() {
    val context = LocalContext.current

    var selectedEnvironment by remember {
        mutableStateOf("Termux")
    }

    var checks by remember {
        mutableStateOf(TermuxEnvironmentChecker.check(context))
    }

    var externalAppsConfirmed by remember {
        mutableStateOf(false)
    }

    var connectionStatus by remember {
        mutableStateOf("لم يتم اختبار الاتصال بعد")
    }

    var connectionSuccess by remember {
        mutableStateOf(false)
    }

    var testing by remember {
        mutableStateOf(false)
    }

    var helpText by remember {
        mutableStateOf<String?>(null)
    }

    var bindingCode by remember {
        mutableStateOf(UUID.randomUUID().toString().take(8).uppercase())
    }

    val externalAppsCommand =
        "mkdir -p ~/.termux && touch ~/.termux/termux.properties && if grep -q '^[[:space:]]*allow-external-apps[[:space:]]*=' ~/.termux/termux.properties; then sed -i 's/^[[:space:]]*allow-external-apps[[:space:]]*=.*/allow-external-apps = true/' ~/.termux/termux.properties; else printf '\\nallow-external-apps = true\\n' >> ~/.termux/termux.properties; fi && termux-reload-settings"

    fun refreshChecks() {
        checks = TermuxEnvironmentChecker.check(context)

        if (!checks.termuxInstalled ||
            !checks.runCommandPermissionGranted ||
            !externalAppsConfirmed
        ) {
            connectionSuccess = false
            connectionStatus = "توجد شروط غير مكتملة"
        }
    }

    fun openTermux() {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage("com.termux")

        if (launchIntent != null) {
            context.startActivity(launchIntent)
        } else {
            helpText = "تطبيق Termux غير مثبت على الجهاز."
        }
    }

    fun copyText(text: String, label: String) {
        val clipboard = context.getSystemService(
            Context.CLIPBOARD_SERVICE
        ) as ClipboardManager

        clipboard.setPrimaryClip(
            ClipData.newPlainText(label, text)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "تجهيز وربط البيئة",
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "أكمل الشروط التالية حتى يتمكن SYRIANO من تشغيل البيئة.",
            color = Muted,
            fontSize = 14.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Termux", "Linux").forEach { environment ->
                val selected = selectedEnvironment == environment

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            selectedEnvironment = environment
                        },
                    color = if (selected) DarkBlue else Color(0xFF151D2B),
                    shape = MaterialTheme.shapes.medium,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (selected) Cyan else Muted.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = environment,
                        color = if (selected) Cyan else Color.White,
                        modifier = Modifier.padding(17.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (selectedEnvironment == "Linux") {
            Surface(
                color = Color(0xFF192638),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = "سيستخدم SYRIANO تطبيق Termux كمحرك، ثم يثبت Debian ويجهزه داخله تلقائياً. إعداد Linux لم يُنفذ بعد.",
                    color = Color.White,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        HorizontalDivider(color = Muted.copy(alpha = 0.25f))

        Text(
            text = "شروط التجهيز",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        CheckRow(
            title = "1. تثبيت Termux",
            description = "وجود تطبيق Termux على الجهاز",
            passed = checks.termuxInstalled,
            onHelp = {
                helpText = "يجب تثبيت Termux من مصدر رسمي. إذا كان مثبتاً، لن تحتاج إلى تنزيله مرة أخرى."
            }
        )

        CheckRow(
            title = "2. صلاحية RUN_COMMAND",
            description = "السماح لـ SYRIANO بإرسال الأوامر",
            passed = checks.runCommandPermissionGranted,
            onHelp = {
                helpText = "هذه صلاحية Android تسمح لـ SYRIANO بطلب تشغيل الأوامر عبر Termux. يجب منحها من إعدادات Android إذا ظهرت ضمن صلاحيات التطبيق."
            }
        )

        CheckRow(
            title = "3. السماح بالتطبيقات الخارجية",
            description = "allow-external-apps = true",
            passed = externalAppsConfirmed,
            onHelp = {
                helpText = "هذا إعداد أمان داخل Termux. سننسخ لك أمراً يفعّله في ملف إعدادات Termux، ثم تعود إلى SYRIANO وتؤكد إتمامه."
            }
        )

        CheckRow(
            title = "4. كود الربط",
            description = "رمز أولي خاص بهذه الجلسة",
            passed = false,
            onHelp = {
                helpText = "الكود الحالي للنسخ فقط. بروتوكول الربط الفعلي لم يُنفذ بعد."
            }
        )

        CheckRow(
            title = "5. الاتصال",
            description = connectionStatus,
            passed = connectionSuccess,
            onHelp = {
                helpText = "سيُرسل SYRIANO أمراً تجريبياً إلى Termux، ثم ينتظر استلام النتيجة للتحقق من الاتصال."
            }
        )

        HorizontalDivider(color = Muted.copy(alpha = 0.25f))

        if (!checks.termuxInstalled) {
            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://f-droid.org/packages/com.termux/")
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تنزيل Termux")
            }
        }

        OutlinedButton(
            onClick = {
                val intent = Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("إعداد صلاحيات SYRIANO")
        }

        Button(
            onClick = {
                copyText(
                    externalAppsCommand,
                    "Termux external apps setup"
                )
                openTermux()
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = checks.termuxInstalled
        ) {
            Text("نسخ أمر التفعيل وفتح Termux")
        }

        OutlinedButton(
            onClick = {
                externalAppsConfirmed = true
                connectionSuccess = false
                connectionStatus = "تم تأكيد التفعيل يدوياً، بانتظار اختبار الاتصال"
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = checks.termuxInstalled && !externalAppsConfirmed
        ) {
            Text("تم تفعيل السماح داخل Termux")
        }

        Surface(
            color = Color(0xFF101A29),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "كود الربط الأولي",
                    color = Muted
                )

                Text(
                    text = bindingCode,
                    color = Cyan,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )

                OutlinedButton(
                    onClick = {
                        copyText(bindingCode, "SYRIANO Binding Code")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("نسخ كود الربط")
                }
            }
        }

        Button(
            onClick = {
                refreshChecks()

                if (checks.termuxInstalled &&
                    checks.runCommandPermissionGranted &&
                    externalAppsConfirmed &&
                    !testing
                ) {
                    testing = true
                    connectionSuccess = false
                    connectionStatus = "جارٍ اختبار الاتصال..."

                    TermuxConnectionManager().testConnection(context) { result ->
                        testing = false
                        connectionSuccess = result.success
                        connectionStatus = result.message
                    }
                } else if (!checks.termuxInstalled) {
                    connectionStatus = "Termux غير مثبت"
                } else if (!checks.runCommandPermissionGranted) {
                    connectionStatus = "صلاحية RUN_COMMAND غير ممنوحة"
                } else if (!externalAppsConfirmed) {
                    connectionStatus = "لم تؤكد تفعيل السماح بالتطبيقات الخارجية"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !testing
        ) {
            Text(
                if (testing) "جارٍ الفحص..." else "تم، افحص الآن"
            )
        }

        if (helpText != null) {
            AlertDialog(
                onDismissRequest = {
                    helpText = null
                },
                title = {
                    Text("شرح الشرط")
                },
                text = {
                    Text(helpText.orEmpty())
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            helpText = null
                        }
                    ) {
                        Text("حسناً")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun CheckRow(
    title: String,
    description: String,
    passed: Boolean,
    onHelp: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFF111B2A),
                MaterialTheme.shapes.medium
            )
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                color = Muted,
                fontSize = 12.sp
            )
        }

        Text(
            text = if (passed) "مكتمل" else "غير مكتمل",
            color = if (passed) Color(0xFF55D68B) else Color(0xFFFFB74D),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "?",
            color = Cyan,
            modifier = Modifier
                .clickable(onClick = onHelp)
                .padding(5.dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
