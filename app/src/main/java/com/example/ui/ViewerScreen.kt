package com.example.ui

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.utils.PrefsManager

@Composable
fun ViewerScreen(onExit: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainId = PrefsManager.getMainId(context)
    val verifierCode = PrefsManager.getVerifier(context)

    var targetCodeInput by remember { mutableStateOf("") }
    var isConnectedToTarget by remember { mutableStateOf(false) }
    var isBackgroundRecordingActive by remember { mutableStateOf(false) }
    var remoteFlashActive by remember { mutableStateOf(false) }

    val neonBlue = Color(0xFF00F0FF)
    val neonRed = Color(0xFFFF0055)
    val neonGreen = Color(0xFF00FF66)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        // Discreet own ID in bottom corners
        Text(
            text = mainId,
            color = Color.DarkGray,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 8.dp)
        )
        Text(
            text = verifierCode,
            color = Color.DarkGray,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 8.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "VISOR MODE",
                    color = neonBlue,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                    modifier = Modifier.height(40.dp)
                ) {
                    Text("SALIR", color = Color.White, fontFamily = FontFamily.Monospace)
                }
            }

            if (!isConnectedToTarget) {
                // Input target camera code to connect
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "INGRESE CÓDIGO DE CÁMARA",
                        color = neonBlue,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    OutlinedTextField(
                        value = targetCodeInput,
                        onValueChange = { targetCodeInput = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = neonBlue,
                            unfocusedTextColor = neonBlue,
                            cursorColor = Color.White,
                            focusedBorderColor = neonBlue,
                            unfocusedBorderColor = Color.DarkGray
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth(0.8f).height(56.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            if (targetCodeInput.isNotBlank()) {
                                isConnectedToTarget = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("CONECTAR", color = neonBlue, fontFamily = FontFamily.Monospace)
                    }
                }
            } else {
                // Real Camera Preview View for Live Transmission Stream
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { previewView ->
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }
                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview
                                    )
                                } catch (exc: Exception) {
                                    exc.printStackTrace()
                                }
                            }, ContextCompat.getMainExecutor(context))
                        }
                    )

                    // Overlay status info
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "LIVE: $targetCodeInput",
                            color = neonGreen,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (isBackgroundRecordingActive) "REC 15min ACTIVE" else "STANDBY",
                            color = if (isBackgroundRecordingActive) neonRed else Color.LightGray,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp
                        )
                    }
                }

                // Bottom Remote Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { remoteFlashActive = !remoteFlashActive },
                        colors = ButtonDefaults.buttonColors(containerColor = if (remoteFlashActive) neonBlue else Color.DarkGray),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Flash remoto", tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("FLASH", color = Color.Black, fontFamily = FontFamily.Monospace)
                    }

                    Button(
                        onClick = { isBackgroundRecordingActive = !isBackgroundRecordingActive },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isBackgroundRecordingActive) neonRed else Color.DarkGray),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.FiberManualRecord, contentDescription = "Grabación continua", tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBackgroundRecordingActive) "DETENER" else "GRABAR",
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
