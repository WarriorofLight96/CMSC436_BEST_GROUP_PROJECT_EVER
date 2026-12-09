package com.example.terpnotes.view

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.terpnotes.R
import com.example.terpnotes.databinding.ActivityClassNotesBinding
import com.example.terpnotes.model.ServerNote
import kotlinx.coroutines.CoroutineScope

class ClassNotesView(inflater : LayoutInflater, classCode: String,
                     scope : CoroutineScope,
                     loadPreview: suspend (String) -> Bitmap) {
    private val binding = ActivityClassNotesBinding.inflate(inflater)
    val root: View = binding.root
    var onHome: () -> Unit = {}
    var onAdd: () -> Unit = {}
    var onOpenNote: (ServerNote) -> Unit = {}

    private val adapter = NoteCardAdapter(scope, loadPreview) { note -> onOpenNote(note) }

    init {
        binding.classTitle.text = classCode
        binding.notesList.layoutManager = LinearLayoutManager(root.context)
        binding.notesList.adapter = adapter
        binding.topBar.root.padForSystemBars(top = true)
        binding.bottomBar.setUp({ onHome() }, { onAdd() })
        binding.bottomBar.root.setBackgroundColor(
            root.context.getColor(R.color.terp_bottom_bar)
        )
    }

    fun showNotes(notes : ArrayList<ServerNote>) {
        adapter.submit(notes)
        binding.message.text = "No notes yet"
        binding.message.visibility = if (notes.isEmpty()) View.VISIBLE else View.GONE
    }
}