package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Base64
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.EmployeeTimesheet
import com.example.data.TimesheetRepository
import com.example.data.TimesheetSession
import com.example.network.Content
import com.example.network.GeminiClient
import com.example.network.GeminiRequest
import com.example.network.GenerationConfig
import com.example.network.InlineData
import com.example.network.Part
import com.example.network.ResponseSchema
import com.example.network.SchemaProperty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.lang.StringBuilder

data class Employee(
    val name: String,
    val insuranceNumber: String = "",
    val isActive: Boolean = true,
    val pageNumber: Int = 0
)

fun findEmployeeInList(extractedName: String, extractedInsurance: String, list: List<Employee>): Employee? {
    val cleanExtractedName = extractedName.trim().lowercase()
    val cleanExtractedInsurance = extractedInsurance.trim()
    
    return list.find { emp ->
        val cleanEmpName = emp.name.trim().lowercase()
        val cleanEmpInsurance = emp.insuranceNumber.trim()
        
        // Match by insurance number if available
        if (cleanExtractedInsurance.isNotEmpty() && cleanEmpInsurance.isNotEmpty() && cleanExtractedInsurance == cleanEmpInsurance) {
            return@find true
        }
        
        // Match by name
        if (cleanExtractedName == cleanEmpName) {
            return@find true
        }
        
        // Also check if one contains the other (fuzzy matching)
        if (cleanExtractedName.isNotEmpty() && cleanEmpName.isNotEmpty() && 
            (cleanExtractedName.contains(cleanEmpName) || cleanEmpName.contains(cleanExtractedName))) {
            return@find true
        }
        
        false
    }
}

sealed interface UploadState {
    object Idle : UploadState
    data class Processing(
        val currentPage: Int, 
        val totalPages: Int, 
        val statusText: String,
        val successCount: Int = 0,
        val skippedCount: Int = 0,
        val sessionId: Long
    ) : UploadState
    data class Error(
        val message: String, 
        val sessionId: Long? = null, 
        val successCount: Int = 0,
        val skippedCount: Int = 0
    ) : UploadState
    data class Success(val sessionId: Long, val fileName: String) : UploadState
}

class TimesheetViewModel(private val repository: TimesheetRepository) : ViewModel() {

    private val _managedEmployees = MutableStateFlow<List<Employee>>(emptyList())
    val managedEmployees: StateFlow<List<Employee>> = _managedEmployees.asStateFlow()

    val sessions: StateFlow<List<TimesheetSession>> = repository.allSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedSessionId = MutableStateFlow<Long?>(null)
    val selectedSessionId: StateFlow<Long?> = _selectedSessionId.asStateFlow()

    private val _selectedSessionTimesheets = MutableStateFlow<List<EmployeeTimesheet>>(emptyList())
    val selectedSessionTimesheets: StateFlow<List<EmployeeTimesheet>> = _selectedSessionTimesheets.asStateFlow()

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _sessionTimesheetCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val sessionTimesheetCounts: StateFlow<Map<Long, Int>> = _sessionTimesheetCounts.asStateFlow()

    init {
        // Automatically fetch and update timesheet counts for all sessions reactively
        viewModelScope.launch {
            sessions.collect { sessionList ->
                refreshSessionCounts(sessionList)
            }
        }

        // Observe currently selected session timesheets safely using cancellable jobs
        var timesheetsJob: kotlinx.coroutines.Job? = null
        viewModelScope.launch {
            _selectedSessionId.collect { sessionId ->
                timesheetsJob?.cancel() // Cancel previous session's active database query
                if (sessionId != null) {
                    timesheetsJob = viewModelScope.launch {
                        repository.getTimesheetsForSession(sessionId).collect { list ->
                            _selectedSessionTimesheets.value = list
                            // Refresh counts on active session changes
                            refreshSessionCounts(sessions.value)
                        }
                    }
                } else {
                    _selectedSessionTimesheets.value = emptyList()
                }
            }
        }
    }

