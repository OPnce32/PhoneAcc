package com.example.phoneacc

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.phoneacc.design.PhoneAccTheme
import com.example.phoneacc.feature.home.HomeViewModel
import com.example.phoneacc.feature.home.ui.HomeScreen
import com.example.phoneacc.service.accessibility.AALExecutorBinder
import com.example.phoneacc.service.accessibility.PhoneAccService
import com.example.phoneacc.service.overlay.OverlayService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhoneAccTheme {
                val viewModel: HomeViewModel = viewModel()
                val state by viewModel.state.collectAsState()
                val context = LocalContext.current
                var hasRecordAudio by remember {
                    mutableStateOf(
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    )
                }
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted -> hasRecordAudio = granted }

                DisposableEffect(context) {
                    val connection = object : ServiceConnection {
                        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                            viewModel.executorBinder = service as? AALExecutorBinder
                        }

                        override fun onServiceDisconnected(name: ComponentName?) {
                            viewModel.executorBinder = null
                        }
                    }
                    val bindIntent = Intent(context, PhoneAccService::class.java).apply {
                        action = PhoneAccService.ACTION_EXECUTE
                    }
                    ContextCompat.startForegroundService(context, Intent(context, OverlayService::class.java))
                    context.bindService(bindIntent, connection, Context.BIND_AUTO_CREATE)
                    onDispose { context.unbindService(connection) }
                }

                if (!hasRecordAudio) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Приложению нужен доступ к микрофону")
                        Button(onClick = { launcher.launch(Manifest.permission.RECORD_AUDIO) }) {
                            Text("Разрешить")
                        }
                    }
                } else {
                    HomeScreen(state = state, onMicClick = { viewModel.onMicClicked() })
                }
            }
        }
    }
}
