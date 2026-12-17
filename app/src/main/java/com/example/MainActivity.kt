package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.service.MonitoringService
import com.example.ui.TerminalScreen
import com.example.ui.ViewerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.utils.PrefsManager

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContent(
                        onFinishApp = { finishAffinity() }
                    )
                }
            }
        }
    }
}

@Composable
fun MainAppContent(onFinishApp: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var hasPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermissions = permissions[Manifest.permission.CAMERA] == true &&
                permissions[Manifest.permission.RECORD_AUDIO] == true
        if (hasPermissions) {
            startMonitoringService(context)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermissions) {
            val permissionsToRequest = mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            startMonitoringService(context)
        }
    }

    val isRegistered = PrefsManager.isCameraRegistered(context)
    var currentScreen by remember { mutableStateOf(if (isRegistered) Screen.Viewer else Screen.Registration) }

    when (currentScreen) {
        Screen.Registration -> {
            TerminalScreen(
                onRegistrationComplete = {
                    startMonitoringService(context)
                    onFinishApp()
                }
            )
        }
        Screen.Viewer -> {
            ViewerScreen(
                onExit = onFinishApp
            )
        }
    }
}

private fun startMonitoringService(context: android.content.Context) {
    try {
        val serviceIntent = Intent(context, MonitoringService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

sealed class Screen {
    object Registration : Screen()
    object Viewer : Screen()
}
