package com.example.bandamap.data

import com.example.bandamap.network.ArtistaDeezer
import com.example.bandamap.network.DeezerApi
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

// REPOSITORY de la API externa: el único que habla con Deezer.
// Devuelve Result: éxito con la lista de bandas, o fallo con un mensaje claro.
class DeezerRepository {

    // Retrofit arma el cliente HTTP; Gson convierte el JSON en objetos Kotlin
    private val api: DeezerApi = Retrofit.Builder()
        .baseUrl("https://api.deezer.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DeezerApi::class.java)

    suspend fun buscarBandas(consulta: String): Result<List<ArtistaDeezer>> {
        return try {
            val respuesta = api.buscarArtistas(consulta.trim())
            if (respuesta.error != null) {
                // Deezer respondió, pero con un error (por ejemplo, demasiadas consultas)
                Result.failure(Exception("Deezer no pudo responder. Intenta de nuevo en unos segundos."))
            } else {
                // Solo dejamos los artistas que traen id y nombre
                val bandas = respuesta.data.orEmpty().filter { it.id != null && !it.name.isNullOrBlank() }
                Result.success(bandas)
            }
        } catch (e: IOException) {
            // Sin internet, modo avión o servidor inalcanzable
            Result.failure(Exception("Sin conexión a internet. Revisa tu red y reintenta."))
        } catch (e: HttpException) {
            Result.failure(Exception("Error del servidor (${e.code()}). Intenta más tarde."))
        } catch (e: Exception) {
            Result.failure(Exception("Error inesperado: ${e.message}"))
        }
    }
}
