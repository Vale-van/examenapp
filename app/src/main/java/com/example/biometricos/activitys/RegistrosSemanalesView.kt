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
fun BitacoraListActivity(recargar: Int = 0) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var entradas by remember { mutableStateOf<List<EntradaBitacora>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }

    fun hayConexion(): Boolean {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun cargar() {
        if (!hayConexion()) {
            Toast.makeText(context, "Sin conexión a internet", Toast.LENGTH_SHORT).show()
            return
        }
        cargando = true
        scope.launch {
            try {
                val resp = RetrofitClient.api.obtenerEntrenamientos()
                if (resp.isSuccessful) {
                    entradas = (resp.body() ?: emptyList()).map { e ->
                        EntradaBitacora(
                            id      = e.id,
                            texto   = e.texto,
                            km      = e.km,
                            minutos = e.minutos,
                            fecha   = e.fecha.take(10),
                            hora    = "",
                            titulo  = "🔥 ${e.km} km · ${e.minutos} min",
                            resumen = e.texto.take(80)
                        )
                    }.reversed()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(recargar) { cargar() }

    if (cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NaranjaFuego)
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tarjeta de resumen naranja
        item {
            val totalKm  = entradas.sumOf { it.km }
            val totalMin = entradas.sumOf { it.minutos }
            ResumenCard(
                totalKm  = totalKm,
                totalMin = totalMin,
                sesiones = entradas.size
            )
        }

        item {
            Text(
                text = "Historial de sesiones",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (entradas.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no hay sesiones registradas.\nAbre el menú → Registrar Sesión.",
                        textAlign = TextAlign.Center,
                        color = TextoSecundario
                    )
                }
            }
        } else {
            items(entradas) { entrada -> LogEntryCard(entrada = entrada) }
        }
    }
}
