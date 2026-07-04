import re

file_path = "app/src/main/java/com/example/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

content = content.replace("androidx.compose.ui.graphics.asImageBitmap(bitmap)", "bitmap.asImageBitmap()")

if "import androidx.compose.ui.graphics.asImageBitmap" not in content:
    content = content.replace("import androidx.compose.foundation.layout.Row", "import androidx.compose.foundation.layout.Row\nimport androidx.compose.ui.graphics.asImageBitmap")

with open(file_path, "w", encoding="utf-8") as f:
    f.write(content)
print("Fixed asImageBitmap")
