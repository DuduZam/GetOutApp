package com.example.getoutapp.model

/**
 * Estados posibles durante el proceso de descarga de archivos de audio
 * Utilizado para manejar la UI y mostrar indicadores apropiados al usuario
 */
sealed class DownloadState {
    /**
     * Estado inicial - el archivo no ha sido descargado ni está en proceso
     */
    object Idle : DownloadState()

    /**
     * Estado de descarga en progreso
     *
     * @param progress Progreso de descarga como porcentaje (0.0 a 1.0)
     */
    data class Downloading(val progress: Float) : DownloadState()

    /**
     * Estado de descarga completada exitosamente
     */
    object Completed : DownloadState()

    /**
     * Estado de error durante la descarga
     *
     * @param message Mensaje descriptivo del error ocurrido
     */
    data class Error(val message: String) : DownloadState()
}