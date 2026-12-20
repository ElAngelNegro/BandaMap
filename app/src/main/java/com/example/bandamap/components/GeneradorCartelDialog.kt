package com.example.bandamap.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.bandamap.model.Convocatoria
import com.example.bandamap.ui.theme.AsphaltCard
import com.example.bandamap.ui.theme.BloodRed
import com.example.bandamap.ui.theme.BoneWhite
import com.example.bandamap.ui.theme.InkBackground

@Composable
fun GeneradorCartelDialog(
    convocatoria: Convocatoria,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = InkBackground,
            border = BorderStroke(2.dp, BloodRed)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header con botón cerrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FLYER OFICIAL",
                        style = MaterialTheme.typography.labelLarge,
                        color = BloodRed,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onCerrar) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = BoneWhite)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cartel estilo Concierto (Flyer)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AsphaltCard),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color.DarkGray)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎸 BANDA MAP PRESENTA 🎸",
                            style = MaterialTheme.typography.labelMedium,
                            color = BoneWhite,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = convocatoria.titulo.uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = BloodRed,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${convocatoria.genero.uppercase()} · ${convocatoria.ciudad.uppercase()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = BoneWhite,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Fecha: ${convocatoria.fecha}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.LightGray
                        )

                        if (convocatoria.descripcion.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = convocatoria.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (convocatoria.bandasConfirmadas.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "— LINE UP / BANDAS CONFIRMADAS —",
                                style = MaterialTheme.typography.labelSmall,
                                color = BoneWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                convocatoria.bandasConfirmadas.forEach { banda ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        AsyncImage(
                                            model = banda.foto,
                                            contentDescription = banda.nombre,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = banda.nombre,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BoneWhite,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botón Compartir Cartel
                Button(
                    onClick = {
                        val textoFlyer = """
                            🎸 ¡FLYER OFICIAL - BANDA MAP! 🎸
                            Evento: ${convocatoria.titulo}
                            Género: ${convocatoria.genero}
                            Ciudad: ${convocatoria.ciudad}
                            Fecha: ${convocatoria.fecha}
                            
                            Bandas Confirmadas:
                            ${convocatoria.bandasConfirmadas.joinToString(", ") { it.nombre }}
                            
                            ¡No te lo pierdas! Organizado en BandaMap.
                        """.trimIndent()

                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, textoFlyer)
                        }
                        context.startActivity(Intent.createChooser(intent, "Compartir Flyer de Concierto"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = BoneWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Compartir Flyer del Evento", color = BoneWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
