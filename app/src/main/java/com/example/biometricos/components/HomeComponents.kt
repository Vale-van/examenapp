package com.example.biometricos.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biometricos.dominios.EntradaBitacora
import com.example.biometricos.ui.theme.AcentoAmarillo
import com.example.biometricos.ui.theme.FondoCard
import com.example.biometricos.ui.theme.FondoSurface
import com.example.biometricos.ui.theme.NaranjaFuego
import com.example.biometricos.ui.theme.NaranjaOscuro
import com.example.biometricos.ui.theme.TextoSecundario

@Composable
fun ResumenCard(
    totalKm: Double,
    totalMin: Int,
    sesiones: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(NaranjaFuego, NaranjaOscuro)
                )
            )
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = "Tu resumen total",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(valor = String.format("%.1f", totalKm), etiqueta = "Kilómetros")
                VerticalDivider()
                StatItem(valor = "$totalMin", etiqueta = "Minutos")
                VerticalDivider()
                StatItem(valor = "$sesiones", etiqueta = "Sesiones")
            }
        }
    }
}

@Composable
private fun StatItem(valor: String, etiqueta: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = AcentoAmarillo
        )
        Text(
            text = etiqueta,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .height(40.dp)
            .width(1.dp)
            .background(Color.White.copy(alpha = 0.3f))
    )
}

@Composable
fun LogEntryCard(
    entrada: EntradaBitacora,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FondoCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícono izquierdo
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NaranjaFuego.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsRun,
                    contentDescription = null,
                    tint = NaranjaFuego,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            // Contenido
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entrada.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
                if (entrada.resumen.isNotEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = entrada.resumen,
                        fontSize = 12.sp,
                        color = TextoSecundario,
                        maxLines = 2
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            // Fecha
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = entrada.fecha,
                    fontSize = 11.sp,
                    color = NaranjaFuego,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Mantener compatibilidad con WelcomeCard que usa BitacoraListActivity
@Composable
fun WelcomeCard(
    nombreUsuario: String,
    modifier: Modifier = Modifier,
    activityGraphContent: @Composable () -> Unit = {}
) {
    ResumenCard(
        totalKm = 0.0,
        totalMin = 0,
        sesiones = 0,
        modifier = modifier
    )
}
