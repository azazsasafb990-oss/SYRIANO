
package com.syriano.app

import android.content.Context
import android.util.Base64
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean

object TermuxPtyBridge {

    private const val PORT = 8765
    private const val HOST = "127.0.0.1"

    private val serverScript = """
import os
import sys
import socket
import select
import pty
import signal
import subprocess
import threading

HOST = "127.0.0.1"
PORT = 8765
TOKEN = sys.argv[1]

class Handler:
    def __init__(self, conn):
        self.conn = conn
        self.process = None
        self.master = None

    def run(self):
        try:
            received = b""
            while b"\n" not in received:
                part = self.conn.recv(256)
                if not part:
                    return
                received += part

            supplied = received.split(b"\n", 1)[0].decode("utf-8")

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

        val encodedScript = Base64.encodeToString(
            serverScript.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )

        val command = """
            pkg install -y python &&
            mkdir -p ~/.syriano &&
            printf '%s' '$encodedScript' | base64 -d > ~/.syriano/pty_server.py &&
            chmod 700 ~/.syriano/pty_server.py &&
            printf '%s' '$token' > ~/.syriano/pty_token &&
            chmod 600 ~/.syriano/pty_token &&
            (nohup python ~/.syriano/pty_server.py '$token' >/dev/null 2>&1 </dev/null &)
        """.trimIndent()

        return TermuxCommandClient.execute(
            context = context,
            command = command
        )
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

        fun start() {
            Thread {
                try {
                    val connection = Socket()
                    socket = connection

                    connection.connect(
                        InetSocketAddress(HOST, PORT),
                        5000
                    )

                    writer = connection.getOutputStream()

                    writer?.write("$token\n".toByteArray())
                    writer?.flush()

                    val reader = BufferedReader(
                        InputStreamReader(
                            connection.getInputStream(),
                            Charsets.UTF_8
                        )
                    )

                    val response = reader.readLine()

                    if (response != "SYRIANO_PTY_READY") {
                        throw IllegalStateException(
                            response ?: "No response from PTY server"
                        )
                    }

                    onConnected()

                    val input = connection.getInputStream()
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
            Thread {
                try {
                    if (!closed.get()) {
                        writer?.write(text.toByteArray(Charsets.UTF_8))
                        writer?.flush()
                    }
                } catch (exception: Exception) {
                    if (!closed.get()) {
                        onError(
                            exception.message ?: "فشل إرسال الكتابة"
                        )
                    }
                }
            }.start()
        }

        fun close() {
            if (closed.compareAndSet(false, true)) {
                try {
                    socket?.close()
                } catch (_: Exception) {
                }
            }
        }
    }
}
