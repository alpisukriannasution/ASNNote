package com.asnproject.asnnote.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(indices = [Index(value = ["pinned", "timestamp"])])
data class BaseNote(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val type: Type,
    val title: String,
    val pinned: Boolean,
    val timestamp: Long,
    val body: String,
    val spans: List<SpanRepresentation>,
    val items: List<ListItem>
) : Item
