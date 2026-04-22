package com.example.biometricos.activitys

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biometricos.components.LogEntryCard
import com.example.biometricos.components.ResumenCard
import com.example.biometricos.dominios.EntradaBitacora
import com.example.biometricos.network.RetrofitClient
import com.example.biometricos.ui.theme.NaranjaFuego
import com.example.biometricos.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

@Composable
fun RegistrosSemanalesView(recargar: Int = 0) {
    val contextoLocal = LocalContext.current
    val hilosEjecucion = rememberCoroutineScope()

    // Variables con nombres nuevos para mayor diferenciación
    var listaDeSesiones by remember { mutableStateOf<List<EntradaBitacora>>(emptyList()) }
    var estaProcesando by remember { mutableStateOf(false) }

    // Función renombrada
    fun verificarConectividad(): Boolean {
        val servicioRed = contextoLocal.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val enlaceActivo = servicioRed.activeNetwork ?: return false
        val capacidades = servicioRed.getNetworkCapabilities(enlaceActivo) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Función de carga renombrada y ajustada
    fun obtenerHistorial() {
        if (!verificarConectividad()) {
            Toast.makeText(contextoLocal, "Sin acceso a red", Toast.LENGTH_SHORT).show()
            return
        }
        estaProcesando = true
        hilosEjecucion.launch {
            try {
                val peticion = RetrofitClient.api.obtenerEntrenamientos()
                if (peticion.isSuccessful) {
                    listaDeSesiones = (peticion.body() ?: emptyList()).map { item ->
                        EntradaBitacora(
                            id      = item.id,
                            texto   = item.texto,
                            km      = item.km,
                            minutos = item.minutos,
                            fecha   = item.fecha.take(10),
                            hora    = "",
                            // Personalización del título de la tarjeta
                            titulo  = "Sesión: ${item.km} km · ${item.minutos} min",
                            resumen = item.texto.take(80)
                        )
                    }.reversed()
                }
            } catch (e: Exception) {
                Toast.makeText(contextoLocal, "Fallo al sincronizar historial", Toast.LENGTH_SHORT).show()
            } finally {
                estaProcesando = false
            }
        }
    }

    LaunchedEffect(recargar) { obtenerHistorial() }

    if (estaProcesando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NaranjaFuego, strokeWidth = 3.dp)
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp) // Espaciado ligeramente cambiado
    ) {
        // Tarjeta de resumen
        item {
            val kmAcumulados = listaDeSesiones.sumOf { it.km }
            val minAcumulados = listaDeSesiones.sumOf { it.minutos }
            ResumenCard(
                totalKm  = kmAcumulados,
                totalMin = minAcumulados,
                sesiones = listaDeSesiones.size
            )
        }

        item {
            Text(
                text = "Actividad Reciente", // Título de sección cambiado
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }

        if (listaDeSesiones.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay registros disponibles.\nUsa el dictado de voz para empezar.",
                        textAlign = TextAlign.Center,
                        color = TextoSecundario,
                        lineHeight = 22.sp
                    )
                }
            }
        } else {
            items(listaDeSesiones) { sesion ->
                LogEntryCard(entrada = sesion)
            }
        }
    }
}