
package com.syriano.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

object TermuxPtyBridge {

    private const val PORT = 8765
    private const val HOST = "127.0.0.1"

    data class SetupResult(
        val success: Boolean,
        val message: String,
        val output: String = "",
        val error: String = ""
    )

    private val serverScript = """
import os
import socket
import select
import pty
import signal
import subprocess
import threading

HOST = "127.0.0.1"
PORT = 8765
TOKEN_PATH = os.path.expanduser("~/.syriano/pty_token")

with open(TOKEN_PATH, "r") as token_file:
    TOKEN = token_file.read().strip()

class Handler:
    def __init__(self, conn):
        self.conn = conn
        self.process = None
        self.master = None

    def run(self):
        try:
            received = b""

            while b"\n" not in received:
                part = self.conn.recv(1)
                if not part:
                    return
                received += part

            supplied = received.strip().decode("utf-8")

            if supplied != TOKEN:
                self.conn.sendall(b"AUTH_FAILED\n")
                return

            self.conn.sendall(b"SYRIANO_PTY_READY\n")

            self.master, slave = pty.openpty()

            self.process = subprocess.Popen(
                ["bash", "-l"],
                stdin=slave,
                stdout=slave,
                stderr=slave,
                preexec_fn=os.setsid,
                close_fds=True
            )

            os.close(slave)

            while True:
                readable, _, _ = select.select(
                    [self.conn, self.master], [], [], 1
                )

                if self.conn in readable:
                    data = self.conn.recv(4096)
                    if not data:
                        break
                    os.write(self.master, data)

                if self.master in readable:
                    try:
                        output = os.read(self.master, 4096)
                    except OSError:
                        break

                    if not output:
                        break

                    self.conn.sendall(output)

                if self.process.poll() is not None:
                    break

        except Exception:
            pass

        finally:
            if self.process and self.process.poll() is None:
                try:
                    os.killpg(self.process.pid, signal.SIGTERM)
                except Exception:
                    pass

            if self.master is not None:
                try:
                    os.close(self.master)
                except Exception:
                    pass

            try:
                self.conn.close()
            except Exception:
                pass

class Server:
    def start(self):
        server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        server.bind((HOST, PORT))
        server.listen(5)

        while True:
            conn, _ = server.accept()
            threading.Thread(
                target=Handler(conn).run,
                daemon=True
            ).start()

Server().start()
""".trimIndent()

    private fun createSetupCommand(token: String): String {
        val encodedScript = Base64.encodeToString(
            serverScript.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        return """
            pkg install -y python &&
            mkdir -p ~/.syriano &&
            printf '%s' '$token' > ~/.syriano/pty_token &&
            chmod 600 ~/.syriano/pty_token &&
            printf '%s' '$encodedScript' | base64 -d > ~/.syriano/pty_server.py &&
            chmod 700 ~/.syriano/pty_server.py &&
            (nohup python ~/.syriano/pty_server.py >/dev/null 2>&1 </dev/null &)
        """.trimIndent()
    }

    fun prepare(
        context: Context,
        token: String
    ): Int {
        require(token.matches(Regex("[A-Fa-f0-9]{32,64}"))) {
            "Invalid bridge token"
        }

        val environment = TermuxEnvironmentChecker.check(context)

        check(environment.readyForConnection) {
            "Termux or RUN_COMMAND permission is unavailable"
        }

        return TermuxCommandClient.execute(
            context = context,
            command = createSetupCommand(token)
        )
    }

    fun prepareAndVerify(
        context: Context,
        token: String,
        onResult: (SetupResult) -> Unit
    ) {
        val appContext = context.applicationContext
        val handler = Handler(Looper.getMainLooper())

        if (!token.matches(Regex("[A-Fa-f0-9]{32,64}"))) {
            onResult(
                SetupResult(false, "رمز الربط غير صالح")
            )
            return
        }

        val environment = TermuxEnvironmentChecker.check(appContext)

        if (!environment.readyForConnection) {
            onResult(
                SetupResult(
                    false,
                    "Termux أو صلاحية RUN_COMMAND غير جاهزة"
                )
            )
            return
        }

        var expectedExecutionId = -1
        var receiverRegistered = false
        var completed = false

        lateinit var receiver: BroadcastReceiver

        fun finish(result: SetupResult) {
            if (completed) return
            completed = true

            handler.removeCallbacksAndMessages(null)

            if (receiverRegistered) {
                try {
                    appContext.unregisterReceiver(receiver)
                } catch (_: Exception) {
                }
                receiverRegistered = false
            }

            onResult(result)
        }

        fun verifyServer(attempt: Int) {
            Thread {
                val ready = try {
                    Socket().use { socket ->
                        socket.connect(
                            InetSocketAddress(HOST, PORT),
                            1500
                        )
                        true
                    }
                } catch (_: Exception) {
                    false
                }

                handler.post {
                    if (completed) return@post

                    if (ready) {
                        finish(
                            SetupResult(
                                success = true,
                                message = "تم تجهيز خادم الطرفية بنجاح"
                            )
                        )
                    } else if (attempt >= 20) {
                        finish(
                            SetupResult(
                                success = false,
                                message = "انتهى الأمر لكن خادم الطرفية لم يبدأ",
                                error = "تعذر الوصول إلى المنفذ $PORT"
                            )
                        )
                    } else {
                        handler.postDelayed(
                            { verifyServer(attempt + 1) },
                            500
                        )
                    }
                }
            }.start()
        }

        receiver = object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?
            ) {
                if (intent?.action != PluginResultsService.ACTION_TERMUX_RESULT) {
                    return
                }

                val receivedId = intent.getIntExtra(
                    PluginResultsService.EXTRA_EXECUTION_ID,
                    -1
                )

                if (receivedId != expectedExecutionId) return

                val stdout = intent.getStringExtra("stdout").orEmpty()
                val stderr = intent.getStringExtra("stderr").orEmpty()
                val exitCode = intent.getIntExtra("exit_code", -1)
                val errorCode = intent.getIntExtra("error_code", -1)
                val errorMessage =
                    intent.getStringExtra("error_message").orEmpty()

                if (exitCode != 0 || errorCode != 0) {
                    finish(
                        SetupResult(
                            success = false,
                            message = "فشل تجهيز خادم الطرفية",
                            output = stdout,
                            error = listOf(stderr, errorMessage)
                                .filter { it.isNotBlank() }
                                .joinToString("\n")
                        )
                    )
                    return
                }

                verifyServer(0)
            }
        }

