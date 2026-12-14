package com.example.bandamap.data

import com.example.bandamap.model.PerfilUsuario
import com.example.bandamap.model.TipoPerfil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// REPOSITORY de perfiles: lee y guarda el documento usuarios/{uid} en Firestore.
class PerfilRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val coleccion = db.collection("usuarios")

    private fun uid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("No hay sesión iniciada")

    // Escucha el perfil del usuario en tiempo real.
    // Si el usuario aún no tiene documento (cuenta recién creada), se crea como OYENTE.
    fun observarPerfil(): Flow<PerfilUsuario> = callbackFlow {
        val usuario = auth.currentUser
        if (usuario == null) {
            close(IllegalStateException("No hay sesión iniciada"))
            return@callbackFlow
        }
        val ref = coleccion.document(usuario.uid)
        val registro = ref.addSnapshotListener { documento, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (documento != null && documento.exists()) {
                documento.toObject(PerfilUsuario::class.java)?.let { trySend(it) }
            } else if (documento != null && !documento.metadata.isFromCache) {
                // Primera vez (confirmado por el servidor, no por la copia local):
                // creamos el perfil por defecto (Oyente)
                val correo = usuario.email.orEmpty()
                ref.set(
                    PerfilUsuario(
                        nombre = correo.substringBefore("@"),
                        correo = correo,
                        creadoEn = System.currentTimeMillis()
                    )
                )
            }
        }
        awaitClose { registro.remove() }
    }

    // Cambia el nombre que se muestra
    suspend fun guardarNombre(nombre: String) {
        withTimeout(5_000) { coleccion.document(uid()).update("nombre", nombre).await() }
    }

    // Activa un perfil nuevo (Banda o Productor) y lo deja en uso
    suspend fun activarPerfil(tipo: TipoPerfil) {
        withTimeout(5_000) {
            coleccion.document(uid()).update(
                mapOf(
                    "perfiles" to FieldValue.arrayUnion(tipo.name),
                    "perfilActivo" to tipo.name
                )
            ).await()
        }
    }

    // "Usando como": cambia entre los perfiles ya activados
    suspend fun usarComo(tipo: TipoPerfil) {
        withTimeout(5_000) {
            coleccion.document(uid()).update("perfilActivo", tipo.name).await()
        }
    }

    // Cambia el tema visual / estilo musical del perfil
    suspend fun guardarTemaVisual(tema: String) {
        withTimeout(5_000) {
            coleccion.document(uid()).update("temaVisual", tema).await()
        }
    }
}
