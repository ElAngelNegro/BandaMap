package com.example.bandamap.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bandamap.data.BandaRepository
import com.example.bandamap.data.ConvocatoriaRepository
import com.example.bandamap.data.DeezerRepository
import com.example.bandamap.data.PerfilRepository
import com.example.bandamap.data.UbicacionRepository

// VIEWMODEL FACTORY: los ViewModels necesitan los Repository en su constructor,
// y Android no sabe crearlos solo. Esta clase le indica cómo construir cada uno.
class BandaMapViewModelFactory(
    private val repository: BandaRepository,
    private val convocatoriaRepository: ConvocatoriaRepository,
    private val ubicacionRepository: UbicacionRepository,
    private val deezerRepository: DeezerRepository,
    private val perfilRepository: PerfilRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BandasViewModel::class.java) ->
                BandasViewModel(repository, perfilRepository) as T
            modelClass.isAssignableFrom(DetalleViewModel::class.java) ->
                DetalleViewModel(repository) as T
            modelClass.isAssignableFrom(RegistrarViewModel::class.java) ->
                RegistrarViewModel(repository) as T
            modelClass.isAssignableFrom(ConvocatoriasViewModel::class.java) ->
                ConvocatoriasViewModel(repository, convocatoriaRepository, perfilRepository) as T
            modelClass.isAssignableFrom(NuevaConvocatoriaViewModel::class.java) ->
                NuevaConvocatoriaViewModel(convocatoriaRepository, ubicacionRepository) as T
            modelClass.isAssignableFrom(BuscarBandasViewModel::class.java) ->
                BuscarBandasViewModel(deezerRepository) as T
            modelClass.isAssignableFrom(PerfilViewModel::class.java) ->
                PerfilViewModel(perfilRepository) as T
            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}
