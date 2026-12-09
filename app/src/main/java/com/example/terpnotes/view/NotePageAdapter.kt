package com.example.terpnotes.view

import android.graphics.Bitmap
import android.util.LruCache
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.terpnotes.databinding.ItempageBinding
import com.example.terpnotes.model.NotePage
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class NotePageAdapter(private val scope : CoroutineScope,
    private val loadPage : suspend (String, Int) -> Bitmap
) : RecyclerView.Adapter<NotePageAdapter.Holder>() {
    private val pages = arrayListOf<NotePage>()

    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
    ) {
        override fun sizeOf(key : String, value : Bitmap) = value.byteCount / 1024
    }

    class Holder(val binding : ItempageBinding) : RecyclerView.ViewHolder(binding.root) {
        var job: Job? = null
    }

    fun add(newPages : List<NotePage>) {
        val start = pages.size
        pages.addAll(newPages)
        notifyItemRangeInserted(start, newPages.size)
    }

    override fun getItemCount() = pages.size

    override fun onCreateViewHolder(parent : ViewGroup, viewType : Int): Holder =
        Holder(ItempageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder : Holder, position : Int) {
        val page = pages[position]
        val image = holder.binding.pageImage
        val key = "${page.url}#${page.index}"
        holder.job?.cancel()

        val cached = cache.get(key)
        if (cached != null) {
            show(image, cached)
            return
        }

        image.setImageDrawable(null)
        image.minimumHeight = image.resources.displayMetrics.widthPixels * 3 / 2

        holder.job = scope.launch {
            try {
                val bitmap = loadPage(page.url, page.index)
                cache.put(key, bitmap)
                show(image, bitmap)
            } catch (e : CancellationException) {
                throw e
            } catch (e : Exception) {
                Log.e("NotePages", "Could not load page ${page.index} of ${page.url}", e)
            }
        }
    }

    private fun show(image : ImageView, bitmap : Bitmap) {
        image.minimumHeight = 0
        image.setImageBitmap(bitmap)
    }

    override fun onViewRecycled(holder : Holder) {
        holder.job?.cancel()
        super.onViewRecycled(holder)
    }
}