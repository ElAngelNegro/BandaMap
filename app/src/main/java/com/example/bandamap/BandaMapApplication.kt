package com.example.bandamap

import android.app.Application
import com.example.bandamap.data.AppDatabase
import com.example.bandamap.data.BandaRepository
import com.example.bandamap.data.ConvocatoriaRepository

// Se crea una sola vez al abrir la app. Guarda la base de datos y los repositorios
// para que todas las pantallas usen la misma instancia.
class BandaMapApplication : Application() {
    val database by lazy { AppDatabase.obtenerBaseDeDatos(this) }
    val bandaRepository by lazy { BandaRepository(database.bandaDao()) }
    // Convocatorias en la nube (Cloud Firestore) - Hito 3
    val convocatoriaRepository by lazy { ConvocatoriaRepository() }
}
