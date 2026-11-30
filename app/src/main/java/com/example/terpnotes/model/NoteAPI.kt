package com.example.terpnotes.model

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class ServerNote(
    val id: Int,
    val classCode: String,
    val title: String,
    val authorEmail: String,
    val createdAt: String,
    val averageRating: Float,   // 0 if nobody has rated it
    val ratingCount: Int,
    val fileUrls: List<String>  // in upload order, each ends in .jpg (pngs converted) or .pdf
)

/** Call these from a coroutine. They throw IOException or JSONException on failure. */
object NoteApi {
    private const val BASE_URL =
        "http://jlee9303.cmsc424-2601.cs.umd.edu/terpnotes"

    /** Newest notes first. */
    suspend fun fetchNotes(classCode: String): List<ServerNote> =
        withContext(Dispatchers.IO) {
            val query = URLEncoder.encode(classCode, "UTF-8")
            val notes = request("$BASE_URL/notes.php?class_code=$query")
                .getJSONArray("notes")
            List(notes.length()) { i ->
                val note = notes.getJSONObject(i)
                val files = note.getJSONArray("files")
                ServerNote(
                    id = note.getInt("id"),
                    classCode = note.getString("class_code"),
                    title = note.getString("title"),
                    authorEmail = note.getString("author_email"),
                    createdAt = note.getString("created_at"),
                    averageRating = note.getDouble("average_rating").toFloat(),
                    ratingCount = note.getInt("rating_count"),
                    fileUrls = List(files.length()) {
                        "$BASE_URL/uploads/${files.getString(it)}"
                    }
                )
            }
        }

    /** For .jpg files only. */
    suspend fun fetchImage(url: String): Bitmap = withContext(Dispatchers.IO) {
        val connection = open(url)
        try {
            if (connection.responseCode != 200) {
                throw IOException("Server error ${connection.responseCode}")
            }
            val bytes = connection.inputStream.use { it.readBytes() }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ?: throw IOException("Not an image")
        } finally {
            connection.disconnect()
        }
    }

    /** stars is 1-5. Rating the same note again replaces the earlier rating. */
    suspend fun rate(noteId: Int, email: String, stars: Int) {
        withContext(Dispatchers.IO) {
            val body = "note_id=$noteId&stars=$stars&rater_email=" +
                    URLEncoder.encode(email, "UTF-8")
            request("$BASE_URL/rate.php", body)
        }
    }

    private fun open(url: String): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 60_000
        return connection
    }

    private fun request(url: String, body: String? = null): JSONObject {
        val connection = open(url)
        try {
            if (body != null) {
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type", "application/x-www-form-urlencoded"
                )
                connection.outputStream.use { it.write(body.toByteArray()) }
            }
            val code = connection.responseCode
            val stream = if (code < 400) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (!text.startsWith("{")) throw IOException("Server error $code")

            val json = JSONObject(text)
            if (!json.optBoolean("ok")) throw IOException(json.optString("error"))
            return json
        } finally {
            connection.disconnect()
        }
    }
}