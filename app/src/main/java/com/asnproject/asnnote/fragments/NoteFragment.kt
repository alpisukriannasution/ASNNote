package com.asnproject.asnnote.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.RecyclerView
import com.asnproject.asnnote.activities.MakeList
import com.asnproject.asnnote.activities.TakeNote
import com.asnproject.asnnote.databinding.FragmentNotesBinding
import com.asnproject.asnnote.miscellaneous.Constants
import com.asnproject.asnnote.miscellaneous.startActivityOnce
import com.asnproject.asnnote.miscellaneous.useSoftAnimator
import com.asnproject.asnnote.recyclerview.ItemListener
import com.asnproject.asnnote.recyclerview.adapter.BaseNoteAdapter
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.room.Item
import com.asnproject.asnnote.room.Type
import com.asnproject.asnnote.viewmodels.BaseNoteModel

abstract class NoteFragment : Fragment(), ItemListener {

    private var adapter: BaseNoteAdapter? = null
    internal var binding: FragmentNotesBinding? = null

    internal val model: BaseNoteModel by activityViewModels()

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
        adapter = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.ImageView?.setImageResource(getBackground())

        setupAdapter()
        setupObserver()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        setHasOptionsMenu(true)
        binding = FragmentNotesBinding.inflate(inflater)
        return binding?.root
    }

    override fun onClick(position: Int) {
        if (position == RecyclerView.NO_POSITION) {
            return
        }
        val item = adapter?.currentList?.getOrNull(position)
        if (item is BaseNote) {
            if (model.actionMode.isEnabled()) {
                handleNoteSelection(item.id, position, item)
            } else {
                when (item.type) {
                    Type.NOTE -> goToActivity(TakeNote::class.java, item)
                    Type.LIST -> goToActivity(MakeList::class.java, item)
                }
            }
        }
    }

    override fun onLongClick(position: Int) {
        if (position == RecyclerView.NO_POSITION) {
            return
        }
        val item = adapter?.currentList?.getOrNull(position)
        if (item is BaseNote) {
            handleNoteSelection(item.id, position, item)
        }
    }

    private fun handleNoteSelection(id: Long, position: Int, baseNote: BaseNote) {
        if (model.actionMode.selectedNotes.contains(id)) {
            model.actionMode.remove(id)
        } else {
            model.actionMode.add(id, baseNote)
        }
        adapter?.notifyItemChanged(position, 0)
    }

    private fun setupAdapter() {
        adapter = BaseNoteAdapter(model.actionMode.selectedIds, this)
        adapter?.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {

            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                if (positionStart == 0 && itemCount > 0) {
                    binding?.RecyclerView?.scrollToPosition(positionStart)
                }
            }
        })
        binding?.RecyclerView?.adapter = adapter
        binding?.RecyclerView?.setHasFixedSize(true)
        binding?.RecyclerView?.useSoftAnimator()
    }

    private fun setupObserver() {
        getObservable().observe(viewLifecycleOwner) { list ->
            adapter?.submitList(list)
            binding?.ImageView?.isVisible = list.isEmpty()
        }

        model.actionMode.closeListener.observe(viewLifecycleOwner) { event ->
            event.handle { ids ->
                adapter?.currentList?.forEachIndexed { index, item ->
                    if (item is BaseNote && ids.contains(item.id)) {
                        adapter?.notifyItemChanged(index, 0)
                    }
                }
            }
        }
    }

    private fun goToActivity(activity: Class<*>, baseNote: BaseNote) {
        val intent = Intent(requireContext(), activity)
        intent.putExtra(Constants.SelectedBaseNote, baseNote.id)
        requireContext().startActivityOnce(intent)
    }

    abstract fun getBackground(): Int

    abstract fun getObservable(): LiveData<List<Item>>
}
