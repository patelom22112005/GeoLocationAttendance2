package com.example.geolocationattendance

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File

class TeacherDashboardActivity : AppCompatActivity() {

    private lateinit var db: DBHelper
    private lateinit var spinnerClasses: Spinner
    private lateinit var classList: ArrayList<ClassModel>

    private val LOCATION_REQUEST = 2001

    private lateinit var etClassName: EditText
    private lateinit var etLatitude: EditText
    private lateinit var etLongitude: EditText
    private lateinit var btnDetectLocation: Button
    private lateinit var btnSaveClass: Button
    private lateinit var btnViewAttendance: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_teacher_dashboard)

        db = DBHelper(this)

        // Bind Views
        etClassName = findViewById(R.id.etClassName)
        etLatitude = findViewById(R.id.etLatitude)
        etLongitude = findViewById(R.id.etLongitude)
        btnDetectLocation = findViewById(R.id.btnDetectLocation)
        btnSaveClass = findViewById(R.id.btnSaveClass)
        btnViewAttendance = findViewById(R.id.btnViewAttendance)
        spinnerClasses = findViewById(R.id.spinnerClasses)

        // Load spinner
        loadClasses()

        // Auto-detect location button
        btnDetectLocation.setOnClickListener {
            detectLocation()
        }

        // Save class button
        btnSaveClass.setOnClickListener {
            saveClass()
        }

        // View/Export attendance button
        btnViewAttendance.setOnClickListener {
            exportAttendanceForSelectedClass()
        }
    }

    // -------------------------------------------------------------------------
    //  AUTO DETECT LOCATION
    // -------------------------------------------------------------------------

    private fun detectLocation() {
        val permissionCheck = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        if (permissionCheck != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_REQUEST
            )
        } else {
            fetchLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        val lm = getSystemService(LOCATION_SERVICE) as LocationManager
        val gps: Location? = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        val network: Location? = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        val location = gps ?: network

        if (location != null) {
            etLatitude.setText(location.latitude.toString())
            etLongitude.setText(location.longitude.toString())
        } else {
            Toast.makeText(this, "Turn On GPS and try again", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            fetchLocation()
        }
    }

    // -------------------------------------------------------------------------
    //  SAVE CLASS INTO DATABASE
    // -------------------------------------------------------------------------

    private fun saveClass() {
        val name = etClassName.text.toString().trim()
        val lat = etLatitude.text.toString().toDoubleOrNull()
        val lng = etLongitude.text.toString().toDoubleOrNull()

        if (name.isEmpty() || lat == null || lng == null) {
            Toast.makeText(this, "Enter valid details", Toast.LENGTH_SHORT).show()
            return
        }

        db.insertClass(name, lat, lng)

        Toast.makeText(this, "Class Added Successfully!", Toast.LENGTH_SHORT).show()

        loadClasses()
    }

    // -------------------------------------------------------------------------
    //  LOAD CLASSES INTO SPINNER
    // -------------------------------------------------------------------------

    private fun loadClasses() {
        classList = db.getAllClasses()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            classList.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerClasses.adapter = adapter
    }

    // -------------------------------------------------------------------------
    //  EXPORT ATTENDANCE FOR SELECTED CLASS
    // -------------------------------------------------------------------------

    private fun exportAttendanceForSelectedClass() {
        val selectedClassIndex = spinnerClasses.selectedItemPosition

        if (selectedClassIndex < 0 || selectedClassIndex >= classList.size) {
            Toast.makeText(this, "Select a valid class", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedClass = classList[selectedClassIndex]

        val attendanceList = db.getAttendanceForClass(selectedClass.id)

        if (attendanceList.isEmpty()) {
            Toast.makeText(this, "No attendance found", Toast.LENGTH_SHORT).show()
            return
        }

        exportAttendanceToCSV(selectedClass.name, attendanceList)
    }

    // -------------------------------------------------------------------------
    //  EXPORT TO CSV
    // -------------------------------------------------------------------------

    private fun exportAttendanceToCSV(className: String, attendanceList: List<AttendanceModel>) {
        val file = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "attendance_${System.currentTimeMillis()}.csv")

        file.printWriter().use { out ->
            out.println("Student Name,Class Name,Date,Latitude,Longitude")

            attendanceList.forEach {
                out.println("${it.studentName},${className},${it.date},${it.latitude},${it.longitude}")
            }
        }

        Toast.makeText(this, "CSV Exported: ${file.absolutePath}", Toast.LENGTH_LONG).show()
    }
}
