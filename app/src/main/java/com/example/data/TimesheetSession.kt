package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timesheet_sessions")
data class TimesheetSession(
    @PrimaryKey val id: Long,
    val fileName: String,
    val totalPages: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val cloneFromSessionId: Long? = null
)
