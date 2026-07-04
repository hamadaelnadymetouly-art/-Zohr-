import re

file_path = "app/src/main/java/com/example/MainActivity.kt"
with open(file_path, "r", encoding="utf-8") as f:
    content = f.read()

old_call = """                                    SessionCard(
                                        session = session,
                                        processedCount = processedCount,
                                        isIncomplete = isIncomplete,
                                        onClick = { viewModel.selectSession(session.id) },
                                        onDelete = { viewModel.deleteSession(session.id) },
                                        onResume = { viewModel.resumeSession(context, session.id, session.fileName, session.totalPages) },
                                        onExport = { viewModel.exportSessionToCsv(context, session.id, session.fileName) }
                                    )"""

new_call = """                                    SessionCard(
                                        session = session,
                                        processedCount = processedCount,
                                        isIncomplete = isIncomplete,
                                        onClick = { viewModel.selectSession(session.id) },
                                        onDelete = { viewModel.deleteSession(session.id) },
                                        onResume = { viewModel.resumeSession(context, session.id, session.fileName, session.totalPages) },
                                        onExport = { viewModel.exportSessionToCsv(context, session.id, session.fileName) },
                                        onRename = { newName -> viewModel.renameSession(session.id, newName) }
                                    )"""

if old_call in content:
    content = content.replace(old_call, new_call)
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)
    print("Updated SessionCard call")
else:
    print("Could not find SessionCard call to update")
