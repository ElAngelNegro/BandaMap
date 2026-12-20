package com.example.bandamap.components

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.example.bandamap.screens.SettingsSection
import com.example.bandamap.ui.theme.*
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun SeccionTokenFcm() {
    var token by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }
    var copiado by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    suspend fun cargar() {
        error = false
        try {
            token = FirebaseMessaging.getInstance().token.await()
            Log.d("FCM_TOKEN", "Token actual: $token")
        } catch (e: Exception) {
            Log.e("FCM_TOKEN", "No se pudo obtener el token", e)
            error = true
        }
    }

    LaunchedEffect(Unit) { cargar() }

    SettingsSection(title = "NOTIFICACIONES PUSH (FCM)") {
        when {
            token != null -> {
                Text(
                    text = "Token: ${token!!.take(24)}...",
                    style = MaterialTheme.typography.bodySmall,
                    color = AshGray
                )
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(token!!))
                        copiado = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                ) {
                    Text(if (copiado) "¡Token copiado!" else "Copiar token", color = BoneWhite)
                }
            }
            error -> {
                Text("No se pudo obtener el token", color = AshGray)
                OutlinedButton(onClick = { scope.launch { cargar() } }) {
                    Text("Reintentar", color = BoneWhite)
                }
            }
            else -> Text("Obteniendo token...", color = AshGray)
        }
    }
}