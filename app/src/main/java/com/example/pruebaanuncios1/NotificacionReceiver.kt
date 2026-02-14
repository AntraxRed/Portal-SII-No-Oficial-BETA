package com.example.pruebaanuncios1

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificacionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val nombreTarea = intent.getStringExtra("tarea_nombre") ?: "Tarea pendiente"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "canal_tareas"

        // Obtener el sonido de notificación por defecto del celular
        val sonidoUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Recordatorios de Tareas",
                NotificationManager.IMPORTANCE_HIGH // Importancia alta para que suene y vibre
            ).apply {
                description = "Notificaciones con sonido para tareas"
                enableVibration(true)
                setSound(sonidoUri, null) // Asignar sonido al canal
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher) // Asegúrate de que este icono exista
            .setContentTitle("¡Es hora de tu tarea!")
            .setContentText(nombreTarea)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(sonidoUri) // Para versiones antiguas de Android
            .setVibrate(longArrayOf(1000, 1000, 1000)) // Vibra 1 seg, descansa 1 seg...
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}