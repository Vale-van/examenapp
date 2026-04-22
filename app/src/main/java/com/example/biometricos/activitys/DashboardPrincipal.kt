package com.example.biometricos.activitys

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biometricos.ui.theme.AcentoAmarillo
import com.example.biometricos.ui.theme.FondoCard
import com.example.biometricos.ui.theme.FondoOscuro
import com.example.biometricos.ui.theme.NaranjaFuego
import com.example.biometricos.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

// Clase renombrada para diferenciar el código
data class SeccionNavegacion(
    val titulo: String,
    val icono: ImageVector,
    val id: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardPrincipal() {
    val estadoDrawer = rememberDrawerState(initialValue = DrawerValue.Closed)
    val hilosEjecucion = rememberCoroutineScope()

    // Variables con nombres nuevos
    var indiceSeccion by remember { mutableStateOf(0) }
    var triggerActualizacion by remember { mutableStateOf(0) }

    val opcionesMenu = listOf(
        SeccionNavegacion("Mis Entrenamientos", Icons.Default.List, 0),
        SeccionNavegacion("Registrar Sesión", Icons.Default.Mic, 1),
        SeccionNavegacion("Estadísticas", Icons.Default.BarChart, 2),
    )

    val encabezadoBarra = opcionesMenu.find { it.id == indiceSeccion }?.titulo ?: "AtletaTrack"

    ModalNavigationDrawer(
        drawerState = estadoDrawer,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = FondoCard,
                modifier = Modifier.width(280.dp)
            ) {
                // Header del Menú Lateral
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NaranjaFuego)
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = AcentoAmarillo,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "ATLETA TRACK",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = Color.White,
                                letterSpacing = 2.sp
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Análisis de rendimiento",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Generación de ítems del menú
                opcionesMenu.forEach { opcion ->
                    val esSeleccionado = indiceSeccion == opcion.id
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = opcion.icono,
                                contentDescription = null,
                                tint = if (esSeleccionado) NaranjaFuego else TextoSecundario
                            )
                        },
                        label = {
                            Text(
                                text = opcion.titulo,
                                fontWeight = if (esSeleccionado) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (esSeleccionado) NaranjaFuego else TextoSecundario
                            )
                        },
                        selected = esSeleccionado,
                        onClick = {
                            indiceSeccion = opcion.id
                            hilosEjecucion.launch { estadoDrawer.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = NaranjaFuego.copy(alpha = 0.15f),
                            unselectedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    text = "App v1.0 · AtletaTrack System",
                    fontSize = 11.sp,
                    color = TextoSecundario.copy(alpha = 0.4f),
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = encabezadoBarra,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { hilosEjecucion.launch { estadoDrawer.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = null,
                                tint = NaranjaFuego
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = FondoCard,
                        titleContentColor = Color.White
                    )
                )
            },
            containerColor = FondoOscuro
        ) { recubrimiento ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(recubrimiento)
            ) {
                // AQUÍ ESTÁN LOS CAMBIOS CLAVE DE LOS NOMBRES NUEVOS
                when (indiceSeccion) {
                    0 -> RegistrosSemanalesView(recargar = triggerActualizacion)
                    1 -> ComandosVozCapture(onRegistroFinalizado = {
                        triggerActualizacion++
                        indiceSeccion = 0
                    })
                    2 -> AnalyticsStatsScreen()
                }
            }
        }
    }
}