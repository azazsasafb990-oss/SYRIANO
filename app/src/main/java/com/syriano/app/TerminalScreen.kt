
package com.syriano.app

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun TerminalScreen(
    token: String,
    onBack: () -> Unit
) {
    val mainHandler = remember {
        Handler(Looper.getMainLooper())
    }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    var terminalOutput by remember {
        mutableStateOf("SYRIANO Terminal\n")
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

    DisposableEffect(token) {
        val newSession = TermuxPtyBridge.connect(
            token = token,
            onConnected = {
                mainHandler.post {
                    connected = true
                    connectionStatus = "متصل بمحرك الطرفية"
                    terminalOutput += "SYRIANO: PTY connected\n"
                }
            },
            onOutput = { output ->
                mainHandler.post {
                    terminalOutput =
                        (terminalOutput + output).takeLast(40000)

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

    fun sendKey(value: String) {
        if (connected) {
            session?.send(value)
        }
    }

    fun submitInput() {
        if (!connected || inputText.isEmpty()) return

        val text = inputText

        when {
            ctrlActive && text.length == 1 -> {
                val character = text[0].uppercaseChar()
                val controlCode = character.code and 31
                sendKey(controlCode.toChar().toString())
            }

            altActive -> {
                sendKey("\u001B$text")
            }

            else -> {
                sendKey(text)
            }
        }

        ctrlActive = false
        altActive = false
        inputText = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "SYRIANO TERMINAL",
                color = Color(0xFF00E5FF),
                fontSize = 17.sp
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
            fontSize = 12.sp
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black)
                .padding(9.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .horizontalScroll(rememberScrollState())
            ) {
                Text(
                    text = terminalOutput,
                    color = Color(0xFFB7F7C5),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    softWrap = false
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = inputText,
                onValueChange = {
                    inputText = it
                },
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF151515))
                    .padding(12.dp),
                enabled = connected,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 15.sp
                ),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        submitInput()
                        sendKey("\r")
                    }
                ),
                decorationBox = { innerTextField ->
                    Box {
                        if (inputText.isEmpty()) {
                            Text(
                                text = "اكتب هنا...",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = {
                    submitInput()
                    sendKey("\r")
                },
                enabled = connected
            ) {
                Text("إرسال")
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
