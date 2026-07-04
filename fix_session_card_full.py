import re

file_path = "app/src/main/java/com/example/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

start_pattern = r"@Composable\nfun SessionCard\([\s\S]*?\}\n    \}\n\}"
match = re.search(start_pattern, content)
if not match:
    print("SessionCard not found")
    exit()

start_idx = match.start()
end_idx = match.end()

new_card = """@Composable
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
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .clickable(onClick = onClick)
            .testTag("session_card_${session.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Open Button (Left Side) - Spans full height
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(70.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isIncomplete) Icons.Default.Refresh else Icons.Default.ExitToApp,
                    contentDescription = "فتح",
                    tint = if (isIncomplete) MaterialTheme.colorScheme.tertiary else Color(0xFF2E7D32),
                    modifier = Modifier.size(36.dp).graphicsLayer { scaleX = -1f }
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Three dots menu (Near the open door)
            Box {
                IconButton(onClick = { expandedMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "خيارات",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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

            Spacer(modifier = Modifier.width(8.dp))

            // Main Content (Right Side)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                // First Row: Name
                Text(
                    text = session.fileName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Second Row: Date/Time and Count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    // Count
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isIncomplete) "$processedCount / ${session.totalPages}" else "${session.totalPages}",
                            fontSize = 16.sp,
                            color = if (isIncomplete) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isIncomplete) "المنجز:" else "العدد:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    // Date/Time
                    val dateTimeParts = formatDateTime(session.createdAt).split(" ")
                    val date = if (dateTimeParts.isNotEmpty()) dateTimeParts[0] else ""
                    val mmdd = if (date.contains("-") && date.split("-").size >= 3) {
                        val parts = date.split("-")
                        "${parts[1]}/${parts[2]}"
                    } else date
                    
                    val time = if (dateTimeParts.size > 1) dateTimeParts.drop(1).joinToString(" ") else ""
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = time,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = mmdd,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (isIncomplete) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onResume,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("استكمال استخراج البيانات")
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
}"""

content = content[:start_idx] + new_card + content[end_idx:]
with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
print("SessionCard updated completely")
