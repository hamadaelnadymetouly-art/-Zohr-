package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.ContactsContract
import android.content.pm.PackageManager
import android.Manifest
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.AppThemeStyle
import androidx.compose.material.icons.filled.Settings
import com.example.data.AppDatabase
import com.example.data.EmployeeTimesheet
import com.example.data.TimesheetRepository
import com.example.data.TimesheetSession
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.Employee
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Checkbox
import com.example.viewmodel.TimesheetViewModel
import com.example.viewmodel.TimesheetViewModelFactory
import com.example.viewmodel.UploadState
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val sharedPrefs = getSharedPreferences("app_settings", MODE_PRIVATE)
        val initialThemeStr = sharedPrefs.getString("app_theme_style", AppThemeStyle.PETROMAINT_LIGHT.name)
        val initialTheme = try {
            AppThemeStyle.valueOf(initialThemeStr ?: AppThemeStyle.PETROMAINT_LIGHT.name)
        } catch (e: Exception) {
            AppThemeStyle.PETROMAINT_LIGHT
        }

        setContent {
            var currentTheme by remember { mutableStateOf(initialTheme) }
            
            MyApplicationTheme(themeStyle = currentTheme) {
                // Force Right-to-Left RTL for perfect Arabic experience
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    val context = LocalContext.current
                    val database = AppDatabase.getDatabase(context)
                    val repository = TimesheetRepository(database.timesheetDao())
                    val viewModel: TimesheetViewModel = viewModel(
                        factory = TimesheetViewModelFactory(repository)
                    )

                    MainScreen(
                        viewModel = viewModel,
                        currentTheme = currentTheme,
                        onThemeChange = { newTheme ->
                            currentTheme = newTheme
                            sharedPrefs.edit().putString("app_theme_style", newTheme.name).apply()
                        }
                    )
                }
            }
        }
    }
}

