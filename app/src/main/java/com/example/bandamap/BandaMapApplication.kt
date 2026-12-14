package com.example.bandamap

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bandamap.data.AppDatabase
import com.example.bandamap.data.BandaRepository
import com.example.bandamap.data.ConvocatoriaRepository
import com.example.bandamap.data.DeezerRepository
import com.example.bandamap.data.PerfilRepository
import com.example.bandamap.data.TocataWorker
import com.example.bandamap.data.UbicacionRepository
import java.util.concurrent.TimeUnit

// Se crea una sola vez al abrir la app. Guarda la base de datos y los repositorios
// para que todas las pantallas usen la misma instancia.
class BandaMapApplication : Application() {
    val database by lazy { AppDatabase.obtenerBaseDeDatos(this) }
    val bandaRepository by lazy { BandaRepository(database.bandaDao()) }
    // Convocatorias en la nube (Cloud Firestore) - Hito 3
    val convocatoriaRepository by lazy { ConvocatoriaRepository() }
    // GPS (servicios de ubicación) - Hito 3
    val ubicacionRepository by lazy { UbicacionRepository(this) }
    // API externa de Deezer (búsqueda de bandas) - Hito 3
    val deezerRepository by lazy { DeezerRepository() }
    // Perfiles de usuario (Oyente / Banda / Productor) en Firestore
    val perfilRepository by lazy { PerfilRepository() }

    override fun onCreate() {
        super.onCreate()
        programarRadarTocatas()
    }

    private fun programarRadarTocatas() {
        val workRequest = PeriodicWorkRequestBuilder<TocataWorker>(
            15, TimeUnit.MINUTES
        ).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "RadarTocatasWork",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}
