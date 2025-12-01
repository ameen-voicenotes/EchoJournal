package dev.ameen4455.echojournal

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class RecordingService : Service() {

    private var audioRecorder: AudioRecorder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action

        if (action == ACTION_STOP) {
            stopRecordingAndSelf()
            return START_NOT_STICKY
        }

        val notification = buildNotification("Recording audio...")
        startForeground(NOTIF_ID, notification)

        // TODO: when on stop command stop and save recording
        // TODO: when app is back from background, show current recording
//        if (audioRecorder == null) {
//            audioRecorder = AudioRecorder(this)
//            audioRecorder?.startRecording()
//        }

        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
//        stopRecordingAndSelf()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun stopRecordingAndSelf() {
        try {
            val recordedFile = audioRecorder?.stopRecording()
            audioRecorder?.release()
            audioRecorder = null
            // Optional: broadcast or log the file path
            broadcastRecordingComplete(recordedFile?.absolutePath ?: "")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun buildNotification(content: String): Notification {
        val stopIntent = Intent(this, RecordingService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Audio Recorder")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .addAction(0, "Stop", stopPendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Audio Recording",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun broadcastRecordingComplete(filePath: String) {
        val intent = Intent(ACTION_RECORDING_COMPLETE).apply {
            putExtra("file_path", filePath)
        }
        sendBroadcast(intent)
    }

    companion object {
        private const val CHANNEL_ID = "audio_rec_channel"
        private const val NOTIF_ID = 1001
        const val ACTION_STOP = "com.example.app.ACTION_STOP"
        const val ACTION_RECORDING_COMPLETE = "com.example.app.ACTION_RECORDING_COMPLETE"
    }
}