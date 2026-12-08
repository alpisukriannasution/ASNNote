package com.asnproject.asnnote.miscellaneous

import android.text.Html
import androidx.core.text.toHtml
import com.asnproject.asnnote.room.BaseNote
import com.asnproject.asnnote.room.Converters
import com.asnproject.asnnote.room.ListItem
import com.asnproject.asnnote.room.Type
import org.json.JSONObject
import java.text.DateFormat

object NoteExporter {

    private const val DEFAULT_FILE_NAME = "Catatan"
    private val INVALID_FILE_NAME_CHARS = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

    const val EXTENSION_TXT = "txt"
    const val EXTENSION_JSON = "json"
    const val EXTENSION_HTML = "html"

    /** Membuat isi berkas sesuai [extension]; ekstensi tidak dikenal menghasilkan TXT. */
    fun getContent(baseNote: BaseNote, extension: String): String {
        return when (extension) {
            EXTENSION_JSON -> getJSON(baseNote)
            EXTENSION_HTML -> getHTML(baseNote)
            else -> getTXT(baseNote)
        }
    }

    fun getFileName(baseNote: BaseNote): String {
        val name = baseNote.title.replace(INVALID_FILE_NAME_CHARS, " ").trim().take(60).trim()
        return name.ifEmpty { DEFAULT_FILE_NAME }
    }

    private fun getTXT(baseNote: BaseNote) = buildString {
        val date = DateFormat.getDateInstance(DateFormat.FULL).format(baseNote.timestamp)

        if (baseNote.title.isNotEmpty()) {
            append("${baseNote.title}\n\n")
        }
        append("$date\n\n")
        when (baseNote.type) {
            Type.NOTE -> append(baseNote.body)
            Type.LIST -> append(getListText(baseNote.items))
        }
    }

    private fun getListText(list: List<ListItem>) = buildString {
        list.forEach { item ->
            append(if (item.checked) "[✓] " else "[ ] ")
            append(item.body)
            append('\n')
        }
    }

    private fun getJSON(baseNote: BaseNote): String {
        val jsonObject = JSONObject()
            .put("type", baseNote.type.name)
            .put("title", baseNote.title)
            .put("pinned", baseNote.pinned)
            .put("date-created", baseNote.timestamp)

        when (baseNote.type) {
            Type.NOTE -> {
                jsonObject.put("body", baseNote.body)
                jsonObject.put("spans", Converters.spansToJSONArray(baseNote.spans))
            }

            Type.LIST -> {
                jsonObject.put("items", Converters.itemsToJSONArray(baseNote.items))
            }
        }

        return jsonObject.toString(2)
    }

    private fun getHTML(baseNote: BaseNote) = buildString {
        val date = DateFormat.getDateInstance(DateFormat.FULL).format(baseNote.timestamp)
        val title = Html.escapeHtml(baseNote.title)

        append("<!DOCTYPE html>")
        append("<html><head>")
        append("<meta charset=\"UTF-8\"><title>$title</title>")
        append("<style>h2{letter-spacing:0.5px}body{letter-spacing:0.25px;line-height:1.3}</style>")
        append("</head><body>")
        append("<h2>$title</h2>")
        append("<p>$date</p>")

        when (baseNote.type) {
            Type.NOTE -> {
                val body = baseNote.body.applySpans(baseNote.spans).toHtml()
                append(body)
            }

            Type.LIST -> {
                append("<ol style=\"list-style: none; padding: 0;\">")
                baseNote.items.forEach { item ->
                    val body = Html.escapeHtml(item.body)
                    val checked = if (item.checked) "checked" else ""
                    append("<li><input style=\"margin-right:8px;\" type=\"checkbox\" $checked>$body</li>")
                }
                append("</ol>")
            }
        }
        append("</body></html>")
    }
}
