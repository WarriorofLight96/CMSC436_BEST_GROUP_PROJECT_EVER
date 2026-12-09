package com.example.terpnotes.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URL

data class NotePage(val url : String, val index : Int)

object NoteFiles {

    suspend fun loadPreview(context : Context, url : String, width : Int): Bitmap =
        loadPage(context, url, 0, width)

    suspend fun pageCount(context : Context, url : String) : Int =
        withContext(Dispatchers.IO) {
            if (isPdf(url)) withRenderer(context, url) { renderer -> renderer.pageCount }
            else 1
        }

    suspend fun loadPage(context : Context, url : String, index : Int, width : Int): Bitmap =
        withContext(Dispatchers.IO) {
            val bitmap =
                if (isPdf(url)) renderPage(context, url, index, width)
                else NoteApi.fetchImage(url)

            if (bitmap.width <= width) bitmap
            else bitmap.scale(width, bitmap.height * width / bitmap.width)
        }

    private fun isPdf(url : String) = url.endsWith(".pdf", ignoreCase = true)

    private fun renderPage(context : Context, url : String, index : Int, width : Int) : Bitmap =
        withRenderer(context, url) { renderer ->
            renderer.openPage(index).use { page ->
                val bitmap = createBitmap(width, width * page.height / page.width)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        }

    private fun <T> withRenderer(context : Context, url : String, block : (PdfRenderer) -> T) : T {
        val file = File(context.cacheDir, "${url.hashCode()}.pdf")
        try {
            if (!file.exists()) download(context, url, file)

            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer -> block(renderer) }
            }
        } catch (e : Exception) {
            file.delete()
            throw IOException("Could not load the pdf", e)
        }
    }

    private fun download(context : Context, url : String, file : File) {
        val temp = File.createTempFile("note", ".part", context.cacheDir)
        try {
            val connection = URL(url).openConnection()
            connection.connectTimeout = 15_000
            connection.readTimeout = 60_000
            connection.getInputStream().use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            temp.renameTo(file)
        } finally {
            temp.delete()
        }
    }
}