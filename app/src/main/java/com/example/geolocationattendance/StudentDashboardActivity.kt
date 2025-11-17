package com.example.geolocationattendance

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var db: DBHelper
    private var selectedClassId: Int? = null   // IMPORTANT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        db = DBHelper(this)

        val edtStudentName = findViewById<EditText>(R.id.edtStudentName)
        val spinnerClass = findViewById<Spinner>(R.id.spinnerClass)
        val btnMarkAttendance = findViewById<Button>(R.id.btnMarkAttendance)

        // Load classes into spinner
        val classes = db.getAllClasses()
        val classNames = classes.map { it.name }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, classNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerClass.adapter = adapter

        // 👉 FIXED: Store selected classId when user selects from dropdown
        spinnerClass.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                selectedClassId = classes[position].id   // SAVE ID 🟢
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                selectedClassId = null
            }
        }

        // Mark Attendance
        btnMarkAttendance.setOnClickListener {
            val name = edtStudentName.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(this, "Enter Name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedClassId == null) {
                Toast.makeText(this, "Select Class", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check location permission
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Get last known location
            val fusedLocationClient =
                com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(this)

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    checkAttendance(name, location)
                } else {
                    Toast.makeText(this, "Cannot fetch location", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun checkAttendance(studentName: String, location: Location) {
        val classData = db.getClassById(selectedClassId!!)
        val edtStudentName = findViewById<EditText>(R.id.edtStudentName)
        val spinnerClass = findViewById<Spinner>(R.id.spinnerClass)
        if (classData == null) {
            Toast.makeText(this, "Class not found", Toast.LENGTH_SHORT).show()
            return
        }

        val classLat = classData.latitude
        val classLng = classData.longitude

        val result = FloatArray(1)
        Location.distanceBetween(
            location.latitude,
            location.longitude,
            classLat,
            classLng,
            result
        )

        val distance = result[0]

        if (distance <= 20) {

            val selectedClassName = spinnerClass.selectedItem.toString()

            // fetch classId from db
            val selectedClassId = db.getAllClasses().find { it.name == selectedClassName }?.id

            if (selectedClassId == null) {
                Toast.makeText(this, "Class not found!", Toast.LENGTH_SHORT).show()
                return
            }

            val studentName = edtStudentName.text.toString().trim()

            if (studentName.isEmpty()) {
                Toast.makeText(this, "Enter Student Name", Toast.LENGTH_SHORT).show()
                return
            }

            db.insertAttendance(studentName, selectedClassId)

            Toast.makeText(this, "Attendance Marked!", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "You are not within 20 meters radius!", Toast.LENGTH_LONG).show()
        }
    }
}
