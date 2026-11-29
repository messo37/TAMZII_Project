package com.servicetracker.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object PhotoStorage {

    fun createImageFile(context: Context): File {
        val dir = File(context.filesDir, "photos")
        dir.mkdirs()
        return File(dir, "IMG_${System.currentTimeMillis()}.jpg")
    }

    fun uriFor(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun loadBitmap(path: String?): Bitmap? {
        if (path == null) return null
        return try {
            val source = ImageDecoder.createSource(File(path))
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.setTargetSampleSize(4)
            }
        } catch (e: Exception) {
            null
        }
    }

    fun delete(path: String?) {
        if (path != null) {
            File(path).delete()
        }
    }
}