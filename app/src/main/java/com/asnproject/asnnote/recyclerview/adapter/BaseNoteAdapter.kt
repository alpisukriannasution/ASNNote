package com.asnproject.asnnote.recyclerview.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.databinding.RecyclerBaseNoteBinding
import com.asnproject.asnnote.databinding.RecyclerHeaderBinding
import com.asnproject.asnnote.recyclerview.ItemListener
import com.asnproject.asnnote.recyclerview.viewholder.BaseNoteVH
import com.asnproject.asnnote.recyclerview.viewholder.HeaderVH
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.room.Header
import com.asnproject.asnnote.room.Item

class BaseNoteAdapter(
    private val selectedIds: Set<Long>,
    private val listener: ItemListener
) : ListAdapter<Item, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is Header -> TYPE_HEADER
            is BaseNote -> TYPE_NOTE
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is Header -> (holder as HeaderVH).bind(item)
            is BaseNote -> (holder as BaseNoteVH).bind(item, selectedIds.contains(item.id))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            onBindViewHolder(holder, position)
        } else {
            val baseNote = getItem(position) as BaseNote
            (holder as BaseNoteVH).updateCheck(selectedIds.contains(baseNote.id))
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderVH(RecyclerHeaderBinding.inflate(inflater, parent, false))
            else -> BaseNoteVH(RecyclerBaseNoteBinding.inflate(inflater, parent, false), listener)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Item>() {

        override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean {
            return when (oldItem) {
                is BaseNote -> newItem is BaseNote && oldItem.id == newItem.id
                is Header -> newItem is Header && oldItem.label == newItem.label
            }
        }

        override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean {
            return when (oldItem) {
                is BaseNote -> newItem is BaseNote && oldItem == newItem
                is Header -> newItem is Header && oldItem.label == newItem.label
            }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_NOTE = 1
    }
}
