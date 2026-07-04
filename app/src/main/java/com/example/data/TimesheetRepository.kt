package com.example.data

import kotlinx.coroutines.flow.Flow

class TimesheetRepository(private val timesheetDao: TimesheetDao) {
    val allSessions: Flow<List<TimesheetSession>> = timesheetDao.getAllSessions()
    
    suspend fun getSessionById(sessionId: Long): TimesheetSession? {
        return timesheetDao.getSessionById(sessionId)
    }

    fun getTimesheetsForSession(sessionId: Long): Flow<List<EmployeeTimesheet>> {
        return timesheetDao.getTimesheetsForSession(sessionId)
    }

    suspend fun getTimesheetsForSessionList(sessionId: Long): List<EmployeeTimesheet> {
        return timesheetDao.getTimesheetsForSessionList(sessionId)
    }

    suspend fun getTimesheetsCountForSession(sessionId: Long): Int {
        return timesheetDao.getTimesheetsCountForSession(sessionId)
    }

    suspend fun insertSession(session: TimesheetSession) {
        timesheetDao.insertSession(session)
    }

    suspend fun findLastWhatsappNumber(name: String, insuranceNumber: String): String? {
        return timesheetDao.findLastWhatsappNumber(name, insuranceNumber)
    }

    suspend fun insertTimesheet(timesheet: EmployeeTimesheet) {
        timesheetDao.insertTimesheet(timesheet)
    }

    suspend fun insertTimesheets(timesheets: List<EmployeeTimesheet>) {
        timesheetDao.insertTimesheets(timesheets)
    }

    suspend fun updateTimesheet(timesheet: EmployeeTimesheet) {
        timesheetDao.updateTimesheet(timesheet)
    }

    
    suspend fun updateSession(session: TimesheetSession) {
        timesheetDao.updateSession(session)
    }

    suspend fun deleteSession(sessionId: Long) {
        timesheetDao.deleteTimesheetsForSession(sessionId)
        timesheetDao.deleteSession(sessionId)
    }

    suspend fun deleteTimesheet(id: Int) {
        timesheetDao.deleteTimesheet(id)
    }

    suspend fun deleteAll() {
        timesheetDao.deleteAllTimesheets()
        timesheetDao.deleteAllSessions()
    }
}
