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
fun VoiceEntryActivity(onEntradaGuardada: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var grabando by remember { mutableStateOf(false) }
    var textoTranscrito by remember { mutableStateOf("") }
    var textoParciable by remember { mutableStateOf("") }
    var kmTexto by remember { mutableStateOf("") }
    var minutosTexto by remember { mutableStateOf("") }
    var mostrarConfirmacion by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    val pulsoScale by animateFloatAsState(
        targetValue = if (grabando) 1.12f else 1f,
        animationSpec = tween(500),
        label = "pulso"
    )

    DisposableEffect(Unit) {
        onDispose { speechRecognizer.destroy() }
    }

    fun iniciarGrabacion() {
        textoTranscrito = ""
        textoParciable = ""
        grabando = true

        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(p: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(v: Float) {}
            override fun onBufferReceived(b: ByteArray?) {}
            override fun onEndOfSpeech() { grabando = false }
            override fun onPartialResults(r: Bundle?) {
                textoParciable = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
            }
            override fun onResults(r: Bundle?) {
                textoTranscrito = r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
                grabando = false
                if (textoTranscrito.isNotBlank()) {
                    val metricas = MetricaExtractor.extraer(textoTranscrito)
                    kmTexto = if (metricas.km > 0) metricas.km.toString() else ""
                    minutosTexto = if (metricas.minutos > 0) metricas.minutos.toString() else ""
                    mostrarConfirmacion = true
                }
            }
            override fun onError(error: Int) {
                grabando = false
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "No se detectó voz, intenta de nuevo"
                    SpeechRecognizer.ERROR_NETWORK  -> "Error de red en reconocimiento de voz"
                    else -> "Error al grabar ($error)"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
            override fun onEvent(t: Int, p: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speechRecognizer.startListening(intent)
    }

    fun detenerGrabacion() {
        speechRecognizer.stopListening()
        grabando = false
    }

    fun hayConexion(): Boolean {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun guardarEntrenamiento() {
        if (!hayConexion()) {
            Toast.makeText(context, "Sin conexión a internet.", Toast.LENGTH_LONG).show()
            return
        }
        val km = kmTexto.toDoubleOrNull() ?: 0.0
        val min = minutosTexto.toIntOrNull() ?: 0
        if (textoTranscrito.isBlank() || (km == 0.0 && min == 0)) {
            Toast.makeText(context, "Completa km o minutos antes de guardar", Toast.LENGTH_SHORT).show()
            return
        }
        guardando = true
        scope.launch {
            try {
                val resp = RetrofitClient.api.guardarEntrenamiento(
                    EntrenamientoRequest(texto = textoTranscrito, km = km, minutos = min)
                )
                if (resp.isSuccessful) {
                    Toast.makeText(context, "✅ Sesión guardada", Toast.LENGTH_SHORT).show()
                    mostrarConfirmacion = false
                    textoTranscrito = ""
                    onEntradaGuardada()
                } else {
                    Toast.makeText(context, "Error del servidor: ${resp.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                guardando = false
            }
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {

        // Título de sección
        Text(
            text = "Nueva Sesión",
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Text(
            text = "Dicta tu entrenamiento con voz",
            fontSize = 13.sp,
            color = TextoSecundario
        )

        Spacer(Modifier.height(8.dp))

        // Botón micrófono grande
        Box(
            modifier = Modifier
                .size(160.dp)
                .scale(pulsoScale)
                .clip(RoundedCornerShape(32.dp))
                .background(
                    if (grabando)
                        Brush.radialGradient(listOf(Color(0xFFFF5252), Color(0xFFB71C1C)))
                    else
                        Brush.radialGradient(listOf(NaranjaFuego, NaranjaOscuro))
                ),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = { if (grabando) detenerGrabacion() else iniciarGrabacion() },
                modifier = Modifier.fillMaxSize()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (grabando) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Micrófono",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (grabando) "Detener" else "Dictar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Texto parcial
        if (grabando || textoParciable.isNotBlank()) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = FondoSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (grabando && textoParciable.isNotBlank()) textoParciable else "🎙 Escuchando…",
                    modifier = Modifier.padding(16.dp),
                    color = AcentoAmarillo,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Card de confirmación
        if (mostrarConfirmacion) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = FondoCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Confirma tu sesión",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = NaranjaFuego
                    )
                    Text(
                        text = textoTranscrito,
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )

                    OutlinedTextField(
                        value = kmTexto,
                        onValueChange = { kmTexto = it },
                        label = { Text("Kilómetros") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NaranjaFuego,
                            focusedLabelColor = NaranjaFuego,
                            cursorColor = NaranjaFuego
                        )
                    )
                    OutlinedTextField(
                        value = minutosTexto,
                        onValueChange = { minutosTexto = it },
                        label = { Text("Minutos") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NaranjaFuego,
                            focusedLabelColor = NaranjaFuego,
                            cursorColor = NaranjaFuego
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { mostrarConfirmacion = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Cancelar") }

                        Button(
                            onClick = { guardarEntrenamiento() },
                            enabled = !guardando,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NaranjaFuego)
                        ) {
                            if (guardando) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Guardar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
