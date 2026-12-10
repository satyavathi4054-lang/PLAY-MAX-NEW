package com.playmax.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

// Receives data messages addressed to the playmax_all topic.
class PlayMaxMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        com.google.firebase.messaging.FirebaseMessaging.getInstance()
            .subscribeToTopic("playmax_all")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: "PLAY MAX"
        val body = data["body"] ?: message.notification?.body ?: "New update is available."
        val deepLink = data["deepLink"] ?: "playmax://new-hot"
        val channelId = "playmax_movie_updates"

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Movie Updates", NotificationManager.IMPORTANCE_HIGH)
            )
        }

        val openApp = Intent(this, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            setData(Uri.parse(deepLink))
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, deepLink.hashCode(), openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_stat_playmax)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        try {
            NotificationManagerCompat.from(this).notify(deepLink.hashCode(), notification)
        } catch (_: SecurityException) {
            // Android 13+ notification permission may be denied by the user.
        }
    }
}
