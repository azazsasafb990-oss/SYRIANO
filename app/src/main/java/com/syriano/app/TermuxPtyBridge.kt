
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
HOME = os.path.expanduser("~/.syriano")

with open(os.path.join(HOME, "pty_token"), "r") as f:
    TOKEN = f.read().strip()

with open(os.path.join(HOME, "environment"), "r") as f:
    ENVIRONMENT = f.read().strip()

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

            if ENVIRONMENT == "Linux":
                command = [
                    "proot-distro",
                    "login",
                    "debian",
                    "--",
                    "bash",
                    "-l"
                ]
            else:
                command = ["bash", "-l"]

            self.master, slave = pty.openpty()

            self.process = subprocess.Popen(
                command,
                stdin=slave,
                stdout=slave,
                stderr=slave,
                preexec_fn=os.setsid,
                close_fds=True
            )

            os.close(slave)
            self.conn.sendall(b"SYRIANO_PTY_READY\n")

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

    private fun createSetupCommand(
        token: String,
        environment: String
    ): String {
        val encodedScript = Base64.encodeToString(
            serverScript.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        val installLinux = if (environment == "Linux") {
            """
            pkg install -y proot-distro &&
            if ! proot-distro login debian -- true >/dev/null 2>&1; then
                proot-distro install debian
            fi &&
            proot-distro login debian -- bash -lc 'apt-get update && DEBIAN_FRONTEND=noninteractive apt-get install -y bash coreutils nano curl wget git python3 python3-pip ca-certificates iproute2 procps'
            """.trimIndent()
        } else {
            "true"
        }

        return """
            set -e
            pkg install -y python &&
            $installLinux &&
            mkdir -p ~/.syriano &&
            printf '%s' '$token' > ~/.syriano/pty_token &&
            printf '%s' '$environment' > ~/.syriano/environment &&
            chmod 600 ~/.syriano/pty_token &&
            printf '%s' '$encodedScript' | base64 -d > ~/.syriano/pty_server.py &&
            chmod 700 ~/.syriano/pty_server.py &&
            (pkill -f '[p]ty_server.py' 2>/dev/null || true) &&
            (nohup python ~/.syriano/pty_server.py >/dev/null 2>&1 </dev/null &)
        """.trimIndent()
    }

    fun prepare(
        context: Context,
        token: String,
        environment: String = "Termux"
    ): Int {
        require(token.matches(Regex("[A-Fa-f0-9]{32,64}"))) {
            "Invalid bridge token"
        }

        require(environment == "Termux" || environment == "Linux") {
            "Invalid environment"
        }

        val check = TermuxEnvironmentChecker.check(context)

        check(check.readyForConnection) {
            "Termux or RUN_COMMAND permission is unavailable"
        }

        return TermuxCommandClient.execute(
            context = context,
            command = createSetupCommand(token, environment)
        )
    }

    fun prepareAndVerify(
        context: Context,
        token: String,
        environment: String = "Termux",
        onResult: (SetupResult) -> Unit
    ) {
        val appContext = context.applicationContext
        val handler = Handler(Looper.getMainLooper())

        if (!token.matches(Regex("[A-Fa-f0-9]{32,64}"))) {
            onResult(SetupResult(false, "رمز الربط غير صالح"))
            return
        }

        if (environment != "Termux" && environment != "Linux") {
            onResult(SetupResult(false, "اختيار البيئة غير صالح"))
            return
        }

        val check = TermuxEnvironmentChecker.check(appContext)

        if (!check.readyForConnection) {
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
                            2000
                        )
                        socket.soTimeout = 3000

                        val output = socket.getOutputStream()
                        output.write(
                            "$token\n".toByteArray(Charsets.UTF_8)
                        )
                        output.flush()

                        val input = socket.getInputStream()
                        val response = StringBuilder()

                        while (response.length < 128) {
                            val value = input.read()
                            if (value == -1 || value == 10) break
                            response.append(value.toChar())
                        }

                        response.toString() == "SYRIANO_PTY_READY"
                    }
                } catch (_: Exception) {
                    false
                }

                handler.post {
                    if (completed) return@post

                    if (ready) {
                        finish(
                            SetupResult(
                                true,
                                if (environment == "Linux") {
                                    "تم تجهيز Debian وخادم الطرفية بنجاح"
                                } else {
                                    "تم تجهيز خادم الطرفية بنجاح"
                                }
                            )
                        )
                    } else if (attempt >= 30) {
                        finish(
                            SetupResult(
                                false,
                                "تعذر تشغيل خادم الطرفية",
                                error = "لم تكتمل المصافحة مع الخادم على المنفذ $PORT"
                            )
                        )
                    } else {
                        handler.postDelayed(
                            { verifyServer(attempt + 1) },
                            1000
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

                val stdout = intent.getStringExtra(
                    PluginResultsService.KEY_STDOUT
                ).orEmpty()

                val stderr = intent.getStringExtra(
                    PluginResultsService.KEY_STDERR
                ).orEmpty()

                val exitCode = intent.getIntExtra(
                    PluginResultsService.KEY_EXIT_CODE,
                    -1
                )

                val errorCode = intent.getIntExtra(
                    PluginResultsService.KEY_ERROR_CODE,
                    -1
                )

                val errorMessage = intent.getStringExtra(
                    PluginResultsService.KEY_ERROR_MESSAGE
                ).orEmpty()

                if (exitCode != 0 || errorCode != 0) {
                    finish(
                        SetupResult(
                            false,
                            "فشل تجهيز المحرك",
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
                            "انتهت مهلة تجهيز المحرك"
                        )
                    )
                },
                900000
            )

            // The callback sets the expected ID before startService is called.
            TermuxCommandClient.execute(
                context = appContext,
                command = createSetupCommand(token, environment),
                onExecutionIdCreated = { id ->
                    expectedExecutionId = id
                }
            )

        } catch (exception: Exception) {
            finish(
                SetupResult(
                    false,
                    "تعذر بدء تجهيز المحرك",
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
            token,
            onConnected,
            onOutput,
            onError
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

                    writer?.write(
                        "$token\n".toByteArray(Charsets.UTF_8)
                    )
                    writer?.flush()

                    val input = connection.getInputStream()
                    val response = StringBuilder()

                    while (response.length < 128) {
                        val value = input.read()
                        if (value == -1 || value == 10) break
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
