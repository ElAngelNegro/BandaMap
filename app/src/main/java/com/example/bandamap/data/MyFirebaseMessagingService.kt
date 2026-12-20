package com.example.bandamap.data

import android.util.Log
import com.example.bandamap.utils.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "Nuevo token de registro FCM: $token")
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val titulo = remoteMessage.notification?.title
            ?: remoteMessage.data["titulo"]
            ?: "BandaMap"

        val mensaje = remoteMessage.notification?.body
            ?: remoteMessage.data["mensaje"]
            ?: "¡Hay una nueva actualización en la app!"

        NotificationHelper.mostrarNotificacion(
            applicationContext,
            titulo,
            mensaje
        )
    }
}
