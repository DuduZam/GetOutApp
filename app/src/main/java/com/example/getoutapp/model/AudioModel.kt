package com.example.getoutapp.model

/**
 * Modelo de datos que representa un archivo de audio con su información básica
 *
 * @param id Identificador único del archivo de audio
 * @param title Título que se mostrará en el botón de la interfaz
 * @param googleDriveFileId ID del archivo en Google Drive para construir la URL de descarga
 * @param fileName Nombre del archivo que se guardará localmente en el dispositivo
 */
data class AudioModel(
    val id: String,
    val title: String,
    val googleDriveFileId: String,
    val fileName: String
) {
    /**
     * Construye la URL completa de descarga de Google Drive usando el ID del archivo
     *
     * @return URL completa para descargar el archivo MP3 desde Google Drive
     */
    fun getDownloadUrl(): String {
        return "https://docs.google.com/uc?export=download&id=$googleDriveFileId"
    }
}