package com.example.terpnotes.view

import android.view.View
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.terpnotes.databinding.IncludeBottomBarBinding

/** Keeps content clear of the status bar, navigation bar and keyboard. */
fun View.padForSystemBars(top: Boolean = false, bottom: Boolean = false) {
    val baseTop = paddingTop
    val baseBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        v.updatePadding(
            top = baseTop + if (top) bars.top else 0,
            bottom = baseBottom + if (bottom) bars.bottom else 0
        )
        insets
    }
}

fun View.toast(message: String) =
    Toast.makeText(context, message, Toast.LENGTH_LONG).show()

fun IncludeBottomBarBinding.setUp(onHome: () -> Unit, onAdd: () -> Unit) {
    root.padForSystemBars(bottom = true)
    homeButton.setOnClickListener { onHome() }
    addButton.setOnClickListener { onAdd() }
}

