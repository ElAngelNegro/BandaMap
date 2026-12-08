package com.example.bandamap.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

// ------------------------------------------------------------------
// API EXTERNA: Deezer (https://api.deezer.com) - gratis y sin clave.
// Ejemplo en el navegador: https://api.deezer.com/search/artist?q=Dewok
// ------------------------------------------------------------------

// Lo que responde Deezer al buscar artistas: {"data":[...], "total": 4}
// Si Deezer falla, responde {"error": {...}} en vez de "data".
data class RespuestaBusquedaDeezer(
    val data: List<ArtistaDeezer>? = null,
    val total: Int? = null,
    val error: ErrorDeezer? = null
)

// De todo el JSON de cada artista, solo tomamos estos campos.
// @SerializedName dice qué nombre tiene el campo en el JSON.
data class ArtistaDeezer(
    val id: Long? = null,
    val name: String? = null,
    @SerializedName("picture_medium") val foto: String? = null,
    @SerializedName("nb_fan") val fans: Int? = null,
    @SerializedName("nb_album") val albumes: Int? = null
)

data class ErrorDeezer(
    val message: String? = null,
    val code: Int? = null
)

// Interfaz de Retrofit: describe la consulta HTTP (Retrofit escribe el código por nosotros)
interface DeezerApi {
    // GET https://api.deezer.com/search/artist?q=<texto>&limit=15
    @GET("search/artist")
    suspend fun buscarArtistas(
        @Query("q") consulta: String,
        @Query("limit") limite: Int = 15
    ): RespuestaBusquedaDeezer
}
