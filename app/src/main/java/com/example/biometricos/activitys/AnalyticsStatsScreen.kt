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
import androidx.compose.ui.text.style.TextAlign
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
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.launch

@Composable
fun GraficaActivity() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var entrenamientos by remember { mutableStateOf<List<EntrenamientoResponse>>(emptyList()) }
    var cargando by remember { mutableStateOf(false) }
    var modoGrafica by remember { mutableStateOf("km") }

    val colorNaranja  = NaranjaFuego.toArgb()
    val colorAmarillo = AcentoAmarillo.toArgb()
    val colorTexto    = Color.White.toArgb()

    fun hayConexion(): Boolean {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun cargarDatos() {
        if (!hayConexion()) {
            Toast.makeText(context, "Sin conexión a internet", Toast.LENGTH_LONG).show()
            return
        }
        cargando = true
        scope.launch {
            try {
                val resp = RetrofitClient.api.obtenerEntrenamientos()
                if (resp.isSuccessful) {
                    entrenamientos = resp.body() ?: emptyList()
                } else {
                    Toast.makeText(context, "Error: ${resp.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) { cargarDatos() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Estadísticas",
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            text = "Tu evolución a lo largo del tiempo",
            fontSize = 13.sp,
            color = TextoSecundario
        )

        // Selector de métrica
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = modoGrafica == "km",
                onClick = { modoGrafica = "km" },
                label = { Text("Kilómetros") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NaranjaFuego,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = modoGrafica == "minutos",
                onClick = { modoGrafica = "minutos" },
                label = { Text("Minutos") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NaranjaFuego,
                    selectedLabelColor = Color.White
                )
            )
        }

        // Gráfica
        if (cargando) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NaranjaFuego)
            }
        } else if (entrenamientos.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().height(280.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FondoCard)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Aún no hay sesiones.\nRegistra tu primera sesión.",
                        textAlign = TextAlign.Center,
                        color = TextoSecundario
                    )
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FondoCard)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    factory = { ctx ->
                        LineChart(ctx).apply {
                            description.isEnabled = false
                            legend.textColor = colorTexto
                            legend.textSize = 12f
                            setTouchEnabled(true)
                            isDragEnabled = true
                            setScaleEnabled(true)
                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                            xAxis.apply {
                                position = XAxis.XAxisPosition.BOTTOM
                                textColor = colorTexto
                                granularity = 1f
                                setDrawGridLines(false)
                                textSize = 10f
                            }
                            axisLeft.apply {
                                textColor = colorTexto
                                textSize = 10f
                            }
                            axisRight.isEnabled = false
                        }
                    },
                    update = { chart ->
                        val etiquetas = entrenamientos.map { e ->
                            e.fecha.take(10)
                                .removePrefix("2024-")
                                .removePrefix("2025-")
                                .removePrefix("2026-")
                        }
                        val entries = entrenamientos.mapIndexed { i, e ->
                            val valor = if (modoGrafica == "km") e.km.toFloat() else e.minutos.toFloat()
                            Entry(i.toFloat(), valor)
                        }
                        val color = if (modoGrafica == "km") colorNaranja else colorAmarillo
                        val label = if (modoGrafica == "km") "Kilómetros" else "Minutos"

                        val dataset = LineDataSet(entries, label).apply {
                            this.color = color
                            valueTextColor = colorTexto
                            lineWidth = 3f
                            circleRadius = 6f
                            setCircleColor(color)
                            setDrawCircleHole(true)
                            circleHoleRadius = 3f
                            mode = LineDataSet.Mode.CUBIC_BEZIER
                            setDrawValues(true)
                            valueTextSize = 10f
                        }

                        chart.xAxis.valueFormatter = IndexAxisValueFormatter(etiquetas)
                        chart.data = LineData(dataset)
                        chart.animateX(900)
                        chart.invalidate()
                    }
                )
            }
        }

        // Stats cards
        if (entrenamientos.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStatCard("Total km",     String.format("%.1f", entrenamientos.sumOf { it.km }), Modifier.weight(1f))
                MiniStatCard("Total min",    "${entrenamientos.sumOf { it.minutos }}",               Modifier.weight(1f))
                MiniStatCard("Sesiones",     "${entrenamientos.size}",                               Modifier.weight(1f))
            }
        }

        Button(
            onClick = { cargarDatos() },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NaranjaFuego)
        ) {
            Text("Actualizar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun MiniStatCard(label: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = FondoCard)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                valor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = NaranjaFuego
            )
            Text(
                label,
                fontSize = 11.sp,
                color = TextoSecundario
            )
        }
    }
}
