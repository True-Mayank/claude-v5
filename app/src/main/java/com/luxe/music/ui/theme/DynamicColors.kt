package com.luxe.music.ui.theme

import android.graphics.Bitmap
import android.graphics.Color
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DynamicColors {

    suspend fun extractFromBitmap(bitmap: Bitmap): PaletteColors = withContext(Dispatchers.IO) {
        val palette = Palette.from(bitmap).generate()
        PaletteColors(
            vibrant = palette.vibrantSwatch?.rgb,
            vibrantLight = palette.lightVibrantSwatch?.rgb,
            vibrantDark = palette.darkVibrantSwatch?.rgb,
            muted = palette.mutedSwatch?.rgb,
            mutedLight = palette.lightMutedSwatch?.rgb,
            mutedDark = palette.darkMutedSwatch?.rgb
        )
    }

    data class PaletteColors(
        val vibrant: Int? = null,
        val vibrantLight: Int? = null,
        val vibrantDark: Int? = null,
        val muted: Int? = null,
        val mutedLight: Int? = null,
        val mutedDark: Int? = null
    ) {
        fun toCssVariables(): String {
            return buildString {
                vibrant?.let { append("--dyn-vibrant: ${toRgbString(it)};") }
                vibrantLight?.let { append("--dyn-vibrant-light: ${toRgbString(it)};") }
                vibrantDark?.let { append("--dyn-vibrant-dark: ${toRgbString(it)};") }
                muted?.let { append("--dyn-muted: ${toRgbString(it)};") }
                mutedLight?.let { append("--dyn-muted-light: ${toRgbString(it)};") }
                mutedDark?.let { append("--dyn-muted-dark: ${toRgbString(it)};") }
            }
        }

        private fun toRgbString(color: Int): String {
            return "rgb(${Color.red(color)}, ${Color.green(color)}, ${Color.blue(color)})"
        }
    }
}