        try {
            val filter = IntentFilter(
                PluginResultsService.ACTION_TERMUX_RESULT
            )

            if (Build.VERSION.SDK_INT >= 33) {
                appContext.registerReceiver(
                    receiver,
                    filter,
                    Context.RECEIVER_NOT_EXPORTED
                )
            } else {
                appContext.registerReceiver(receiver, filter)
            }

            receiverRegistered = true

            handler.postDelayed(
                {
                    finish(
                        SetupResult(
                            false,
                            "انتهت مهلة تجهيز خادم الطرفية"
                        )
                    )
                },
                180000
            )

            expectedExecutionId = TermuxCommandClient.execute(
                context = appContext,
                command = createSetupCommand(token)
            )

        } catch (exception: Exception) {
            finish(
                SetupResult(
                    false,
                    "تعذر بدء تجهيز الطرفية",
                    error = exception.message.orEmpty()
                )
            )
        }
    }

    fun connect(
        token: String,
        onConnected: () -> Unit,
        onOutput: (String) -> Unit,
        onError: (String) -> Unit
    ): PtySession {
        val session = PtySession(
            token = token,
            onConnected = onConnected,
            onOutput = onOutput,
            onError = onError
        )

        session.start()
        return session
    }

    class PtySession internal constructor(
        private val token: String,
        private val onConnected: () -> Unit,
        private val onOutput: (String) -> Unit,
        private val onError: (String) -> Unit
    ) {
        private var socket: Socket? = null
        private var writer: java.io.OutputStream? = null

        private val closed = AtomicBoolean(false)
        private val sender = Executors.newSingleThreadExecutor()

        fun start() {
            Thread {
                try {
                    require(token.matches(Regex("[A-Fa-f0-9]{32,64}"))) {
                        "Invalid bridge token"
                    }

                    val connection = Socket()
                    socket = connection

                    connection.connect(
                        InetSocketAddress(HOST, PORT),
                        5000
                    )

                    writer = connection.getOutputStream()

                    writer?.write("$token\n".toByteArray(Charsets.UTF_8))
                    writer?.flush()

                    val input = connection.getInputStream()
                    val response = StringBuilder()

                    while (response.length < 128) {
                        val value = input.read()
                        if (value == -1) break
                        if (value == 10) break
                        response.append(value.toChar())
                    }

                    if (response.toString() != "SYRIANO_PTY_READY") {
                        throw IllegalStateException(
                            response.toString().ifBlank {
                                "No response from PTY server"
                            }
                        )
                    }

                    onConnected()

                    val buffer = ByteArray(4096)

                    while (!closed.get()) {
                        val count = input.read(buffer)

                        if (count == -1) break

                        onOutput(
                            String(
                                buffer,
                                0,
                                count,
                                Charsets.UTF_8
                            )
                        )
                    }

                    if (!closed.get()) {
                        onError("انقطع اتصال الطرفية")
                    }

                } catch (exception: Exception) {
                    if (!closed.get()) {
                        onError(
                            exception.message ?: "فشل الاتصال بالطرفية"
                        )
                    }
                } finally {
                    close()
                }
            }.start()
        }

        fun send(text: String) {
            if (closed.get()) return

            sender.execute {
                try {
                    writer?.write(text.toByteArray(Charsets.UTF_8))
                    writer?.flush()
                } catch (exception: Exception) {
                    if (!closed.get()) {
                        onError(
                            exception.message ?: "فشل إرسال الكتابة"
                        )
                    }
                }
            }
        }

        fun close() {
            if (closed.compareAndSet(false, true)) {
                sender.shutdownNow()

                try {
                    socket?.close()
                } catch (_: Exception) {
                }
            }
        }
    }
}
