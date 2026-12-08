package com.example.terpnotes.controller

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.terpnotes.model.LocalUserData
import com.example.terpnotes.model.NoteApi
import com.example.terpnotes.model.NoteFiles
import com.example.terpnotes.model.UserSession
import com.example.terpnotes.view.NoteViewerView
import com.example.terpnotes.view.toast
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class NoteViewActivity : AppCompatActivity() {
    private lateinit var ui: NoteViewerView
    private var noteId = 0
    private var savedRating = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        val title = intent.getStringExtra(EXTRA_TITLE) ?: ""
        val fileUrls = intent.getStringArrayListExtra(EXTRA_FILE_URLS) ?: arrayListOf()
        noteId = intent.getIntExtra(EXTRA_NOTE_ID, 0)

        ui = NoteViewerView(layoutInflater, title)
        setContentView(ui.root)

        ui.onBack = { finish() }
        ui.onRate = { stars -> saveRating(stars) }

        val email = UserSession(this).getEmail()
        savedRating = LocalUserData(this).getRating(email, noteId)
        if (savedRating > 0) {
            ui.showRating(savedRating)
        }
        loadImage(fileUrls.firstOrNull())
    }

    private fun saveRating(stars: Int) {
        val email = UserSession(this).getEmail()
        lifecycleScope.launch {
            try {
                withContext(NonCancellable) {
                    NoteApi.rate(noteId, email, stars)
                    LocalUserData(applicationContext).saveRating(email, noteId, stars)
                }
                savedRating = stars
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NoteView", "Could not save rating", e)
                ui.showRating(savedRating)
            }
        }
    }

    private fun loadImage(url: String?) {
        if (url == null) {
            return
        }
        val width = resources.displayMetrics.widthPixels

        lifecycleScope.launch {
            try {
                ui.showImage(NoteFiles.loadPreview(applicationContext, url, width))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NoteView", "Could not load $url", e)
            }
        }
    }

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_FILE_URLS = "file_urls"
        const val EXTRA_AVERAGE_RATING = "average_rating"
    }
}