package com.example.bandamap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bandamap.data.ConvocatoriaRepository
import com.example.bandamap.data.ResultadoUbicacion
import com.example.bandamap.data.UbicacionRepository
import com.example.bandamap.model.BandaConfirmada
import com.example.bandamap.model.Convocatoria
import com.example.bandamap.network.ArtistaDeezer
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado inmutable para el formulario de Nueva / Editar Convocatoria
data class NuevaConvocatoriaFormState(
    val titulo: String = "",
    val genero: String = "",
    val fecha: String = "",
    val ciudad: String = "",
    val cupos: String = "",
    val descripcion: String = "",
    val intentoGuardar: Boolean = false,
    val guardando: Boolean = false,     // muestra "Guardando..." y bloquea el botón
    val guardado: Boolean = false,      // cuando es true, la pantalla vuelve atrás
    val error: String? = null,          // mensaje si Firestore falló
    // --- Ubicación del recinto: dirección escrita o GPS ---
    val direccion: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val obteniendoUbicacion: Boolean = false,   // muestra la ruedita mientras el GPS responde
    val mensajeUbicacion: String? = null,       // aviso: permiso rechazado, GPS apagado, etc.
    val ubicacionDesactivada: Boolean = false,  // muestra el botón "Activar ubicación"
    // --- API Deezer (Hito 3) ---
    val bandasConfirmadas: List<BandaConfirmada> = emptyList()
) {
    val tieneUbicacion get() = latitud != null && longitud != null

    val cuposNumero get() = cupos.toIntOrNull()

    val tituloError get() = intentoGuardar && titulo.isBlank()
    val generoError get() = intentoGuardar && genero.isBlank()
    val fechaError get() = intentoGuardar && fecha.isBlank()
    val ciudadError get() = intentoGuardar && ciudad.isBlank()
    val cuposError get() = intentoGuardar && (cupos.isBlank() || cuposNumero == null || cuposNumero!! < 1)

    val esValido get() = titulo.isNotBlank() && genero.isNotBlank() &&
                         fecha.isNotBlank() && ciudad.isNotBlank() &&
                         cuposNumero != null && cuposNumero!! > 0
}

