package com.clearscreen.app.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AdEventStore(context: Context) : SQLiteOpenHelper(context, "clearscreen.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE events (id INTEGER PRIMARY KEY AUTOINCREMENT, package_name TEXT NOT NULL, action TEXT NOT NULL, created_at INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun record(packageName: String, action: String) {
        writableDatabase.execSQL(
            "INSERT INTO events(package_name, action, created_at) VALUES(?, ?, ?)",
            arrayOf(packageName, action, System.currentTimeMillis())
        )
    }

    fun count(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM events", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}
