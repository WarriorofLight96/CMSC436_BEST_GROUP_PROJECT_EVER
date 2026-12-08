package com.example.terpnotes.view

import android.graphics.Bitmap
import android.util.LruCache
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.terpnotes.model.ServerNote
import com.example.terpnotes.databinding.ItemNoteBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class NoteCardAdapter(private val scope: CoroutineScope,
                      private val loadPreview: suspend (String) -> Bitmap,
                      private val onOpen: (ServerNote) -> Unit) :
    RecyclerView.Adapter<NoteCardAdapter.Holder>() {
    private var notes = arrayListOf<ServerNote>()

    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount / 1024
    }

    class Holder(val binding : ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        var job : Job? = null
    }

    fun submit(newNotes: ArrayList<ServerNote>) {
        notes = newNotes
        notifyDataSetChanged()
    }

    override fun getItemCount() = notes.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val note = notes[position]
        holder.binding.noteTitle.text = note.title
        holder.binding.authorEmail.text = note.authorEmail
        holder.binding.ratingText.text = "%.1f (%d)".format(note.averageRating, note.ratingCount)
        holder.binding.notePreview.setOnClickListener { onOpen(note) }
        showPreview(holder, note.fileUrls.firstOrNull())
    }

    private fun showPreview(holder: Holder, url: String?) {
        val binding = holder.binding
        holder.job?.cancel()

        if (url == null) {
            binding.notePreview.setImageDrawable(null)
            binding.previewStatus.text = "No file"
            binding.previewStatus.visibility = View.VISIBLE
            return
        }

        val cached = cache.get(url)
        if (cached != null) {
            binding.notePreview.setImageBitmap(cached)
            binding.previewStatus.visibility = View.GONE
            return
        }

        binding.notePreview.setImageDrawable(null)
        binding.previewStatus.text = "Loading..."
        binding.previewStatus.visibility = View.VISIBLE

        holder.job = scope.launch {
            try {
                val bitmap = loadPreview(url)
                cache.put(url, bitmap)
                binding.notePreview.setImageBitmap(bitmap)
                binding.previewStatus.visibility = View.GONE
            } catch (e: CancellationException) {
                throw e  // the card was reused or the screen closed
            } catch (e: Exception) {
                binding.previewStatus.text = "Preview unavailable"
            }
        }
    }

    override fun onViewRecycled(holder: Holder) {
        holder.job?.cancel()
        super.onViewRecycled(holder)
    }

}