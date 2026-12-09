package com.example.terpnotes.controller

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.terpnotes.MainActivity
import com.example.terpnotes.model.NoteApi
import com.example.terpnotes.model.ServerNote
import com.example.terpnotes.view.ClassNotesView
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import com.example.terpnotes.model.NoteFiles

class ClassNotesActivity : AppCompatActivity() {
    private lateinit var ui: ClassNotesView
    private var classCode = ""

    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        classCode = intent.getStringExtra(EXTRA_CLASS_CODE) ?: ""
        val previewWidth = (resources.displayMetrics.widthPixels * 0.75).toInt()

        ui = ClassNotesView(layoutInflater, classCode, lifecycleScope) { url ->
            NoteFiles.loadPreview(applicationContext, url, previewWidth)
        }

        setContentView(ui.root)

        ui.onHome = {startActivity(
            Intent(this,
                MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
        ui.onAdd = {startActivity(Intent(this, UploadActivity::class.java))}
        ui.onOpenNote = { note ->
            if (note.fileUrls.isNotEmpty()) {
                startActivity(
                    Intent(this, NoteViewActivity::class.java)
                        .putExtra(NoteViewActivity.EXTRA_NOTE_ID, note.id)
                        .putExtra(NoteViewActivity.EXTRA_TITLE, note.title)
                        .putStringArrayListExtra(
                            NoteViewActivity.EXTRA_FILE_URLS, ArrayList(note.fileUrls)
                        ).putExtra(NoteViewActivity.EXTRA_AVERAGE_RATING, note.averageRating)
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes(classCode)
    }

    fun loadNotes(classCode : String) {
        lifecycleScope.launch {
            try {
                var notes = NoteApi.fetchNotes(classCode) as ArrayList<ServerNote>
                Log.w("ClassNotes", "$classCode has ${notes.size} notes")
                ui.showNotes(notes)
                for (note in notes) {
                    Log.w("ClassNotes", "id=${note.id} title=${note.title} author=${note.authorEmail} " +
                            "rating=${note.averageRating} (${note.ratingCount}) files=${note.fileUrls}")
                }
            } catch (e : CancellationException) {
                throw e
            } catch (e : Exception) {
                Log.e("ClassNotes", "Invalid class", e)
            }
        }
    }
    companion object {
        const val EXTRA_CLASS_CODE = "class_code"
    }
}