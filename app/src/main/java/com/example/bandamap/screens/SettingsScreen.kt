package com.example.bandamap.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bandamap.components.BarraSuperior
import com.example.bandamap.components.EstadoVacio
import com.example.bandamap.components.FondoFijo
import com.example.bandamap.model.TipoPerfil
import com.example.bandamap.viewmodel.PerfilViewModel
import com.example.bandamap.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: PerfilViewModel,
    currentEmail: String,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit,
    onMostrarMensaje: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val perfil = uiState.perfil

    // Nombre editable: se rellena cuando llega el perfil desde Firestore
    var username by remember(perfil?.nombre) { mutableStateOf(perfil?.nombre.orEmpty()) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    // Avisos del ViewModel ("Perfil Banda activado", errores...) en el Snackbar
    LaunchedEffect(uiState.mensaje) {
        uiState.mensaje?.let {
            onMostrarMensaje(it)
            viewModel.mensajeMostrado()
        }
    }

    FondoFijo(imagen = com.example.bandamap.R.drawable.fondo_2) {
        Scaffold(
            topBar = { BarraSuperior("Ajustes de Cuenta", onVolver) },
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ) { padding ->
            when {
                uiState.cargando && perfil == null -> Box(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                perfil == null -> EstadoVacio(
                    icon = Icons.Default.Warning,
                    titulo = "Algo salió mal",
                    mensaje = uiState.error ?: "No se pudo cargar tu perfil",
                    modifier = Modifier.padding(padding),
                    textoBoton = "Reintentar",
                    onAccionBoton = { viewModel.reintentar() }
                )

                else -> Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 1. Cabecera de Identidad
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = AsphaltSurface),
                        border = BorderStroke(1.dp, SteelBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(56.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = SteelBorder
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = BoneWhite)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "@${perfil.nombre}", style = MaterialTheme.typography.titleMedium, color = BoneWhite)
                                // Badge con el perfil en uso
                                InsigniaPerfil(texto = "USANDO COMO ${perfil.tipoActivo.etiqueta.uppercase()}")
                            }
                        }
                    }

                    // 2. Bloque: Datos de Identidad (se guarda en Firestore)
                    SettingsSection(title = "IDENTIDAD") {
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Nombre de usuario") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BoneWhite,
                                unfocusedTextColor = BoneWhite,
                                focusedBorderColor = BloodRed,
                                unfocusedBorderColor = SteelBorder,
                                focusedLabelColor = BoneWhite,
                                unfocusedLabelColor = AshGray
                            ),
                            shape = RoundedCornerShape(6.dp)
                        )
                        OutlinedButton(
                            onClick = { viewModel.guardarNombre(username) },
                            enabled = username.trim() != perfil.nombre,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SteelBorder)
                        ) {
                            Text("Guardar nombre", color = BoneWhite)
                        }
                    }

                    // 3. Bloque: Perfiles (cuenta + perfiles)
                    SettingsSection(title = "MIS PERFILES · USANDO COMO") {
                        Text(
                            text = "Activa los perfiles que necesites y elige con cuál usar BandaMap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AshGray
                        )
                        TipoPerfil.entries.forEach { tipo ->
                            FilaPerfil(
                                tipo = tipo,
                                activado = perfil.tiene(tipo),
                                enUso = perfil.tipoActivo == tipo,
                                onActivar = { viewModel.activarPerfil(tipo) },
                                onUsar = { viewModel.usarComo(tipo) }
                            )
                        }
                    }

                    // Bloque: Estilo Visual / Tema Musical
                    SettingsSection(title = "ESTILO VISUAL / TEMA MUSICAL") {
                        Text(
                            text = "Personaliza el color de acento de la app según tu género favorito.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AshGray
                        )
                        val temas = listOf(
                            "METAL" to "Metal / Punk (Rojo)",
                            "POP" to "Pop (Magenta)",
                            "ELECTRO" to "Electro (Cian)",
                            "RAP" to "Rap (Dorado)",
                            "REGGAETON" to "Reggaeton (Púrpura)"
                        )
                        temas.forEach { (codigo, etiqueta) ->
                            val seleccionado = perfil.temaVisual == codigo
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = etiqueta,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (seleccionado) BloodRed else BoneWhite,
                                    modifier = Modifier.weight(1f)
                                )
                                if (seleccionado) {
                                    InsigniaPerfil(texto = "ACTIVO")
                                } else {
                                    OutlinedButton(
                                        onClick = { viewModel.guardarTemaVisual(codigo) },
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(1.dp, SteelBorder)
                                    ) {
                                        Text("Elegir", color = BoneWhite)
                                    }
                                }
                            }
                        }
                    }

                    // Bloque: Token FCM (para la prueba desde la consola)
                    com.example.bandamap.components.SeccionTokenFcm()

                    // 4. Bloque: Cuenta
                    SettingsSection(title = "CUENTA") {
                        Text(text = "Correo: $currentEmail", style = MaterialTheme.typography.bodyMedium, color = AshGray)
                        Text(text = "Acceso: correo y contraseña (Firebase)", style = MaterialTheme.typography.bodySmall, color = BoneWhite)
                    }

                    // 5. Bloque: Preferencias
                    SettingsSection(title = "PREFERENCIAS") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Notificaciones de radar y avisos", style = MaterialTheme.typography.bodyMedium, color = BoneWhite)
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { notificationsEnabled = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = BoneWhite,
                                    checkedTrackColor = BloodRed,
                                    uncheckedThumbColor = AshGray,
                                    uncheckedTrackColor = SteelBorder
                                )
                            )
                        }
                    }

                    // 6. Sesión
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onCerrarSesion,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
                    ) {
                        Text("CERRAR SESIÓN", color = BoneWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Una fila por perfil: "Activar" si aún no lo tiene, "Usar" si lo tiene, "En uso" si es el actual
@Composable
private fun FilaPerfil(
    tipo: TipoPerfil,
    activado: Boolean,
    enUso: Boolean,
    onActivar: () -> Unit,
    onUsar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(tipo.etiqueta, style = MaterialTheme.typography.titleSmall, color = BoneWhite)
            Text(tipo.descripcion, style = MaterialTheme.typography.bodySmall, color = AshGray)
        }
        when {
            enUso -> InsigniaPerfil(texto = "EN USO")
            activado -> OutlinedButton(
                onClick = onUsar,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, SteelBorder)
            ) { Text("Usar", color = BoneWhite) }
            else -> Button(
                onClick = onActivar,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloodRed)
            ) { Text("Activar", color = BoneWhite) }
        }
    }
}

@Composable
private fun InsigniaPerfil(texto: String) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = InkBackground,
        border = BorderStroke(1.dp, BloodRed)
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
            color = BloodRed,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = AsphaltCard),
        border = BorderStroke(1.dp, SteelBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = AshGray,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
