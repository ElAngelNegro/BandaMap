package com.example.bandamap.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

// Posibles resultados al pedir la ubicación
sealed class ResultadoUbicacion {
    data class Exito(val latitud: Double, val longitud: Double) : ResultadoUbicacion()
    object SinPermiso : ResultadoUbicacion()            // el usuario rechazó el permiso
    object UbicacionDesactivada : ResultadoUbicacion()  // el GPS del teléfono está apagado
    data class Error(val mensaje: String) : ResultadoUbicacion()
}

// REPOSITORY del GPS: el único que habla con los servicios de ubicación de Google.
class UbicacionRepository(private val context: Context) {

    // Cliente de ubicación de Google Play Services (Fused Location Provider)
    private val cliente = LocationServices.getFusedLocationProviderClient(context)

    // ¿El usuario ya dio permiso de ubicación (precisa o aproximada)?
    fun tienePermiso(): Boolean {
        val precisa = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val aproximada = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return precisa || aproximada
    }

    // ¿La ubicación del teléfono está encendida?
    fun ubicacionActivada(): Boolean {
        val gestor = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return LocationManagerCompat.isLocationEnabled(gestor)
    }

    // Pide la ubicación actual al GPS (espera máximo 15 segundos)
    @SuppressLint("MissingPermission") // el permiso se revisa en la primera línea
    suspend fun obtenerUbicacionActual(): ResultadoUbicacion {
        if (!tienePermiso()) return ResultadoUbicacion.SinPermiso
        if (!ubicacionActivada()) return ResultadoUbicacion.UbicacionDesactivada

        return try {
            val token = CancellationTokenSource()
            val ubicacion = withTimeoutOrNull(15_000) {
                cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token).await()
            }
            if (ubicacion == null) {
                token.cancel()
                ResultadoUbicacion.Error("No se pudo obtener la ubicación. Intenta de nuevo.")
            } else {
                ResultadoUbicacion.Exito(ubicacion.latitude, ubicacion.longitude)
            }
        } catch (e: SecurityException) {
            ResultadoUbicacion.SinPermiso
        } catch (e: Exception) {
            ResultadoUbicacion.Error("Error al obtener la ubicación: ${e.message}")
        }
    }
}
