package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TimesheetDao {
    @Query("SELECT * FROM timesheet_sessions ORDER BY createdAt DESC")
    fun getAllSessions(): Flow<List<TimesheetSession>>

    @Query("SELECT * FROM timesheet_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: Long): TimesheetSession?

    @Query("SELECT * FROM employee_timesheets WHERE sessionId = :sessionId ORDER BY serial ASC")
    fun getTimesheetsForSession(sessionId: Long): Flow<List<EmployeeTimesheet>>

    @Query("SELECT * FROM employee_timesheets WHERE sessionId = :sessionId ORDER BY serial ASC")
    suspend fun getTimesheetsForSessionList(sessionId: Long): List<EmployeeTimesheet>

    @Query("SELECT COUNT(*) FROM employee_timesheets WHERE sessionId = :sessionId")
    suspend fun getTimesheetsCountForSession(sessionId: Long): Int

    @Query("SELECT * FROM employee_timesheets ORDER BY id DESC")
    fun getAllTimesheets(): Flow<List<EmployeeTimesheet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TimesheetSession)

    @Query("SELECT whatsappNumber FROM employee_timesheets WHERE (name = :name OR (insuranceNumber != '' AND insuranceNumber = :insuranceNumber)) AND whatsappNumber != '' ORDER BY id DESC LIMIT 1")
    suspend fun findLastWhatsappNumber(name: String, insuranceNumber: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimesheet(timesheet: EmployeeTimesheet)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimesheets(timesheets: List<EmployeeTimesheet>)

    @Update
    suspend fun updateSession(session: TimesheetSession)

    @Update
    suspend fun updateTimesheet(timesheet: EmployeeTimesheet)

    @Query("DELETE FROM timesheet_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM employee_timesheets WHERE sessionId = :sessionId")
    suspend fun deleteTimesheetsForSession(sessionId: Long)

    @Query("DELETE FROM employee_timesheets WHERE id = :id")
    suspend fun deleteTimesheet(id: Int)

    @Query("DELETE FROM timesheet_sessions")
    suspend fun deleteAllSessions()

    @Query("DELETE FROM employee_timesheets")
    suspend fun deleteAllTimesheets()
}
