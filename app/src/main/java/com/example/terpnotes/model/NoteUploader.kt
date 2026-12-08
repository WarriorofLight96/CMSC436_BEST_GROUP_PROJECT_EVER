package com.example.terpnotes.model

import android.content.ContentResolver
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object NoteUploader {
    private const val UPLOAD_URL =
        "http://jlee9303.cmsc424-2601.cs.umd.edu/terpnotes/upload.php"
    private const val MAX_FILES = 10
    private const val MAX_BYTES = 20 * 1024 * 1024

    private class NoteFile(val name: String, val type: String, val bytes: ByteArray)

    suspend fun upload(
        resolver: ContentResolver,
        classCode: String,
        title: String,
        uris: List<Uri>,
        email: String
    ): Int = withContext(Dispatchers.IO) {
        if (uris.size > MAX_FILES) throw IOException("Choose $MAX_FILES files or fewer")

        var total = 0
        val files = uris.map { uri ->
            val file = read(resolver, uri)
            total += file.bytes.size
            if (total > MAX_BYTES) throw IOException("Files must total 20 MB or less")
            file
        }
        val fields = mapOf(
            "class_code" to classCode,
            "title" to title,
            // Use the signed-in user's email once login is ready
            "author_email" to email
        )
        post(fields, files)
    }

    private fun read(resolver: ContentResolver, uri: Uri): NoteFile {
        if (resolver.getType(uri) == "application/pdf") {
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IOException("Could not read file")
            return NoteFile("note.pdf", "application/pdf", bytes)
        }
        val bytes = ImageCodec.encode(resolver, uri, 2000, 900_000)
        return NoteFile("note.jpg", "image/jpeg", bytes)
    }

    private fun post(fields: Map<String, String>, files: List<NoteFile>): Int {
        val boundary = "TerpNotes" + UUID.randomUUID()
        val connection = URL(UPLOAD_URL).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 15_000
            connection.readTimeout = 120_000
            connection.setRequestProperty(
                "Content-Type", "multipart/form-data; boundary=$boundary"
            )

            connection.outputStream.use { out ->
                fun write(text: String) {
                    out.write(text.toByteArray())
                }
                for ((name, value) in fields) {
                    write("--$boundary\r\n")
                    write("Content-Disposition: form-data; name=\"$name\"\r\n\r\n")
                    write("$value\r\n")
                }
                for (file in files) {
                    write("--$boundary\r\n")
                    write("Content-Disposition: form-data; name=\"files[]\"; filename=\"${file.name}\"\r\n")
                    write("Content-Type: ${file.type}\r\n\r\n")
                    out.write(file.bytes)
                    write("\r\n")
                }
                write("--$boundary--\r\n")
            }

            val code = connection.responseCode
            val stream = if (code < 400) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (!text.startsWith("{")) throw IOException("Server error $code")

            val json = JSONObject(text)
            if (!json.optBoolean("ok")) throw IOException(json.optString("error"))
            return json.getInt("id")
        } finally {
            connection.disconnect()
        }
    }
}