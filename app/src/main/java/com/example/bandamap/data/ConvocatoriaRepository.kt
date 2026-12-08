package com.example.bandamap.data

import com.example.bandamap.model.Convocatoria
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

// REPOSITORY de convocatorias: es el único que habla con Cloud Firestore.
// Los ViewModels le piden los datos a él, nunca a Firestore directamente.
class ConvocatoriaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val coleccion = db.collection("convocatorias")

    // uid del usuario con sesión iniciada (null si no hay sesión)
    val uidActual: String? get() = auth.currentUser?.uid

    // LEER: Flow que avisa cada vez que cambia algo en la colección (en tiempo real)
    fun observarConvocatorias(): Flow<List<Convocatoria>> = callbackFlow {
        val registro = coleccion
            .orderBy("creadoEn", Query.Direction.DESCENDING)
            .addSnapshotListener { resultado, error ->
                if (error != null) {
                    close(error)              // el ViewModel recibe el error
                    return@addSnapshotListener
                }
                trySend(resultado?.toObjects(Convocatoria::class.java) ?: emptyList())
            }
        awaitClose { registro.remove() }      // deja de escuchar al salir de la pantalla
    }

    // LEER una sola (para el modo editar)
    suspend fun obtener(id: String): Convocatoria? =
        esperar(coleccion.document(id).get()).toObject(Convocatoria::class.java)

    // CREAR: se guarda con el uid del dueño y la hora de creación
    suspend fun crear(convocatoria: Convocatoria) {
        val uid = uidActual ?: throw IllegalStateException("No hay sesión iniciada")
        val nueva = convocatoria.copy(ownerUid = uid, creadoEn = System.currentTimeMillis())
        esperar(coleccion.add(nueva))
    }

    // MODIFICAR: reemplaza el documento con los datos nuevos
    suspend fun actualizar(convocatoria: Convocatoria) {
        esperar(coleccion.document(convocatoria.id).set(convocatoria))
    }

    // ELIMINAR
    suspend fun eliminar(id: String) {
        esperar(coleccion.document(id).delete())
    }

    // POSTULAR: transacción para revisar cupos y agregar la banda sin pisar a otro usuario.
    // Devuelve true si se pudo postular.
    suspend fun postular(convocatoriaId: String, bandaId: Int): Boolean {
        val tarea = db.runTransaction { transaccion ->
            val ref = coleccion.document(convocatoriaId)
            val actual = transaccion.get(ref).toObject(Convocatoria::class.java)
            if (actual == null || bandaId in actual.postulantes ||
                actual.postulantes.size >= actual.cupos
            ) {
                false
            } else {
                transaccion.update(ref, "postulantes", FieldValue.arrayUnion(bandaId))
                true
            }
        }
        return esperar(tarea)
    }

    // Espera la respuesta de Firestore, pero máximo 5 segundos.
    // Sin internet, Firestore se quedaría esperando la confirmación del servidor:
    // así el ViewModel puede avisar al usuario en vez de quedarse "cargando".
    private suspend fun <T> esperar(tarea: Task<T>): T =
        withTimeout(5_000) { tarea.await() }
}
