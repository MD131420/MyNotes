package pl.edu.ur.ob131409.mynotes.ui.screens

import android.app.Activity
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import pl.edu.ur.ob131409.mynotes.data.notification.NotificationHelper
import pl.edu.ur.ob131409.mynotes.ui.components.SpeechRecognizerHelper
import pl.edu.ur.ob131409.mynotes.ui.viewmodel.NotesViewModel
// ✅ Dodany import ColorPicker
import pl.edu.ur.ob131409.mynotes.ui.components.ColorPicker
import java.text.SimpleDateFormat
import java.util.*

private val dateFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: Long?,
    viewModel: NotesViewModel,
    onBackClick: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf<Long?>(null) }

    var showFolderDialog by remember { mutableStateOf(false) }
    // ✅ NOWA ZMIENNA: Stan dla okna tworzenia folderu
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    var reminderTime by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val folders by viewModel.folders.collectAsState()

    val note by remember(noteId) {
        if (noteId != null) {
            viewModel.getNoteById(noteId)
        } else {
            flowOf(null)
        }
    }.collectAsState(initial = null)

    LaunchedEffect(note) {
        note?.let {
            title = it.title
            content = it.content
            selectedFolder = it.folderId
            reminderTime = it.reminderTime
        }
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.get(0)
            spokenText?.let {
                content += if (content.isEmpty()) it else " $it"
            }
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate ?: System.currentTimeMillis()
    )

    val timePickerState = rememberTimePickerState(
        initialHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        initialMinute = Calendar.getInstance().get(Calendar.MINUTE)
    )

    Scaffold(
        topBar = {
            Surface(shadowElevation = 3.dp, tonalElevation = 0.dp) {
                TopAppBar(
                    title = {
                        Text(if (noteId == null) "New Note" else "Edit Note", style = MaterialTheme.typography.titleLarge)
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                if (title.isNotBlank() && content.isNotBlank() && !isSaving) {
                                    isSaving = true
                                    scope.launch {
                                        try {
                                            val validReminderTime = reminderTime?.let { time ->
                                                if (time > System.currentTimeMillis()) time else null
                                            }

                                            val result = viewModel.saveNote(
                                                noteId = noteId,
                                                title = title,
                                                content = content,
                                                folderId = selectedFolder,
                                                reminderTime = validReminderTime
                                            )

                                            result.onSuccess { saveResult ->
                                                if (validReminderTime != null) {
                                                    NotificationHelper.scheduleNotification(
                                                        context = context,
                                                        noteId = saveResult.noteId,
                                                        noteTitle = title,
                                                        noteContent = content,
                                                        reminderTime = validReminderTime
                                                    )
                                                    Toast.makeText(context, "Note saved & Reminder set!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    if (reminderTime == null && noteId != null) {
                                                        NotificationHelper.cancelNotification(context, noteId)
                                                    }
                                                    Toast.makeText(context, "Note saved", Toast.LENGTH_SHORT).show()
                                                }
                                                onBackClick()
                                            }

                                            result.onFailure { error ->
                                                android.util.Log.e("NoteEditor", "Failed to save", error)
                                                Toast.makeText(context, "Error saving note", Toast.LENGTH_SHORT).show()
                                                isSaving = false
                                            }
                                        } catch (e: Exception) {
                                            android.util.Log.e("NoteEditor", "Exception during save", e)
                                            isSaving = false
                                        }
                                    }
                                }
                            },
                            enabled = title.isNotBlank() && content.isNotBlank() && !isSaving
                        ) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = "Save",
                                tint = if (title.isNotBlank() && content.isNotBlank() && !isSaving) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface, titleContentColor = MaterialTheme.colorScheme.onSurface)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val helper = SpeechRecognizerHelper(context)
                    if (helper.checkSpeechRecognitionAvailability()) {
                        speechRecognizerLauncher.launch(helper.createSpeechIntent())
                    } else {
                        Toast.makeText(context, "Speech recognition not available", Toast.LENGTH_SHORT).show()
                    }
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp, pressedElevation = 12.dp)
            ) {
                Icon(Icons.Default.KeyboardVoice, contentDescription = "Voice Input")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title", style = MaterialTheme.typography.labelLarge) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                shape = MaterialTheme.shapes.medium,
                leadingIcon = { Icon(Icons.Default.Title, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showFolderDialog = true },
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(text = "Folder", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = selectedFolder?.let { id -> folders.find { it.id == id }?.name } ?: "None (All Notes)", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Folder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showDatePicker = true },
                colors = CardDefaults.outlinedCardColors(containerColor = if (reminderTime != null) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (reminderTime != null) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                            contentDescription = null,
                            tint = if (reminderTime != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(text = "Reminder", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (reminderTime != null) dateFormatter.format(Date(reminderTime!!)) else "No reminder set",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (reminderTime != null) {
                            IconButton(
                                onClick = {
                                    reminderTime = null
                                    Toast.makeText(context, "Reminder removed", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Reminder", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Set Reminder", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Content", style = MaterialTheme.typography.labelLarge) },
                modifier = Modifier.fillMaxWidth().weight(1f),
                textStyle = MaterialTheme.typography.bodyLarge,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                shape = MaterialTheme.shapes.medium
            )
        }
    }

    // --- OKNA DIALOGOWE ---

    if (showFolderDialog) {
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            icon = { Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Select Folder", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            selectedFolder = null
                            showFolderDialog = false
                        },
                        colors = CardDefaults.outlinedCardColors(containerColor = if (selectedFolder == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FolderOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "None (All Notes)", style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    folders.forEach { folder ->
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selectedFolder = folder.id
                                showFolderDialog = false
                            },
                            colors = CardDefaults.outlinedCardColors(containerColor = if (selectedFolder == folder.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = Color(folder.color))
                                Text(text = folder.name, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            },
            // ✅ PRZYCISK "NEW FOLDER"
            confirmButton = {
                TextButton(
                    onClick = {
                        showFolderDialog = false      // Zamknij wybór
                        showCreateFolderDialog = true // Otwórz tworzenie
                    }
                ) {
                    Text("New Folder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFolderDialog = false }) { Text("Cancel") }
            },
            shape = MaterialTheme.shapes.extraLarge
        )
    }

    // ✅ OKNO TWORZENIA FOLDERU (Skopiowane i dostosowane)
    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        var selectedColor by remember { mutableStateOf(0xFF6750A4L) }

        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            icon = {
                Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = Color(selectedColor))
            },
            title = {
                Text("Create New Folder", style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        label = { Text("Folder Name") },
                        placeholder = { Text("e.g., Work") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ColorPicker(
                        selectedColor = selectedColor,
                        onColorSelected = { selectedColor = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (folderName.isNotBlank()) {
                            viewModel.createFolder(folderName, selectedColor)
                            showCreateFolderDialog = false
                            folderName = ""
                            selectedColor = 0xFF6750A4L
                            // Opcjonalnie: można tu od razu otworzyć z powrotem showFolderDialog = true
                        }
                    },
                    enabled = folderName.isNotBlank()
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = MaterialTheme.shapes.extraLarge
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { datePickerState.selectedDateMillis?.let { selectedDate = it; showDatePicker = false; showTimePicker = true } }) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            icon = { Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Select Time", style = MaterialTheme.typography.headlineSmall) },
            text = { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { TimePicker(state = timePickerState) } },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDate?.let { dateMillis ->
                            val calendar = Calendar.getInstance().apply {
                                timeInMillis = dateMillis
                                set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                set(Calendar.MINUTE, timePickerState.minute)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            val finalTime = calendar.timeInMillis
                            val currentTime = System.currentTimeMillis()
                            if (finalTime > currentTime) {
                                reminderTime = finalTime
                                showTimePicker = false
                                Toast.makeText(context, "Reminder time set!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Cannot set reminder in the past!", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) { Text("Set Reminder") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
            shape = MaterialTheme.shapes.extraLarge
        )
    }
}