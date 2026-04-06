package com.example.getoutapp.service

import android.content.Context
import android.media.MediaPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Servicio encargado de reproducir archivos de audio locales
 * Maneja múltiples instancias de MediaPlayer para permitir reproducción simultánea
 */
class AudioPlayer(private val context: Context) {

    // Lista de MediaPlayers activos para manejar múltiples reproducciones simultáneas
    private val mediaPlayers = mutableListOf<MediaPlayer>()

    /**
     * Reproduce un archivo de audio desde una ruta local
     * Cada reproducción crea una nueva instancia de MediaPlayer
     * permitiendo que múltiples sonidos se reproduzcan simultáneamente
     *
     * @param filePath Ruta completa del archivo de audio a reproducir
     */
    suspend fun playAudio(filePath: String) {
        withContext(Dispatchers.IO) {
            try {
                // Crear nueva instancia de MediaPlayer para esta reproducción
                val mediaPlayer = MediaPlayer().apply {
                    // Configurar la fuente del audio
                    setDataSource(filePath)

                    // Configurar listener para limpiar recursos cuando termine la reproducción
                    setOnCompletionListener { player ->
                        // Remover de la lista de players activos
                        mediaPlayers.remove(player)
                        // Liberar recursos del MediaPlayer
                        player.release()
                    }

                    // Configurar listener para manejar errores durante la reproducción
                    setOnErrorListener { player, what, extra ->
                        // Remover de la lista y liberar recursos en caso de error
                        mediaPlayers.remove(player)
                        player.release()
                        true // Indica que el error fue manejado
                    }
                }

                // Añadir a la lista de players activos
                mediaPlayers.add(mediaPlayer)

                // Preparar el MediaPlayer de forma síncrona
                mediaPlayer.prepare()

                // Iniciar la reproducción
                mediaPlayer.start()

            } catch (e: IOException) {
                // Manejar errores de E/O (archivo no encontrado, formato inválido, etc.)
                e.printStackTrace()
            } catch (e: Exception) {
                // Manejar cualquier otro tipo de error
                e.printStackTrace()
            }
        }
    }

    /**
     * Libera todos los recursos de MediaPlayer activos
     * Debe llamarse cuando se destruya la actividad o se cierre la aplicación
     */
    fun releaseAll() {
        mediaPlayers.forEach { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
                player.release()
            } catch (e: Exception) {
                // Ignorar errores durante la liberación
                e.printStackTrace()
            }
        }
        mediaPlayers.clear()
    }
}