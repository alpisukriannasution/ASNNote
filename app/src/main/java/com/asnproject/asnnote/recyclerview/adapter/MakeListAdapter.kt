package com.asnproject.asnnote.recyclerview.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.R
import com.asnproject.asnnote.databinding.RecyclerListItemBinding
import com.asnproject.asnnote.recyclerview.DragCallback
import com.asnproject.asnnote.recyclerview.ListItemListener
import com.asnproject.asnnote.recyclerview.viewholder.MakeListVH
import com.asnproject.asnnote.room.ListItem

class MakeListAdapter(
    elevation: Float,
    val list: ArrayList<ListItem>,
    private val listener: ListItemListener
) : RecyclerView.Adapter<MakeListVH>() {

    private val touchHelper = ItemTouchHelper(DragCallback(elevation, this))

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        touchHelper.attachToRecyclerView(recyclerView)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: MakeListVH, position: Int) {
        holder.bind(list[position])
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MakeListVH {
        val inflater = LayoutInflater.from(parent.context)
        val binding = RecyclerListItemBinding.inflate(inflater, parent, false)
        binding.root.setBackgroundColor(ContextCompat.getColor(parent.context, R.color.asn_bg_base))
        return MakeListVH(binding, listener, touchHelper)
    }
}
