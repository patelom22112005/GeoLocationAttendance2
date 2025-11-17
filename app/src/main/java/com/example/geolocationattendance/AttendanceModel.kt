package com.example.geolocationattendance

import org.w3c.dom.Text

data class AttendanceModel(
    val id: Int,
    val studentName: String,
    val classId: Int,
    val className: String = "",
    val date: String,
    val latitude: Double,
    val longitude: Double
)

