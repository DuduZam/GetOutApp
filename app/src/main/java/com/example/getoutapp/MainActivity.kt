package com.example.getoutapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.getoutapp.model.DownloadState
import com.example.getoutapp.ui.components.AudioButton
import com.example.getoutapp.ui.theme.GetOutTheme
import com.example.getoutapp.viewmodel.MainViewModel

/**
 * Actividad principal de la aplicación Get Out
 * Contiene la interfaz única con el título y los 4 botones de audio
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Habilitar diseño edge-to-edge para usar toda la pantalla
        enableEdgeToEdge()
        setContent {
            // Aplicar tema personalizado de Get Out
            GetOutTheme {
                // Superficie principal con color de fondo del tema
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Pantalla principal de la aplicación
                    MainScreen()
                }
            }
        }
    }
}

/**
 * Composable de la pantalla principal
 * Contiene toda la UI de la aplicación: título y botones de audio
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    // Obtener instancia del ViewModel
    val viewModel: MainViewModel = viewModel()

    // Scaffold proporciona estructura básica de Material Design
    Scaffold(
        topBar = {
            // Barra superior con el título de la aplicación
            TopAppBar(
                title = {
                    Text(
                        text = "Get Out",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        // Contenido principal con padding para evitar solapamiento con la TopBar
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Espaciado superior adicional
            Spacer(modifier = Modifier.height(24.dp))

            // Iterar sobre cada audio y crear su botón correspondiente
            viewModel.audioList.forEach { audioModel ->
                // Observar el estado de descarga para este audio específico
                val downloadState by viewModel.getDownloadState(audioModel.id)
                    .collectAsState(initial = DownloadState.Idle)

                // Crear botón de audio con su estado correspondiente
                AudioButton(
                    audioModel = audioModel,
                    downloadState = downloadState,
                    onClick = {
                        // Manejar click del botón a través del ViewModel
                        viewModel.onAudioButtonClick(audioModel)
                    }
                )
            }

            // Espaciado inferior adicional
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}