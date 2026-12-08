package com.asnproject.asnnote.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.viewModelScope
import com.asnproject.asnnote.ActionMode
import com.asnproject.asnnote.R
import com.asnproject.asnnote.miscellaneous.BetterLiveData
import com.asnproject.asnnote.room.AsnNoteDatabase
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.room.Header
import com.asnproject.asnnote.room.Item
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BaseNoteModel(app: Application) : AndroidViewModel(app) {

    private val baseNoteDao = AsnNoteDatabase.getDatabase(app).getBaseNoteDao()

    private val pinned = Header(app.getString(R.string.pinned))
    private val others = Header(app.getString(R.string.others))

    private val notes: LiveData<List<BaseNote>> = baseNoteDao.getAll()

    val baseNotes: LiveData<List<Item>> = Transformations.map(notes, ::transform)

    val searchQuery = BetterLiveData(String())

    // Pencarian disaring di memori dari daftar yang sudah dimuat: tanpa kueri database per ketukan tombol.
    val searchResults: LiveData<List<Item>> = MediatorLiveData<List<Item>>().apply {
        fun refresh() {
            val list = notes.value ?: return
            val keyword = searchQuery.value
            value = if (keyword.isEmpty()) emptyList() else transform(list.filter { matches(it, keyword) })
        }
        addSource(notes) { refresh() }
        addSource(searchQuery) { refresh() }
    }

    val actionMode = ActionMode()

    fun updateSearchKeyword(keyword: String) {
        if (searchQuery.value != keyword) {
            searchQuery.value = keyword
        }
    }

    fun pinBaseNote(pinned: Boolean) {
        val ids = actionMode.selectedIds.toLongArray()
        actionMode.close(false)
        executeAsync { baseNoteDao.updatePinned(ids, pinned) }
    }

    fun deleteBaseNotes() {
        val ids = actionMode.selectedIds.toLongArray()
        actionMode.close(false)
        executeAsync { baseNoteDao.delete(ids) }
    }

    private fun matches(baseNote: BaseNote, keyword: String): Boolean {
        return baseNote.title.contains(keyword, true) ||
                baseNote.body.contains(keyword, true) ||
                baseNote.items.any { item -> item.body.contains(keyword, true) }
    }

    private fun transform(list: List<BaseNote>): List<Item> {
        if (list.isEmpty() || !list[0].pinned) {
            return list
        }
        val firstUnpinnedNote = list.indexOfFirst { baseNote -> !baseNote.pinned }
        val items = ArrayList<Item>(list.size + 2)
        items.add(pinned)
        list.forEachIndexed { index, baseNote ->
            if (index == firstUnpinnedNote) {
                items.add(others)
            }
            items.add(baseNote)
        }
        return items
    }

    private fun executeAsync(function: suspend () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) { function() }
    }
}
