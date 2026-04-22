package com.example.biometricos.activitys

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.biometricos.ui.theme.AcentoAmarillo
import com.example.biometricos.ui.theme.FondoCard
import com.example.biometricos.ui.theme.FondoOscuro
import com.example.biometricos.ui.theme.NaranjaFuego
import com.example.biometricos.ui.theme.NaranjaOscuro

@Composable
fun AccesoUsuarioActivity(onAutenticacionExitosa: () -> Unit) {
    val contextoLocal = LocalContext.current
    val actividadPrincipal = contextoLocal as? FragmentActivity

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoOscuro)
    ) {
        // Degradado superior dinámico
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NaranjaFuego, NaranjaOscuro, FondoOscuro)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Cabecera de identidad
            Column(
                modifier = Modifier
                    .padding(top = 72.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = AcentoAmarillo,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "ATLETA",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 4.sp
                    )
                }
                Text(
                    text = "TRACK",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    color = AcentoAmarillo,
                    letterSpacing = 4.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Tu progreso, bajo control.",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }

            // Panel de seguridad
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 56.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = FondoCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(NaranjaFuego.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = NaranjaFuego,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Identidad requerida",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Por favor, usa el sensor biométrico para desbloquear la sesión",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (actividadPrincipal != null) {
                                IniciarValidacionBiometrica(actividadPrincipal, onAutenticacionExitosa)
                            } else {
                                Toast.makeText(contextoLocal, "Error de inicialización", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaranjaFuego,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Entrar ahora",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// Función renombrada y lógica ajustada
fun IniciarValidacionBiometrica(actividad: FragmentActivity, alFinalizar: () -> Unit) {
    val ejecutor = ContextCompat.getMainExecutor(actividad)
    val gestorBiometrico = BiometricPrompt(actividad, ejecutor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(actividad, "Aviso: $errString", Toast.LENGTH_SHORT).show()
            }
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Toast.makeText(actividad, "¡Acceso concedido!", Toast.LENGTH_SHORT).show()
                alFinalizar()
            }
            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(actividad, "Fallo de lectura, intenta nuevamente", Toast.LENGTH_SHORT).show()
            }
        })

    val configuracionPrompt = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Seguridad AtletaTrack")
        .setSubtitle("Confirmar acceso")
        .setDescription("Escanea tu huella para entrar al sistema")
        .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
        .build()

    val manager = BiometricManager.from(actividad)
    if (manager.canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS) {
        gestorBiometrico.authenticate(configuracionPrompt)
    } else {
        Toast.makeText(actividad, "Hardware biométrico no disponible", Toast.LENGTH_SHORT).show()
    }
}