package com.example.getoutapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.getoutapp.R

/**
 * Definición de colores personalizados para el tema de la aplicación
 * Basado en Material 3 con colores específicos del diseño
 */
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF769CDF),           // Color primario: azul suave
    secondary = Color(0xFF8991A2),         // Color secundario: gris azulado
    tertiary = Color(0xFFA288A6),          // Color terciario: morado suave
    error = Color(0xFFFF5449),             // Color de error: rojo brillante
    outline = Color(0xFF919093),           // Color neutral: gris medio
    outlineVariant = Color(0xFF8E9098)     // Variante neutral: gris oscuro
)

/**
 * Fuente Bebas Neue para títulos, headlines y displays
 * Fuente condensada y llamativa para elementos principales
 */
val BebasNeueFontFamily = FontFamily(
    Font(R.font.bebas_neue_regular, FontWeight.Normal)
)

/**
 * Fuente Montserrat para body text y labels
 * Fuente legible y moderna para texto de contenido
 */
val MontserratFontFamily = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
    Font(R.font.montserrat_bold, FontWeight.Bold)
)

/**
 * Tema principal de la aplicación Get Out
 * Aplica los colores personalizados y tipografías específicas
 *
 * @param content Contenido composable que usará este tema
 */
@Composable
fun GetOutTheme(content: @Composable () -> Unit) {
    // Crear tipografía personalizada combinando las dos fuentes
    val customTypography = MaterialTheme.typography.copy(
        // Bebas Neue para elementos de display y títulos
        displayLarge = MaterialTheme.typography.displayLarge.copy(fontFamily = BebasNeueFontFamily),
        displayMedium = MaterialTheme.typography.displayMedium.copy(fontFamily = BebasNeueFontFamily),
        displaySmall = MaterialTheme.typography.displaySmall.copy(fontFamily = BebasNeueFontFamily),
        headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontFamily = BebasNeueFontFamily),
        headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontFamily = BebasNeueFontFamily),
        headlineSmall = MaterialTheme.typography.headlineSmall.copy(fontFamily = BebasNeueFontFamily),
        titleLarge = MaterialTheme.typography.titleLarge.copy(fontFamily = BebasNeueFontFamily),
        titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = BebasNeueFontFamily),
        titleSmall = MaterialTheme.typography.titleSmall.copy(fontFamily = BebasNeueFontFamily),

        // Montserrat para body text y labels
        bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = MontserratFontFamily),
        bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontFamily = MontserratFontFamily),
        bodySmall = MaterialTheme.typography.bodySmall.copy(fontFamily = MontserratFontFamily),
        labelLarge = MaterialTheme.typography.labelLarge.copy(fontFamily = MontserratFontFamily),
        labelMedium = MaterialTheme.typography.labelMedium.copy(fontFamily = MontserratFontFamily),
        labelSmall = MaterialTheme.typography.labelSmall.copy(fontFamily = MontserratFontFamily)
    )

    // Aplicar el tema con colores y tipografía personalizados
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = customTypography,
        content = content
    )
}