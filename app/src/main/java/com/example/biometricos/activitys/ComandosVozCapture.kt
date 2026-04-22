package com.example.biometricos.activitys

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.biometricos.network.EntrenamientoRequest
import com.example.biometricos.network.RetrofitClient
import com.example.biometricos.utils.MetricaExtractor
import com.example.biometricos.ui.theme.AcentoAmarillo
import com.example.biometricos.ui.theme.FondoCard
import com.example.biometricos.ui.theme.FondoOscuro
import com.example.biometricos.ui.theme.FondoSurface
import com.example.biometricos.ui.theme.NaranjaFuego
import com.example.biometricos.ui.theme.NaranjaOscuro
import com.example.biometricos.ui.theme.TextoSecundario
import kotlinx.coroutines.launch

@Composable
fun ComandosVozCapture(onRegistroFinalizado: () -> Unit) { // Renombrado callback
    val entorno = LocalContext.current
    val hilosApp = rememberCoroutineScope()

    // Nombres de variables modificados
    var escuchandoVoz by remember { mutableStateOf(false) }
    var fraseCapturada by remember { mutableStateOf("") }
    var avanceDictado by remember { mutableStateOf("") }
    var valorDistancia by remember { mutableStateOf("") }
    var valorTiempo by remember { mutableStateOf("") }
    var panelConfirmacion by remember { mutableStateOf(false) }
    var enviandoDatos by remember { mutableStateOf(false) }

    val reconocedorVoz = remember { SpeechRecognizer.createSpeechRecognizer(entorno) }

    val escalaEfecto by animateFloatAsState(
        targetValue = if (escuchandoVoz) 1.15f else 1f,
        animationSpec = tween(400),
        label = "escala_mic"
    )

    DisposableEffect(Unit) {
        onDispose { reconocedorVoz.destroy() }
    }

    fun comenzarEscucha() {
        fraseCapturada = ""
        avanceDictado = ""
        escuchandoVoz = true

        reconocedorVoz.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(v: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() { escuchandoVoz = false }
            override fun onPartialResults(r: Bundle?) {
                avanceDictado = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
            }
            override fun onResults(r: Bundle?) {
                fraseCapturada = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                escuchandoVoz = false
                if (fraseCapturada.isNotBlank()) {
                    val extraccion = MetricaExtractor.extraer(fraseCapturada)
                    valorDistancia = if (extraccion.km > 0) extraccion.km.toString() else ""
                    valorTiempo = if (extraccion.minutos > 0) extraccion.minutos.toString() else ""
                    panelConfirmacion = true
                }
            }
            override fun onError(error: Int) {
                escuchandoVoz = false
                val errorMsg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No entendí, ¿puedes repetir?"
                    SpeechRecognizer.ERROR_NETWORK  -> "Error de conexión"
                    else -> "Reintenta el dictado"
                }
                Toast.makeText(entorno, errorMsg, Toast.LENGTH_SHORT).show()
            }
            override fun onEvent(t: Int, p: Bundle?) {}
        })

        val configIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        reconocedorVoz.startListening(configIntent)
    }

    fun pararEscucha() {
        reconocedorVoz.stopListening()
        escuchandoVoz = false
    }

    fun validarInternet(): Boolean {
        val manager = entorno.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = manager.activeNetwork ?: return false
        val caps = manager.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun ejecutarGuardado() {
        if (!validarInternet()) {
            Toast.makeText(entorno, "Sin señal de red.", Toast.LENGTH_LONG).show()
            return
        }
        val numKm = valorDistancia.toDoubleOrNull() ?: 0.0
        val numMin = valorTiempo.toIntOrNull() ?: 0

        if (fraseCapturada.isBlank() || (numKm == 0.0 && numMin == 0)) {
            Toast.makeText(entorno, "Datos incompletos", Toast.LENGTH_SHORT).show()
            return
        }

        enviandoDatos = true
        hilosApp.launch {
            try {
                val apiResponse = RetrofitClient.api.guardarEntrenamiento(
                    EntrenamientoRequest(texto = fraseCapturada, km = numKm, minutos = numMin)
                )
                if (apiResponse.isSuccessful) {
                    Toast.makeText(entorno, "Métrica almacenada", Toast.LENGTH_SHORT).show()
                    panelConfirmacion = false
                    fraseCapturada = ""
                    onRegistroFinalizado()
                }
            } catch (e: Exception) {
                Toast.makeText(entorno, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                enviandoDatos = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = "Registro por Voz", // Título cambiado
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = "Habla para registrar tu actividad",
            fontSize = 14.sp,
            color = TextoSecundario,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(10.dp))

        // Botón circular modificado
        Box(
            modifier = Modifier
                .size(150.dp)
                .scale(escalaEfecto)
                .clip(RoundedCornerShape(75.dp)) // Ahora es un círculo perfecto
                .background(
                    if (escuchandoVoz)
                        Brush.verticalGradient(listOf(Color(0xFFFF4B2B), Color(0xFFFF416C)))
                    else
                        Brush.verticalGradient(listOf(NaranjaFuego, NaranjaOscuro))
                ),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = { if (escuchandoVoz) pararEscucha() else comenzarEscucha() },
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = if (escuchandoVoz) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }
        }

        if (escuchandoVoz || avanceDictado.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = FondoSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (escuchandoVoz && avanceDictado.isNotBlank()) avanceDictado else "Procesando audio...",
                    modifier = Modifier.padding(20.dp),
                    color = AcentoAmarillo,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (panelConfirmacion) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = FondoCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Verificar Información", fontWeight = FontWeight.Black, color = NaranjaFuego)

                    OutlinedTextField(
                        value = valorDistancia,
                        onValueChange = { valorDistancia = it },
                        label = { Text("Kilómetros totales") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = valorTiempo,
                        onValueChange = { valorTiempo = it },
                        label = { Text("Minutos totales") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(
                            onClick = { panelConfirmacion = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("Borrar") }

                        Button(
                            onClick = { ejecutarGuardado() },
                            enabled = !enviandoDatos,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NaranjaFuego)
                        ) {
                            if (enviandoDatos) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp // Opcional: para que no se vea muy grueso
                                )
                            } else {
                                Text(text = "Confirmar")
                            }
                        }
                    }
                }
            }
        }
    }
}