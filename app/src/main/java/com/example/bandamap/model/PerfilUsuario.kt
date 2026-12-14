package com.example.bandamap.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude

// Los 3 perfiles que puede tener una cuenta.
// Todos parten como OYENTE; BANDA y PRODUCTOR se activan desde la pestaña Perfil.
enum class TipoPerfil(val etiqueta: String, val descripcion: String) {
    OYENTE("Oyente", "Descubre bandas, convocatorias y tocatas"),
    BANDA("Banda", "Postula tu banda a las convocatorias"),
    PRODUCTOR("Productor", "Publica convocatorias y arma el cartel de tus tocatas");

    companion object {
        // Convierte el texto guardado en Firestore al enum (OYENTE si viene algo raro)
        fun desde(valor: String?): TipoPerfil =
            entries.firstOrNull { it.name == valor } ?: OYENTE
    }
}

// Documento privado de cada usuario en Firestore: usuarios/{uid}
// (las reglas de seguridad permiten que solo su dueño lo lea y lo edite)
data class PerfilUsuario(
    @DocumentId val uid: String = "",
    val nombre: String = "",
    val correo: String = "",
    val perfiles: List<String> = listOf(TipoPerfil.OYENTE.name),   // perfiles activados
    val perfilActivo: String = TipoPerfil.OYENTE.name,            // "Usando como"
    val temaVisual: String = "METAL",                             // Tema musical seleccionado
    val creadoEn: Long = 0
) {
    @get:Exclude   // solo se usa dentro de la app: Firestore no lo guarda
    val tipoActivo: TipoPerfil get() = TipoPerfil.desde(perfilActivo)
    fun tiene(tipo: TipoPerfil): Boolean = tipo.name in perfiles
}
