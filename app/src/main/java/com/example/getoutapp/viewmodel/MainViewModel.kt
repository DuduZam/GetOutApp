package com.example.getoutapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.getoutapp.model.AudioModel
import com.example.getoutapp.model.DownloadState
import com.example.getoutapp.service.AudioDownloader
import com.example.getoutapp.service.AudioPlayer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * ViewModel principal que maneja la lógica de negocio de la aplicación
 * Coordina las operaciones de descarga y reproducción de audio
 *
 * @param application Contexto de aplicación para inicializar servicios
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    // Servicios para manejo de audio
    private val audioDownloader = AudioDownloader(application)
    private val audioPlayer = AudioPlayer(application)

    /**
     * Lista de modelos de audio con su configuración
     * Contiene los 4 audios solicitados con sus URLs de Google Drive
     */
    val audioList = listOf(
        AudioModel(
            id = "get",
            title = "Get",
            googleDriveFileId = "1s4FNeDo52voTbEMWhq8EalCVzEqLy3lK",
            fileName = "get.mp3"
        ),
        AudioModel(
            id = "get_out_normal",
            title = "Get Out Normal",
            googleDriveFileId = "1puCrWtGq8774yJIBLJjFvivmyUZf4RXF",
            fileName = "get_out_normal.mp3"
        ),
        AudioModel(
            id = "get_out_slowed",
            title = "Get Out Slowed",
            googleDriveFileId = "1hoFHIeNh6-VsNUvZyfG1FIb0p5xQVUdw",
            fileName = "get_out_slowed.mp3"
        ),
        AudioModel(
            id = "get_out_speedup",
            title = "Get Out SpeedUp",
            googleDriveFileId = "1-gcrOGoaVxPOi0j55UUUC4NYEMynYySD",
            fileName = "get_out_speedup.mp3"
        )
    )

    /**
     * Obtiene el Flow del estado de descarga para un audio específico
     *
     * @param audioId ID único del audio
     * @return Flow que emite cambios en el estado de descarga
     */
    fun getDownloadState(audioId: String): Flow<DownloadState> {
        return audioDownloader.getDownloadState(audioId)
    }

    /**
     * Maneja el click en un botón de audio
     * Determina si necesita descargar el archivo o reproducirlo directamente
     *
     * @param audioModel Modelo del audio seleccionado
     */
    fun onAudioButtonClick(audioModel: AudioModel) {
        viewModelScope.launch {
            // Verificar si el archivo ya existe localmente
            if (audioDownloader.isFileDownloaded(audioModel.fileName)) {
                // Archivo existe - reproducir directamente
                playAudioFromLocal(audioModel)
            } else {
                // Archivo no existe - descargar primero y luego reproducir
                downloadAndPlayAudio(audioModel)
            }
        }
    }

    /**
     * Reproduce un archivo de audio que ya existe localmente
     *
     * @param audioModel Modelo del audio a reproducir
     */
    private suspend fun playAudioFromLocal(audioModel: AudioModel) {
        val filePath = audioDownloader.getLocalFilePath(audioModel.fileName)
        audioPlayer.playAudio(filePath)
    }

    /**
     * Descarga un archivo de audio y lo reproduce una vez completada la descarga
     *
     * @param audioModel Modelo del audio a descargar y reproducir
     */
    private suspend fun downloadAndPlayAudio(audioModel: AudioModel) {
        try {
            // Iniciar descarga del archivo
            audioDownloader.downloadAudio(
                url = audioModel.getDownloadUrl(),
                fileName = audioModel.fileName,
                audioId = audioModel.id
            )

            // Una vez descargado, reproducir el archivo
            playAudioFromLocal(audioModel)

        } catch (e: Exception) {
            // Manejar errores durante la descarga
            // El estado de error ya se maneja en AudioDownloader
            e.printStackTrace()
        }
    }

    /**
     * Libera todos los recursos cuando el ViewModel se destruye
     * Importante para evitar memory leaks
     */
    override fun onCleared() {
        super.onCleared()
        audioPlayer.releaseAll()
    }
}