package com.nerpy.dsa.runner

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

class PythonRunnerService : Service() {

    private lateinit var workerThread: HandlerThread
    private lateinit var workerHandler: Handler
    private lateinit var messenger: Messenger

    override fun onCreate() {
        super.onCreate()
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(applicationContext))
        }
        workerThread = HandlerThread("NerpyPythonWorker").apply { start() }
        workerHandler = WorkerHandler(workerThread.looper)
        messenger = Messenger(workerHandler)
    }

    override fun onBind(intent: Intent?): IBinder = messenger.binder

    override fun onDestroy() {
        workerThread.quitSafely()
        super.onDestroy()
    }

    private class WorkerHandler(looper: Looper) : Handler(looper) {
        override fun handleMessage(msg: Message) {
            val replyTo = msg.replyTo ?: return
            val requestId = msg.arg1
            val data = msg.data

            when (msg.what) {
                MSG_PING -> {
                    val reply = Message.obtain(null, MSG_PONG, requestId, Process.myPid())
                    runCatching { replyTo.send(reply) }
                }

                MSG_JUDGE -> {
                    val code = data.getString(KEY_CODE).orEmpty()
                    val specJson = data.getString(KEY_SPEC_JSON).orEmpty()
                    val sampleOnly = data.getBoolean(KEY_SAMPLE_ONLY, false)
                    val resultJson = runCatching {
                        val py = Python.getInstance()
                        val mod = py.getModule("judge")
                        mod.callAttr("judge_submission_json", code, specJson, sampleOnly).toString()
                    }.getOrElse { err ->
                        """{"status":"Runtime Error","passed":0,"total":0,"runtime_ms":0,"memory_kb":0,"error":${org.json.JSONObject.quote(err.message ?: err.toString())}}"""
                    }
                    sendResult(replyTo, requestId, resultJson)
                }

                MSG_PLAYGROUND -> {
                    val code = data.getString(KEY_CODE).orEmpty()
                    val stdinText = data.getString(KEY_STDIN).orEmpty()
                    val resultJson = runCatching {
                        val py = Python.getInstance()
                        val mod = py.getModule("judge")
                        mod.callAttr("run_playground_json", code, stdinText).toString()
                    }.getOrElse { err ->
                        """{"status":"Error","stdout":"","stderr":${org.json.JSONObject.quote(err.message ?: err.toString())},"runtime_ms":0,"memory_kb":0}"""
                    }
                    sendResult(replyTo, requestId, resultJson)
                }
            }
        }

        private fun sendResult(replyTo: Messenger, requestId: Int, json: String) {
            val reply = Message.obtain(null, MSG_RESULT, requestId, Process.myPid()).apply {
                data = Bundle().apply {
                    putString(KEY_RESULT_JSON, json)
                }
            }
            runCatching { replyTo.send(reply) }
        }
    }

    companion object {
        const val MSG_PING = 1
        const val MSG_PONG = 2
        const val MSG_JUDGE = 10
        const val MSG_PLAYGROUND = 11
        const val MSG_RESULT = 20

        const val KEY_CODE = "code"
        const val KEY_SPEC_JSON = "spec_json"
        const val KEY_SAMPLE_ONLY = "sample_only"
        const val KEY_STDIN = "stdin"
        const val KEY_RESULT_JSON = "result_json"
    }
}
