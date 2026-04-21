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

data class DrawerItem(
    val label: String,
    val icon: ImageVector,
    val index: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeActivity() {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var pantallaActual by remember { mutableStateOf(0) }
    var recargarBitacora by remember { mutableStateOf(0) }

    val items = listOf(
        DrawerItem("Mis Entrenamientos", Icons.Default.List, 0),
        DrawerItem("Registrar Sesión", Icons.Default.Mic, 1),
        DrawerItem("Estadísticas", Icons.Default.BarChart, 2),
    )

    val tituloActual = items.find { it.index == pantallaActual }?.label ?: "AtletaTrack"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = FondoCard,
                modifier = Modifier.width(280.dp)
            ) {
                // Header del drawer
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
                            text = "Tu rendimiento, tu historia",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Items del menú
                items.forEach { item ->
                    val seleccionado = pantallaActual == item.index
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = if (seleccionado) NaranjaFuego else TextoSecundario
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
                                color = if (seleccionado) NaranjaFuego else TextoSecundario
                            )
                        },
                        selected = seleccionado,
                        onClick = {
                            pantallaActual = item.index
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = NaranjaFuego.copy(alpha = 0.12f),
                            unselectedContainerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.weight(1f))

                // Versión en el fondo del drawer
                Text(
                    text = "v1.0 · Examen Parcial 2",
                    fontSize = 11.sp,
                    color = TextoSecundario.copy(alpha = 0.5f),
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
                            text = tituloActual,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú",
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
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (pantallaActual) {
                    0 -> BitacoraListActivity(recargar = recargarBitacora)
                    1 -> VoiceEntryActivity(onEntradaGuardada = {
                        recargarBitacora++
                        pantallaActual = 0
                    })
                    2 -> GraficaActivity()
                }
            }
        }
    }
}
