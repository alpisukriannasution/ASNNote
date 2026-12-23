package com.asnproject.asnnote.recyclerview.viewholder

import android.text.format.DateUtils
import android.view.View
import android.widget.TextView
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.R
import com.asnproject.asnnote.databinding.RecyclerBaseNoteBinding
import com.asnproject.asnnote.miscellaneous.applySpans
import com.asnproject.asnnote.recyclerview.ItemListener
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.room.ListItem
import com.asnproject.asnnote.room.SpanRepresentation
import com.asnproject.asnnote.room.Type
import kotlin.math.abs

class BaseNoteVH(
    private val binding: RecyclerBaseNoteBinding,
    listener: ItemListener
) : RecyclerView.ViewHolder(binding.root) {

    init {
        binding.root.setOnClickListener {
            listener.onClick(adapterPosition)
        }

        binding.root.setOnLongClickListener {
            listener.onLongClick(adapterPosition)
            true
        }
    }

    fun updateCheck(checked: Boolean) {
        binding.root.isChecked = checked
    }

    fun bind(baseNote: BaseNote, checked: Boolean) {
        updateCheck(checked)

        when (baseNote.type) {
            Type.NOTE -> bindNote(baseNote.body, baseNote.spans)
            Type.LIST -> bindList(baseNote.items)
        }

        binding.Date.text = formatDate(baseNote.timestamp)

        binding.Title.text = baseNote.title
        binding.Title.isVisible = baseNote.title.isNotEmpty()

        if (isEmpty(baseNote)) {
            binding.Title.setText(getEmptyMessage(baseNote))
            binding.Title.visibility = View.VISIBLE
        }
    }

    private fun bindNote(body: String, spans: List<SpanRepresentation>) {
        binding.LinearLayout.visibility = View.GONE

        // Kartu hanya menampilkan 8 baris; teks panjang tidak perlu diukur seluruhnya.
        val preview = body.take(MAX_PREVIEW_CHARS)
        binding.Note.text = if (spans.isEmpty()) preview else preview.applySpans(spans.filter { it.start < preview.length })
        binding.Note.isVisible = body.isNotEmpty()
    }

    private fun bindList(items: List<ListItem>) {
        binding.Note.visibility = View.GONE

        if (items.isEmpty()) {
            binding.LinearLayout.visibility = View.GONE
            return
        }

        binding.LinearLayout.visibility = View.VISIBLE

        val visibleItems = items.take(MAX_ITEMS)
        binding.LinearLayout.children.forEachIndexed { index, view ->
            if (view.id != R.id.ItemsRemaining) {
                if (index < visibleItems.size) {
                    val item = visibleItems[index]
                    view as TextView
                    view.text = item.body
                    handleChecked(view, item.checked)
                    view.visibility = View.VISIBLE
                } else {
                    view.visibility = View.GONE
                }
            }
        }

        if (items.size > MAX_ITEMS) {
            binding.ItemsRemaining.visibility = View.VISIBLE
            binding.ItemsRemaining.text = (items.size - MAX_ITEMS).toString()
        } else {
            binding.ItemsRemaining.visibility = View.GONE
        }
    }

    private fun formatDate(timestamp: Long): CharSequence {
        val now = System.currentTimeMillis()
        if (abs(now - timestamp) < DateUtils.MINUTE_IN_MILLIS) {
            return binding.root.context.getString(R.string.just_now)
        }
        return DateUtils.getRelativeTimeSpanString(timestamp, now, DateUtils.MINUTE_IN_MILLIS)
    }

    private fun isEmpty(baseNote: BaseNote): Boolean {
        return when (baseNote.type) {
            Type.NOTE -> baseNote.title.isBlank() && baseNote.body.isBlank()
            Type.LIST -> baseNote.title.isBlank() && baseNote.items.isEmpty()
        }
    }

    private fun getEmptyMessage(baseNote: BaseNote): Int {
        return when (baseNote.type) {
            Type.NOTE -> R.string.empty_note
            Type.LIST -> R.string.empty_list
        }
    }

    private fun handleChecked(textView: TextView, checked: Boolean) {
        val icon = if (checked) R.drawable.checkbox_16 else R.drawable.checkbox_outline_16
        textView.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0)
    }

    private companion object {
        const val MAX_ITEMS = 4
        const val MAX_PREVIEW_CHARS = 800
    }
}
