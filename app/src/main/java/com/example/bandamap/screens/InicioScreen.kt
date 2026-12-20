package com.example.bandamap.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bandamap.components.ConvocatoriaCard
import com.example.bandamap.components.FondoFijo
import com.example.bandamap.model.Convocatoria
import com.example.bandamap.ui.theme.BandaMapTheme
import com.example.bandamap.ui.theme.BloodRed
import com.example.bandamap.ui.theme.BoneWhite
import com.example.bandamap.viewmodel.ConvocatoriasViewModel

@Composable
fun InicioScreen(
    viewModel: ConvocatoriasViewModel,
    onCerrarSesion: () -> Unit,
    onEditarConvocatoria: (String) -> Unit = {},
    onIrAConvocatorias: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val convocatoriasRecientes = uiState.convocatorias.take(3)
    val context = LocalContext.current
    // Convocatoria que el usuario quiere eliminar (muestra el diálogo de confirmación)
    var porEliminar by remember { mutableStateOf<Convocatoria?>(null) }

    // Confirmación antes de eliminar (igual que en la pestaña Convocatorias)
    porEliminar?.let { convocatoria ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar convocatoria?") },
            text = { Text("Se eliminará \"${convocatoria.titulo}\". Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(convocatoria) { mensaje ->
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                    porEliminar = null
                }) { Text("Eliminar", color = BloodRed) }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    FondoFijo(imagen = com.example.bandamap.R.drawable.fondo_6) {
        Scaffold(
            containerColor = Color.Transparent
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeroTitulo()

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Próximas tocatas y convocatorias",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (uiState.cargando) {
                    CircularProgressIndicator(color = BloodRed, modifier = Modifier.align(Alignment.CenterHorizontally))
                } else if (convocatoriasRecientes.isEmpty()) {
                    Text(
                        text = "Sin tocatas registradas aún en la escena.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                } else {
                    convocatoriasRecientes.forEach { convocatoria ->
                        ConvocatoriaCard(
                            convocatoria = convocatoria,
                            // Postular se hace en la pestaña Convocatorias (ahí se elige la banda)
                            onPostular = onIrAConvocatorias,
                            esPropia = convocatoria.ownerUid == viewModel.uidActual,
                            onEditar = { onEditarConvocatoria(convocatoria.id) },
                            onEliminar = { porEliminar = convocatoria }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, Color.Red),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Red.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Cerrar sesión",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroTitulo() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = BloodRed.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, BloodRed.copy(alpha = 0.7f))
        ) {
            Text(
                text = "MÚSICA EN VIVO · CHILE",
                color = BoneWhite,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            color = BoneWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 44.sp,
                            letterSpacing = 2.sp
                        )
                    ) {
                        append("BANDA")
                    }
                    withStyle(
                        style = SpanStyle(
                            color = BloodRed,
                            fontWeight = FontWeight.Black,
                            fontSize = 44.sp,
                            letterSpacing = 2.sp
                        )
                    ) {
                        append("MAP")
                    }
                }
            )
        }

        Text(
            text = "Descubre bandas locales y conecta con la música de todo Chile",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
            lineHeight = 20.sp
        )
    }
}
