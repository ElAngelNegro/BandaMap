package com.example.bandamap.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.bandamap.network.ArtistaDeezer
import com.example.bandamap.viewmodel.BuscarBandasViewModel
import com.example.bandamap.viewmodel.EstadoBusqueda

// Pantalla completa para buscar bandas en la API de Deezer y agregarlas a la convocatoria
@Composable
fun BuscadorDeezerDialog(
    viewModel: BuscarBandasViewModel,
    idsAgregados: Set<Long>,                 // bandas que ya están en la convocatoria
    onAgregar: (ArtistaDeezer) -> Unit,
    onCerrar: () -> Unit
) {
    val texto by viewModel.texto.collectAsState()
    val estado by viewModel.estado.collectAsState()

    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                // Título y botón cerrar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Buscar bandas en Deezer",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onCerrar) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar buscador")
                    }
                }

                // Campo de búsqueda: busca con la lupa o con "Buscar" del teclado
                OutlinedTextField(
                    value = texto,
                    onValueChange = viewModel::onTextoChange,
                    label = { Text("Nombre de la banda") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.buscar() }),
                    trailingIcon = {
                        IconButton(onClick = { viewModel.buscar() }, enabled = texto.isNotBlank()) {
                            Icon(Icons.Default.Search, contentDescription = "Buscar")
                        }
                    }
                )

                Spacer(modifier = Modifier.padding(top = 12.dp))

                // Lo que se muestra depende del estado de la búsqueda
                Box(modifier = Modifier.fillMaxSize()) {
                    when (val e = estado) {
                        EstadoBusqueda.Inicial -> EstadoVacio(
                            icon = Icons.Default.Search,
                            titulo = "Busca una banda",
                            mensaje = "Escribe el nombre y presiona la lupa. Los datos vienen de la API de Deezer."
                        )

                        EstadoBusqueda.Cargando -> CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )

                        EstadoBusqueda.SinResultados -> EstadoVacio(
                            icon = Icons.Default.Search,
                            titulo = "Sin resultados",
                            mensaje = "No encontramos bandas con ese nombre en Deezer. Prueba con otro."
                        )

                        is EstadoBusqueda.Error -> EstadoVacio(
                            icon = Icons.Default.Warning,
                            titulo = "No se pudo buscar",
                            mensaje = e.mensaje,
                            textoBoton = "Reintentar",
                            onAccionBoton = { viewModel.reintentar() }
                        )

                        is EstadoBusqueda.Exito -> LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(e.bandas, key = { it.id ?: 0L }) { artista ->
                                FilaArtista(
                                    artista = artista,
                                    yaAgregada = artista.id in idsAgregados,
                                    onAgregar = { onAgregar(artista) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Una fila del resultado: foto, nombre, fans y botón agregar
@Composable
private fun FilaArtista(
    artista: ArtistaDeezer,
    yaAgregada: Boolean,
    onAgregar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = artista.foto,
                contentDescription = "Foto de ${artista.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(artista.name.orEmpty(), fontWeight = FontWeight.Bold)
                Text(
                    "${artista.fans ?: 0} fans · ${artista.albumes ?: 0} álbumes",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (yaAgregada) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = "Ya agregada",
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                TextButton(onClick = onAgregar) { Text("Agregar") }
            }
        }
    }
}
