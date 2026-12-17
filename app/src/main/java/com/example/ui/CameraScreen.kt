package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.MonitoringService
import kotlinx.coroutines.delay

@Composable
fun CameraScreen(mainId: String, verifierCode: String, onBack: () -> Unit) {
    val context = LocalContext.current
    var batteryLevel by remember { mutableStateOf(100) }
    var isRecording by remember { mutableStateOf(false) }
    var isFlashOn by remember { mutableStateOf(false) }
    var storageUsedMb by remember { mutableStateOf(0L) }

    val neonBlue = Color(0xFF00F0FF)
    val neonRed = Color(0xFFFF0055)
    val neonGreen = Color(0xFF00FF66)

    LaunchedEffect(Unit) {
        while (true) {
            batteryLevel = MonitoringService.currentBatteryLevel
            val filesDir = context.getExternalFilesDir(null)
            if (filesDir != null) {
                val totalBytes = filesDir.walkTopDown().sumOf { it.length() }
                storageUsedMb = totalBytes / (1024 * 1024)
            }
            delay(5000)
        }
    }

    // Battery threshold updated to < 15%
    val isVideoAllowed = batteryLevel > 15
    if (!isVideoAllowed && isRecording) {
        isRecording = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        // Discreet ID in bottom corners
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
            // Top Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "CAM MODE",
                    color = neonBlue,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
                Text(
                    text = "BATT: $batteryLevel%",
                    color = if (isVideoAllowed) neonGreen else neonRed,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            }

            // Center Viewfinder Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "Camera Stream",
                        tint = neonBlue,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isVideoAllowed) "BLOQUE 15 MIN - ACTIVO" else "BATERÍA CRÍTICA (<15%): PAUSADO",
                        color = if (isVideoAllowed) neonBlue else neonRed,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Almacenamiento: ${storageUsedMb}MB / 50GB",
                        color = Color.LightGray,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            }

            // Bottom Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { isFlashOn = !isFlashOn },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isFlashOn) neonBlue else Color.DarkGray),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Flash", tint = Color.Black)
                }

                Button(
                    onClick = {
                        if (isVideoAllowed) {
                            isRecording = !isRecording
                        }
                    },
                    enabled = isVideoAllowed,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) neonRed else Color.DarkGray),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.FiberManualRecord, contentDescription = "Record", tint = if (isRecording) Color.White else neonRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRecording) "GRABANDO" else "GRABAR",
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
