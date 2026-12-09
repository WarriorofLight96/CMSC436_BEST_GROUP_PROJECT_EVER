package com.example.terpnotes.view

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.terpnotes.databinding.ActivityNoteViewerBinding
import com.example.terpnotes.model.NotePage
import kotlinx.coroutines.CoroutineScope

class NoteViewerView(inflater : LayoutInflater, title : String,
    scope : CoroutineScope,
    loadPage : suspend (String, Int) -> Bitmap) {
    private val binding = ActivityNoteViewerBinding.inflate(inflater)
    val root : View = binding.root
    var onBack : () -> Unit = {}
    var onRate : (Int) -> Unit = {}

    private val adapter = NotePageAdapter(scope, loadPage)
    private var shownRating = 0

    init {
        binding.noteTitle.text = title
        binding.pagesList.layoutManager = LinearLayoutManager(root.context)
        binding.pagesList.adapter = adapter
        binding.pagesList.padForSystemBars(top = true)
        binding.topOverlay.padForSystemBars(top = true)
        binding.ratingCard.padForSystemBars(bottom = true)
        binding.backButton.setOnClickListener { onBack() }
        binding.ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) picked(rating.toInt())
        }
    }

    private fun picked(rating : Int) {
        if (rating == 0) {
            showRating(shownRating)
        } else {
            showRating(rating)
            onRate(rating)
        }
    }

    fun addPages(pages : List<NotePage>) {
        adapter.add(pages)
    }

    fun showRating(rating : Int) {
        shownRating = rating
        binding.ratingBar.rating = rating.toFloat()
        if (rating > 0) {
            binding.ratingLabel.visibility = View.GONE
        } else {
            binding.ratingLabel.visibility = View.VISIBLE
        }
    }
}