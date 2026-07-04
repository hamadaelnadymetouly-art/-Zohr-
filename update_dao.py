import re

file_path = "app/src/main/java/com/example/data/TimesheetDao.kt"

with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

if "fun updateSession" not in content:
    new_method = "    @Update\n    suspend fun updateSession(session: TimesheetSession)\n\n"
    content = content.replace("    @Update\n    suspend fun updateTimesheet", new_method + "    @Update\n    suspend fun updateTimesheet")
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)
    print("Added updateSession to DAO")
else:
    print("updateSession already exists")
