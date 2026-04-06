package com.example.getoutapp.service

import android.content.Context
import com.example.getoutapp.model.DownloadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Servicio encargado de descargar archivos de audio desde URLs remotas
 * y guardarlos en el almacenamiento interno del dispositivo
 *
 * @param context Contexto de la aplicación para acceder al sistema de archivos
 */
class AudioDownloader(private val context: Context) {

    // Cliente HTTP para realizar las descargas
    private val httpClient = OkHttpClient()

    // StateFlow para trackear el estado de descarga de cada archivo
    private val _downloadStates = mutableMapOf<String, MutableStateFlow<DownloadState>>()

    /**
     * Obtiene el Flow del estado de descarga para un archivo específico
     *
     * @param audioId ID único del archivo de audio
     * @return Flow que emite los cambios de estado de descarga
     */
    fun getDownloadState(audioId: String): Flow<DownloadState> {
        return _downloadStates.getOrPut(audioId) {
            MutableStateFlow(DownloadState.Idle)
        }.asStateFlow()
    }

    /**
     * Verifica si un archivo ya existe en el almacenamiento local
     *
     * @param fileName Nombre del archivo a verificar
     * @return true si el archivo existe, false en caso contrario
     */
    fun isFileDownloaded(fileName: String): Boolean {
        val file = File(context.filesDir, fileName)
        return file.exists() && file.length() > 0
    }

    /**
     * Obtiene la ruta completa del archivo en el almacenamiento local
     *
     * @param fileName Nombre del archivo
     * @return Ruta completa del archivo
     */
    fun getLocalFilePath(fileName: String): String {
        return File(context.filesDir, fileName).absolutePath
    }

    /**
     * Descarga un archivo de audio desde una URL remota
     * Maneja el progreso de descarga y guarda el archivo localmente
     *
     * @param url URL remota del archivo a descargar
     * @param fileName Nombre con el que se guardará el archivo localmente
     * @param audioId ID único del archivo para trackear el estado
     */
    suspend fun downloadAudio(url: String, fileName: String, audioId: String) {
        withContext(Dispatchers.IO) {
            val stateFlow = _downloadStates.getOrPut(audioId) {
                MutableStateFlow(DownloadState.Idle)
            }

            try {
                // Actualizar estado a descargando
                stateFlow.value = DownloadState.Downloading(0f)

                // Crear la petición HTTP
                val request = Request.Builder()
                    .url(url)
                    .build()

                // Ejecutar la petición
                val response = httpClient.newCall(request).execute()

                if (!response.isSuccessful) {
                    throw IOException("Error en la descarga: ${response.code}")
                }

                val responseBody = response.body
                    ?: throw IOException("Cuerpo de respuesta vacío")

                // Obtener el tamaño total del archivo para calcular progreso
                val totalBytes = responseBody.contentLength()
                val inputStream = responseBody.byteStream()

                // Crear archivo de destino
                val file = File(context.filesDir, fileName)
                val outputStream = FileOutputStream(file)

                try {
                    val buffer = ByteArray(8192) // Buffer de 8KB
                    var bytesRead: Int
                    var totalBytesRead = 0L

                    // Leer y escribir el archivo en chunks, actualizando el progreso
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        outputStream.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead

                        // Actualizar progreso si conocemos el tamaño total
                        if (totalBytes > 0) {
                            val progress = totalBytesRead.toFloat() / totalBytes.toFloat()
                            stateFlow.value = DownloadState.Downloading(progress)
                        }
                    }

                    // Descarga completada exitosamente
                    stateFlow.value = DownloadState.Completed

                } finally {
                    // Cerrar streams para liberar recursos
                    inputStream.close()
                    outputStream.close()
                }

            } catch (e: Exception) {
                // Manejar errores y actualizar estado
                stateFlow.value = DownloadState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}