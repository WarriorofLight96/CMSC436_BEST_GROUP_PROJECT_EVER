package com.example.terpnotes.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.graphics.scale
import java.io.File
import java.net.URL
import androidx.core.graphics.createBitmap
import java.io.IOException

object NoteFiles {

    suspend fun loadPreview(context: Context, url: String, width: Int): Bitmap =
        withContext(Dispatchers.IO) {
            val bitmap =
                if (url.endsWith(".pdf", ignoreCase = true)) renderFirstPage(context, url, width)
                else NoteApi.fetchImage(url)

            if (bitmap.width <= width) bitmap
            else bitmap.scale(width, bitmap.height * width / bitmap.width)
        }

    private fun renderFirstPage(context: Context, url: String, width: Int): Bitmap {
        val file = File(context.cacheDir, "${url.hashCode()}.pdf")
        try {
            if (!file.exists()) {
                val connection = URL(url).openConnection()
                connection.connectTimeout = 15_000
                connection.readTimeout = 60_000
                connection.getInputStream().use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
            }

            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use {
                descriptor -> PdfRenderer(descriptor).use { renderer ->
                    renderer.openPage(0).use { page ->
                        val bitmap = createBitmap(width, width * page.height / page.width)
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null,
                            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        return bitmap
                    }
                }
            }
        } catch (e: Exception) {
            file.delete()
            throw IOException("Could not load the pdf", e)
        }
    }
}