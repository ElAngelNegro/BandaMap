package com.example.bandamap.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bandamap.components.BarraSuperior
import com.example.bandamap.components.FondoFijo
import com.example.bandamap.ui.theme.*

@Composable
fun SettingsScreen(
    currentUsername: String,
    currentEmail: String,
    userRole: String, // "OYENTE", "BANDA" o "PRODUCTOR"
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var username by remember { mutableStateOf(currentUsername) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    FondoFijo(imagen = com.example.bandamap.R.drawable.fondo_2) {
        Scaffold(
            topBar = { BarraSuperior("Ajustes de Cuenta", onVolver) },
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ) { padding ->
            Column(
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
                            Text(text = "@$username", style = MaterialTheme.typography.titleMedium, color = BoneWhite)

                            // Badge de rol
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = InkBackground,
                                border = BorderStroke(1.dp, BloodRed)
                            ) {
                                Text(
                                    text = userRole,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BloodRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Bloque: Datos de Identidad
                SettingsSection(title = "IDENTIDAD") {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Nombre de usuario") },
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
                }

                // 3. Bloque: Seguridad y Acceso
                SettingsSection(title = "SEGURIDAD Y ACCESO") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Correo: $currentEmail", style = MaterialTheme.typography.bodyMedium, color = AshGray)
                        Text(text = "Estado: Vinculado con Google (Gmail)", style = MaterialTheme.typography.bodySmall, color = BoneWhite)

                        OutlinedButton(
                            onClick = { /* TODO: Crear contraseña local */ },
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, SteelBorder)
                        ) {
                            Text("Crear contraseña local", color = BoneWhite)
                        }
                    }
                }

                // 4. Bloque: Calidad de Servicio y Preferencias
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

                // 5. Zona de Peligro / Sesión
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
