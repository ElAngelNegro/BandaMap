package com.example.bandamap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bandamap.data.BandaRepository
import com.example.bandamap.data.ConvocatoriaRepository
import com.example.bandamap.data.PerfilRepository
import com.example.bandamap.model.TipoPerfil
import kotlinx.coroutines.flow.map
import com.example.bandamap.model.Banda
import com.example.bandamap.model.Convocatoria
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado de la pantalla de convocatorias
data class ConvocatoriasUiState(
    val cargando: Boolean = true,
    val convocatorias: List<Convocatoria> = emptyList(),
    val error: String? = null
)

class ConvocatoriasViewModel(
    bandaRepository: BandaRepository,
    private val convocatoriaRepository: ConvocatoriaRepository,
    perfilRepository: PerfilRepository
) : ViewModel() {

    // Perfil en uso ("Usando como"): decide quién puede publicar y quién puede postular
    val perfilActivo: StateFlow<TipoPerfil> = perfilRepository.observarPerfil()
        .map { it.tipoActivo }
        .catch { emit(TipoPerfil.OYENTE) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TipoPerfil.OYENTE)

    private val _uiState = MutableStateFlow(ConvocatoriasUiState())
    val uiState: StateFlow<ConvocatoriasUiState> = _uiState.asStateFlow()

    // La convocatoria que se seleccionó para postular (abre el diálogo)
    private val _convocatoriaSeleccionada = MutableStateFlow<Convocatoria?>(null)
    val convocatoriaSeleccionada: StateFlow<Convocatoria?> = _convocatoriaSeleccionada.asStateFlow()

    // Bandas guardadas en Room (para elegir con cuál postular)
    val misBandas: StateFlow<List<Banda>> = bandaRepository.bandas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // uid del usuario actual: sirve para saber qué convocatorias son suyas
    val uidActual: String? get() = convocatoriaRepository.uidActual

    private var escucha: Job? = null

    init {
        escuchar()
    }

    // Empieza a escuchar Firestore. Si falla, guarda el error para mostrar "Reintentar".
    private fun escuchar() {
        escucha?.cancel()
        _uiState.update { it.copy(cargando = true, error = null) }
        escucha = viewModelScope.launch {
            convocatoriaRepository.observarConvocatorias()
                .catch { e ->
                    val mensaje = if (e is FirebaseFirestoreException &&
                        e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
                    ) {
                        "Sin permiso para leer las convocatorias (revisa las reglas de Firestore)."
                    } else {
                        "No se pudieron cargar las convocatorias. Revisa tu conexión."
                    }
                    _uiState.update { it.copy(cargando = false, error = mensaje) }
                }
                .collect { lista ->
                    _uiState.update { it.copy(cargando = false, convocatorias = lista, error = null) }
                }
        }
    }

    fun reintentar() = escuchar()

    fun seleccionarConvocatoria(convocatoria: Convocatoria?) {
        _convocatoriaSeleccionada.value = convocatoria
    }

    // POSTULAR: el resultado llega como mensaje para mostrar en el Snackbar
    fun postular(banda: Banda, onResultado: (String) -> Unit) {
        val convocatoria = _convocatoriaSeleccionada.value ?: return
        _convocatoriaSeleccionada.value = null   // cerramos el diálogo
        viewModelScope.launch {
            val mensaje = try {
                if (convocatoriaRepository.postular(convocatoria.id, banda.id)) {
                    "${banda.nombre} postuló con éxito"
                } else {
                    "${banda.nombre} ya había postulado o no hay cupos"
                }
            } catch (e: TimeoutCancellationException) {
                "Sin conexión: no se pudo postular. Intenta de nuevo."
            } catch (e: Exception) {
                "Error al postular: ${e.message}"
            }
            onResultado(mensaje)
        }
    }

    // ELIMINAR (solo aparece el botón si la convocatoria es del usuario)
    fun eliminar(convocatoria: Convocatoria, onResultado: (String) -> Unit) {
        viewModelScope.launch {
            val mensaje = try {
                convocatoriaRepository.eliminar(convocatoria.id)
                "Convocatoria eliminada"
            } catch (e: TimeoutCancellationException) {
                "Sin conexión: se eliminará al volver internet"
            } catch (e: Exception) {
                "Error al eliminar: ${e.message}"
            }
            onResultado(mensaje)
        }
    }
}
