package com.example.bandamap.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bandamap.utils.NotificationHelper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TocataWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): androidx.work.ListenableWorker.Result {
        return try {
            val db = FirebaseFirestore.getInstance()
            val snapshot = db.collection("convocatorias")
                .orderBy("creadoEn", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .await()

            if (!snapshot.isEmpty) {
                val doc = snapshot.documents[0]
                val titulo = doc.getString("titulo") ?: "Nueva Tocata"
                val ciudad = doc.getString("ciudad") ?: "Chile"
                val genero = doc.getString("genero") ?: "Música"

                val prefs = applicationContext.getSharedPreferences("bandamap_prefs", Context.MODE_PRIVATE)
                val ultimaIdVista = prefs.getString("ultima_tocata_id", "")
                val actualId = doc.id

                if (actualId != ultimaIdVista) {
                    prefs.edit().putString("ultima_tocata_id", actualId).apply()

                    NotificationHelper.mostrarNotificacion(
                        applicationContext,
                        "¡Nueva Tocata de $genero!",
                        "$titulo en $ciudad. ¡Revisa los detalles!"
                    )
                }
            }
            androidx.work.ListenableWorker.Result.success()
        } catch (e: Exception) {
            androidx.work.ListenableWorker.Result.retry()
        }
    }
}
