package com.example.bandamap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bandamap.data.PerfilRepository
import com.example.bandamap.model.PerfilUsuario
import com.example.bandamap.model.TipoPerfil
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val cargando: Boolean = true,
    val perfil: PerfilUsuario? = null,
    val error: String? = null,
    val mensaje: String? = null        // avisos para el Snackbar ("Perfil Banda activado", etc.)
)

class PerfilViewModel(
    private val repository: PerfilRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private var escucha: Job? = null

    init { escuchar() }

    private fun escuchar() {
        escucha?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        escucha = viewModelScope.launch {
            repository.observarPerfil()
                .catch {
                    _uiState.update {
                        it.copy(cargando = false, error = "No se pudo cargar tu perfil. Revisa tu conexión.")
                    }
                }
                .collect { perfil ->
                    _uiState.update { it.copy(cargando = false, perfil = perfil, error = null) }
                }
        }
    }

    fun reintentar() = escuchar()
    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    fun guardarNombre(nombre: String) {
        if (nombre.isBlank()) {
            _uiState.update { it.copy(mensaje = "El nombre no puede quedar vacío") }
            return
        }
        ejecutar("Nombre actualizado") { repository.guardarNombre(nombre.trim()) }
    }

    fun activarPerfil(tipo: TipoPerfil) =
        ejecutar("Perfil ${tipo.etiqueta} activado") { repository.activarPerfil(tipo) }

    fun usarComo(tipo: TipoPerfil) =
        ejecutar("Ahora usas BandaMap como ${tipo.etiqueta}") { repository.usarComo(tipo) }

    fun guardarTemaVisual(tema: String) =
        ejecutar("Estilo visual cambiado a $tema") { repository.guardarTemaVisual(tema) }

    // Ejecuta una acción en Firestore y deja un mensaje de éxito o de error
    private fun ejecutar(mensajeExito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            val mensaje = try {
                accion()
                mensajeExito
            } catch (e: TimeoutCancellationException) {
                "Sin conexión: el cambio se aplicará al volver internet"
            } catch (e: Exception) {
                "No se pudo guardar: ${e.message}"
            }
            _uiState.update { it.copy(mensaje = mensaje) }
        }
    }
}
