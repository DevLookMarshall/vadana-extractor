package ir.vadana.extractor.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

class ExtractionService : Service() {

    private lateinit var serviceScope: CoroutineScope
    private var activeJob: Job? = null
    private var activeCancelHook: (() -> Unit)? = null
    private val isRunningTask = AtomicBoolean(false)
    private val notifLock = Any()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        activeInstance = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val text = intent.getStringExtra(EXTRA_TEXT) ?: "در حال پردازش کلاس..."
                val pct = intent.getIntExtra(EXTRA_PROGRESS, 0)
                synchronized(notifLock) {
                    isRunningTask.set(true)
                    startForeground(NOTIF_ID, buildNotification(text, pct))
                }

                val pending = pendingTask.getAndSet(null)
                if (pending != null) {
                    activeJob?.cancel()
                    activeCancelHook = pending.onCancel
                    activeJob = serviceScope.launch {
                        try {
                            pending.block()
                        } finally {
                            finishAndClearNotification()
                        }
                    }
                } else {
                    finishAndClearNotification()
                }
            }
            ACTION_STOP -> {
                cancelAndStop()
            }
            else -> {
                if (!isRunningTask.get()) {
                    finishAndClearNotification()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun updateNotificationIfRunning(text: String, pct: Int) {
        synchronized(notifLock) {
            if (!isRunningTask.get()) return
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, buildNotification(text, pct))
        }
    }

    private fun finishAndClearNotification() {
        synchronized(notifLock) {
            isRunningTask.set(false)
            activeCancelHook = null
            stopForeground(STOP_FOREGROUND_REMOVE)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIF_ID)
        }
        stopSelf()
    }

    private fun cancelAndStop() {
        activeCancelHook?.invoke()
        activeCancelHook = null
        activeJob?.cancel()
        activeJob = null
        finishAndClearNotification()
    }

    override fun onDestroy() {
        if (activeInstance === this) {
            activeInstance = null
        }
        activeCancelHook?.invoke()
        activeCancelHook = null
        activeJob?.cancel()
        activeJob = null
        synchronized(notifLock) {
            isRunningTask.set(false)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIF_ID)
        }
        if (::serviceScope.isInitialized) {
            serviceScope.cancel()
        }
        super.onDestroy()
    }

    private fun buildNotification(text: String, progress: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Vadana Extractor")
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(100, progress.coerceIn(0, 100), progress <= 0)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "پردازش ویدیو و فایل‌های وادانا",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(ch)
        }
    }

    private class ServiceTask(
        val onCancel: () -> Unit,
        val block: suspend () -> Unit
    )

    companion object {
        const val CHANNEL_ID = "vadana_extraction"
        const val NOTIF_ID = 1001
        const val ACTION_START = "START"
        const val ACTION_STOP = "STOP"
        const val EXTRA_TEXT = "text"
        const val EXTRA_PROGRESS = "progress"

        @Volatile
        private var activeInstance: ExtractionService? = null
        private val pendingTask = AtomicReference<ServiceTask?>(null)

        fun launchInService(
            context: Context,
            initialText: String,
            onCancel: () -> Unit = {},
            block: suspend () -> Unit
        ) {
            pendingTask.set(ServiceTask(onCancel = onCancel, block = block))
            start(context, initialText)
        }

        fun cancelActive(context: Context) {
            pendingTask.set(null)
            stop(context)
        }

        fun start(context: Context, text: String) {
            val i = Intent(context, ExtractionService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TEXT, text)
                putExtra(EXTRA_PROGRESS, 0)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(i)
            } else {
                context.startService(i)
            }
        }

        fun update(context: Context, text: String, progress: Int) {
            // Update synchronously on active service instance under notifLock so
            // queued intents can never re-post an ongoing notification after completion.
            if (progress >= 100) return
            activeInstance?.updateNotificationIfRunning(text, progress)
        }

        fun stop(context: Context) {
            val inst = activeInstance
            if (inst != null) {
                inst.cancelAndStop()
            } else {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(NOTIF_ID)
            }
        }
    }
}
