import re

# Update Repository
repo_path = "app/src/main/java/com/example/data/TimesheetRepository.kt"
with open(repo_path, "r", encoding="utf-8") as f:
    repo_content = f.read()

if "fun updateSession" not in repo_content:
    new_repo_method = "\n    suspend fun updateSession(session: TimesheetSession) {\n        timesheetDao.updateSession(session)\n    }\n"
    repo_content = repo_content.replace("suspend fun deleteSession", new_repo_method + "\n    suspend fun deleteSession")
    with open(repo_path, "w", encoding="utf-8") as f:
        f.write(repo_content)
    print("Added updateSession to Repository")
else:
    print("updateSession already exists in Repository")

# Update ViewModel
vm_path = "app/src/main/java/com/example/viewmodel/TimesheetViewModel.kt"
with open(vm_path, "r", encoding="utf-8") as f:
    vm_content = f.read()

if "fun renameSession" not in vm_content:
    new_vm_method = """
    fun renameSession(sessionId: Long, newName: String) {
        viewModelScope.launch {
            val session = repository.getSessionById(sessionId)
            if (session != null) {
                repository.updateSession(session.copy(fileName = newName))
            }
        }
    }
"""
    vm_content = vm_content.replace("fun deleteSession(sessionId: Long)", new_vm_method + "\n    fun deleteSession(sessionId: Long)")
    with open(vm_path, "w", encoding="utf-8") as f:
        f.write(vm_content)
    print("Added renameSession to ViewModel")
else:
    print("renameSession already exists in ViewModel")
