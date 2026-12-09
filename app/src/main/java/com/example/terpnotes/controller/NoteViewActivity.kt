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
import com.example.terpnotes.model.NotePage
import com.example.terpnotes.model.UserSession
import com.example.terpnotes.view.NoteViewerView
import com.example.terpnotes.view.toast
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class NoteViewActivity : AppCompatActivity() {
    private lateinit var ui : NoteViewerView
    private var noteId = 0
    private var savedRating = 0

    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        val title = intent.getStringExtra(EXTRA_TITLE) ?: ""
        val fileUrls = intent.getStringArrayListExtra(EXTRA_FILE_URLS) ?: arrayListOf()
        noteId = intent.getIntExtra(EXTRA_NOTE_ID, 0)

        val width = resources.displayMetrics.widthPixels

        ui = NoteViewerView(layoutInflater, title, lifecycleScope) { url, index ->
            NoteFiles.loadPage(applicationContext, url, index, width)
        }
        setContentView(ui.root)
        ui.onBack = { finish() }
        ui.onRate = { stars -> saveRating(stars) }
        val email = UserSession(this).getEmail()
        savedRating = LocalUserData(this).getRating(email, noteId)
        if (savedRating > 0) {
            ui.showRating(savedRating)
        }
        loadPages(fileUrls)
    }

    private fun saveRating(stars : Int) {
        val email = UserSession(this).getEmail()
        if (email.isEmpty()) {
            ui.root.toast("Please sign in first")
            ui.showRating(savedRating)
            return
        }

        lifecycleScope.launch {
            try {
                withContext(NonCancellable) {
                    NoteApi.rate(noteId, email, stars)
                    LocalUserData(applicationContext).saveRating(email, noteId, stars)
                }
                savedRating = stars
            } catch (e : CancellationException) {
                throw e
            } catch (e : Exception) {
                Log.e("NoteView", "Could not save rating", e)
                ui.root.toast("Could not save your rating")
                ui.showRating(savedRating)
            }
        }
    }

    private fun loadPages(urls : List<String>) {
        lifecycleScope.launch {
            for (url in urls) {
                try {
                    val count = NoteFiles.pageCount(applicationContext, url)
                    ui.addPages(List(count) { index -> NotePage(url, index) })
                } catch (e : CancellationException) {
                    throw e
                } catch (e : Exception) {
                    Log.e("NoteView", "Could not open $url", e)
                }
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