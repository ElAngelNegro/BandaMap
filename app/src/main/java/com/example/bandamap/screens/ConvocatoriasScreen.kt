package com.example.bandamap.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bandamap.components.BarraSuperior
import com.example.bandamap.components.ConvocatoriaCard
import com.example.bandamap.components.EncabezadoSeccion
import com.example.bandamap.components.EstadoVacio
import com.example.bandamap.model.TipoPerfil
import com.example.bandamap.components.FondoFijo
import com.example.bandamap.model.Banda
import com.example.bandamap.model.Convocatoria
import com.example.bandamap.viewmodel.ConvocatoriasViewModel

@Composable
fun ConvocatoriasScreen(
    onVolver: () -> Unit,
    onNuevaConvocatoria: () -> Unit,
    onEditarConvocatoria: (String) -> Unit,
    onMostrarMensaje: (String) -> Unit,
    viewModel: ConvocatoriasViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val misBandas by viewModel.misBandas.collectAsState()
    val convocatoriaSeleccionada by viewModel.convocatoriaSeleccionada.collectAsState()
    val perfilActivo by viewModel.perfilActivo.collectAsState()

    // Solo el perfil PRODUCTOR publica convocatorias
    val publicar: () -> Unit = {
        if (perfilActivo == TipoPerfil.PRODUCTOR) onNuevaConvocatoria()
        else onMostrarMensaje("Para publicar, activa el perfil Productor en la pestaña Perfil")
    }
    // Convocatoria que el usuario quiere borrar (abre el diálogo de confirmación)
    var porEliminar by remember { mutableStateOf<Convocatoria?>(null) }

    FondoFijo(imagen = com.example.bandamap.R.drawable.fondo_4) {
        Scaffold(
            topBar = { BarraSuperior("Convocatorias", onVolver, rolActivo = perfilActivo.etiqueta) },
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            floatingActionButton = {
                FloatingActionButton(onClick = publicar) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Nueva Convocatoria")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                EncabezadoSeccion(
                    badge = "Comunidad Activa",
                    titulo = "Convocatorias",
                    subtitulo = "Encuentra fechas, festivales y escenarios disponibles para tocar."
                )
                Spacer(modifier = Modifier.height(8.dp))

                when {
                    // 1) Cargando desde Firestore
                    uiState.cargando -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    // 2) Error (por ejemplo, sin conexión): botón para reintentar
                    uiState.error != null -> EstadoVacio(
                        icon = Icons.Default.Warning,
                        titulo = "Algo salió mal",
                        mensaje = uiState.error ?: "",
                        textoBoton = "Reintentar",
                        onAccionBoton = { viewModel.reintentar() }
                    )

                    // 3) Sin convocatorias todavía
                    uiState.convocatorias.isEmpty() -> EstadoVacio(
                        icon = Icons.Default.Info,
                        titulo = "Aún no hay convocatorias",
                        mensaje = "Sé el primero en publicar una con el botón +",
                        textoBoton = "Publicar convocatoria",
                        onAccionBoton = publicar
                    )

                    // 4) Lista de convocatorias
                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 340.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(uiState.convocatorias, key = { it.id }) { convocatoria ->
                            ConvocatoriaCard(
                                convocatoria = convocatoria,
                                onPostular = {
                                    // Solo el perfil BANDA postula
                                    if (perfilActivo == TipoPerfil.BANDA) viewModel.seleccionarConvocatoria(convocatoria)
                                    else onMostrarMensaje("Para postular, activa el perfil Banda en la pestaña Perfil")
                                },
                                esPropia = convocatoria.ownerUid == viewModel.uidActual,
                                onEditar = { onEditarConvocatoria(convocatoria.id) },
                                onEliminar = { porEliminar = convocatoria }
                            )
                        }
                    }
                }
            }
        }

        convocatoriaSeleccionada?.let { convocatoria ->
            DialogoPostular(
                convocatoria = convocatoria,
                misBandas = misBandas,
                onElegirBanda = { banda -> viewModel.postular(banda, onMostrarMensaje) },
                onCancelar = { viewModel.seleccionarConvocatoria(null) }
            )
        }

        // Confirmación antes de eliminar
        porEliminar?.let { convocatoria ->
            AlertDialog(
                onDismissRequest = { porEliminar = null },
                title = { Text("¿Eliminar convocatoria?") },
                text = { Text("Se eliminará \"${convocatoria.titulo}\". Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.eliminar(convocatoria, onMostrarMensaje)
                        porEliminar = null
                    }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
private fun DialogoPostular(
    convocatoria: Convocatoria,
    misBandas: List<Banda>,
    onElegirBanda: (Banda) -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("¿Con qué banda postulas?") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Postulando a: ${convocatoria.titulo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (misBandas.isEmpty()) {
                    Text("No tienes bandas registradas aún.")
                } else {
                    misBandas.forEach { banda ->
                        TextButton(
                            onClick = { onElegirBanda(banda) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("${banda.nombre} (${banda.genero})")
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
