package com.example.bandamap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bandamap.data.DeezerRepository
import com.example.bandamap.network.ArtistaDeezer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Los 5 estados posibles del buscador (lo que pide la rúbrica)
sealed class EstadoBusqueda {
    object Inicial : EstadoBusqueda()                                   // aún no se busca nada
    object Cargando : EstadoBusqueda()                                  // esperando a Deezer
    object SinResultados : EstadoBusqueda()                             // la búsqueda no encontró bandas
    data class Error(val mensaje: String) : EstadoBusqueda()            // sin internet, etc.
    data class Exito(val bandas: List<ArtistaDeezer>) : EstadoBusqueda()
}

class BuscarBandasViewModel(
    private val repository: DeezerRepository
) : ViewModel() {

    private val _texto = MutableStateFlow("")
    val texto: StateFlow<String> = _texto.asStateFlow()

    private val _estado = MutableStateFlow<EstadoBusqueda>(EstadoBusqueda.Inicial)
    val estado: StateFlow<EstadoBusqueda> = _estado.asStateFlow()

    private var ultimaConsulta = ""
    private var busqueda: Job? = null

    fun onTextoChange(valor: String) {
        _texto.value = valor
    }

    // Hace la consulta real a la API de Deezer
    fun buscar() {
        val consulta = _texto.value.trim()
        if (consulta.isBlank()) return
        ultimaConsulta = consulta
        busqueda?.cancel()                       // si había una búsqueda en curso, se cancela
        _estado.value = EstadoBusqueda.Cargando
        busqueda = viewModelScope.launch {
            repository.buscarBandas(consulta)
                .onSuccess { bandas ->
                    _estado.value = if (bandas.isEmpty()) EstadoBusqueda.SinResultados
                                    else EstadoBusqueda.Exito(bandas)
                }
                .onFailure { e ->
                    _estado.value = EstadoBusqueda.Error(e.message ?: "Error desconocido")
                }
        }
    }

    // Botón "Reintentar": repite la última búsqueda
    fun reintentar() {
        if (ultimaConsulta.isNotBlank()) {
            _texto.value = ultimaConsulta
            buscar()
        }
    }

    // Deja el buscador limpio para la próxima vez que se abra
    fun limpiar() {
        busqueda?.cancel()
        _texto.value = ""
        ultimaConsulta = ""
        _estado.value = EstadoBusqueda.Inicial
    }
}
