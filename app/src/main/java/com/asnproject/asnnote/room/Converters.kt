package com.asnproject.asnnote.room

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

object Converters {

    @TypeConverter
    fun jsonToSpans(json: String): List<SpanRepresentation> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            SpanRepresentation(
                bold = obj.optBoolean("bold"),
                link = obj.optBoolean("link"),
                italic = obj.optBoolean("italic"),
                monospace = obj.optBoolean("monospace"),
                strikethrough = obj.optBoolean("strikethrough"),
                start = obj.getInt("start"),
                end = obj.getInt("end")
            )
        }
    }

    @TypeConverter
    fun spansToJson(list: List<SpanRepresentation>): String = spansToJSONArray(list).toString()

    @TypeConverter
    fun jsonToItems(json: String): List<ListItem> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            ListItem(obj.getString("body"), obj.getBoolean("checked"))
        }
    }

    @TypeConverter
    fun itemsToJson(list: List<ListItem>): String = itemsToJSONArray(list).toString()

    fun itemsToJSONArray(list: List<ListItem>): JSONArray {
        val array = JSONArray()
        list.forEach { item ->
            array.put(JSONObject().put("body", item.body).put("checked", item.checked))
        }
        return array
    }

    fun spansToJSONArray(list: List<SpanRepresentation>): JSONArray {
        val array = JSONArray()
        list.forEach { span ->
            array.put(
                JSONObject()
                    .put("bold", span.bold)
                    .put("link", span.link)
                    .put("italic", span.italic)
                    .put("monospace", span.monospace)
                    .put("strikethrough", span.strikethrough)
                    .put("start", span.start)
                    .put("end", span.end)
            )
        }
        return array
    }
}
