package com.example.geolocationattendance

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.w3c.dom.Text
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DBHelper(context: Context) : SQLiteOpenHelper(context, "attendance.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            "CREATE TABLE classes (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT," +
                    "latitude REAL," +
                    "longitude REAL)"
        )
        db?.execSQL(
            "CREATE TABLE attendance (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "studentName TEXT," +
                    "classId INTEGER," +
                    "date TEXT," +
                    "latitude REAL," +
                    "longitude REAL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS classes")
        db?.execSQL("DROP TABLE IF EXISTS attendance")
        onCreate(db)
    }

    // Classes
    fun insertClass(name: String, lat: Double, lng: Double) {
        val cv = ContentValues()
        cv.put("name", name)
        cv.put("latitude", lat)
        cv.put("longitude", lng)
        writableDatabase.insert("classes", null, cv)
    }

    fun getAllClasses(): ArrayList<ClassModel> {
        val list = ArrayList<ClassModel>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM classes", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    ClassModel(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    // Attendance
    fun insertAttendance(studentName: String, classId: Int): Boolean {
        val db = writableDatabase
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val time = dateFormat.format(Date())
        val values = ContentValues().apply {
            put("studentName", studentName)
            put("classId", classId)
            put("date", time)
        }
        return db.insert("attendance", null, values) > 0
    }


    fun getAttendanceForClass(classId: Int): List<AttendanceModel> {
        val list = ArrayList<AttendanceModel>()
        val query = """
        SELECT a.id, a.studentName, a.classId, c.name AS className, a.date, a.latitude, a.longitude
        FROM attendance a
        INNER JOIN classes c ON a.classId = c.id
        WHERE a.classId = ?
    """.trimIndent()

        val cursor = readableDatabase.rawQuery(query, arrayOf(classId.toString()))
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    AttendanceModel(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        studentName = cursor.getString(cursor.getColumnIndexOrThrow("studentName")),
                        classId = cursor.getInt(cursor.getColumnIndexOrThrow("classId")),
                        className = cursor.getString(cursor.getColumnIndexOrThrow("className")),
                        date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                        longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getAllAttendance(): List<AttendanceModel> {
        val list = ArrayList<AttendanceModel>()
        val query = """
        SELECT a.id, a.studentName, a.classId, c.name AS className, a.date, a.latitude, a.longitude
        FROM attendance a
        INNER JOIN classes c ON a.classId = c.id
    """.trimIndent()

        val cursor = readableDatabase.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(
                    AttendanceModel(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        studentName = cursor.getString(cursor.getColumnIndexOrThrow("studentName")),
                        classId = cursor.getInt(cursor.getColumnIndexOrThrow("classId")),
                        className = cursor.getString(cursor.getColumnIndexOrThrow("className")),
                        date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                        latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                        longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
    fun getClassById(id: Int): ClassModel? {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM classes WHERE id = ?", arrayOf(id.toString()))
        return if (cursor.moveToFirst()) {
            ClassModel(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"))
            )
        } else null
    }



}