fun String.normalizeArabic(): String {
    return this.replace("ة", "ه")
        .replace("أ", "ا")
        .replace("إ", "ا")
        .replace("آ", "ا")
        .replace("ى", "ي")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: TimesheetViewModel,
    currentTheme: AppThemeStyle,
    onThemeChange: (AppThemeStyle) -> Unit
) {
    val context = LocalContext.current
    val sessions by viewModel.sessions.collectAsState()
    val sessionTimesheetCounts by viewModel.sessionTimesheetCounts.collectAsState()
    val selectedSessionId by viewModel.selectedSessionId.collectAsState()
    val timesheets by viewModel.selectedSessionTimesheets.collectAsState()
    val uploadState by viewModel.uploadState.collectAsState()
    val managedEmployees by viewModel.managedEmployees.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Files, 1 = Employees
    var searchQuery by remember { mutableStateOf("") }
    var showExitDialog by remember { mutableStateOf(false) }
    
    var showDisclaimerDialog by rememberSaveable { mutableStateOf(true) }
    
    val activity = (LocalContext.current as? ComponentActivity)

    if (showDisclaimerDialog) {
        AlertDialog(
            onDismissRequest = { showDisclaimerDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تنويه هام", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            text = {
                Text(
                    text = "هذا التطبيق غير رسمي ولا يمثل شركة الإسكندرية للصيانة البترولية (بترومنت) بأي شكل من الأشكال، ولم يصدر عنها.\n\n" +
                           "تم تطوير هذا التطبيق كأداة مساعدة لتسهيل عمل الإداريين في المواقع المختلفة، ولتنظيم وتسريع عملية إعادة توجيه التيم شيت للموظفين.",
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Right
                )
            },
            confirmButton = {
                Button(
                    onClick = { showDisclaimerDialog = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("موافق")
                }
            }
        )
    }

    BackHandler {
        if (searchQuery.isNotEmpty()) {
            searchQuery = ""
        } else if (selectedSessionId != null) {
            viewModel.selectSession(null)
        } else if (activeTab != 0) {
            activeTab = 0
        } else {
            showExitDialog = true
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إغلاق التطبيق", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    text = "هل تريد بالتأكيد الخروج من التطبيق؟ يتم حفظ جميع بياناتك تلقائياً.",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { 
                        showExitDialog = false
                        activity?.finish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("إغلاق")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        viewModel.loadManagedEmployees(context)
    }

    var showEditDialogFor by remember { mutableStateOf<EmployeeTimesheet?>(null) }
    var showImageFullscreenItem by remember { mutableStateOf<EmployeeTimesheet?>(null) }
    
    var isProcessingMinimized by remember { mutableStateOf(false) }
    var lastProcessingSessionId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(uploadState) {
        if (uploadState is UploadState.Processing) {
            val currentSessionId = (uploadState as UploadState.Processing).sessionId
            if (currentSessionId != lastProcessingSessionId) {
                isProcessingMinimized = false
                lastProcessingSessionId = currentSessionId
            }
        } else {
            lastProcessingSessionId = null
        }
    }

    var pendingPdfUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPdfName by remember { mutableStateOf("") }

    var extractionMode by remember { mutableStateOf(1) } // 0=AI, 1=Employee List, 2=Clone
    var selectedCloneSessionId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(pendingPdfUri) {
        if (pendingPdfUri != null) {
            extractionMode = 1
            selectedCloneSessionId = sessions.firstOrNull()?.id
        }
    }

    // Launcher for PDF picking
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = getFileName(context, uri)
            pendingPdfUri = uri
            pendingPdfName = fileName
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_company_logo),
                            contentDescription = "بترومنت",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مستخرج التيم شيت",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (selectedSessionId == null) "شركة إسكندرية للصيانة البترولية" else {
                                    val activeSession = sessions.find { it.id == selectedSessionId }
                                    activeSession?.fileName ?: ""
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (selectedSessionId != null) {
                        IconButton(onClick = { viewModel.selectSession(null) }) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward, // RTL Forward means Back in English
                                contentDescription = "رجوع"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    // Settings button
                    var showSettingsDialog by remember { mutableStateOf(false) }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "الإعدادات",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    if (selectedSessionId == null) {
                        // Quick instructions button
                        var showInfo by remember { mutableStateOf(false) }
                        IconButton(onClick = { showInfo = true }) {
                            Icon(Icons.Default.Info, contentDescription = "معلومات")
                        }
                        if (showInfo) {
                            Dialog(onDismissRequest = { showInfo = false }) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "عن التطبيق",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "هذا التطبيق مصمم لمساعدتك في إدارة التيم شيت الخاص بالموظفين وتوزيعه بسهولة من خلال الخطوات التالية:\n\n" +
                                                    "1️⃣ اختر ملف PDF يحتوي على صفحات التيم شيت للموظفين (كل صفحة مخصصة لموظف).\n" +
                                                    "2️⃣ يقوم التطبيق تلقائياً باستخراج كل صفحة كصورة وحفظها.\n" +
                                            "3️⃣ يتم استخدام الذكاء الاصطناعي (Gemini) لاستخراج اسم الموظف والرقم المالي من الصورة تلقائياً، أو يمكنك إدخالهم يدوياً.\n" +
                                                    "4️⃣ يتم ترتيب الموظفين وفقاً لمسلسل يطابق رقم الصفحة في ملف الـ PDF.\n" +
                                                    "5️⃣ يمكنك الضغط على زر مشاركة الواتساب لإرسال صورة التيم شيت الخاصة بالموظف مباشرة إليه.",
                                            fontSize = 14.sp,
                                            lineHeight = 22.sp,
                                            textAlign = TextAlign.Right
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(onClick = { showInfo = false }) {
                                            Text("موافق")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showSettingsDialog) {
                        ThemeSelectionDialog(
                            currentTheme = currentTheme,
                            onThemeSelect = onThemeChange,
                            onDismiss = { showSettingsDialog = false }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedSessionId == null && activeTab == 0) {
                FloatingActionButton(
                    onClick = { pdfPickerLauncher.launch("application/pdf") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("import_pdf_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "إضافة")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("رفع تيم شيت جديد (PDF)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Global Search Bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "بحث",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "بحث...",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            androidx.compose.foundation.text.BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_input"),
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Start,
                                    textDirection = androidx.compose.ui.text.style.TextDirection.ContentOrRtl
                                )
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "مسح",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (selectedSessionId == null) {
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    ) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { 
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("ملفات التيم شيت", fontWeight = FontWeight.Bold)
                                }
                            }
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { 
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text("قائمة الموظفين (${managedEmployees.size})", fontWeight = FontWeight.Bold)
                                }
                            }
                        )
                    }

                    if (activeTab == 0) {
                        if (sessions.isEmpty()) {
                            EmptyStateHome { pdfPickerLauncher.launch("application/pdf") }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    PetromaintHeaderBanner(modifier = Modifier.padding(bottom = 8.dp))
                                }
                                item {
                                    Text(
                                        "ملفات التيم شيت المرفوعة",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                items(sessions, key = { it.id }) { session ->
                                    val processedCount = sessionTimesheetCounts[session.id] ?: 0
                                    val isIncomplete = viewModel.isSessionIncomplete(context, session.id)
                                    SessionCard(
                                        session = session,
                                        processedCount = processedCount,
                                        isIncomplete = isIncomplete,
                                        onClick = { viewModel.selectSession(session.id) },
                                        onDelete = { viewModel.deleteSession(session.id) },
                                        onResume = { viewModel.resumeSession(context, session.id, session.fileName, session.totalPages) },
                                        onExport = { viewModel.exportSessionToCsv(context, session.id, session.fileName) },
                                        onRename = { newName -> viewModel.renameSession(session.id, newName) }
                                    )
                                }
                            }
                        }
                    } else {
                        EmployeesListView(
                            employees = managedEmployees,
                            searchQuery = searchQuery,
                            onAddEmployee = { newEmp -> viewModel.addEmployee(context, newEmp) },
                            onEditEmployee = { oldName, updatedEmp -> viewModel.updateEmployee(context, oldName, updatedEmp) },
                            onDeleteEmployee = { name -> viewModel.deleteEmployee(context, name) },
                            onToggleEmployeeActive = { name -> viewModel.toggleEmployeeActive(context, name) },
                            onSelectAll = { active -> viewModel.setAllEmployeesActive(context, active) },
                            onImportCsv = { uri -> viewModel.importCsv(context, uri) },
                            onExportCsv = { uri -> viewModel.exportCsv(context, uri) }
                        )
                    }
                } else {
                // Session details view: list of employees in selected session
                val normalizedSearchQuery = searchQuery.normalizeArabic()
                val filteredTimesheets = timesheets.filter {
                    it.name.normalizeArabic().contains(normalizedSearchQuery, ignoreCase = true) ||
                            it.insuranceNumber.contains(normalizedSearchQuery) ||
                            it.serial.toString() == normalizedSearchQuery
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    // Session summary card (Professional Polish theme)
                    val activeSession = sessions.find { it.id == selectedSessionId }
                    if (activeSession != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "الملف الحالي:",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = activeSession.fileName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "مستخرج: ${timesheets.size}",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    FilledTonalButton(
                                        onClick = { viewModel.exportSessionToCsv(context, activeSession.id, activeSession.fileName) },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "تنزيل الكشف",
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تنزيل الكشف", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (filteredTimesheets.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "لا توجد نتائج",
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "لا توجد نتائج تطابق بحثك",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.outline,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)
                        ) {
                            items(filteredTimesheets, key = { it.id }) { item ->
                                EmployeeTimesheetCard(
                                    item = item,
                                    onEdit = { showEditDialogFor = item },
                                    onShare = {
                                        shareTimesheet(context, item)
                                        viewModel.updateEmployeeTimesheet(item.copy(isShared = true), context)
                                    },
                                    onImageClick = { showImageFullscreenItem = item }
                                )
                            }
                        }
                    }
                }
            }
            }
            
            // Processing / Uploading Overlay
            AnimatedVisibility(
                visible = uploadState is UploadState.Processing,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                val state = uploadState as? UploadState.Processing
                if (state != null) {
                    val sessionName = sessions.find { it.id == state.sessionId }?.fileName ?: "timesheet.pdf"
                    ProcessingOverlay(
                        state = state,
                        isMinimized = isProcessingMinimized,
                        onMinimizeToggle = { isProcessingMinimized = !isProcessingMinimized },
                        onCancel = { viewModel.cancelProcessing() },
                        onExport = { viewModel.exportSessionToCsv(context, state.sessionId, sessionName) }
                    )
                }
            }

            // Error Dialog
            if (uploadState is UploadState.Error) {
                val errorState = uploadState as UploadState.Error
                val errorMsg = errorState.message
                val sessionId = errorState.sessionId
                val isIncomplete = sessionId != null && viewModel.isSessionIncomplete(context, sessionId)
                val sessionName = if (sessionId != null) sessions.find { it.id == sessionId }?.fileName ?: "timesheet.pdf" else "timesheet.pdf"
                val sessionTotalPages = if (sessionId != null) sessions.find { it.id == sessionId }?.totalPages ?: 0 else 0

                Dialog(onDismissRequest = { viewModel.resetUploadState() }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "خطأ",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "توقف معالجة الملف",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                errorMsg,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                            )

                            if (errorState.successCount > 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "تم استخراج ${errorState.successCount} موظف بنجاح وحفظهم.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (isIncomplete && sessionId != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.resetUploadState()
                                            viewModel.resumeSession(context, sessionId, sessionName, sessionTotalPages)
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onErrorContainer)
                                    ) {
                                        Text("استئناف", fontSize = 12.sp, color = MaterialTheme.colorScheme.errorContainer)
                                    }

                                    if (errorState.successCount > 0) {
                                        Button(
                                            onClick = {
                                                viewModel.exportSessionToCsv(context, sessionId, sessionName)
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f))
                                        ) {
                                            Text("تنزيل كشف", fontSize = 12.sp, color = MaterialTheme.colorScheme.errorContainer)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            TextButton(
                                onClick = { viewModel.resetUploadState() }
                            ) {
                                Text("إغلاق التنبيه", color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Edit Employee Dialog
            if (showEditDialogFor != null) {
                EditEmployeeDialog(
                    item = showEditDialogFor!!,
                    onDismiss = { showEditDialogFor = null },
                    onSave = { updatedItem ->
                        viewModel.updateEmployeeTimesheet(updatedItem, context)
                        showEditDialogFor = null
                    }
                )
            }



            // Fullscreen Image Dialog
            if (showImageFullscreenItem != null) {
                FullscreenImageDialog(
                    item = showImageFullscreenItem!!,
                    onDismiss = { showImageFullscreenItem = null },
                    onShare = {
                        shareTimesheet(context, showImageFullscreenItem!!)
                        viewModel.updateEmployeeTimesheet(showImageFullscreenItem!!.copy(isShared = true), context)
                    }
                )
            }

            // New PDF Upload Options Dialog (to clear old content or append)
            if (pendingPdfUri != null) {
                Dialog(onDismissRequest = {
                    pendingPdfUri = null
                    pendingPdfName = ""
                }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "خيارات رفع الملف الجديد",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "لقد اخترت الملف:\n\"$pendingPdfName\"",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                            if (sessions.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "هل ترغب في تفريغ ومسح البيانات القديمة كلياً، أم الاحتفاظ بالملفات القديمة وإضافة هذا الملف كملف إضافي؟",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 16.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        text = "طريقة استخراج أسماء الموظفين:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Option 0: AI
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { extractionMode = 0 },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = extractionMode == 0,
                                            onClick = { extractionMode = 0 }
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("استخدام الذكاء الاصطناعي AI", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                    
                                    // Option 1: Employee List
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { extractionMode = 1 },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = extractionMode == 1,
                                            onClick = { extractionMode = 1 }
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Column {
                                            Text("من قائمة الموظفين (الأسرع)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                            Text("جلب الصفحة المسجلة لكل موظف في قائمة الموظفين", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    
                                    // Option 2: Clone from previous session
                                    if (sessions.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable { extractionMode = 2 },
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = extractionMode == 2,
                                                onClick = { extractionMode = 2 }
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("من ترتيب شهر سابق", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        }
                                        
                                        if (extractionMode == 2) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            var dropdownExpanded by remember { mutableStateOf(false) }
                                            val selectedSession = sessions.find { it.id == selectedCloneSessionId } ?: sessions.firstOrNull()
                                            
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                                    .clickable { dropdownExpanded = true }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = selectedSession?.fileName ?: "اختر الكشف السابق",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Default.ArrowBack,
                                                        contentDescription = null,
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .rotate(-90f),
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }

                                                DropdownMenu(
                                                    expanded = dropdownExpanded,
                                                    onDismissRequest = { dropdownExpanded = false },
                                                    modifier = Modifier.fillMaxWidth(0.8f)
                                                ) {
                                                    sessions.forEach { sess ->
                                                        DropdownMenuItem(
                                                            text = {
                                                                Column {
                                                                    Text(sess.fileName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                                    Text("${sess.totalPages} صفحة - ${formatDateTime(sess.createdAt)}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                                }
                                                            },
                                                            onClick = {
                                                                selectedCloneSessionId = sess.id
                                                                dropdownExpanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            if (sessions.isEmpty()) {
                                Button(
                                    onClick = {
                                        val uri = pendingPdfUri!!
                                        val name = pendingPdfName
                                        val cloneId = when (extractionMode) {
                                            0 -> -1L
                                            1 -> -2L
                                            else -> selectedCloneSessionId
                                        }
                                        pendingPdfUri = null
                                        pendingPdfName = ""
                                        viewModel.clearAllAndImportPdf(uri, context, name, cloneId)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("ابدأ الاستخراج", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                // Option 1: Clear old and upload new
                                Button(
                                    onClick = {
                                        val uri = pendingPdfUri!!
                                        val name = pendingPdfName
                                        val cloneId = when (extractionMode) {
                                            0 -> -1L
                                            1 -> -2L
                                            else -> selectedCloneSessionId
                                        }
                                        pendingPdfUri = null
                                        pendingPdfName = ""
                                        viewModel.clearAllAndImportPdf(uri, context, name, cloneId)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("تفريغ القديم وإضافة الجديد (مسح)", fontWeight = FontWeight.Bold)
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
    
                                // Option 2: Append new without clearing
                                FilledTonalButton(
                                    onClick = {
                                        val uri = pendingPdfUri!!
                                        val name = pendingPdfName
                                        val cloneId = when (extractionMode) {
                                            0 -> -1L
                                            1 -> -2L
                                            else -> selectedCloneSessionId
                                        }
                                        pendingPdfUri = null
                                        pendingPdfName = ""
                                        viewModel.importPdf(uri, context, name, cloneId)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("الاحتفاظ بالقديم وإضافة الجديد", fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Option 3: Cancel
                            OutlinedButton(
                                onClick = {
                                    pendingPdfUri = null
                                    pendingPdfName = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text("إلغاء", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateHome(onImportClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PetromaintHeaderBanner()
        
        Spacer(modifier = Modifier.weight(1f))
        
        Image(
            painter = painterResource(id = R.drawable.ic_company_logo),
            contentDescription = "بترومنت",
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "إدارة التيم شيت (بترومنت)",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "مرحباً بك في التطبيق المخصص لشركة إسكندرية للصيانة البترولية. ارفع ملف PDF يحتوي على كشوف مرتبات وتيم شيت الموظفين وسنقوم باستخراج البيانات ومشاركتها عبر الواتساب.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        
        Spacer(modifier = Modifier.weight(1.2f))
        
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "اضغط على الزر العائم بالأسفل لرفع ملف جديد (PDF)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SessionCard(
    session: TimesheetSession,
    processedCount: Int,
    isIncomplete: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onResume: () -> Unit,
    onExport: () -> Unit,
    onRename: (String) -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var expandedMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(session.fileName) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp)
            .clickable(onClick = onClick)
            .testTag("session_card_${session.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Info Section (Right side in RTL)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = session.fileName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date/Time
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val dateTimeParts = formatDateTime(session.createdAt).split(" ")
                            val date = if (dateTimeParts.isNotEmpty()) dateTimeParts[0] else ""
                            val mmdd = if (date.contains("-") && date.split("-").size >= 3) {
                                val parts = date.split("-")
                                "${parts[1]}/${parts[2]}"
                            } else date
                            val time = if (dateTimeParts.size > 1) dateTimeParts.drop(1).joinToString(" ") else ""
                            
                            Text(
                                text = "$mmdd $time",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                        
                        // Count
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = if (isIncomplete) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val countText = if (isIncomplete) "$processedCount / ${session.totalPages}" else "${session.totalPages}"
                            Text(
                                text = countText,
                                fontSize = 12.sp,
                                color = if (isIncomplete) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Door / Open Button
                IconButton(
                    onClick = onClick,
                    modifier = Modifier
                        .size(36.dp)
                        .background(if (isIncomplete) MaterialTheme.colorScheme.tertiaryContainer else Color(0xFFE8F5E9), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isIncomplete) Icons.Default.Refresh else Icons.Default.ExitToApp,
                        contentDescription = "فتح",
                        tint = if (isIncomplete) MaterialTheme.colorScheme.onTertiaryContainer else Color(0xFF2E7D32),
                        modifier = Modifier.size(20.dp).graphicsLayer { scaleX = -1f }
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Three dots menu (Far left in RTL)
                Box {
                    IconButton(
                        onClick = { expandedMenu = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "خيارات",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("تعديل الاسم") },
                            onClick = { 
                                expandedMenu = false
                                renameText = session.fileName
                                showRenameDialog = true
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("حذف", color = MaterialTheme.colorScheme.error) },
                            onClick = { 
                                expandedMenu = false
                                showDeleteConfirm = true
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        )
                    }
                }
            }

            if (isIncomplete) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onResume,
                        modifier = Modifier.weight(1f).height(36.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) {
                        Text("استكمال استخراج البيانات", fontSize = 13.sp)
                    }
                }
            }
        }
    }
    
    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("تعديل اسم الملف", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (renameText.isNotBlank()) {
                        onRename(renameText)
                    }
                    showRenameDialog = false
                }) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
    
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("تأكيد الحذف", fontWeight = FontWeight.Bold) },
            text = { Text("هل أنت متأكد من حذف هذا التيم شيت (${session.fileName})؟ لا يمكن التراجع عن هذا الإجراء.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}


@Composable
fun EmployeeTimesheetCard(
    item: com.example.data.EmployeeTimesheet,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onImageClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 12.dp)
            .clickable { onImageClick() },
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(10.dp)
        ) {
            // Top Section
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Texts on the right (Start in RTL)
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
                        // Serial
                        val serialStr = item.serial.toString()
                        val serialFormatted = if (serialStr.length == 1 && serialStr.toIntOrNull() != null) "0$serialStr" else serialStr
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE3F2FD), RoundedCornerShape(6.dp))
                                .border(1.dp, Color(0xFF90CAF9), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = serialFormatted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1565C0)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = item.name.ifBlank { "بدون اسم" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
                         Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF1976D2))
                         Spacer(modifier = Modifier.width(4.dp))
                         Text(
                             text = "الرقم المالي: ${if (item.insuranceNumber.isNotBlank()) item.insuranceNumber else "-"}",
                             fontSize = 12.sp,
                             fontWeight = FontWeight.Bold,
                             color = MaterialTheme.colorScheme.onSurfaceVariant
                         )
                         
                         Spacer(modifier = Modifier.width(12.dp))
                         
                         // Page number red box
                         Box(
                             modifier = Modifier
                                 .background(Color(0xFFFFF0F5), RoundedCornerShape(4.dp))
                                 .padding(horizontal = 4.dp, vertical = 2.dp)
                         ) {
                             Text(
                                 text = "صفحة ${item.serial}",
                                 color = Color(0xFFD32F2F),
                                 fontWeight = FontWeight.Bold,
                                 fontSize = 9.sp
                             )
                         }
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onShare,
                            colors = ButtonDefaults.buttonColors(containerColor = if (item.isShared) Color(0xFF2ED573) else Color(0xFF1976D2)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = if (item.isShared) "تمت المشاركة ✔️✔️" else "مشاركة",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (!item.isShared) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Image Thumbnail (Left/End)
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(110.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.imagePath.isNotBlank()) {
                        val imageFile = java.io.File(item.imagePath)
                        if (imageFile.exists()) {
                            val bitmap = android.graphics.BitmapFactory.decodeFile(imageFile.absolutePath)
                            if (bitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "صورة الموظف",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                            }
                        } else {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                        }
                    } else {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                    }
                    // Magnifying glass icon overlay
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "تكبير الصورة",
                        modifier = Modifier
                            .size(24.dp)
                            .background(Color.White.copy(alpha = 0.7f), CircleShape)
                            .padding(4.dp),
                        tint = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun PlaceholderImage() {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEmployeeDialog(
    item: EmployeeTimesheet,
    onDismiss: () -> Unit,
    onSave: (EmployeeTimesheet) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var insuranceNumber by remember { mutableStateOf(item.insuranceNumber) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "تعديل بيانات الموظف (صفحة ${item.serial})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الموظف") },
                    placeholder = { Text("أدخل الاسم الكامل") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_name_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = insuranceNumber,
                    onValueChange = { insuranceNumber = it },
                    label = { Text("الرقم المالي") },
                    placeholder = { Text("أدخل الرقم المالي") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_insurance_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            onSave(
                                item.copy(
                                    name = name,
                                    insuranceNumber = insuranceNumber
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_employee_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("حفظ")
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إلغاء")
                    }
                }
            }
        }
    }
}



@Composable
fun FullscreenImageDialog(
    item: EmployeeTimesheet,
    onDismiss: () -> Unit,
    onShare: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offset += pan
                            } else {
                                offset = Offset.Zero
                            }
                        }
                    }
            ) {
                val bitmap = remember(item.imagePath) {
                    try {
                        val options = BitmapFactory.Options().apply {
                            inSampleSize = 2 // Slightly downscale for display to ensure it fits in texture limits
                        }
                        BitmapFactory.decodeFile(item.imagePath, options)
                    } catch (e: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "صورة كاملة للتيم شيت",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            ),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("تعذر تحميل الصورة", color = Color.White)
                    }
                }

                // Close button at top-left
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .padding(top = 40.dp, start = 16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق",
                        tint = Color.White
                    )
                }
                
                // Share button at top-end
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .padding(top = 40.dp, end = 16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                        .align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "مشاركة",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// Helper formatting functions
private fun formatDateTime(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd hh:mm a", java.util.Locale.getDefault())
    return sdf.format(date)
}

private fun getFileName(context: Context, uri: Uri): String {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = cursor.getString(index)
                }
            }
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/')
        if (cut != null && cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result ?: "Timesheet.pdf"
}

private fun shareTimesheet(context: Context, item: EmployeeTimesheet) {
    val file = File(item.imagePath)
    if (!file.exists()) {
        Toast.makeText(context, "ملف الصورة غير موجود على الجهاز", Toast.LENGTH_SHORT).show()
        return
    }

    try {
        val uri = FileProvider.getUriForFile(
            context,
            "com.example.fileprovider",
            file
        )

        // Standard message template
        val message = "السلام عليكم ${item.name}،\n\nمرفق صورة التيم شيت الخاصة بك.\nرقمك المالي: ${item.insuranceNumber.ifEmpty { "غير متوفر" }}"

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Prefill WhatsApp specific number if supplied
        if (item.whatsappNumber.isNotEmpty()) {
            val phoneClean = item.whatsappNumber.replace("+", "").replace(" ", "")
            intent.setPackage("com.whatsapp")
            // Prefill URI for WhatsApp direct text
            intent.putExtra("jid", "$phoneClean@s.whatsapp.net")
        }

        val shareIntent = Intent.createChooser(intent, "مشاركة التيم شيت")
        context.startActivity(shareIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "حدث خطأ أثناء المشاركة: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}

// Simple placeholder implementation for BorderStroke since we used it
@Composable
fun BorderStroke(width: androidx.compose.ui.unit.Dp, color: Color): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(width, color)
}

@Composable
fun PetromaintHeaderBanner(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Right Arabic Column (First in code, so it appears on the Right in RTL)
                Column(
                    modifier = Modifier.weight(1.2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "شركة إسكندرية للصيانة البترولية\n(بترومنت)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1),
                        textAlign = TextAlign.Center,
                        lineHeight = 12.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "الإدارة العامة للموارد البشرية",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }

                // Center Logo Box
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_company_logo),
                        contentDescription = "بترومنت",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Left English Column (Last in code, so it appears on the Left in RTL)
                Column(
                    modifier = Modifier.weight(1.2f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ALEXANDRIA PETROLEUM\nMAINTENANCE CO.\n(PETROMAINT)",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0D47A1),
                        textAlign = TextAlign.Center,
                        lineHeight = 10.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Human Resource General Department",
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        lineHeight = 8.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Bottom Divider Line representing the black sheet divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(Color(0xFF0D47A1))
            )
        }
    }
}


@Composable
fun ThemeSelectionDialog(
    currentTheme: AppThemeStyle,
    onThemeSelect: (AppThemeStyle) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(16.dp)
                .heightIn(max = 700.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Logo / Icon
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "الأشكال المقترحة لمظهر التطبيق",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "اختر التصميم والشكل المناسب لك لتغيير ألوان ومظهر التطبيق فوراً:",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Options list
                AppThemeStyle.values().forEach { style ->
                    val isSelected = currentTheme == style
                    
                    // Specific palette color descriptors for visual preview circles
                    val paletteColors = when (style) {
                        AppThemeStyle.PETROMAINT_LIGHT -> listOf(Color(0xFF0D47A1), Color(0xFFE3F2FD), Color(0xFFD32F2F))
                        AppThemeStyle.PETROMAINT_DARK -> listOf(Color(0xFF64B5F6), Color(0xFF1E3A8A), Color(0xFFEF5350))
                        AppThemeStyle.WARM_DESERT -> listOf(Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFFB91C1C))
                        AppThemeStyle.PROFESSIONAL_SLATE -> listOf(Color(0xFF475569), Color(0xFFF1F5F9), Color(0xFF0F172A))
                    }

                    val optionDescription = when (style) {
                        AppThemeStyle.PETROMAINT_LIGHT -> "الهوية الرسمية للشركة بألوان زاهية وواضحة"
                        AppThemeStyle.PETROMAINT_DARK -> "تصميم داكن فخم مريح للعين أثناء العمل ليلاً"
                        AppThemeStyle.WARM_DESERT -> "ألوان الصحراء والرمال الذهبية الدافئة والمريحة"
                        AppThemeStyle.PROFESSIONAL_SLATE -> "تصميم رمادي هادئ واحترافي يركز على الإنتاجية"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onThemeSelect(style) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = style.displayName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "مفعل",
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = optionDescription,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            
                            // Visual color palette circle preview
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                paletteColors.forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(0.5.dp, Color.LightGray, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                // Cancel button
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("إغلاق", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeesListView(
    employees: List<Employee>,
    searchQuery: String,
    onAddEmployee: (Employee) -> Unit,
    onEditEmployee: (String, Employee) -> Unit,
    onDeleteEmployee: (String) -> Unit,
    onToggleEmployeeActive: (String) -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onImportCsv: (Uri) -> Unit,
    onExportCsv: (Uri) -> Unit
) {
    var showInstructionsDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialogFor by remember { mutableStateOf<Employee?>(null) }
    var employeeToDelete by remember { mutableStateOf<String?>(null) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            onExportCsv(uri)
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCsv(uri)
        }
    }

    val normalizedSearchQuery = searchQuery.normalizeArabic()
    val filteredEmployees = employees.filter {
        it.name.normalizeArabic().contains(normalizedSearchQuery, ignoreCase = true) ||
                it.insuranceNumber.contains(normalizedSearchQuery)
    }

    val allSelected = employees.isNotEmpty() && employees.all { it.isActive }
    val anySelected = employees.any { it.isActive }

    if (employeeToDelete != null) {
        AlertDialog(
            onDismissRequest = { employeeToDelete = null },
            title = { Text("تحذير") },
            text = { Text("هل أنت متأكد من حذف الموظف '${employeeToDelete}'؟ لن يتم سحب التيم شيت الخاص به مستقبلاً إذا قمت بحذفه.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEmployee(employeeToDelete!!)
                        employeeToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { employeeToDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showAddDialog) {
        EditEmployeeDialog(
            initialEmployee = null,
            onDismiss = { showAddDialog = false },
            onSave = { newEmp, _ -> 
                onAddEmployee(newEmp)
                showAddDialog = false
            }
        )
    }

    if (showEditDialogFor != null) {
        EditEmployeeDialog(
            initialEmployee = showEditDialogFor,
            onDismiss = { showEditDialogFor = null },
            onSave = { updatedEmp, oldName -> 
                if (oldName != null) {
                    onEditEmployee(oldName, updatedEmp)
                }
                showEditDialogFor = null
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Instructions Dialog
            if (showInstructionsDialog) {
                AlertDialog(
                    onDismissRequest = { showInstructionsDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تعليمات", fontWeight = FontWeight.Bold)
                        }
                    },
                    text = {
                        Text(
                            text = "قم بتحديد الموظفين النشطين باستخدام علامة الاختيار (Checkbox). عند رفع تيم شيت جديد، سيتم جلب التيم شيت فقط لمن هو محدد باللون الأخضر وتجاهل الباقين دون حذفهم لتسهيل إعادتهم لاحقاً.",
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showInstructionsDialog = false }) {
                            Text("حسناً")
                        }
                    }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                var menuExpanded by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "المزيد")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("استيراد CSV") },
                            onClick = {
                                menuExpanded = false
                                importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv"))
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("تصدير CSV") },
                            onClick = {
                                menuExpanded = false
                                exportCsvLauncher.launch("Employees.csv")
                            }
                        )
                    }
                }
                
                TextButton(
                    onClick = { showInstructionsDialog = true },
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تعليمات", fontSize = 13.sp)
                }
                
                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة موظف", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            // Select/Deselect All Row
            if (employees.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp, start = 4.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.clickable { onSelectAll(!allSelected) }
                    ) {
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = { onSelectAll(it) }
                        )
                        Text(
                            text = "تحديد الكل (${employees.count { it.isActive }} من ${employees.size} نشط)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    TextButton(
                        onClick = { onSelectAll(!anySelected) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (anySelected) "إلغاء تحديد الكل" else "تحديد الكل",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (filteredEmployees.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty()) "لا توجد نتائج تطابق البحث" else "قائمة الموظفين فارغة حالياً",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "سيتم إضافة الموظفين تلقائياً عند استيراد أول ملف تيم شيت، أو يمكنك إضافتهم يدوياً بالضغط على زر إضافة.",
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(filteredEmployees, key = { _, emp -> emp.name }) { index, employee ->
                        var showPageEditDialog by remember { mutableStateOf(false) }
                        var newPageNumber by remember { mutableStateOf("") }
                        
                        if (showPageEditDialog) {
                            AlertDialog(
                                onDismissRequest = { showPageEditDialog = false },
                                title = { Text("تعديل رقم الصفحة", fontWeight = FontWeight.Bold) },
                                text = {
                                    Column {
                                        Text("أدخل رقم الصفحة الجديد للموظف ${employee.name}:")
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedTextField(
                                            value = newPageNumber,
                                            onValueChange = { newPageNumber = it.filter { char -> char.isDigit() } },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            label = { Text("رقم الصفحة") },
                                            singleLine = true
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(onClick = {
                                        val newPage = newPageNumber.toIntOrNull() ?: 0
                                        onEditEmployee(employee.name, employee.copy(pageNumber = newPage))
                                        showPageEditDialog = false
                                    }) {
                                        Text("تأكيد")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showPageEditDialog = false }) {
                                        Text("إلغاء")
                                    }
                                }
                            )
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleEmployeeActive(employee.name) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (employee.isActive) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                }
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (employee.isActive) {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = employee.isActive,
                                    onCheckedChange = { onToggleEmployeeActive(employee.name) },
                                    modifier = Modifier.scale(0.9f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    if (employee.isActive) {
                                                        Color(0xFF4CAF50)
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceVariant
                                                    },
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AnimatedContent(
                                                targetState = employee.isActive,
                                                transitionSpec = { fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300)) },
                                                label = "check_anim"
                                            ) { isActive ->
                                                if (isActive) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = "${index + 1}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = employee.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (employee.isActive) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (employee.insuranceNumber.isNotEmpty()) "الرقم المالي: ${employee.insuranceNumber}" else "بدون رقم مالي",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (employee.isActive) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            }
                                        )

                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFFF0F5), RoundedCornerShape(6.dp))
                                                .pointerInput(Unit) {
                                                    detectTapGestures(
                                                        onDoubleTap = {
                                                            newPageNumber = ""
                                                            showPageEditDialog = true
                                                        }
                                                    )
                                                }
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (employee.pageNumber > 0) "صفحة ${employee.pageNumber}" else "بدون صفحة",
                                                color = Color(0xFFD32F2F),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                var menuExpanded by remember { mutableStateOf(false) }
                                Box {
                                    IconButton(onClick = { menuExpanded = true }) {
                                        Icon(
                                            Icons.Default.MoreVert,
                                            contentDescription = "خيارات",
                                            tint = if (employee.isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("تعديل") },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                showEditDialogFor = employee
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("حذف", color = MaterialTheme.colorScheme.error) },
                                            leadingIcon = {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            },
                                            onClick = {
                                                menuExpanded = false
                                                employeeToDelete = employee.name
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEmployeeDialog(
    initialEmployee: Employee? = null,
    onDismiss: () -> Unit,
    onSave: (Employee, String?) -> Unit // Employee, oldName
) {
    var name by remember { mutableStateOf(initialEmployee?.name ?: "") }
    var insuranceNumber by remember { mutableStateOf(initialEmployee?.insuranceNumber ?: "") }
    var pageNumber by remember { mutableStateOf(if (initialEmployee != null && initialEmployee.pageNumber > 0) initialEmployee.pageNumber.toString() else "") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = if (initialEmployee == null) "إضافة موظف جديد للقائمة" else "تعديل بيانات الموظف",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        if (it.isNotEmpty()) isError = false
                    },
                    label = { Text("اسم الموظف") },
                    placeholder = { Text("أدخل الاسم بالكامل") },
                    isError = isError,
                    supportingText = {
                        if (isError) {
                            Text("الاسم مطلوب", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = insuranceNumber,
                    onValueChange = { insuranceNumber = it },
                    label = { Text("الرقم المالي (اختياري)") },
                    placeholder = { Text("أدخل الرقم المالي") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = pageNumber,
                    onValueChange = { newValue -> 
                        if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                            pageNumber = newValue 
                        }
                    },
                    label = { Text("رقم الصفحة في الـ PDF (اختياري)") },
                    placeholder = { Text("أدخل رقم الصفحة لتخطي الذكاء الاصطناعي") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                
                Text(
                    text = "تلميح: إذا قمت بتحديد رقم الصفحة للموظف، سيقوم التطبيق بسحب التيم شيت الخاص به من هذه الصفحة مباشرة في الأشهر القادمة بدون استخدام الذكاء الاصطناعي.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    lineHeight = 16.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إلغاء")
                    }
                    Button(
                        onClick = {
                            if (name.trim().isEmpty()) {
                                isError = true
                            } else {
                                val parsedPage = pageNumber.trim().toIntOrNull() ?: 0
                                onSave(
                                    Employee(
                                        name = name.trim(), 
                                        insuranceNumber = insuranceNumber.trim(),
                                        isActive = initialEmployee?.isActive ?: true,
                                        pageNumber = parsedPage
                                    ),
                                    initialEmployee?.name
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (initialEmployee == null) "إضافة" else "حفظ التعديلات")
                    }
                }
            }
        }
    }
}


@Composable
fun ProcessingOverlay(
    state: UploadState.Processing,
    isMinimized: Boolean,
    onMinimizeToggle: () -> Unit,
    onCancel: () -> Unit,
    onExport: () -> Unit
) {
    val progressValue = if (state.totalPages > 0) state.currentPage.toFloat() / state.totalPages.toFloat() else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onMinimizeToggle() },
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isMinimized) "جاري المعالجة... (${(progressValue * 100).toInt()}%)" else "جاري استخراج البيانات",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onMinimizeToggle, modifier = Modifier.size(24.dp)) {
                    Icon(
                        imageVector = if (isMinimized) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "تصغير/تكبير",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (!isMinimized) {
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { progressValue },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.statusText,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${state.currentPage} / ${state.totalPages}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onCancel) {
                        Text("إلغاء", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
