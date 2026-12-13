package com.alan.asistenciaqr.ui.admin

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

/**
 * Genera la imagen del QR a partir de un texto, con ZXing.
 * Se ejecuta en memoria, sin red y sin guardar archivos.
 */
fun generarQrBitmap(texto: String, tamanioPx: Int = 512): Bitmap {
    val matriz: BitMatrix = MultiFormatWriter().encode(
        texto,
        BarcodeFormat.QR_CODE,
        tamanioPx,
        tamanioPx
    )
    val bitmap = Bitmap.createBitmap(tamanioPx, tamanioPx, Bitmap.Config.RGB_565)
    for (x in 0 until tamanioPx) {
        for (y in 0 until tamanioPx) {
            // BitMatrix no tiene operador [x, y] en Kotlin: se usa get(x, y).
            bitmap.setPixel(x, y, if (matriz.get(x, y)) Color.BLACK else Color.WHITE)
        }
    }
    return bitmap
}

/** Versión para Compose: recuerda el bitmap mientras el texto no cambie. */
@Composable
fun rememberQrImageBitmap(texto: String): ImageBitmap {
    return remember(texto) { generarQrBitmap(texto).asImageBitmap() }
}
