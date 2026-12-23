package com.asnproject.asnnote

import androidx.lifecycle.MutableLiveData
import com.asnproject.asnnote.miscellaneous.BetterLiveData
import com.asnproject.asnnote.miscellaneous.Event
import com.asnproject.asnnote.room.BaseNote

class ActionMode {

    val enabled = BetterLiveData(false)
    val count = BetterLiveData(0)
    val selectedNotes = HashMap<Long, BaseNote>()
    val selectedIds = selectedNotes.keys
    val closeListener = MutableLiveData<Event<Set<Long>>>()

    private fun refresh() {
        count.value = selectedNotes.size
        enabled.value = selectedNotes.isNotEmpty()
    }

    fun add(id: Long, baseNote: BaseNote) {
        selectedNotes[id] = baseNote
        refresh()
    }

    fun remove(id: Long) {
        selectedNotes.remove(id)
        refresh()
    }

    fun close(notify: Boolean) {
        val previous = HashSet(selectedIds)
        selectedNotes.clear()
        refresh()
        if (notify) {
            closeListener.value = Event(previous)
        }
    }

    fun isEnabled() = enabled.value

    fun getFirstNote() = selectedNotes.values.first()
}
