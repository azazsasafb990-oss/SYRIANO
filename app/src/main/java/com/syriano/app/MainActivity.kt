
package com.syriano.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syriano.app.ui.screens.HomeScreen
import com.syriano.app.ui.screens.LearningScreen
import com.syriano.app.ui.screens.SettingsScreen
import com.syriano.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.security.SecureRandom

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

    var terminalToken by remember {
        mutableStateOf<String?>(null)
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

                "CONNECT" -> ConnectionSetupScreen(
                    onTerminalReady = { token ->
                        terminalToken = token
                        currentScreen = "TERMINAL"
                    }
                )

                "TERMINAL" -> {
                    val token = terminalToken

                    if (token != null) {
                        TerminalScreen(
                            token = token,
                            onBack = {
                                currentScreen = "CONNECT"
                            }
                        )
                    } else {
                        currentScreen = "CONNECT"
                    }
                }
            }
        }

        if (currentScreen != "TERMINAL") {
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
}

@Composable
fun ConnectionSetupScreen(
    onTerminalReady: (String) -> Unit
) {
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

    var preparing by remember {
        mutableStateOf(false)
    }

    var helpText by remember {
        mutableStateOf<String?>(null)
    }

    val externalAppsCommand =
        "mkdir -p ~/.termux && touch ~/.termux/termux.properties && if grep -q '^[[:space:]]*allow-external-apps[[:space:]]*=' ~/.termux/termux.properties; then sed -i 's/^[[:space:]]*allow-external-apps[[:space:]]*=.*/allow-external-apps = true/' ~/.termux/termux.properties; else printf '\\nallow-external-apps = true\\n' >> ~/.termux/termux.properties; fi && termux-reload-settings"

    fun refreshChecks() {
        checks = TermuxEnvironmentChecker.check(context)

        if (!checks.termuxInstalled ||
            !checks.runCommandPermissionGranted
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
            helpText = "تطبيق Termux غير مثبت."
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

    fun generateToken(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)

        return bytes.joinToString("") {
            "%02x".format(it)
        }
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
            text = "أكمل الشروط لتشغيل البيئة من SYRIANO.",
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
                    text = "سيجهز SYRIANO محرك Termux أولاً، ثم يثبت Debian داخله تلقائياً. ربط Linux لم يكتمل بعد.",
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
            description = "وجود التطبيق على الجهاز",
            passed = checks.termuxInstalled,
            onHelp = {
                helpText = "يجب تثبيت Termux من مصدر رسمي."
            }
        )

        CheckRow(
            title = "2. صلاحية RUN_COMMAND",
            description = "السماح لـ SYRIANO بإرسال الأوامر",
            passed = checks.runCommandPermissionGranted,
            onHelp = {
                helpText = "يجب منح SYRIANO صلاحية RUN_COMMAND من إعدادات Android إذا كانت متاحة."
            }
        )

        CheckRow(
            title = "3. السماح بالتطبيقات الخارجية",
            description = "allow-external-apps = true",
            passed = externalAppsConfirmed,
            onHelp = {
                helpText = "هذا إعداد أمان داخل Termux. يجب تنفيذ أمر التفعيل مرة واحدة ثم تأكيده هنا."
            }
        )

        CheckRow(
            title = "4. خادم الطرفية",
            description = connectionStatus,
            passed = connectionSuccess,
            onHelp = {
                helpText = "سيجهز SYRIANO خادم PTY داخل Termux، ثم يتحقق من إمكانية الوصول إليه."
            }
        )

        HorizontalDivider(color = Muted.copy(alpha = 0.25f))

        if (!checks.termuxInstalled) {
            Button(
                onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://f-droid.org/packages/com.termux/")
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("تنزيل Termux")
            }
        }

        OutlinedButton(
            onClick = {
                context.startActivity(
                    Intent(
                        android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${context.packageName}")
                    )
                )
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
                connectionStatus = "تم التأكيد اليدوي، لم يتم اختبار الخادم بعد"
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = checks.termuxInstalled && !externalAppsConfirmed
        ) {
            Text("تم تفعيل السماح داخل Termux")
        }

        Button(
            onClick = {
                refreshChecks()

                if (!checks.readyForConnection) {
                    connectionStatus = "أكمل شروط Termux والصلاحيات أولاً"
                    return@Button
                }

                if (!externalAppsConfirmed) {
                    connectionStatus = "فعّل السماح بالتطبيقات الخارجية أولاً"
                    return@Button
                }

                if (preparing) return@Button

                preparing = true
                connectionSuccess = false
                connectionStatus = "جارٍ تجهيز خادم الطرفية..."

                val token = generateToken()

                TermuxPtyBridge.prepareAndVerify(
                    context = context,
                    token = token
                ) { result ->
                    preparing = false
                    connectionSuccess = result.success
                    connectionStatus = result.message

                    if (result.success) {
                        onTerminalReady(token)
                    } else {
                        helpText = buildString {
                            append(result.message)

                            if (result.error.isNotBlank()) {
                                append("\n\n")
                                append(result.error)
                            }

                            if (result.output.isNotBlank()) {
                                append("\n\n")
                                append(result.output)
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !preparing
        ) {
            Text(
                if (preparing) {
                    "جارٍ تجهيز المحرك..."
                } else {
                    "تجهيز المحرك وفتح الطرفية"
                }
            )
        }

        if (helpText != null) {
            AlertDialog(
                onDismissRequest = {
                    helpText = null
                },
                title = {
                    Text("معلومات")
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

@Composable
fun TerminalScreen(
    token: String,
    onBack: () -> Unit
) {
    val mainHandler = remember {
        Handler(Looper.getMainLooper())
    }

    val scrollState = rememberScrollState()
    val horizontalState = rememberScrollState()
    val scope = rememberCoroutineScope()

    var terminalOutput by remember {
        mutableStateOf("SYRIANO TERMINAL\n")
    }

    var inputText by remember {
        mutableStateOf("")
    }

    var connected by remember {
        mutableStateOf(false)
    }

    var connectionStatus by remember {
        mutableStateOf("جارٍ الاتصال بمحرك الطرفية...")
    }

    var ctrlActive by remember {
        mutableStateOf(false)
    }

    var altActive by remember {
        mutableStateOf(false)
    }

    var session by remember {
        mutableStateOf<TermuxPtyBridge.PtySession?>(null)
    }

    fun sendKey(value: String) {
        if (connected) {
            session?.send(value)
        }
    }

    fun submitInput() {
        if (!connected) return

        sendKey("\r")
        inputText = ""
        ctrlActive = false
        altActive = false
    }

    DisposableEffect(token) {
        val newSession = TermuxPtyBridge.connect(
            token = token,
            onConnected = {
                mainHandler.post {
                    connected = true
                    connectionStatus = "متصل بمحرك الطرفية"
                    terminalOutput += "PTY connected\n"
                }
            },
            onOutput = { output ->
                mainHandler.post {
                    terminalOutput =
                        (terminalOutput + output).takeLast(60000)

                    scope.launch {
                        scrollState.animateScrollTo(
                            scrollState.maxValue
                        )
                    }
                }
            },
            onError = { error ->
                mainHandler.post {
                    connected = false
                    connectionStatus = error
                }
            }
        )

        session = newSession

        onDispose {
            newSession.close()
            session = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SYRIANO TERMINAL",
                color = Color(0xFF00E5FF),
                fontSize = 16.sp
            )

            TextButton(onClick = onBack) {
                Text("رجوع")
            }
        }

        Text(
            text = connectionStatus,
            color = if (connected) {
                Color(0xFF55D68B)
            } else {
                Color(0xFFFFB74D)
            },
            fontSize = 11.sp
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black)
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .horizontalScroll(horizontalState)
            ) {
                Text(
                    text = terminalOutput,
                    color = Color(0xFFB7F7C5),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    softWrap = false
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ">",
                    color = Color(0xFF00E5FF),
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.width(7.dp))

                BasicTextField(
                    value = inputText,
                    onValueChange = { newValue ->
                        if (!connected) return@BasicTextField

                        var commonLength = 0

                        while (
                            commonLength < inputText.length &&
                            commonLength < newValue.length &&
                            inputText[commonLength] == newValue[commonLength]
                        ) {
                            commonLength++
                        }

                        val removedCount =
                            inputText.length - commonLength

                        val addedText =
                            newValue.substring(commonLength)

                        if (removedCount > 0) {
                            sendKey("\u007f".repeat(removedCount))
                        }

                        if (addedText.isNotEmpty()) {
                            var textToSend = addedText

                            if (ctrlActive && textToSend.isNotEmpty()) {
                                val character =
                                    textToSend.first().uppercaseChar()

                                sendKey(
                                    (character.code and 31).toChar().toString()
                                )

                                textToSend = textToSend.drop(1)
                                ctrlActive = false
                            } else if (altActive && textToSend.isNotEmpty()) {
                                sendKey("\u001B${textToSend.first()}")
                                textToSend = textToSend.drop(1)
                                altActive = false
                            }

                            if (textToSend.isNotEmpty()) {
                                sendKey(textToSend)
                            }
                        }

                        inputText = newValue
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    enabled = connected,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFFB7F7C5),
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(Color(0xFF00E5FF)),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            submitInput()
                        }
                    )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ShortcutButton("CTRL", ctrlActive) {
                ctrlActive = !ctrlActive
                altActive = false
            }

            ShortcutButton("ALT", altActive) {
                altActive = !altActive
                ctrlActive = false
            }

            ShortcutButton("ESC") {
                sendKey("\u001B")
            }

            ShortcutButton("TAB") {
                sendKey("\t")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ShortcutButton("↑") {
                sendKey("\u001B[A")
            }

            ShortcutButton("↓") {
                sendKey("\u001B[B")
            }

            ShortcutButton("←") {
                sendKey("\u001B[D")
            }

            ShortcutButton("→") {
                sendKey("\u001B[C")
            }
        }
    }
}

@Composable
private fun ShortcutButton(
    label: String,
    active: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = 7.dp
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (active) {
                Color(0xFF164B5A)
            } else {
                Color(0xFF151515)
            },
            contentColor = if (active) {
                Color(0xFF00E5FF)
            } else {
                Color.White
            }
        )
    ) {
        Text(label)
    }
}
