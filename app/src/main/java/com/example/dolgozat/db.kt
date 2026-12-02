package com.example.dolgozat

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Parking(
    val id: Int,
    val plate: String,
    val arrivalTime: Long,
    val departureTime: Long?,
    val fee: Int?
)

class DbHelper(context: Context) : SQLiteOpenHelper(context, "parking.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE parking (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "plate TEXT, " +
                    "arrival_time INTEGER, " +
                    "departure_time INTEGER, " +
                    "fee INTEGER)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }

    fun isParked(plate: String): Boolean {
        val c = readableDatabase.rawQuery(
            "SELECT id FROM parking WHERE plate = ? AND departure_time IS NULL",
            arrayOf(plate)
        )
        val result = c.count > 0
        c.close()
        return result
    }

    fun insertCar(plate: String, arrival: Long) {
        val v = ContentValues()
        v.put("plate", plate)
        v.put("arrival_time", arrival)
        writableDatabase.insert("parking", null, v)
    }

    fun leave(id: Int, departure: Long, fee: Int) {
        val v = ContentValues()
        v.put("departure_time", departure)
        v.put("fee", fee)
        writableDatabase.update("parking", v, "id = ?", arrayOf(id.toString()))
    }

    fun deleteHistory(id: Int) {
        writableDatabase.delete(
            "parking",
            "id = ? AND departure_time IS NOT NULL",
            arrayOf(id.toString())
        )
    }

    private fun query(where: String): List<Parking> {
        val list = ArrayList<Parking>()
        val c = readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM parking WHERE " + where + " ORDER BY id DESC",
            null
        )
        while (c.moveToNext()) {
            list.add(
                Parking(
                    c.getInt(0),
                    c.getString(1),
                    c.getLong(2),
                    if (c.isNull(3)) null else c.getLong(3),
                    if (c.isNull(4)) null else c.getInt(4)
                )
            )
        }
        c.close()
        return list
    }

    fun getActive(): List<Parking> = query("departure_time IS NULL")

    fun getHistory(): List<Parking> = query("departure_time IS NOT NULL")
}