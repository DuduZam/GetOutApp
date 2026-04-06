package com.example.getoutapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.getoutapp.model.AudioModel
import com.example.getoutapp.model.DownloadState

/**
 * Componente de botón personalizado para reproducir audio
 * Incluye indicador de descarga cuando el archivo no está disponible localmente
 *
 * @param audioModel Modelo de datos del audio a reproducir
 * @param downloadState Estado actual de descarga del archivo
 * @param onClick Función que se ejecuta al hacer click en el botón
 */
@Composable
fun AudioButton(
    audioModel: AudioModel,
    downloadState: DownloadState,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Botón principal con el título del audio
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            // Deshabilitar botón solo durante la descarga
            enabled = downloadState !is DownloadState.Downloading
        ) {
            Text(
                text = audioModel.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        // Mostrar indicador de progreso según el estado de descarga
        when (downloadState) {
            is DownloadState.Downloading -> {
                Spacer(modifier = Modifier.height(8.dp))

                // Barra de progreso lineal
                LinearProgressIndicator(
                    progress = { downloadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline,
                )

                // Texto con porcentaje de descarga
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Descargando... ${(downloadState.progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            is DownloadState.Error -> {
                Spacer(modifier = Modifier.height(8.dp))

                // Mensaje de error
                Text(
                    text = "Error: ${downloadState.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // No mostrar nada adicional para estados Idle y Completed
            else -> { /* No UI adicional */ }
        }
    }
}