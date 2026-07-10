package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.DrawingPath
import com.example.data.model.DrawingPoint
import com.example.data.model.Note
import com.example.data.model.NoteConverters
import com.example.data.model.TodoItem
import com.example.data.model.VoiceNote
import com.example.data.model.ImageAttachment
import com.example.data.repository.NoteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

// Enum representing the active view state of the app
enum class AppScreen {
    NOTES_LIST,
    NOTE_DETAIL,
    SHARED,
    STARRED,
    SYNC_SETTINGS
}

class NoteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NoteRepository
    val allNotes: StateFlow<List<Note>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NoteRepository(database.noteDao())
        allNotes = repository.allNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Navigation and screen state
    private val _currentScreen = MutableStateFlow(AppScreen.NOTES_LIST)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Note form state
    var editingNoteId = mutableStateOf<Int?>(null)
    var selectedEditorTool = mutableStateOf("text")
    var noteTitle = mutableStateOf("")
    var noteContent = mutableStateOf("")
    var todoList = mutableStateListOf<TodoItem>()
    var sketchPaths = mutableStateListOf<DrawingPath>()
    var voiceNotes = mutableStateListOf<VoiceNote>()
    var imageAttachments = mutableStateListOf<ImageAttachment>()
    var isStarred = mutableStateOf(false)
    var isShared = mutableStateOf(false)

    // Current Drawing brush options
    var brushColor = mutableStateOf(0xFF6750A4.toInt()) // Default theme primary purple
    var brushWidth = mutableStateOf(8f)
    var isEraserMode = mutableStateOf(false)

    // Expense Tracker and Gym Routine interactive dashboard state
    val expensesList = mutableStateListOf<Transaction>().apply {
        addAll(
            listOf(
                Transaction(UUID.randomUUID().toString(), "Gym Membership Monthly", 45.0, false, System.currentTimeMillis() - 86400000 * 3),
                Transaction(UUID.randomUUID().toString(), "Client Consultation Sale", 850.0, true, System.currentTimeMillis() - 86400000 * 2),
                Transaction(UUID.randomUUID().toString(), "Organic Food Mealprep", 72.50, false, System.currentTimeMillis() - 86400000 * 1),
                Transaction(UUID.randomUUID().toString(), "Ergonomic Office Chair", 249.0, false, System.currentTimeMillis() - 1200000)
            )
        )
    }

    val gymRoutineList = mutableStateListOf<GymExercise>().apply {
        addAll(
            listOf(
                GymExercise(UUID.randomUUID().toString(), "Barbell Bench Press", 4, 3, false),
                GymExercise(UUID.randomUUID().toString(), "Overhead Shoulder Press", 3, 2, false),
                GymExercise(UUID.randomUUID().toString(), "Weighted Triceps Dip", 3, 3, true),
                GymExercise(UUID.randomUUID().toString(), "Incline Dumbbell Fly", 3, 0, false)
            )
        )
    }

    fun addExpenseTransaction(title: String, amount: Double, isIncome: Boolean) {
        if (title.isNotBlank() && amount > 0.0) {
            expensesList.add(0, Transaction(UUID.randomUUID().toString(), title.trim(), amount, isIncome, System.currentTimeMillis()))
        }
    }

    fun deleteExpenseTransaction(id: String) {
        expensesList.removeAll { it.id == id }
    }

    fun toggleGymExerciseSet(id: String) {
        val index = gymRoutineList.indexOfFirst { it.id == id }
        if (index != -1) {
            val current = gymRoutineList[index]
            val nextCompletedSets = if (current.completedSets < current.sets) current.completedSets + 1 else 0
            val isCompleted = nextCompletedSets == current.sets
            gymRoutineList[index] = current.copy(completedSets = nextCompletedSets, isCompleted = isCompleted)
        }
    }

    fun addGymExercise(name: String, targetSets: Int) {
        if (name.isNotBlank() && targetSets > 0) {
            gymRoutineList.add(GymExercise(UUID.randomUUID().toString(), name.trim(), targetSets, 0, false))
        }
    }

    fun deleteGymExercise(id: String) {
        gymRoutineList.removeAll { it.id == id }
    }

    // Active screen navigation
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen == AppScreen.NOTES_LIST || screen == AppScreen.SHARED || screen == AppScreen.STARRED) {
            clearForm()
        }
    }

    private fun clearForm() {
        editingNoteId.value = null
        selectedEditorTool.value = "text"
        noteTitle.value = ""
        noteContent.value = ""
        todoList.clear()
        sketchPaths.clear()
        voiceNotes.clear()
        imageAttachments.clear()
        isStarred.value = false
        isShared.value = false
        isEraserMode.value = false
    }

    // Set the form with existing Note details
    fun editNote(note: Note) {
        editingNoteId.value = note.id
        noteTitle.value = note.title
        noteContent.value = note.content
        isStarred.value = note.isStarred
        isShared.value = note.isShared

        // Populate checklists
        todoList.clear()
        todoList.addAll(NoteConverters.deserializeTodoList(note.todoListJson))

        // Populate drawing paths
        sketchPaths.clear()
        sketchPaths.addAll(NoteConverters.deserializeSketch(note.sketchData))

        // Populate voice notes
        voiceNotes.clear()
        voiceNotes.addAll(NoteConverters.deserializeVoiceNotes(note.voiceNotesJson))

        // Populate image attachments
        imageAttachments.clear()
        imageAttachments.addAll(NoteConverters.deserializeImageAttachments(note.imageAttachmentsJson))

        _currentScreen.value = AppScreen.NOTE_DETAIL
    }

    // Start a fresh, new note
    fun createNewNote() {
        clearForm()
        noteTitle.value = "New Board"
        _currentScreen.value = AppScreen.NOTE_DETAIL
    }

    // Save note to local Room database
    fun saveNote() {
        val title = noteTitle.value.trim().ifEmpty { "Untitled Board" }
        val content = noteContent.value
        val todoJson = NoteConverters.serializeTodoList(todoList)
        val sketchStr = NoteConverters.serializeSketch(sketchPaths)
        val voiceJson = NoteConverters.serializeVoiceNotes(voiceNotes)
        val imageJson = NoteConverters.serializeImageAttachments(imageAttachments)
        val idValue = editingNoteId.value ?: 0

        val updatedNote = Note(
            id = idValue,
            title = title,
            content = content,
            todoListJson = todoJson,
            sketchData = sketchStr,
            voiceNotesJson = voiceJson,
            imageAttachmentsJson = imageJson,
            isStarred = isStarred.value,
            isShared = isShared.value,
            lastUpdated = System.currentTimeMillis(),
            editorName = "You"
        )

        viewModelScope.launch {
            repository.insertNote(updatedNote)
            navigateTo(AppScreen.NOTES_LIST)
        }
    }

    // Voice Note helper operations
    fun addVoiceNote(title: String, durationMs: Long, uri: String) {
        voiceNotes.add(
            VoiceNote(
                id = UUID.randomUUID().toString(),
                title = title,
                durationMs = durationMs,
                timestamp = System.currentTimeMillis(),
                uri = uri
            )
        )
    }

    fun removeVoiceNote(id: String) {
        voiceNotes.removeAll { it.id == id }
    }

    // Image Attachment helper operations
    fun addImageAttachment(name: String, uri: String, folderSource: String) {
        imageAttachments.add(
            ImageAttachment(
                id = UUID.randomUUID().toString(),
                name = name,
                uri = uri,
                folderSource = folderSource,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    fun removeImageAttachment(id: String) {
        imageAttachments.removeAll { it.id == id }
    }

    // Delete note
    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // Delete current note from detail screen
    fun deleteCurrentNote() {
        val currentId = editingNoteId.value
        if (currentId != null) {
            viewModelScope.launch {
                repository.deleteNoteById(currentId)
                navigateTo(AppScreen.NOTES_LIST)
            }
        } else {
            navigateTo(AppScreen.NOTES_LIST)
        }
    }

    // STARRED TOGGLES
    fun toggleStarred(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isStarred = !note.isStarred, lastUpdated = System.currentTimeMillis())
            repository.insertNote(updated)
        }
    }

    fun toggleCurrentStarred() {
        isStarred.value = !isStarred.value
    }

    // SHARED TOGGLES
    fun toggleShared(note: Note) {
        viewModelScope.launch {
            val updated = note.copy(isShared = !note.isShared, lastUpdated = System.currentTimeMillis())
            repository.insertNote(updated)
        }
    }

    fun toggleCurrentShared() {
        isShared.value = !isShared.value
    }

    // Checklist operations
    fun addTodoItem(text: String) {
        if (text.isNotBlank()) {
            todoList.add(TodoItem(id = UUID.randomUUID().toString(), text = text, isCompleted = false))
        }
    }

    fun toggleTodoCompleted(id: String) {
        val index = todoList.indexOfFirst { it.id == id }
        if (index != -1) {
            val currentItem = todoList[index]
            todoList[index] = currentItem.copy(isCompleted = !currentItem.isCompleted)
        }
    }

    fun removeTodoItem(id: String) {
        todoList.removeAll { it.id == id }
    }

    // Sketch Canvas interactions
    fun addSketchPath(path: DrawingPath) {
        sketchPaths.add(path)
    }

    fun undoSketchPath() {
        if (sketchPaths.isNotEmpty()) {
            sketchPaths.removeAt(sketchPaths.size - 1)
        }
    }

    fun clearSketch() {
        sketchPaths.clear()
    }

    // Real-Time Sync & Collaboration Simulation Engine
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isCollabSessionActive = MutableStateFlow(false)
    val isCollabSessionActive: StateFlow<Boolean> = _isCollabSessionActive.asStateFlow()

    private val _connectionMode = MutableStateFlow("Local Mesh Network") // Local Mesh Network, WebSockets cloud, WebRTC Peer-to-peer
    val connectionMode: StateFlow<String> = _connectionMode.asStateFlow()

    private val _syncLogs = MutableStateFlow<List<String>>(
        listOf(
            "System initialized.",
            "Ready for local device mesh scanning.",
            "No active collaborative rooms."
        )
    )
    val syncLogs: StateFlow<List<String>> = _syncLogs.asStateFlow()

    private val _connectedPeers = MutableStateFlow<List<String>>(emptyList())
    val connectedPeers: StateFlow<List<String>> = _connectedPeers.asStateFlow()

    private var collabSimulationJob: Job? = null

    fun setConnectionMode(mode: String) {
        _connectionMode.value = mode
        addSyncLog("Changed connectivity option to: $mode")
    }

    fun addSyncLog(message: String) {
        val timeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _syncLogs.value = listOf("[$timeStr] $message") + _syncLogs.value.take(25)
    }

    fun toggleCollabSession() {
        val isNowActive = !_isCollabSessionActive.value
        _isCollabSessionActive.value = isNowActive

        if (isNowActive) {
            _isSyncing.value = true
            _connectedPeers.value = listOf("Sarah", "Alex")
            addSyncLog("Mesh Host started on port 8080. Multi-device sync active.")
            addSyncLog("Sarah joined the session.")
            addSyncLog("Alex joined the session.")

            // Start background simulation to mock live sync edits!
            collabSimulationJob = viewModelScope.launch {
                val peerNames = listOf("Sarah", "Alex")
                val mockActions = listOf(
                    "edited drawing: added a brush stroke",
                    "added a checklist item: 'Finalize database diagram'",
                    "marked task 'Invite backend team' as completed",
                    "added a sketch note",
                    "edited title to: 'System Architecture Redesign'"
                )

                while (true) {
                    delay(7000) // update every 7s
                    val randomPeer = peerNames.random()
                    val randomAction = mockActions.random()
                    
                    addSyncLog("$randomPeer $randomAction")

                    // Apply the simulated peer edits into our open note detail if editing!
                    if (_currentScreen.value == AppScreen.NOTE_DETAIL) {
                        when {
                            randomAction.contains("added a checklist item") -> {
                                todoList.add(TodoItem(id = UUID.randomUUID().toString(), text = "Team: Finalize database diagram", isCompleted = false))
                                addSyncLog("Auto-synced: Added task from $randomPeer")
                            }
                            randomAction.contains("marked task") -> {
                                if (todoList.isNotEmpty()) {
                                    val item = todoList.first()
                                    toggleTodoCompleted(item.id)
                                    addSyncLog("Auto-synced: Updated task status by $randomPeer")
                                }
                            }
                            randomAction.contains("added a brush stroke") -> {
                                // Add a mock random curved path
                                val randomColor = if (randomPeer == "Sarah") 0xFFE91E63.toInt() else 0xFF009688.toInt()
                                val points = mutableListOf<DrawingPoint>()
                                val startX = (200..600).random().toFloat()
                                val startY = (300..700).random().toFloat()
                                for (i in 0..10) {
                                    points.add(DrawingPoint(startX + i * 15, startY + (i * i) / 5))
                                }
                                sketchPaths.add(DrawingPath(points, randomColor, 6f))
                                addSyncLog("Auto-synced: Rendered live sketch path from $randomPeer")
                            }
                            randomAction.contains("edited title") -> {
                                noteTitle.value = "Team Sync: Architecture Board"
                                addSyncLog("Auto-synced: Title updated by $randomPeer")
                            }
                        }
                    }
                }
            }
        } else {
            collabSimulationJob?.cancel()
            _isSyncing.value = false
            _connectedPeers.value = emptyList()
            addSyncLog("Collaboration session disconnected. All changes saved locally.")
        }
    }

    // Trigger manual full-device sync
    fun triggerManualSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            addSyncLog("Manual synchronization initiated...")
            delay(1500)
            addSyncLog("Negotiating state delta with other mesh nodes...")
            delay(1000)
            addSyncLog("Sync completed successfully. Delta: 0 differences.")
            _isSyncing.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        collabSimulationJob?.cancel()
    }
}

// Data models for interactive dashboards
data class Transaction(
    val id: String,
    val title: String,
    val amount: Double,
    val isIncome: Boolean,
    val timestamp: Long
)

data class GymExercise(
    val id: String,
    val name: String,
    val sets: Int,
    val completedSets: Int,
    val isCompleted: Boolean
)

