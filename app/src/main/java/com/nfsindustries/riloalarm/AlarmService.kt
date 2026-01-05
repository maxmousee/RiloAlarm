package com.nfsindustries.riloalarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.lang.reflect.Field

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()
        val notification = createNotification()
        startForeground(1, notification)

        // Get a random MP3 resource ID from the raw folder.
        val randomMp3ResourceId = getRandomRawMp3()

        if (randomMp3ResourceId != null) {
            // Create a MediaPlayer with the randomly selected audio file.
            mediaPlayer = MediaPlayer.create(this, randomMp3ResourceId)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()
        } else {
            // Optional: Handle the case where no raw audio files are found.
            // You could play a default sound or log an error.
            stopSelf() // Stop the service if there's nothing to play.
        }

        // The service will continue running until it is explicitly stopped, so we return sticky.
        return START_STICKY
    }

    /**
     * Gets a random resource ID for an MP3 file from the res/raw directory.
     * @return A random resource ID, or null if no raw resources are found.
     */
    private fun getRandomRawMp3(): Int? {
        // Get all fields from the R.raw class using reflection.
        val rawFields: Array<Field> = R.raw::class.java.fields

        // Filter out any non-mp3 files if you have other types of files in raw.
        // This is optional but good practice. It assumes your mp3 files are named like 'my_song.mp3'.
        val mp3Files = rawFields.filter { it.name.endsWith("") } // Keep all if named without extension in class

        // If there are raw resources available, pick one at random.
        return if (mp3Files.isNotEmpty()) {
            // Select a random field.
            val randomField = mp3Files.random()
            try {
                // Get the integer resource ID from the selected field.
                randomField.getInt(null)
            } catch (e: Exception) {
                // Handle potential exceptions from reflection.
                null
            }
        } else {
            // Return null if no raw resources were found.
            null
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "ALARM_CHANNEL")
            .setContentTitle("Alarm")
            .setContentText("Alarm is ringing.")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with your icon
            .build()
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            "ALARM_CHANNEL",
            "Alarm Service Channel",
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)

    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.stop()
        mediaPlayer?.release()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
