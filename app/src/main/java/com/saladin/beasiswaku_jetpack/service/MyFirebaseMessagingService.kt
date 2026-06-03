package com.saladin.beasiswaku_jetpack.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.saladin.beasiswaku_jetpack.MainActivity
import com.saladin.beasiswaku_jetpack.R
import kotlin.random.Random

class MyFirebaseMessagingService : FirebaseMessagingService() {

    // Fungsi ini dipanggil saat notifikasi masuk
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: "Info Baru Beasiswaku"
        val body = message.notification?.body ?: "Ada pembaruan menarik untukmu!"

        tampilkanNotifikasi(title, body)
    }

    // Fungsi ini dipanggil jika token HP berubah (biarkan kosong dulu)
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Nanti berguna jika sudah pakai Laravel
    }

    private fun tampilkanNotifikasi(title: String, message: String) {
        val channelId = "beasiswaku_channel"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        // Membuat Channel Notifikasi (Wajib untuk Android 8.0 Oreo ke atas)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Pengumuman Beasiswaku",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel untuk notifikasi beasiswa dan artikel terbaru"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Intent saat notifikasi di-klik (membuka MainActivity)
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        // Desain bentuk notifikasinya
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Nanti bisa diganti logo aplikasimu
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)

        // Munculkan ke layar
        notificationManager.notify(Random.Default.nextInt(), notificationBuilder.build())
    }
}