package com.asnproject.asnnote.room

import android.app.Application
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.asnproject.asnnote.room.dao.BaseNoteDao

@TypeConverters(Converters::class)
@Database(entities = [BaseNote::class], version = 1, exportSchema = false)
abstract class AsnNoteDatabase : RoomDatabase() {

    abstract fun getBaseNoteDao(): BaseNoteDao

    companion object {

        private const val DATABASE_NAME = "AsnNoteDatabase"

        @Volatile
        private var instance: AsnNoteDatabase? = null

        fun getDatabase(app: Application): AsnNoteDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(app, AsnNoteDatabase::class.java, DATABASE_NAME)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
