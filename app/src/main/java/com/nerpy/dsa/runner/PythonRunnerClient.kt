package com.nerpy.dsa.runner

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import com.nerpy.dsa.data.JudgeVerdict
import com.nerpy.dsa.data.PlaygroundVerdict
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import java.util.concurrent.atomic.AtomicInteger

class PythonRunnerClient(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private val nextReqId = AtomicInteger(1)

    @Volatile
    private var serviceMessenger: Messenger? = null
    @Volatile
    private var remotePid: Int = -1

    private var connection: ServiceConnection? = null
    private val pendingResults = mutableMapOf<Int, CompletableDeferred<String>>()
    private val replyHandler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            if (msg.arg2 > 0) {
                remotePid = msg.arg2
            }
            when (msg.what) {
                PythonRunnerService.MSG_PONG -> {
                    pendingResults.remove(msg.arg1)?.complete("pong")
                }
                PythonRunnerService.MSG_RESULT -> {
                    val payload = msg.data.getString(PythonRunnerService.KEY_RESULT_JSON).orEmpty()
                    pendingResults.remove(msg.arg1)?.complete(payload)
                }
            }
        }
    }
    private val replyMessenger = Messenger(replyHandler)

    suspend fun judge(
        code: String,
        specJson: String,
        sampleOnly: Boolean,
        timeoutMs: Long = 3500L
    ): JudgeVerdict = mutex.withLock {
        val raw = executeInIsolatedProcess(
            what = PythonRunnerService.MSG_JUDGE,
            payload = Bundle().apply {
                putString(PythonRunnerService.KEY_CODE, code)
                putString(PythonRunnerService.KEY_SPEC_JSON, specJson)
                putBoolean(PythonRunnerService.KEY_SAMPLE_ONLY, sampleOnly)
            },
            timeoutMs = timeoutMs
        ) ?: return@withLock JudgeVerdict(
            status = "Time Limit Exceeded",
            runtimeMs = timeoutMs.toDouble(),
            error = "Execution exceeded ${timeoutMs}ms and the Python worker process was terminated safely."
        )

        return@withLock runCatching {
            json.decodeFromString<JudgeVerdict>(raw)
        }.getOrElse {
            JudgeVerdict(
                status = "Runtime Error",
                error = "Failed to parse judge output: ${it.message}\n$raw"
            )
        }
    }

    suspend fun runPlayground(
        code: String,
        stdinText: String,
        timeoutMs: Long = 5000L
    ): PlaygroundVerdict = mutex.withLock {
        val raw = executeInIsolatedProcess(
            what = PythonRunnerService.MSG_PLAYGROUND,
            payload = Bundle().apply {
                putString(PythonRunnerService.KEY_CODE, code)
                putString(PythonRunnerService.KEY_STDIN, stdinText)
            },
            timeoutMs = timeoutMs
        ) ?: return@withLock PlaygroundVerdict(
            status = "Time Limit Exceeded",
            stderr = "Execution exceeded ${timeoutMs}ms and the Python worker process was terminated safely.",
            runtimeMs = timeoutMs.toDouble()
        )

        return@withLock runCatching {
            json.decodeFromString<PlaygroundVerdict>(raw)
        }.getOrElse {
            PlaygroundVerdict(
                status = "Error",
                stderr = "Failed to parse output: ${it.message}\n$raw"
            )
        }
    }

    private suspend fun executeInIsolatedProcess(
        what: Int,
        payload: Bundle,
        timeoutMs: Long
    ): String? = withContext(Dispatchers.Main) {
        val messenger = ensureConnected() ?: return@withContext null

        // Warm-up ping first so we always know the remote PID before running user code
        if (remotePid <= 0) {
            val pingId = nextReqId.getAndIncrement()
            val pingDeferred = CompletableDeferred<String>()
            pendingResults[pingId] = pingDeferred
            val pingMsg = Message.obtain(null, PythonRunnerService.MSG_PING, pingId, 0).apply {
                replyTo = replyMessenger
            }
            runCatching { messenger.send(pingMsg) }
            withTimeoutOrNull(8000L) { pingDeferred.await() }
        }

        val reqId = nextReqId.getAndIncrement()
        val deferred = CompletableDeferred<String>()
        pendingResults[reqId] = deferred

        val msg = Message.obtain(null, what, reqId, 0).apply {
            data = payload
            replyTo = replyMessenger
        }
        val sent = runCatching { messenger.send(msg); true }.getOrDefault(false)
        if (!sent) {
            pendingResults.remove(reqId)
            resetConnection(killRemote = true)
            return@withContext null
        }

        val result = withTimeoutOrNull(timeoutMs) {
            deferred.await()
        }
        if (result == null) {
            pendingResults.remove(reqId)
            resetConnection(killRemote = true)
        }
        result
    }

    private suspend fun ensureConnected(): Messenger? {
        serviceMessenger?.let { return it }
        val connected = CompletableDeferred<Messenger?>()
        val conn = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val m = if (service != null) Messenger(service) else null
                serviceMessenger = m
                if (!connected.isCompleted) connected.complete(m)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                serviceMessenger = null
                remotePid = -1
                pendingResults.values.forEach { it.cancel() }
                pendingResults.clear()
                if (!connected.isCompleted) connected.complete(null)
            }
        }
        connection = conn
        val intent = Intent(context.applicationContext, PythonRunnerService::class.java)
        val bound = context.applicationContext.bindService(intent, conn, Context.BIND_AUTO_CREATE)
        if (!bound) {
            connection = null
            return null
        }
        return withTimeoutOrNull(10_000L) { connected.await() }
    }

    private fun resetConnection(killRemote: Boolean) {
        val pid = remotePid
        remotePid = -1
        serviceMessenger = null
        connection?.let { conn ->
            runCatching { context.applicationContext.unbindService(conn) }
        }
        connection = null
        if (killRemote && pid > 0 && pid != Process.myPid()) {
            runCatching { Process.killProcess(pid) }
        }
    }
}
