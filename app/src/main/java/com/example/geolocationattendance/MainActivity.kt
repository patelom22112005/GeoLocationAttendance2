package com.example.geolocationattendance

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnTeacher = findViewById<Button>(R.id.btnTeacher)
        val btnStudent = findViewById<Button>(R.id.btnStudent)

        btnTeacher.setOnClickListener {
            startActivity(Intent(this, TeacherDashboardActivity::class.java))
        }

        btnStudent.setOnClickListener {
            startActivity(Intent(this, StudentDashboardActivity::class.java))
        }
    }
}
