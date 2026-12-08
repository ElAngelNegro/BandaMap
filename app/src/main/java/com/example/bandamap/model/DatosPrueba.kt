package com.example.bandamap.model

import androidx.compose.runtime.mutableStateListOf

object DatosPrueba {

    val bandas = mutableStateListOf(
        Banda(1, "Sur de Acero", "Metal", "Santiago",
            "Cuarteto de metal de Santiago. Riffs intensos y letras sobre la vida en la ciudad.",
            spotify = "https://open.spotify.com",
            instagram = "https://www.instagram.com",
            youtube = "https://www.youtube.com"),
        Banda(2, "Puerto Ruido", "Rock", "Valparaíso",
            "Rock porteño con influencias de los 90.",
            spotify = "https://open.spotify.com",
            instagram = "https://www.instagram.com"),
        Banda(3, "Último Andén", "Punk", "Concepción",
            "Punk rápido y directo desde el sur.",
            instagram = "https://www.instagram.com",
            youtube = "https://www.youtube.com"),
        Banda(4, "Luz Austral", "Pop", "Valdivia",
            "Pop alternativo con sintetizadores y voces suaves.",
            spotify = "https://open.spotify.com")
    )

    val tocatas = listOf(
        Tocata(1, 1, "14 nov 2026 · 20:00", "Sala Horizonte · Santiago"),
        Tocata(2, 1, "28 nov 2026 · 19:00", "Sala del Sur · Concepción"),
        Tocata(3, 2, "21 nov 2026 · 19:30", "Espacio Puerto · Valparaíso"),
        Tocata(4, 3, "5 dic 2026 · 21:00", "Bar La Estación · Concepción")
    )

    fun buscarPorId(id: Int): Banda? = bandas.find { it.id == id }

    fun toggleFavorito(bandaId: Int) {
        val index = bandas.indexOfFirst { it.id == bandaId }
        if (index != -1) {
            val banda = bandas[index]
            bandas[index] = banda.copy(esFavorito = !banda.esFavorito)
        }
    }

    fun tocatasDeBanda(bandaId: Int): List<Tocata> =
        tocatas.filter { it.bandaId == bandaId }

    fun agregarBanda(
        nombre: String,
        genero: String,
        ciudad: String,
        descripcion: String,
        spotify: String,
        instagram: String
    ) {
        val nuevoId = (bandas.maxOfOrNull { it.id } ?: 0) + 1
        bandas.add(
            Banda(nuevoId, nombre, genero, ciudad, descripcion,
                spotify = spotify, instagram = instagram)
        )
    }
}
