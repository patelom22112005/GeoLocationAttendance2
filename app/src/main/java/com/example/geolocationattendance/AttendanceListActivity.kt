package com.example.geolocationattendance

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class AttendanceListActivity : AppCompatActivity() {

    private lateinit var db: DBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_list)

        db = DBHelper(this)
        val listView: ListView = findViewById(R.id.listViewAttendance)

        val data = db.getAllAttendance()
        val displayList = data.map {
            "Date: ${it.date}\nLat: ${it.latitude}\nLng: ${it.longitude}"
        }

        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, displayList)
    }
}
