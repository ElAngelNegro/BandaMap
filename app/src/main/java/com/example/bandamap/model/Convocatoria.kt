package com.example.bandamap.model

import com.google.firebase.firestore.DocumentId

// Convocatoria guardada en Cloud Firestore (colección "convocatorias").
// Todos los campos tienen valor por defecto: Firestore necesita poder crear
// el objeto vacío y luego rellenarlo con los datos del documento.
data class Convocatoria(
    @DocumentId val id: String = "",          // ID del documento (lo pone Firestore)
    val titulo: String = "",
    val genero: String = "",
    val fecha: String = "",
    val ciudad: String = "",
    val cupos: Int = 0,
    val descripcion: String = "",
    val postulantes: List<Int> = emptyList(), // IDs de las bandas que postularon
    val ownerUid: String = "",                // uid del usuario que la creó (Firebase Auth)
    val direccion: String = "",              // dirección del recinto escrita a mano (acuerdos a distancia)
    val latitud: Double? = null,              // se llenan con el GPS (si el productor está en el local)
    val longitud: Double? = null,
    val creadoEn: Long = 0,                   // fecha de creación, para ordenar la lista
    // Bandas confirmadas, buscadas con la API de Deezer (Hito 3: flujo integrado)
    val bandasConfirmadas: List<BandaConfirmada> = emptyList()
)

// Banda confirmada en el cartel: se guarda solo lo necesario (el ID de Deezer y lo que se muestra)
data class BandaConfirmada(
    val deezerId: Long = 0,
    val nombre: String = "",
    val foto: String = "",
    val fans: Int = 0,
    val link: String = ""
)
