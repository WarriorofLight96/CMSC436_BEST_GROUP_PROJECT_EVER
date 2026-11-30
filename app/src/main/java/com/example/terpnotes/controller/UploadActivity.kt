package com.example.terpnotes.controller

import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.terpnotes.model.NoteUploader
import com.example.terpnotes.view.UploadView
import com.example.terpnotes.view.toast
import kotlinx.coroutines.launch
import androidx.activity.result.PickVisualMediaRequest

class UploadActivity : AppCompatActivity() {
    private lateinit var ui: UploadView
    private var fileUris = listOf<Uri>()

    private val photoPicker = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris -> useFiles(uris) }

    private val pdfPicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> useFiles(uris) }

    private fun useFiles(uris: List<Uri>) {
        if (uris.isNotEmpty()) {
            fileUris = uris
            ui.showSelection(uris.size)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        ui = UploadView(layoutInflater, listOf("CMSC424", "CMSC436", "CMSC451"))
        setContentView(ui.root)

        ui.onPickImage = {
            ui.askSource(
                onPhotos = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onPdfs = { pdfPicker.launch(arrayOf("application/pdf")) }
            )
        }
        ui.onPost = { post() }
        ui.onHome = { finish() }

        savedInstanceState?.getStringArrayList("uris")?.let { saved ->
            fileUris = saved.map { Uri.parse(it) }
            if (fileUris.isNotEmpty()) ui.showSelection(fileUris.size)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList("uris", ArrayList(fileUris.map { it.toString() }))
    }

    private fun post() {
        val uris = fileUris
        if (ui.title.isEmpty() || uris.isEmpty()) {
            ui.root.toast("Add a title and a file first")
            return
        }
        ui.setBusy(true)
        lifecycleScope.launch {
            try {
                NoteUploader.upload(contentResolver, ui.selectedClass, ui.title, uris)
                ui.root.toast("Note posted")
                finish()
            } catch (e: Exception) {
                ui.root.toast("Upload failed: ${e.message}")
                ui.setBusy(false)
            }
        }
    }
}