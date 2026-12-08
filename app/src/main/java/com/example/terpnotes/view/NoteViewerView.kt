package com.example.terpnotes.view

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import com.example.terpnotes.R
import com.example.terpnotes.databinding.ActivityNoteViewerBinding
import kotlin.math.roundToInt

class NoteViewerView(inflater: LayoutInflater, title: String) {
    private val binding = ActivityNoteViewerBinding.inflate(inflater)
    val root: View = binding.root
    var onBack: () -> Unit = {}
    var onRate: (Int) -> Unit = {}

    private var shownRating = 0

    init {
        binding.noteTitle.text = title
        binding.topOverlay.padForSystemBars(top = true)
        binding.backButton.setOnClickListener { onBack() }

        binding.ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) picked(rating.toInt())
        }
    }

    fun showImage(bitmap: Bitmap) {
        binding.noteImage.setImageBitmap(bitmap)
    }

    private fun picked(rating: Int) {
        if (rating == 0) {
            showRating(shownRating)
        } else {
            showRating(rating)
            onRate(rating)
        }
    }

    fun showRating(rating: Int) {
        shownRating = rating
        binding.ratingBar.rating = rating.toFloat()
        if (rating > 0) {
            binding.ratingLabel.visibility = View.GONE
        } else {
            binding.ratingLabel.visibility = View.VISIBLE
        }
    }
}