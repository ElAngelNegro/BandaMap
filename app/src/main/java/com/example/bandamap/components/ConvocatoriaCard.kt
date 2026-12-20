package com.example.bandamap.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bandamap.model.Convocatoria

@Composable
fun ConvocatoriaCard(
    convocatoria: Convocatoria,
    onPostular: () -> Unit,
    modifier: Modifier = Modifier,
    esPropia: Boolean = false,          // true si la creó el usuario actual
    onEditar: () -> Unit = {},
    onEliminar: () -> Unit = {}
) {
    val context = LocalContext.current
    var mostrarCartel by remember { mutableStateOf(false) }

    if (mostrarCartel) {
        GeneradorCartelDialog(convocatoria = convocatoria, onCerrar = { mostrarCartel = false })
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Convocatoria ${convocatoria.titulo}, género ${convocatoria.genero}, ciudad ${convocatoria.ciudad}, fecha ${convocatoria.fecha}"
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = convocatoria.titulo,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { mostrarCartel = true }) {
                    Icon(Icons.Default.Star, contentDescription = "Ver Flyer del Evento", tint = MaterialTheme.colorScheme.primary)
                }
                // Editar y eliminar: solo el dueño de la convocatoria los ve
                if (esPropia) {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar convocatoria")
                    }
                    IconButton(onClick = onEliminar) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar convocatoria",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${convocatoria.genero} · ${convocatoria.ciudad}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Fecha: ${convocatoria.fecha}",
                style = MaterialTheme.typography.bodyMedium
            )
            
            // La descripción es opcional: solo se muestra si tiene texto
            if (convocatoria.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = convocatoria.descripcion,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            // Bandas confirmadas (datos de la API de Deezer)
            if (convocatoria.bandasConfirmadas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Confirmadas: " + convocatoria.bandasConfirmadas.joinToString(", ") { it.nombre },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            // "Cómo llegar": usa las coordenadas del GPS si existen; si no, la dirección escrita.
            // Abre Google Maps con un enlace (no necesita API de pago).
            val tieneGps = convocatoria.latitud != null && convocatoria.longitud != null
            val tieneDireccion = convocatoria.direccion.isNotBlank()
            if (tieneDireccion) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📍 ${convocatoria.direccion}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (tieneGps || tieneDireccion) {
                val uriHandler = LocalUriHandler.current
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    val destino = if (tieneGps) {
                        "${convocatoria.latitud},${convocatoria.longitud}"
                    } else {
                        android.net.Uri.encode(convocatoria.direccion)
                    }
                    val url = "https://www.google.com/maps/search/?api=1&query=$destino"
                    try {
                        uriHandler.openUri(url)
                    } catch (e: Exception) {
                        // Sin navegador ni Maps instalado: no hacemos nada (evita que la app se cierre)
                    }
                }) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Ubicación en mapa")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cómo llegar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Cálculo de cupos disponibles
                val cuposDisponibles = convocatoria.cupos - convocatoria.postulantes.size
                
                Text(
                    text = when (cuposDisponibles) {
                        0 -> "Cupos llenos"
                        1 -> "1 cupo disponible"
                        else -> "$cuposDisponibles cupos disponibles"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (cuposDisponibles > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "¡Aviso de Convocatoria en BandaMap! 📢\n${convocatoria.titulo}\nFecha: ${convocatoria.fecha}\nCiudad: ${convocatoria.ciudad}\nGénero: ${convocatoria.genero}\nDescripción: ${convocatoria.descripcion}"
                        )
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Compartir convocatoria")
                    context.startActivity(shareIntent)
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir convocatoria")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onPostular,
                    enabled = cuposDisponibles > 0
                ) {
                    Text("Postular")
                }
            }
        }
    }
}