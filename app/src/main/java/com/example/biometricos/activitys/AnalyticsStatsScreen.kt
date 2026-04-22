package com.example.biometricos.activitys

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.biometricos.network.EntrenamientoResponse
import com.example.biometricos.network.RetrofitClient
import com.example.biometricos.ui.theme.AcentoAmarillo
import com.example.biometricos.ui.theme.FondoCard
import com.example.biometricos.ui.theme.FondoOscuro
import com.example.biometricos.ui.theme.NaranjaFuego
import com.example.biometricos.ui.theme.TextoSecundario
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.launch

@Composable
fun AnalyticsStatsScreen() {
    val contexto = LocalContext.current
    val cicloCorrutina = rememberCoroutineScope()

    // Nombres de variables cambiados
    var listaEntrenamientos by remember { mutableStateOf<List<EntrenamientoResponse>>(emptyList()) }
    var busquedaActiva by remember { mutableStateOf(false) }
    var metricaFiltro by remember { mutableStateOf("km") }

    val hexNaranja = NaranjaFuego.toArgb()
    val hexAmarillo = AcentoAmarillo.toArgb()
    val hexBlanco = Color.White.toArgb()

    // Función interna renombrada
    fun checarEstadoRed(): Boolean {
        val servicio = contexto.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val linkActivo = servicio.activeNetwork ?: return false
        val specs = servicio.getNetworkCapabilities(linkActivo) ?: return false
        return specs.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Función interna renombrada
    fun sincronizarConServidor() {
        if (!checarEstadoRed()) {
            Toast.makeText(contexto, "Sin acceso a internet", Toast.LENGTH_SHORT).show()
            return
        }
        busquedaActiva = true
        cicloCorrutina.launch {
            try {
                val peticion = RetrofitClient.api.obtenerEntrenamientos()
                if (peticion.isSuccessful) {
                    listaEntrenamientos = peticion.body() ?: emptyList()
                }
            } catch (e: Exception) {
                Toast.makeText(contexto, "Fallo de conexión", Toast.LENGTH_SHORT).show()
            } finally {
                busquedaActiva = false
            }
        }
    }

    LaunchedEffect(Unit) { sincronizarConServidor() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            Text(
                text = "Rendimiento Atleta", // Título diferente
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = "Seguimiento detallado de registros",
                fontSize = 14.sp,
                color = TextoSecundario.copy(alpha = 0.7f)
            )
        }

        val categorias = listOf("km", "minutos")
        TabRow(
            selectedTabIndex = categorias.indexOf(metricaFiltro),
            containerColor = Color.Transparent,
            contentColor = NaranjaFuego,
            divider = {}
        ) {
            categorias.forEach { item ->
                Tab(
                    selected = metricaFiltro == item,
                    onClick = { metricaFiltro = item },
                    text = {
                        Text(
                            if(item == "km") "Distancia" else "Tiempo", // Etiquetas cambiadas
                            fontWeight = if(metricaFiltro == item) FontWeight.ExtraBold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        if (busquedaActiva) {
            Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = NaranjaFuego)
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().height(320.dp),
                shape = RoundedCornerShape(28.dp), // Radio cambiado
                colors = CardDefaults.cardColors(containerColor = FondoCard)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    factory = { ctx ->
                        BarChart(ctx).apply {
                            description.isEnabled = false
                            legend.textColor = hexBlanco
                            setTouchEnabled(true)
                            xAxis.apply {
                                position = XAxis.XAxisPosition.BOTTOM
                                textColor = hexBlanco
                                setDrawGridLines(false)
                            }
                            axisLeft.textColor = hexBlanco
                            axisRight.isEnabled = false
                            animateY(1100)
                        }
                    },
                    update = { view ->
                        val labelsX = listaEntrenamientos.map { it.fecha.takeLast(5) }
                        val barras = listaEntrenamientos.mapIndexed { index, dato ->
                            val valorY = if (metricaFiltro == "km") dato.km.toFloat() else dato.minutos.toFloat()
                            BarEntry(index.toFloat(), valorY)
                        }

                        val dataSet = BarDataSet(barras, if(metricaFiltro == "km") "Km" else "Min").apply {
                            color = if (metricaFiltro == "km") hexNaranja else hexAmarillo
                            valueTextColor = hexBlanco
                            setDrawValues(true)
                        }

                        view.xAxis.valueFormatter = IndexAxisValueFormatter(labelsX)
                        view.data = BarData(dataSet).apply { barWidth = 0.55f }
                        view.invalidate()
                    }
                )
            }
        }

        if (listaEntrenamientos.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Función InfoTile llamada con nombres de etiquetas nuevos
                IndicadorIndividual("Kilometraje Total", "${String.format("%.1f", listaEntrenamientos.sumOf { it.km })} km")
                IndicadorIndividual("Minutos en Pista", "${listaEntrenamientos.sumOf { it.minutos }} min")
            }
        }

        Button(
            onClick = { sincronizarConServidor() },
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaranjaFuego)
        ) {
            Text("Actualizar Reporte", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun IndicadorIndividual(titulo: String, cantidad: String) { // Renombrado de InfoTile
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FondoCard.copy(alpha = 0.5f),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titulo, color = TextoSecundario, fontSize = 14.sp)
            Text(cantidad, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
        }
    }
}