class NuevaConvocatoriaViewModel(
    private val repository: ConvocatoriaRepository,
    private val ubicacionRepository: UbicacionRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(NuevaConvocatoriaFormState())
    val formState: StateFlow<NuevaConvocatoriaFormState> = _formState.asStateFlow()

    // Si estamos editando, aquí queda la convocatoria original (con su id, dueño, postulantes...)
    private var original: Convocatoria? = null
    val esEdicion: Boolean get() = original != null

    fun onTituloChange(valor: String) = _formState.update { it.copy(titulo = valor) }
    fun onGeneroChange(valor: String) = _formState.update { it.copy(genero = valor) }
    fun onFechaChange(valor: String) = _formState.update { it.copy(fecha = valor) }
    fun onCiudadChange(valor: String) = _formState.update { it.copy(ciudad = valor) }
    fun onCuposChange(valor: String) = _formState.update { it.copy(cupos = valor) }
    fun onDescripcionChange(valor: String) = _formState.update { it.copy(descripcion = valor) }
    fun onDireccionChange(valor: String) = _formState.update { it.copy(direccion = valor) }
    fun limpiarError() = _formState.update { it.copy(error = null) }

    // Modo editar: trae la convocatoria desde Firestore y rellena el formulario
    fun cargarConvocatoria(id: String) {
        if (original != null) return   // ya se cargó
        viewModelScope.launch {
            try {
                val c = repository.obtener(id) ?: return@launch
                original = c
                _formState.update {
                    it.copy(
                        titulo = c.titulo, genero = c.genero, fecha = c.fecha,
                        ciudad = c.ciudad, cupos = c.cupos.toString(), descripcion = c.descripcion,
                        direccion = c.direccion,
                        latitud = c.latitud, longitud = c.longitud,
                        bandasConfirmadas = c.bandasConfirmadas
                    )
                }
            } catch (e: Exception) {
                _formState.update { it.copy(error = "No se pudo cargar la convocatoria") }
            }
        }
    }

    // GUARDAR: crea una nueva o modifica la existente
    fun guardarConvocatoria() {
        _formState.update { it.copy(intentoGuardar = true) }
        val estado = _formState.value
        if (!estado.esValido) {
            _formState.update { it.copy(error = "Por favor, revisa los campos") }
            return
        }

        _formState.update { it.copy(guardando = true, error = null) }
        viewModelScope.launch {
            try {
                val base = original ?: Convocatoria()
                val datos = base.copy(
                    titulo = estado.titulo.trim(),
                    genero = estado.genero.trim(),
                    fecha = estado.fecha.trim(),
                    ciudad = estado.ciudad.trim(),
                    cupos = estado.cuposNumero ?: 1,
                    descripcion = estado.descripcion.trim(),
                    direccion = estado.direccion.trim(),   // dirección escrita (o vacía)
                    latitud = estado.latitud,       // coordenadas del GPS (o null si no se usó)
                    longitud = estado.longitud,
                    bandasConfirmadas = estado.bandasConfirmadas   // bandas elegidas con la API
                )
                if (original == null) repository.crear(datos) else repository.actualizar(datos)
                _formState.update { it.copy(guardando = false, guardado = true) }
            } catch (e: TimeoutCancellationException) {
                // Sin internet Firestore guarda el cambio en el teléfono y lo sube solo al reconectar
                _formState.update {
                    it.copy(guardando = false, guardado = true,
                        error = "Sin conexión: se guardó en el teléfono y se subirá al volver internet")
                }
            } catch (e: Exception) {
                _formState.update { it.copy(guardando = false, error = "Error al guardar: ${e.message}") }
            }
        }
    }

    // ---------------- GPS ----------------

    fun tienePermisoUbicacion(): Boolean = ubicacionRepository.tienePermiso()

    // Pide la ubicación actual y la guarda en el formulario
    fun obtenerUbicacion() {
        _formState.update {
            it.copy(obteniendoUbicacion = true, mensajeUbicacion = null, ubicacionDesactivada = false)
        }
        viewModelScope.launch {
            when (val resultado = ubicacionRepository.obtenerUbicacionActual()) {
                is ResultadoUbicacion.Exito -> _formState.update {
                    it.copy(
                        obteniendoUbicacion = false,
                        latitud = resultado.latitud,
                        longitud = resultado.longitud,
                        mensajeUbicacion = null
                    )
                }
                ResultadoUbicacion.SinPermiso -> permisoRechazado()
                ResultadoUbicacion.UbicacionDesactivada -> _formState.update {
                    it.copy(
                        obteniendoUbicacion = false,
                        ubicacionDesactivada = true,
                        mensajeUbicacion = "La ubicación del teléfono está desactivada. Actívala para continuar."
                    )
                }
                is ResultadoUbicacion.Error -> _formState.update {
                    it.copy(obteniendoUbicacion = false, mensajeUbicacion = resultado.mensaje)
                }
            }
        }
    }

    // El usuario dijo "No permitir": avisamos, pero puede publicar igual sin ubicación
    fun permisoRechazado() = _formState.update {
        it.copy(
            obteniendoUbicacion = false,
            mensajeUbicacion = "Permiso de ubicación rechazado. Puedes publicar sin ubicación o permitirlo en Ajustes."
        )
    }

    fun quitarUbicacion() = _formState.update {
        it.copy(latitud = null, longitud = null, mensajeUbicacion = null, ubicacionDesactivada = false)
    }

    // ---------------- API Deezer: bandas confirmadas ----------------

    // Agrega la banda elegida en el buscador (si no estaba ya en la lista)
    fun agregarBanda(artista: ArtistaDeezer) {
        val id = artista.id ?: return
        _formState.update { estado ->
            if (estado.bandasConfirmadas.any { it.deezerId == id }) estado
            else estado.copy(
                bandasConfirmadas = estado.bandasConfirmadas + BandaConfirmada(
                    deezerId = id,
                    nombre = artista.name.orEmpty(),
                    foto = artista.foto.orEmpty(),
                    fans = artista.fans ?: 0,
                    link = artista.link.orEmpty()
                )
            )
        }
    }

    fun quitarBanda(deezerId: Long) = _formState.update { estado ->
        estado.copy(bandasConfirmadas = estado.bandasConfirmadas.filterNot { it.deezerId == deezerId })
    }
}