    fun refreshSessionCounts(sessionList: List<TimesheetSession> = sessions.value) {
        viewModelScope.launch(Dispatchers.IO) {
            val counts = mutableMapOf<Long, Int>()
            sessionList.forEach { s ->
                counts[s.id] = repository.getTimesheetsCountForSession(s.id)
            }
            _sessionTimesheetCounts.value = counts
        }
    }

    fun selectSession(sessionId: Long?) {
        _selectedSessionId.value = sessionId
    }

    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }

    
    fun renameSession(sessionId: Long, newName: String) {
        viewModelScope.launch {
            val session = repository.getSessionById(sessionId)
            if (session != null) {
                repository.updateSession(session.copy(fileName = newName))
            }
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Also clean up local images using take(1) to avoid infinite/hanging flow collections
                repository.getTimesheetsForSession(sessionId).take(1).collect { list ->
                    list.forEach { item ->
                        val file = File(item.imagePath)
                        if (file.exists()) {
                            file.delete()
                        }
                    }
                    repository.deleteSession(sessionId)
                    if (_selectedSessionId.value == sessionId) {
                        _selectedSessionId.value = null
                    }
                }
            } catch (e: Exception) {
                Log.e("TimesheetViewModel", "Error deleting session", e)
            }
        }
    }

    fun updateEmployeeTimesheet(timesheet: EmployeeTimesheet, context: Context? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTimesheet(timesheet)
            if (context != null && timesheet.whatsappNumber.isNotBlank()) {
                saveWhatsappNumber(context, timesheet.name, timesheet.insuranceNumber, timesheet.whatsappNumber)
            }
        }
    }

    fun deleteEmployeeTimesheet(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTimesheet(id)
        }
    }

    private var processingJob: kotlinx.coroutines.Job? = null
    private var isProcessingCancelled = false

    fun cancelProcessing() {
        isProcessingCancelled = true
        processingJob?.cancel()
    }

    fun isSessionIncomplete(context: Context, sessionId: Long): Boolean {
        val pdfFile = File(context.filesDir, "timesheets/$sessionId/document.pdf")
        return pdfFile.exists()
    }

    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun clearAllAndImportPdf(uri: Uri, context: Context, originalFileName: String, cloneFromSessionId: Long? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Delete all stored local timesheet images from filesDir
                val timesheetsFolder = File(context.filesDir, "timesheets")
                if (timesheetsFolder.exists()) {
                    timesheetsFolder.deleteRecursively()
                }
                
                // Clear SQLite tables
                repository.deleteAll()
                
                // Reset active selected session
                _selectedSessionId.value = null
                
                // Now proceed with starting the new session on the main / IO dispatcher
                withContext(Dispatchers.Main) {
                    startNewSession(uri, context, originalFileName, cloneFromSessionId)
                }
            } catch (e: Exception) {
                Log.e("TimesheetViewModel", "Error in clearAllAndImportPdf", e)
                _uploadState.value = UploadState.Error("فشل في تفريغ البيانات السابقة: ${e.message}")
            }
        }
    }

    fun importPdf(uri: Uri, context: Context, originalFileName: String, cloneFromSessionId: Long? = null) {
        startNewSession(uri, context, originalFileName, cloneFromSessionId)
    }

    fun startNewSession(uri: Uri, context: Context, originalFileName: String, cloneFromSessionId: Long? = null) {
        processingJob?.cancel()
        processingJob = viewModelScope.launch {
            val sessionId = System.currentTimeMillis()
            _uploadState.value = UploadState.Processing(0, 0, "جاري تحضير ملف PDF...", sessionId = sessionId)
            try {
                withContext(Dispatchers.IO) {
                    val outputDir = File(context.filesDir, "timesheets/$sessionId")
                    outputDir.mkdirs()
                    val pdfFile = File(outputDir, "document.pdf")

                    // Copy Uri content to local document.pdf
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(pdfFile).use { output ->
                            input.copyTo(output)
                        }
                    } ?: throw Exception("تعذر فتح ملف الـ PDF")

                    // Open to read total pages
                    val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                    val pdfRenderer = PdfRenderer(fileDescriptor)
                    val totalPages = pdfRenderer.pageCount
                    pdfRenderer.close()
                    fileDescriptor.close()

                    if (totalPages <= 0) {
                        throw Exception("ملف الـ PDF فارغ")
                    }

                    // Create the session
                    val session = TimesheetSession(
                        id = sessionId,
                        fileName = originalFileName,
                        totalPages = totalPages,
                        cloneFromSessionId = cloneFromSessionId
                    )
                    repository.insertSession(session)
                    
                    // Start processing pages
                    processSessionPages(context, sessionId, originalFileName, totalPages, cloneFromSessionId)
                }
            } catch (e: Exception) {
                Log.e("TimesheetViewModel", "Error starting session", e)
                _uploadState.value = UploadState.Error(
                    message = e.localizedMessage ?: "حدث خطأ أثناء تحضير الملف",
                    sessionId = sessionId
                )
            }
        }
    }

    fun resumeSession(context: Context, sessionId: Long, fileName: String, totalPages: Int) {
        processingJob?.cancel()
        processingJob = viewModelScope.launch {
            _uploadState.value = UploadState.Processing(
                currentPage = 0, 
                totalPages = totalPages, 
                statusText = "جاري استئناف المعالجة...", 
                sessionId = sessionId
            )
            withContext(Dispatchers.IO) {
                try {
                    val session = repository.getSessionById(sessionId)
                    val cloneId = session?.cloneFromSessionId
                    processSessionPages(context, sessionId, fileName, totalPages, cloneId)
                } catch (e: Exception) {
                    Log.e("TimesheetViewModel", "Error resuming session", e)
                    _uploadState.value = UploadState.Error(
                        message = e.localizedMessage ?: "حدث خطأ أثناء استئناف المعالجة",
                        sessionId = sessionId
                    )
                }
            }
        }
    }

    private suspend fun processSessionPages(
        context: Context, 
        sessionId: Long, 
        fileName: String, 
        totalPages: Int,
        cloneFromSessionId: Long? = null
    ) {
        isProcessingCancelled = false
        val outputDir = File(context.filesDir, "timesheets/$sessionId")
        val pdfFile = File(outputDir, "document.pdf")

        if (!pdfFile.exists()) {
            throw Exception("ملف الـ PDF غير موجود في الذاكرة المحلية لتكملة المعالجة.")
        }

        val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val pdfRenderer = PdfRenderer(fileDescriptor)

        // Load already processed timesheets for this session to skip them
        val existingTimesheets = repository.getTimesheetsForSessionList(sessionId)
        val existingSerials = existingTimesheets.map { it.serial }.toSet()

        // Load clone timesheets map if cloneFromSessionId is specified
        val cloneTimesheetsMap = if (cloneFromSessionId != null && cloneFromSessionId > 0) {
            repository.getTimesheetsForSessionList(cloneFromSessionId).associateBy { it.serial }
        } else {
            emptyMap()
        }

        if (_managedEmployees.value.isEmpty()) {
            loadManagedEmployees(context)
        }
        val currentManaged = _managedEmployees.value
        val filterEnabled = currentManaged.isNotEmpty()
        val autoAddedEmployees = mutableListOf<Employee>()

        var successCount = existingTimesheets.size
        var skippedCount = 0

        for (i in 0 until totalPages) {
            if (isProcessingCancelled) {
                _uploadState.value = UploadState.Error(
                    message = "تم إيقاف المعالجة يدوياً وحفظ الصفحات المنجزة.",
                    sessionId = sessionId,
                    successCount = successCount,
                    skippedCount = skippedCount
                )
                break
            }

            val pageNum = i + 1

            // If already processed, count it and skip
            if (existingSerials.contains(pageNum)) {
                _uploadState.value = UploadState.Processing(
                    currentPage = pageNum,
                    totalPages = totalPages,
                    statusText = "تخطي الصفحة $pageNum (تمت معالجتها سابقاً)",
                    successCount = successCount,
                    skippedCount = skippedCount,
                    sessionId = sessionId
                )
                continue
            }

            _uploadState.value = UploadState.Processing(
                currentPage = pageNum,
                totalPages = totalPages,
                statusText = "جاري استخراج الصفحة رقم $pageNum من أصل $totalPages...",
                successCount = successCount,
                skippedCount = skippedCount,
                sessionId = sessionId
            )

            // Render page to bitmap at high resolution for maximum quality
            val page = pdfRenderer.openPage(i)
            val scale = 4.0 // High resolution multiplier
            val width = (page.width * scale).toInt()
            val height = (page.height * scale).toInt()
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.WHITE) // Ensure white background
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
            page.close()

            // Save bitmap as JPEG with maximum quality
            val imageFile = File(outputDir, "page_${pageNum}.jpg")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }

            // Try to use mapped page number, or clone source, or Gemini to extract employee details
            var name = "موظف مسلسل $pageNum"
            var insuranceNumber = ""
            var isCloned = false
            var isMapped = false

            if (cloneFromSessionId == -1L) {
                // AI Only, skip mapping and cloning
            } else if (cloneFromSessionId == -2L) {
                val mappedEmp = currentManaged.find { it.pageNumber == pageNum }
                if (mappedEmp != null) {
                    name = mappedEmp.name
                    insuranceNumber = mappedEmp.insuranceNumber
                    isMapped = true
                }
            } else if (cloneFromSessionId != null && cloneFromSessionId > 0L) {
                val clonedTimesheet = cloneTimesheetsMap[pageNum]
                if (clonedTimesheet != null) {
                    name = clonedTimesheet.name
                    insuranceNumber = clonedTimesheet.insuranceNumber
                    isCloned = true
                }
            }

            if (isMapped) {
                _uploadState.value = UploadState.Processing(
                    currentPage = pageNum,
                    totalPages = totalPages,
                    statusText = "جاري استخدام بيانات الموظف المربوطة بالصفحة $pageNum...",
                    successCount = successCount,
                    skippedCount = skippedCount,
                    sessionId = sessionId
                )
                kotlinx.coroutines.delay(50)
            } else if (isCloned) {
                _uploadState.value = UploadState.Processing(
                    currentPage = pageNum,
                    totalPages = totalPages,
                    statusText = "جاري نسخ بيانات الموظف للصفحة $pageNum من كشف سابق (توفير الاستهلاك)...",
                    successCount = successCount,
                    skippedCount = skippedCount,
                    sessionId = sessionId
                )
                kotlinx.coroutines.delay(100)
            } else {
                var apiKey = BuildConfig.GEMINI_API_KEY
                Log.d("TimesheetViewModel", "Raw BuildConfig API key: ${if (apiKey.isEmpty()) "EMPTY" else if (apiKey == "MY_GEMINI_API_KEY") "PLACEHOLDER" else "PRESENT"}")

                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    val envKey = System.getenv("GEMINI_API_KEY") ?: ""
                    Log.d("TimesheetViewModel", "System env GEMINI_API_KEY: ${if (envKey.isEmpty()) "EMPTY" else "PRESENT"}")
                    if (envKey.isNotEmpty()) {
                        apiKey = envKey
                    }
                }
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    val envKey2 = System.getenv("MY_GEMINI_API_KEY") ?: ""
                    Log.d("TimesheetViewModel", "System env MY_GEMINI_API_KEY: ${if (envKey2.isEmpty()) "EMPTY" else "PRESENT"}")
                    if (envKey2.isNotEmpty()) {
                        apiKey = envKey2
                    }
                }
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    val envKey3 = System.getenv("API_KEY") ?: ""
                    Log.d("TimesheetViewModel", "System env API_KEY: ${if (envKey3.isEmpty()) "EMPTY" else "PRESENT"}")
                    if (envKey3.isNotEmpty()) {
                        apiKey = envKey3
                    }
                }

                val isApiKeyValid = apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY"

                if (isApiKeyValid) {
                    _uploadState.value = UploadState.Processing(
                        currentPage = pageNum,
                        totalPages = totalPages,
                        statusText = "جاري تحليل الصفحة $pageNum واستخراج البيانات بالذكاء الاصطناعي...",
                        successCount = successCount,
                        skippedCount = skippedCount,
                        sessionId = sessionId
                    )

                    // Check internet connectivity
                    if (!isNetworkAvailable(context)) {
                        bitmap.recycle()
                        throw java.io.IOException("انقطع الاتصال بالإنترنت أثناء معالجة الصفحة $pageNum. تم حفظ الصفحات السابقة.")
                    }

                    try {
                        val base64Image = bitmapToBase64(bitmap)
                        val responseText = callGeminiForExtraction(apiKey, base64Image)
                        if (responseText != null) {
                            val parsed = parseGeminiResponse(responseText)
                            name = parsed.first.ifEmpty { "موظف مسلسل $pageNum" }
                            insuranceNumber = parsed.second
                        }
                    } catch (e: Exception) {
                        Log.e("TimesheetViewModel", "Gemini extraction failed for page $pageNum", e)
                        name = "خطأ: ${e.message ?: e.toString()}"
                        insuranceNumber = "ERR"
                        // If network error specifically, throw it to pause
                        if (e is java.io.IOException || e.message?.contains("Unable to resolve host") == true || e.message?.contains("network") == true) {
                            bitmap.recycle()
                            throw java.io.IOException("انقطع الاتصال بالإنترنت أثناء معالجة الصفحة $pageNum. تم حفظ الصفحات السابقة.")
                        }
                        // Keep default name and continue for other parser exceptions
                    }
                }
            }

            bitmap.recycle()

            var shouldImport = true
            if (filterEnabled) {
                val matchedEmp = findEmployeeInList(name, insuranceNumber, currentManaged)
                if (matchedEmp != null) {
                    if (!matchedEmp.isActive) {
                        shouldImport = false
                    }
                } else {
                    // Brand new employee! Auto-add them as active and import them
                    val cleanName = name.trim()
                    if (cleanName.isNotEmpty() && !cleanName.startsWith("موظف مسلسل")) {
                        if (autoAddedEmployees.none { it.name.trim().lowercase() == cleanName.lowercase() }) {
                            autoAddedEmployees.add(Employee(name = cleanName, insuranceNumber = insuranceNumber, isActive = true))
                        }
                    }
                }
            }

            if (shouldImport) {
                if (!filterEnabled) {
                    val cleanName = name.trim()
                    if (cleanName.isNotEmpty() && !cleanName.startsWith("موظف مسلسل")) {
                        if (autoAddedEmployees.none { it.name.trim().lowercase() == cleanName.lowercase() }) {
                            autoAddedEmployees.add(Employee(name = cleanName, insuranceNumber = insuranceNumber, isActive = true))
                        }
                    }
                }

                val existingWhatsapp = getSavedWhatsappNumber(context, name, insuranceNumber).ifEmpty {
                    repository.findLastWhatsappNumber(name, insuranceNumber) ?: ""
                }

                val employeeTimesheet = EmployeeTimesheet(
                    sessionId = sessionId,
                    serial = pageNum,
                    name = name,
                    insuranceNumber = insuranceNumber,
                    imagePath = imageFile.absolutePath,
                    whatsappNumber = existingWhatsapp
                )
                
                // Save incrementally!
                repository.insertTimesheet(employeeTimesheet)
                successCount++
                
                // Update live counts
                refreshSessionCounts()
            } else {
                skippedCount++
                if (imageFile.exists()) {
                    imageFile.delete()
                }
            }
        }

        // Save new employees automatically
        if (autoAddedEmployees.isNotEmpty()) {
            val updatedList = currentManaged.toMutableList()
            autoAddedEmployees.forEach { newEmp ->
                if (updatedList.none { it.name.trim().lowercase() == newEmp.name.trim().lowercase() }) {
                    updatedList.add(newEmp)
                }
            }
            saveManagedEmployees(context, updatedList)
        }

        pdfRenderer.close()
        fileDescriptor.close()

        if (!isProcessingCancelled) {
            // Delete the PDF if processing is 100% complete to free up space
            if (pdfFile.exists()) {
                pdfFile.delete()
            }
            _uploadState.value = UploadState.Success(sessionId, fileName)
            _selectedSessionId.value = sessionId
        }
        
        // Refresh counts at the end
        refreshSessionCounts()
    }

    fun exportSessionToCsv(context: Context, sessionId: Long, fileName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val timesheets = repository.getTimesheetsForSessionList(sessionId)
                val csvBuilder = StringBuilder()
                // Excel-compatible BOM for UTF-8 so Arabic characters display perfectly!
                csvBuilder.append('\ufeff')
                csvBuilder.append("المسلسل,اسم الموظف,رقم التأمين,رقم الواتساب\n")
                timesheets.forEach { item ->
                    csvBuilder.append("${item.serial},\"${item.name}\",\"${item.insuranceNumber}\",\"${item.whatsappNumber}\"\n")
                }
                
                val outputFolder = File(context.filesDir, "timesheets")
                outputFolder.mkdirs()
                val csvFile = File(outputFolder, "export_${sessionId}.csv")
                csvFile.writeText(csvBuilder.toString(), Charsets.UTF_8)
                
                // Share the CSV file
                withContext(Dispatchers.Main) {
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "com.example.fileprovider",
                        csvFile
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val chooser = Intent.createChooser(intent, "تصدير كشف التيم شيت")
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(chooser)
                }
            } catch (e: Exception) {
                Log.e("TimesheetViewModel", "Error exporting CSV", e)
            }
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    private suspend fun callGeminiForExtraction(apiKey: String, base64Image: String): String? {
        val prompt = """
            This is a rendered salary slip / timesheet of an employee of "Alexandria Petroleum Maintenance Co. (PETROMAINT)" (شركة إسكندرية للصيانة البترولية - بترومنت).
            
            Please carefully analyze the image and extract:
            1. The Employee Name (اسم الموظف):
               - Look for the line under "بيان بمفردات المرتب" containing the full Arabic name of the employee.
               - For example, "حمادة النادي المتولي عبد الرحيم فني كهرباء..." -> the employee's name is "حمادة النادي المتولي عبد الرحيم". Extract the full human name (exclude job title/level like "فني كهرباء بالمستوى الثاني" if possible, but keep the complete name).
            
            2. The Insurance Number / Employee ID (الرقم التأميني أو الكود):
               - This is located in the top-right corner of the document, directly preceding or next to/above the name.
               - CRITICAL LAYOUT RULE: In these documents, this ID code is often split across two rows! The main digits are on the first row (e.g., "20531" or "٢٠٥٣١"), and the last digit is placed directly below it on the second row (e.g., "3" or "٣"). You must combine them together into a single continuous number (e.g., "205313").
               - Always check the top-right area for these numbers. Combine the first line's digits with any single digit immediately below them on the second line to get the complete insurance number/ID (e.g., "20531" + "3" -> "205313").
            
            Respond strictly in valid JSON format.
        """.trimIndent()

        val schema = ResponseSchema(
            type = "OBJECT",
            properties = mapOf(
                "name" to SchemaProperty(type = "STRING", description = "The extracted Arabic full name of the employee"),
                "insurance_number" to SchemaProperty(type = "STRING", description = "The extracted combined insurance number or code of the employee")
            ),
            required = listOf("name", "insurance_number")
        )

        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                responseSchema = schema
            )
        )

        val models = listOf("gemini-2.5-flash", "gemini-3.1-flash-lite-preview", "gemini-3.5-flash")
        var lastException: Exception? = null

        for (model in models) {
            try {
                Log.d("TimesheetViewModel", "Attempting extraction with model: $model")
                val response = GeminiClient.service.generateContent(model, apiKey, request)
                val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!text.isNullOrEmpty()) {
                    Log.d("TimesheetViewModel", "Successfully extracted with model: $model")
                    return text
                }
            } catch (e: Exception) {
                Log.w("TimesheetViewModel", "Model $model failed: ${e.message}")
                lastException = e
            }
        }
        throw lastException ?: Exception("All Gemini models failed to extract details")
    }

    private fun parseGeminiResponse(rawText: String): Pair<String, String> {
        return try {
            val startIndex = rawText.indexOf('{')
            val endIndex = rawText.lastIndexOf('}')
            if (startIndex == -1 || endIndex == -1 || endIndex < startIndex) {
                return Pair("", "")
            }
            val jsonString = rawText.substring(startIndex, endIndex + 1)
            val json = JSONObject(jsonString)
            val name = json.optString("name", "").trim()
            val insuranceNumber = json.optString("insurance_number", "").trim()
            Pair(name, insuranceNumber)
        } catch (e: Exception) {
            Log.e("TimesheetViewModel", "Error parsing JSON response: $rawText", e)
            Pair("", "")
        }
    }

    private fun getSavedWhatsappNumber(context: Context, name: String, insuranceNumber: String): String {
        val prefs = context.getSharedPreferences("employee_contacts_prefs", Context.MODE_PRIVATE)
        val cleanName = name.trim()
        if (cleanName.isNotEmpty()) {
            val savedByName = prefs.getString("contact_name_$cleanName", "") ?: ""
            if (savedByName.isNotEmpty()) {
                return savedByName
            }
        }
        val cleanInsurance = insuranceNumber.trim()
        if (cleanInsurance.isNotEmpty()) {
            val savedByInsurance = prefs.getString("contact_insurance_$cleanInsurance", "") ?: ""
            if (savedByInsurance.isNotEmpty()) {
                return savedByInsurance
            }
        }
        return ""
    }

    private fun saveWhatsappNumber(context: Context, name: String, insuranceNumber: String, number: String) {
        if (number.isBlank()) return
        val prefs = context.getSharedPreferences("employee_contacts_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val cleanName = name.trim()
        if (cleanName.isNotEmpty()) {
            editor.putString("contact_name_$cleanName", number)
        }
        val cleanInsurance = insuranceNumber.trim()
        if (cleanInsurance.isNotEmpty()) {
            editor.putString("contact_insurance_$cleanInsurance", number)
        }
        editor.apply()
    }

    fun loadManagedEmployees(context: Context) {
        val prefs = context.getSharedPreferences("managed_employees_prefs", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("employees_list", "[]") ?: "[]"
        val list = mutableListOf<Employee>()
        try {
            val jsonArray = org.json.JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Employee(
                        name = obj.getString("name"),
                        insuranceNumber = obj.optString("insuranceNumber", ""),
                        isActive = obj.optBoolean("isActive", true),
                        pageNumber = obj.optInt("pageNumber", 0)
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("TimesheetViewModel", "Failed to load employees", e)
        }
        _managedEmployees.value = list
    }

    fun saveManagedEmployees(context: Context, list: List<Employee>) {
        val prefs = context.getSharedPreferences("managed_employees_prefs", Context.MODE_PRIVATE)
        try {
            val jsonArray = org.json.JSONArray()
            list.forEach { emp ->
                val obj = org.json.JSONObject()
                obj.put("name", emp.name)
                obj.put("insuranceNumber", emp.insuranceNumber)
                obj.put("isActive", emp.isActive)
                obj.put("pageNumber", emp.pageNumber)
                jsonArray.put(obj)
            }
            prefs.edit().putString("employees_list", jsonArray.toString()).apply()
        } catch (e: Exception) {
            Log.e("TimesheetViewModel", "Failed to save employees", e)
        }
        _managedEmployees.value = list
    }

    fun deleteEmployee(context: Context, name: String) {
        val currentList = _managedEmployees.value.toMutableList()
        currentList.removeAll { it.name.trim().lowercase() == name.trim().lowercase() }
        saveManagedEmployees(context, currentList)
    }

    fun addEmployee(context: Context, employee: Employee) {
        val currentList = _managedEmployees.value.toMutableList()
        if (currentList.none { it.name.trim().lowercase() == employee.name.trim().lowercase() }) {
            currentList.add(employee)
            saveManagedEmployees(context, currentList)
        }
    }

    fun updateEmployee(context: Context, oldName: String, updatedEmployee: Employee) {
        val currentList = _managedEmployees.value.toMutableList()
        val index = currentList.indexOfFirst { it.name.trim().lowercase() == oldName.trim().lowercase() }
        if (index != -1) {
            currentList[index] = updatedEmployee
            saveManagedEmployees(context, currentList)
        }
    }

    fun toggleEmployeeActive(context: Context, name: String) {
        val currentList = _managedEmployees.value.map {
            if (it.name.trim().lowercase() == name.trim().lowercase()) {
                it.copy(isActive = !it.isActive)
            } else {
                it
            }
        }
        saveManagedEmployees(context, currentList)
    }

    fun setAllEmployeesActive(context: Context, active: Boolean) {
        val currentList = _managedEmployees.value.map {
            it.copy(isActive = active)
        }
        saveManagedEmployees(context, currentList)
    }

    fun exportCsv(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    // Adding BOM to support UTF-8 in Excel
                    outputStream.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
                    outputStream.write("الاسم,الرقم التأميني,رقم الصفحة,نشط\n".toByteArray(Charsets.UTF_8))
                    _managedEmployees.value.forEach { emp ->
                        val name = emp.name.replace(",", " ")
                        val ins = emp.insuranceNumber.replace(",", " ")
                        val page = emp.pageNumber.toString()
                        val active = if (emp.isActive) "نعم" else "لا"
                        val line = "$name,$ins,$page,$active\n"
                        outputStream.write(line.toByteArray(Charsets.UTF_8))
                    }
                }
            } catch (e: Exception) {
                Log.e("TimesheetViewModel", "Failed to export CSV", e)
            }
        }
    }

    fun importCsv(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val newEmployees = mutableListOf<Employee>()
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val reader = inputStream.bufferedReader(Charsets.UTF_8)
                    val header = reader.readLine()
                    var line = reader.readLine()
                    while (line != null) {
                        val parts = line.split(",")
                        if (parts.isNotEmpty()) {
                            val name = parts.getOrNull(0)?.trim() ?: ""
                            val ins = parts.getOrNull(1)?.trim() ?: ""
                            val page = parts.getOrNull(2)?.trim()?.toIntOrNull() ?: 0
                            val activeStr = parts.getOrNull(3)?.trim()
                            val active = activeStr != "لا" && activeStr != "false" && activeStr != "0"
                            if (name.isNotEmpty()) {
                                newEmployees.add(Employee(name, ins, active, page))
                            }
                        }
                        line = reader.readLine()
                    }
                }
                
                if (newEmployees.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        saveManagedEmployees(context, newEmployees)
                    }
                }
            } catch (e: Exception) {
                Log.e("TimesheetViewModel", "Failed to import CSV", e)
            }
        }
    }
}

class TimesheetViewModelFactory(private val repository: TimesheetRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimesheetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TimesheetViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
