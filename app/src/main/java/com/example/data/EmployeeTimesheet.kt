package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employee_timesheets")
data class EmployeeTimesheet(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Long,
    val serial: Int,
    val name: String,
    val insuranceNumber: String,
    val imagePath: String,
    val whatsappNumber: String = "",
    val isShared: Boolean = false
)
