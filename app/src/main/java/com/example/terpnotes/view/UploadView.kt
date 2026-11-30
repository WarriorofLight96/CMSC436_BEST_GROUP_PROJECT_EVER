package com.example.terpnotes.view

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import com.example.terpnotes.R
import com.example.terpnotes.databinding.ActivityUploadBinding
import androidx.appcompat.app.AlertDialog

class UploadView(inflater: LayoutInflater, private val classes: List<String>) {
    private val binding = ActivityUploadBinding.inflate(inflater)
    val root: View = binding.root

    var onPickImage: () -> Unit = {}
    var onPost: () -> Unit = {}
    var onHome: () -> Unit = {}

    val selectedClass: String get() = classes[binding.classSpinner.selectedItemPosition]
    val title: String get() = binding.titleInput.text.toString().trim()

    init {
        val adapter = ArrayAdapter(root.context, R.layout.item_spinner, classes)
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown)
        binding.classSpinner.adapter = adapter
        binding.topBar.root.padForSystemBars(top = true)
        binding.bottomBar.setUp({ onHome() }, {})  // already on the upload screen
        binding.pickArea.setOnClickListener { onPickImage() }
        binding.postButton.setOnClickListener { onPost() }
        binding.bottomBar.addButton.isSelected = true
    }

    fun selectClass(code: String) {
        val index = classes.indexOf(code)
        if (index >= 0) binding.classSpinner.setSelection(index)
    }

    fun showPreview(bitmap: Bitmap) {
        binding.preview.setImageBitmap(bitmap)
        binding.pickPrompt.isVisible = false
    }

    fun setBusy(busy: Boolean) {
        binding.postButton.isEnabled = !busy
        binding.pickArea.isEnabled = !busy
        binding.uploading.isVisible = busy
    }

    fun showSelection(count: Int) {
        binding.pickPrompt.text =
            if (count == 1) "1 file selected" else "$count files selected"
    }

    fun askSource(onPhotos: () -> Unit, onPdfs: () -> Unit) {
        AlertDialog.Builder(root.context)
            .setTitle("Add from")
            .setItems(arrayOf("Photo gallery", "PDF files")) { _, which ->
                if (which == 0) onPhotos() else onPdfs()
            }
            .show()
    }
}