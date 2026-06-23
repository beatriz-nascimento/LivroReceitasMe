package com.dhiego.livroreceitas.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.io.ByteArrayOutputStream

/**
 * Image helpers for storing photos as Base64 text inside Firestore
 *
 * Firestore caps a document at ~1 MB, so we downscale and compress the image
 * until its Base64 text comfortably fits.
 */
object ImageUtils {
    private const val MAX_DIM = 1024          // longest side, in pixels
    private const val MAX_BASE64_CHARS = 700_000  // well under Firestore's 1 MB doc limit

    /** Reads a picked image and returns compressed Base64, or null if it can't fit. */
    fun encodeImageToBase64(context: Context, uri: Uri): String? {
        val original = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return null

        val scaled = downscale(original, MAX_DIM)
        var quality = 80
        var base64 = Base64.encodeToString(compress(scaled, quality), Base64.NO_WRAP)
        while (base64.length > MAX_BASE64_CHARS && quality > 30) {
            quality -= 15
            base64 = Base64.encodeToString(compress(scaled, quality), Base64.NO_WRAP)
        }
        return if (base64.length > MAX_BASE64_CHARS) null else base64
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            null
        }
    }

    private fun downscale(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val ratio = w.toFloat() / h.toFloat()
        val newW: Int
        val newH: Int
        if (w >= h) {
            newW = maxDim; newH = (maxDim / ratio).toInt()
        } else {
            newH = maxDim; newW = (maxDim * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun compress(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }
}

@Composable
fun RecipePhoto(base64: String, contentDescription: String?, modifier: Modifier) {
    val bitmap = remember(base64) { ImageUtils.decodeBase64ToBitmap(base64) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
