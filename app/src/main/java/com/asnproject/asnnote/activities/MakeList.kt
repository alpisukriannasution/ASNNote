package com.asnproject.asnnote.activities

import android.view.inputmethod.InputMethodManager
import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.miscellaneous.setOnNextAction
import com.asnproject.asnnote.recyclerview.ListItemListener
import com.asnproject.asnnote.recyclerview.adapter.MakeListAdapter
import com.asnproject.asnnote.recyclerview.viewholder.MakeListVH
import com.asnproject.asnnote.room.ListItem
import com.asnproject.asnnote.room.Type

class MakeList : NoteActivity(Type.LIST) {

    private lateinit var adapter: MakeListAdapter

    override fun configureUI() {
        binding.EnterTitle.setOnNextAction {
            moveToNext(-1)
        }

        if (model.isNewNote && model.items.isEmpty()) {
            addListItem()
        }
    }

    override fun setupListeners() {
        super.setupListeners()
        binding.AddItem.setOnClickListener {
            addListItem()
        }
    }

    override fun setStateFromModel() {
        super.setStateFromModel()
        val elevation = resources.displayMetrics.density * 2

        adapter = MakeListAdapter(elevation, model.items, object : ListItemListener {

            override fun delete(position: Int) {
                if (position != RecyclerView.NO_POSITION) {
                    model.items.removeAt(position)
                    adapter.notifyItemRemoved(position)
                }
            }

            override fun moveToNext(position: Int) {
                this@MakeList.moveToNext(position)
            }

            override fun textChanged(position: Int, text: String) {
                if (position != RecyclerView.NO_POSITION) model.items[position].body = text
            }

            override fun checkedChanged(position: Int, checked: Boolean) {
                if (position != RecyclerView.NO_POSITION) model.items[position].checked = checked
            }
        })

        binding.RecyclerView.adapter = adapter
    }

    private fun addListItem() {
        val position = model.items.size
        val listItem = ListItem(String(), false)
        model.items.add(listItem)
        adapter.notifyItemInserted(position)
        val inputManager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        binding.RecyclerView.post {
            val viewHolder = binding.RecyclerView.findViewHolderForAdapterPosition(position) as MakeListVH?
            if (viewHolder != null) {
                viewHolder.binding.EditText.requestFocus()
                inputManager.showSoftInput(viewHolder.binding.EditText, InputMethodManager.SHOW_IMPLICIT)
            }
        }
    }

    private fun moveToNext(currentPosition: Int) {
        val viewHolder = binding.RecyclerView.findViewHolderForAdapterPosition(currentPosition + 1) as MakeListVH?
        if (viewHolder != null) {
            if (viewHolder.binding.CheckBox.isChecked) {
                moveToNext(currentPosition + 1)
            } else viewHolder.binding.EditText.requestFocus()
        } else addListItem()
    }
}
