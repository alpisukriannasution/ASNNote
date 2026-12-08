package com.asnproject.asnnote.viewmodels

import android.app.Application
import android.graphics.Typeface
import android.text.Editable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.CharacterStyle
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.text.style.URLSpan
import android.widget.Toast
import androidx.core.text.getSpans
import androidx.lifecycle.AndroidViewModel
import com.asnproject.asnnote.R
import com.asnproject.asnnote.miscellaneous.BetterLiveData
import com.asnproject.asnnote.miscellaneous.applySpans
import com.asnproject.asnnote.room.AsnNoteDatabase
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.room.ListItem
import com.asnproject.asnnote.room.SpanRepresentation
import com.asnproject.asnnote.room.Type
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class NoteModel(private val app: Application) : AndroidViewModel(app) {

    private val baseNoteDao = AsnNoteDatabase.getDatabase(app).getBaseNoteDao()

    var isNewNote = true
    var isFirstInstance = true

    var type = Type.NOTE

    var id = 0L
    private val saveMutex = Mutex()
    private var deleted = false

    var title = String()
    val pinned = BetterLiveData(false)
    var timestamp = System.currentTimeMillis()

    var body: Editable = SpannableStringBuilder()

    val items = ArrayList<ListItem>()

    fun togglePin() {
        pinned.value = !pinned.value
    }

    suspend fun setState(id: Long) {
        if (id == 0L) {
            return
        }

        isNewNote = false

        val baseNote = baseNoteDao.get(id)

        if (baseNote != null) {
            this.id = id

            title = baseNote.title
            pinned.value = baseNote.pinned
            timestamp = baseNote.timestamp

            body = baseNote.body.applySpans(baseNote.spans)

            items.clear()
            items.addAll(baseNote.items)
        } else {
            isNewNote = true
            Toast.makeText(app, R.string.cant_find_note, Toast.LENGTH_LONG).show()
        }
    }

    fun isEmpty(): Boolean {
        return title.isBlank() && when (type) {
            Type.NOTE -> body.isBlank()
            Type.LIST -> items.none { item -> item.body.isNotBlank() }
        }
    }

    suspend fun deleteBaseNote() {
        saveMutex.withLock {
            deleted = true
            val oldId = id
            if (oldId != 0L) {
                withContext(Dispatchers.IO) { baseNoteDao.delete(oldId) }
                id = 0L
            }
        }
    }

    /**
     * Menyimpan catatan. Catatan yang masih kosong tidak disimpan; bila catatan yang sudah
     * tersimpan dikosongkan, barisnya dihapus agar tidak ada catatan kosong di daftar.
     */
    suspend fun saveNote() {
        saveMutex.withLock {
            if (deleted) {
                return
            }
            if (isEmpty()) {
                if (id != 0L) {
                    val oldId = id
                    withContext(Dispatchers.IO) { baseNoteDao.delete(oldId) }
                    id = 0L
                }
            } else {
                val note = getBaseNote()
                id = withContext(Dispatchers.IO) { baseNoteDao.insert(note) }
            }
        }
    }

    fun toBaseNote() = getBaseNote()

    private fun getBaseNote(): BaseNote {
        val spans = getFilteredSpans(body)
        val text = body.trimEnd().toString()
        val listItems = items.filter { item -> item.body.isNotEmpty() }
        return BaseNote(id, type, title, pinned.value, timestamp, text, spans, listItems)
    }

    private fun getFilteredSpans(spanned: Spanned): ArrayList<SpanRepresentation> {
        val representations = LinkedHashSet<SpanRepresentation>()
        spanned.getSpans<CharacterStyle>().forEach { span ->
            val end = spanned.getSpanEnd(span)
            val start = spanned.getSpanStart(span)
            val representation = SpanRepresentation(false, false, false, false, false, start, end)

            when (span) {
                is StyleSpan -> {
                    representation.bold = span.style == Typeface.BOLD
                    representation.italic = span.style == Typeface.ITALIC
                }

                is URLSpan -> representation.link = true
                is TypefaceSpan -> representation.monospace = span.family == "monospace"
                is StrikethroughSpan -> representation.strikethrough = true
            }

            if (representation.isNotUseless()) {
                representations.add(representation)
            }
        }
        return getFilteredRepresentations(ArrayList(representations))
    }

    private fun getFilteredRepresentations(representations: ArrayList<SpanRepresentation>): ArrayList<SpanRepresentation> {
        representations.forEachIndexed { index, representation ->
            val match = representations.find { spanRepresentation ->
                spanRepresentation.isEqualInSize(representation)
            }
            if (match != null && representations.indexOf(match) != index) {
                if (match.bold) {
                    representation.bold = true
                }
                if (match.link) {
                    representation.link = true
                }
                if (match.italic) {
                    representation.italic = true
                }
                if (match.monospace) {
                    representation.monospace = true
                }
                if (match.strikethrough) {
                    representation.strikethrough = true
                }
                val copy = ArrayList(representations)
                copy[index] = representation
                copy.remove(match)
                return getFilteredRepresentations(copy)
            }
        }
        return representations
    }
}
