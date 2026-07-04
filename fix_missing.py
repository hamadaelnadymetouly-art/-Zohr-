import re

file_path = "app/src/main/java/com/example/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

# Add import IntrinsicSize
if "import androidx.compose.foundation.layout.IntrinsicSize" not in content:
    content = content.replace("import androidx.compose.foundation.layout.Row", "import androidx.compose.foundation.layout.Row\nimport androidx.compose.foundation.layout.IntrinsicSize")

card_code = """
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
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image Thumbnail
            if (item.imagePath.isNotBlank()) {
                val imageFile = java.io.File(item.imagePath)
                if (imageFile.exists()) {
                    val bitmap = android.graphics.BitmapFactory.decodeFile(imageFile.absolutePath)
                    if (bitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = androidx.compose.ui.graphics.asImageBitmap(bitmap),
                            contentDescription = "صورة الموظف",
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onImageClick() },
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Details
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = item.name.ifBlank { "بدون اسم" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
                if (item.insuranceNumber.isNotBlank()) {
                    Text(
                        text = "رقم التأمين: ${item.insuranceNumber}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }
                Text(
                    text = "صفحة رقم: ${item.serial}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
                if (item.whatsappNumber.isNotBlank()) {
                    Text(
                        text = "واتساب: ${item.whatsappNumber}",
                        fontSize = 12.sp,
                        color = Color(0xFF2E7D32),
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Actions
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "تعديل", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(36.dp)
                        .background(if (item.isShared) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.primaryContainer, CircleShape)
                ) {
                    Icon(
                        Icons.Default.Share, 
                        contentDescription = "مشاركة", 
                        modifier = Modifier.size(20.dp), 
                        tint = if (item.isShared) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
"""

if "fun EmployeeTimesheetCard" not in content:
    # Insert right before @OptIn(ExperimentalMaterial3Api::class) which is for EditEmployeeDialog
    insert_idx = content.find("@OptIn(ExperimentalMaterial3Api::class)\n@Composable\nfun EditEmployeeDialog")
    if insert_idx != -1:
        content = content[:insert_idx] + card_code + "\n" + content[insert_idx:]
        with open(file_path, "w", encoding="utf-8") as f:
            f.write(content)
        print("Restored EmployeeTimesheetCard")
    else:
        print("Could not find insertion point for EmployeeTimesheetCard")
else:
    print("EmployeeTimesheetCard already exists")
