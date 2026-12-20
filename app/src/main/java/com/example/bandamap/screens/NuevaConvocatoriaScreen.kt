package com.example.bandamap.screens

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.bandamap.components.BuscadorDeezerDialog
import com.example.bandamap.model.BandaConfirmada
import com.example.bandamap.viewmodel.BuscarBandasViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bandamap.components.BarraSuperior
import com.example.bandamap.components.EncabezadoSeccion
import com.example.bandamap.components.FondoFijo
import com.example.bandamap.viewmodel.NuevaConvocatoriaFormState
import com.example.bandamap.viewmodel.NuevaConvocatoriaViewModel
import java.util.Locale

@Composable
fun NuevaConvocatoriaScreen(
    onVolver: () -> Unit,
    convocatoriaId: String? = null,     // null = nueva; con id = editar
    onMostrarMensaje: (String) -> Unit,
    viewModel: NuevaConvocatoriaViewModel = viewModel(),
    buscarViewModel: BuscarBandasViewModel = viewModel()
) {
    val formState by viewModel.formState.collectAsState()
    // ¿Está abierto el buscador de bandas (API Deezer)?
    var mostrarBuscador by remember { mutableStateOf(false) }
    val esEdicion = convocatoriaId != null
    val context = LocalContext.current

    // Ventana del sistema que pide el permiso de ubicación
    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        // Basta con que acepte la precisa o la aproximada
        if (resultados.values.any { it }) viewModel.obtenerUbicacion()
        else viewModel.permisoRechazado()
    }

    // Modo editar: carga los datos de Firestore una sola vez
    LaunchedEffect(convocatoriaId) {
        if (convocatoriaId != null) viewModel.cargarConvocatoria(convocatoriaId)
    }

    // Cuando Firestore confirma el guardado, avisamos y volvemos atrás
    LaunchedEffect(formState.guardado) {
        if (formState.guardado) {
            onMostrarMensaje(
                formState.error ?: if (esEdicion) "¡Convocatoria actualizada!" else "¡Convocatoria publicada!"
            )
            onVolver()
        }
    }

    // Errores (campos inválidos o fallo de Firestore) se muestran en el Snackbar
    LaunchedEffect(formState.error) {
        val error = formState.error
        if (error != null && !formState.guardado) {
            onMostrarMensaje(error)
            viewModel.limpiarError()
        }
    }

    FondoFijo(imagen = com.example.bandamap.R.drawable.fondo_7) {
        // Buscador de Deezer a pantalla completa
    if (mostrarBuscador) {
        BuscadorDeezerDialog(
            viewModel = buscarViewModel,
            idsAgregados = formState.bandasConfirmadas.map { it.deezerId }.toSet(),
            onAgregar = { artista ->
                viewModel.agregarBanda(artista)
                onMostrarMensaje("${artista.name} agregada al cartel")
            },
            onCerrar = {
                mostrarBuscador = false
                buscarViewModel.limpiar()
            }
        )
    }

    Scaffold(
            topBar = { BarraSuperior(if (esEdicion) "Editar convocatoria" else "Nueva convocatoria", onVolver) },
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EncabezadoSeccion(
                    badge = "Publicar Aviso",
                    titulo = if (esEdicion) "Editar Convocatoria" else "Nueva Convocatoria",
                    subtitulo = "Arma tu tocata y encuentra bandas o músicos colaboradores. Los campos con * son obligatorios."
                )

                Spacer(modifier = Modifier.height(4.dp))

                CampoFormularioIcono(
                    etiqueta = "Título * (ej: Se buscan 2 bandas de metal)",
                    valor = formState.titulo,
                    onCambio = viewModel::onTituloChange,
                    icono = Icons.Default.Star,
                    mensajeError = if (formState.tituloError) "Este campo es obligatorio" else null
                )

                CampoFormularioIcono(
                    etiqueta = "Género buscado *",
                    valor = formState.genero,
                    onCambio = viewModel::onGeneroChange,
                    icono = Icons.Default.Info,
                    mensajeError = if (formState.generoError) "Este campo es obligatorio" else null
                )

                CampoFormularioIcono(
                    etiqueta = "Fecha * (ej: 15 nov 2026)",
                    valor = formState.fecha,
                    onCambio = viewModel::onFechaChange,
                    icono = Icons.Default.DateRange,
                    mensajeError = if (formState.fechaError) "Este campo es obligatorio" else null
                )

                CampoFormularioIcono(
                    etiqueta = "Ciudad *",
                    valor = formState.ciudad,
                    onCambio = viewModel::onCiudadChange,
                    icono = Icons.Default.LocationOn,
                    mensajeError = if (formState.ciudadError) "Este campo es obligatorio" else null
                )

                CampoFormularioIcono(
                    etiqueta = "Cupos *",
                    valor = formState.cupos,
                    onCambio = viewModel::onCuposChange,
                    icono = Icons.Default.Person,
                    mensajeError = if (formState.cuposError) "Ingresa un número mayor a 0" else null,
                    teclado = KeyboardType.Number
                )

                CampoFormularioIcono(
                    etiqueta = "Descripción",
                    valor = formState.descripcion,
                    onCambio = viewModel::onDescripcionChange,
                    icono = Icons.Default.Info,
                    mensajeError = null,
                    unaLinea = false
                )

                // Bandas confirmadas, buscadas con la API de Deezer (opcional)
                SeccionBandasConfirmadas(
                    bandas = formState.bandasConfirmadas,
                    onAgregar = { mostrarBuscador = true },
                    onQuitar = viewModel::quitarBanda
                )

                // Ubicación del local con el GPS (opcional)
                SeccionUbicacion(
                    estado = formState,
                    onDireccionChange = viewModel::onDireccionChange,
                    onUsarUbicacion = {
                        if (viewModel.tienePermisoUbicacion()) {
                            viewModel.obtenerUbicacion()
                        } else {
                            lanzadorPermiso.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    onQuitar = viewModel::quitarUbicacion,
                    onActivarUbicacion = {
                        // Abre los ajustes de ubicación del teléfono
                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.guardarConvocatoria() },
                    enabled = !formState.guardando,   // evita guardar dos veces
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = when {
                            formState.guardando -> "Guardando..."
                            esEdicion -> "Guardar cambios"
                            else -> "Publicar Convocatoria"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun CampoFormularioIcono(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    icono: ImageVector,
    mensajeError: String?,
    unaLinea: Boolean = true,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(imageVector = icono, contentDescription = null) },
        isError = mensajeError != null,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedTextColor = androidx.compose.ui.graphics.Color.White,
            unfocusedTextColor = androidx.compose.ui.graphics.Color.White,
            focusedLabelColor = androidx.compose.ui.graphics.Color.White,
            unfocusedLabelColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f),
            focusedLeadingIconColor = androidx.compose.ui.graphics.Color.White,
            unfocusedLeadingIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
        ),
        supportingText = { 
            AnimatedVisibility(
                visible = mensajeError != null,
                enter = fadeIn() + expandVertically()
            ) {
                if (mensajeError != null) {
                    Text(mensajeError, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        singleLine = unaLinea,
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            capitalization = if (teclado == KeyboardType.Text) KeyboardCapitalization.Sentences else KeyboardCapitalization.None,
            imeAction = if (unaLinea) ImeAction.Next else ImeAction.Default
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// Tarjeta de ubicación del recinto: dirección escrita (a distancia) o GPS (en el local)
@Composable
private fun SeccionUbicacion(
    estado: NuevaConvocatoriaFormState,
    onDireccionChange: (String) -> Unit,
    onUsarUbicacion: () -> Unit,
    onQuitar: () -> Unit,
    onActivarUbicacion: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Ubicación del recinto (opcional)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Escribe la dirección del recinto o, si estás en el lugar, usa el GPS. " +
                    "Así las bandas podrán abrir \"Cómo llegar\" en Google Maps.",
                style = MaterialTheme.typography.bodySmall
            )

            // Opción 1: dirección escrita (para acuerdos a distancia)
            OutlinedTextField(
                value = estado.direccion,
                onValueChange = onDireccionChange,
                label = { Text("Dirección del recinto") },
                placeholder = { Text("Ej: Av. Brasil 2950, Valparaíso") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Opción 2: GPS (si el productor está en el local)
            Text(
                "— o si estás en el lugar —",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            if (estado.tieneUbicacion) {
                // Coordenadas obtenidas del GPS
                Text(
                    text = String.format(
                        Locale.US, "Latitud: %.5f\nLongitud: %.5f",
                        estado.latitud, estado.longitud
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onUsarUbicacion,
                    enabled = !estado.obteniendoUbicacion
                ) {
                    if (estado.obteniendoUbicacion) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Obteniendo...")
                    } else {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (estado.tieneUbicacion) "Actualizar ubicación" else "Usar mi ubicación actual")
                    }
                }
                if (estado.tieneUbicacion) {
                    TextButton(onClick = onQuitar) { Text("Quitar") }
                }
            }

            // Avisos: permiso rechazado, GPS apagado o error
            estado.mensajeUbicacion?.let { mensaje ->
                Text(mensaje, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (estado.ubicacionDesactivada) {
                TextButton(onClick = onActivarUbicacion) { Text("Activar ubicación") }
            }
        }
    }
}

// Tarjeta con las bandas confirmadas (vienen de la API de Deezer)
@Composable
private fun SeccionBandasConfirmadas(
    bandas: List<BandaConfirmada>,
    onAgregar: () -> Unit,
    onQuitar: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Bandas confirmadas (opcional)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Busca en Deezer las bandas que ya están en el cartel.",
                style = MaterialTheme.typography.bodySmall
            )

            bandas.forEach { banda ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = banda.foto,
                        contentDescription = "Foto de ${banda.nombre}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(banda.nombre, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onQuitar(banda.deezerId) }) {
                        Icon(Icons.Default.Close, contentDescription = "Quitar ${banda.nombre}")
                    }
                }
            }

            OutlinedButton(onClick = onAgregar) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Agregar banda (Deezer)")
            }
        }
    }
}
