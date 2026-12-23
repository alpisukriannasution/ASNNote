package com.asnproject.asnnote.recyclerview.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.databinding.RecyclerHeaderBinding
import com.asnproject.asnnote.room.Header

class HeaderVH(private val binding: RecyclerHeaderBinding) : RecyclerView.ViewHolder(binding.root) {

    fun bind(header: Header) {
        binding.root.text = header.label
    }
}
