package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.PrefsManager
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun TerminalScreen(
    onRegistrationComplete: () -> Unit
) {
    var mainIdInput by remember { mutableStateOf("") }
    var verifierInput by remember { mutableStateOf("") }
    var isAnimating by remember { mutableStateOf(false) }
    var animationText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    val neonBlue = Color(0xFF00F0FF)
    val neonGreen = Color(0xFF00FF66)
    val neonRed = Color(0xFFFF0055)

    // Auto-trigger when verifier reaches exactly 2 digits
    LaunchedEffect(verifierInput) {
        if (verifierInput.length == 2) {
            keyboardController?.hide()
            val main = mainIdInput.trim()
            val verif = verifierInput.trim()
            if (main.isEmpty() || verif.length != 2 || main.equals("DENIED", ignoreCase = true)) {
                errorMessage = "Acceso denegado"
                delay(1500)
                kotlin.system.exitProcess(0)
            } else {
                errorMessage = null
                PrefsManager.saveCameraRegistration(context, main, verif)
                isAnimating = true
            }
        }
    }

    LaunchedEffect(isAnimating) {
        if (isAnimating) {
            val chars = "0101010101ABCDEFXYZ#*$&@!"
            val startTime = System.currentTimeMillis()
            while (System.currentTimeMillis() - startTime < 2000) {
                val sb = StringBuilder()
                repeat(10) {
                    repeat(12) {
                        sb.append(chars[Random.nextInt(chars.length)])
                    }
                    sb.append("\n")
                }
                animationText = sb.toString()
                delay(80)
            }
            isAnimating = false
            onRegistrationComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isAnimating) {
            Text(
                text = animationText,
                color = neonGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxSize().wrapContentHeight(Alignment.CenterVertically)
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = neonRed,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                }

                // Horizontal layout for Mi ID (max 13) and Verifier (exact 2 digits)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = mainIdInput,
                        onValueChange = { if (it.length <= 13) mainIdInput = it },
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
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .weight(0.7f)
                            .height(56.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = verifierInput,
                        onValueChange = { if (it.length <= 2 && it.all { char -> char.isDigit() }) verifierInput = it },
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
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier
                            .weight(0.3f)
                            .height(56.dp)
                    )
                }
            }
        }
    }
}
