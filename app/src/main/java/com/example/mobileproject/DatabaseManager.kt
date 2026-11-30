package com.example.mobileproject

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.io.FileOutputStream

class DatabaseManager(private val context: Context) {

    private val dbName = "SleepTrackerDatabase.db"

    fun prepareDatabase() {
        val dbFile = context.getDatabasePath(dbName)
        if (!dbFile.exists()) {
            dbFile.parentFile?.mkdirs()
            context.assets.open(dbName).use { input ->
                FileOutputStream(dbFile).use { output ->
                    input.copyTo(output)
                }
            }
        }
    }

    fun openReadyDatabase(): SQLiteDatabase {
        val dbFile: File = context.getDatabasePath(dbName)
        require(dbFile.exists()) { "Файл базы не найден: ${dbFile.absolutePath}" }
        return SQLiteDatabase.openDatabase(
            dbFile.path,
            null,
            SQLiteDatabase.OPEN_READWRITE
        )
    }
    fun insertSleepRecord(date: String, duration: Int, quality: Int) {
        val db = openReadyDatabase()
        val contentValues = ContentValues().apply {
            put("date", date)
            put("duration", duration)
            put("quality", quality)
        }
        db.insert("Data", null, contentValues)
        db.close()
    }

    fun findById(id: Int): List<Data> {
        val result = mutableListOf<Data>()
        val db = openReadyDatabase()

        val cursor = db.rawQuery(
            "SELECT id, date, duration, quality FROM Data WHERE id = ?",
            arrayOf(id.toString()) // Исправлено безопасное приведение типов
        )

        cursor.use { c ->
            val idIdx = c.getColumnIndexOrThrow("id")
            val dateIdx = c.getColumnIndexOrThrow("date")
            val durationIdx = c.getColumnIndexOrThrow("duration")
            val qualityIdx = c.getColumnIndexOrThrow("quality")

            while (c.moveToNext()) {
                result.add(
                    Data(
                        id = c.getInt(idIdx),
                        date = c.getString(dateIdx),
                        duration = c.getDouble(durationIdx),
                        quality = c.getInt(qualityIdx)
                    )
                )
            }
        }
        db.close()
        return result
    }
}