package com.example.bandamap.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bandamap.model.TipoPerfil
import com.example.bandamap.ui.theme.*
import com.example.bandamap.viewmodel.PerfilViewModel

@Composable
fun RoleSelectionScreen(
    viewModel: PerfilViewModel,
    onContinuar: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = InkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DEFINE TU ESCENA",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = BoneWhite,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Selecciona tu rol principal en Bandamap para calibrar tu radar.",
                style = MaterialTheme.typography.bodyMedium,
                color = AshGray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Tarjeta Rol: Oyente
            RoleCard(
                title = "OYENTE",
                description = "Descubre bandas, sigue perfiles y encuentra tocatas cercanas.",
                onClick = {
                    viewModel.activarPerfil(TipoPerfil.OYENTE)
                    viewModel.usarComo(TipoPerfil.OYENTE)
                    onContinuar()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta Rol: Banda
            RoleCard(
                title = "BANDA",
                description = "Perfil grupal, galería, redes sociales y postulación a convocatorias.",
                onClick = {
                    viewModel.activarPerfil(TipoPerfil.BANDA)
                    viewModel.usarComo(TipoPerfil.BANDA)
                    onContinuar()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta Rol: Productor
            RoleCard(
                title = "PRODUCTOR",
                description = "Crea eventos, gestiona geolocalización y publica convocatorias.",
                onClick = {
                    viewModel.activarPerfil(TipoPerfil.PRODUCTOR)
                    viewModel.usarComo(TipoPerfil.PRODUCTOR)
                    onContinuar()
                }
            )
        }
    }
}

@Composable
fun RoleCard(title: String, description: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, SteelBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AsphaltSurface,
            contentColor = BoneWhite
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BloodRed,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = AshGray
            )
        }
    }
}
