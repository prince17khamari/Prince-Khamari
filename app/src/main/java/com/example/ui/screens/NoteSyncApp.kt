package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import com.example.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import com.example.data.model.DrawingPath
import com.example.data.model.DrawingPoint
import com.example.data.model.Note
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.NoteViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteSyncApp(viewModel: NoteViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val isCollabSessionActive by viewModel.isCollabSessionActive.collectAsState()
    val allNotes by viewModel.allNotes.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("app_scaffold"),
        containerColor = BackgroundLavender,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "App Logo",
                            tint = PrimaryPurple,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "NoteSync",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )
                    }
                },
                actions = {
                    // Syncing Indicator Badge
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp).testTag("syncing_indicator"),
                            color = PrimaryPurple,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    // Collaborative Peer Indicator Count
                    if (isCollabSessionActive) {
                        Badge(
                            containerColor = PrimaryPurple,
                            contentColor = SurfaceWhite,
                            modifier = Modifier.padding(horizontal = 4.dp).testTag("collab_peers_badge")
                        ) {
                            Text("3 Active")
                        }
                    }

                    // Manual Sync Trigger
                    IconButton(
                        onClick = { viewModel.triggerManualSync() },
                        modifier = Modifier.testTag("manual_sync_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync now",
                            tint = DarkPurple
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite,
                    titleContentColor = DarkPurple
                ),
                modifier = Modifier.testTag("top_app_bar")
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWhite,
                tonalElevation = 0.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = currentScreen == AppScreen.NOTES_LIST,
                    onClick = { viewModel.navigateTo(AppScreen.NOTES_LIST) },
                    icon = { Icon(Icons.Default.List, contentDescription = "My Notes") },
                    label = { Text("My Notes", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        indicatorColor = PrimaryContainerLight,
                        unselectedIconColor = OnSurfaceVariantGray,
                        unselectedTextColor = OnSurfaceVariantGray
                    ),
                    modifier = Modifier.testTag("nav_notes_list")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.STARRED,
                    onClick = { viewModel.navigateTo(AppScreen.STARRED) },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Starred") },
                    label = { Text("Starred", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        indicatorColor = PrimaryContainerLight,
                        unselectedIconColor = OnSurfaceVariantGray,
                        unselectedTextColor = OnSurfaceVariantGray
                    ),
                    modifier = Modifier.testTag("nav_starred")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.SHARED,
                    onClick = { viewModel.navigateTo(AppScreen.SHARED) },
                    icon = { Icon(Icons.Default.Share, contentDescription = "Shared") },
                    label = { Text("Collaborative", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        indicatorColor = PrimaryContainerLight,
                        unselectedIconColor = OnSurfaceVariantGray,
                        unselectedTextColor = OnSurfaceVariantGray
                    ),
                    modifier = Modifier.testTag("nav_shared")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.SYNC_SETTINGS,
                    onClick = { viewModel.navigateTo(AppScreen.SYNC_SETTINGS) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Sync Options") },
                    label = { Text("Sync", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryPurple,
                        selectedTextColor = PrimaryPurple,
                        indicatorColor = PrimaryContainerLight,
                        unselectedIconColor = OnSurfaceVariantGray,
                        unselectedTextColor = OnSurfaceVariantGray
                    ),
                    modifier = Modifier.testTag("nav_sync")
                )
            }
        },
        floatingActionButton = {
            if (currentScreen == AppScreen.NOTES_LIST) {
                FloatingActionButton(
                    onClick = { viewModel.createNewNote() },
                    containerColor = PrimaryPurple,
                    contentColor = SurfaceWhite,
                    shape = CircleShape,
                    modifier = Modifier.testTag("create_note_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create New Board")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundLavender)
        ) {
            when (currentScreen) {
                AppScreen.NOTES_LIST -> NotesListScreen(
                    notes = allNotes,
                    viewModel = viewModel,
                    onNoteClick = { viewModel.editNote(it) },
                    onToggleStar = { viewModel.toggleStarred(it) },
                    onToggleShare = { viewModel.toggleShared(it) },
                    modifier = Modifier.fillMaxSize()
                )
                AppScreen.STARRED -> StarredNotesScreen(
                    notes = allNotes.filter { it.isStarred },
                    onNoteClick = { viewModel.editNote(it) },
                    onToggleStar = { viewModel.toggleStarred(it) },
                    onToggleShare = { viewModel.toggleShared(it) },
                    modifier = Modifier.fillMaxSize()
                )
                AppScreen.SHARED -> SharedNotesScreen(
                    notes = allNotes.filter { it.isShared },
                    onNoteClick = { viewModel.editNote(it) },
                    onToggleStar = { viewModel.toggleStarred(it) },
                    onToggleShare = { viewModel.toggleShared(it) },
                    modifier = Modifier.fillMaxSize()
                )
                AppScreen.SYNC_SETTINGS -> SyncSettingsScreen(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
                AppScreen.NOTE_DETAIL -> NoteDetailScreen(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Floating Prince Voice Assistant Console
            PrinceVoiceAssistantConsole(
                viewModel = viewModel,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
fun NotesListScreen(
    notes: List<Note>,
    viewModel: NoteViewModel,
    onNoteClick: (Note) -> Unit,
    onToggleStar: (Note) -> Unit,
    onToggleShare: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Text(
            text = "My Organizer Board",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPurple,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Clean, structured thoughts paired with live, fluid sketches.",
            fontSize = 14.sp,
            color = OnSurfaceVariantGray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 2 Beautiful Interactive Dashboard Boxes (Expense & Money, Gym Routine)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InteractiveExpenseTrackerBox(
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
            InteractiveGymRoutineBox(
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        }

        if (notes.isEmpty()) {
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
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Empty Notes",
                        tint = OutlineGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Your board is empty",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkPurple
                    )
                    Text(
                        text = "Tap + to create a note with integrated live drawing canvas.",
                        fontSize = 13.sp,
                        color = OnSurfaceVariantGray
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).testTag("notes_grid")
            ) {
                items(notes) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onNoteClick(note) },
                        onToggleStar = { onToggleStar(note) },
                        onToggleShare = { onToggleShare(note) }
                    )
                }
            }
        }
    }
}

@Composable
fun StarredNotesScreen(
    notes: List<Note>,
    onNoteClick: (Note) -> Unit,
    onToggleStar: (Note) -> Unit,
    onToggleShare: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Text(
            text = "Starred Thoughts",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPurple,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Your curated focus board of highly organized sketches and texts.",
            fontSize = 14.sp,
            color = OnSurfaceVariantGray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (notes.isEmpty()) {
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
                        imageVector = Icons.Default.Star,
                        contentDescription = "No Starred Notes",
                        tint = OutlineGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No starred notes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkPurple
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).testTag("starred_grid")
            ) {
                items(notes) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onNoteClick(note) },
                        onToggleStar = { onToggleStar(note) },
                        onToggleShare = { onToggleShare(note) }
                    )
                }
            }
        }
    }
}

@Composable
fun SharedNotesScreen(
    notes: List<Note>,
    onNoteClick: (Note) -> Unit,
    onToggleStar: (Note) -> Unit,
    onToggleShare: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Text(
            text = "Collaborative Hub",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkPurple,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Text(
            text = "Live collaborative documents synchronized across the peer network.",
            fontSize = 14.sp,
            color = OnSurfaceVariantGray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Social sharing options (WhatsApp, Instagram, Invite friends)
        CollaborativeHubSocialHeader()

        if (notes.isEmpty()) {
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
                        imageVector = Icons.Default.Share,
                        contentDescription = "No Collaborative Notes",
                        tint = OutlineGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No active collaborative boards",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkPurple
                    )
                    Text(
                        text = "Mark a note's collaboration icon to share in local mesh rooms.",
                        fontSize = 13.sp,
                        color = OnSurfaceVariantGray
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f).testTag("shared_grid")
            ) {
                items(notes) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onNoteClick(note) },
                        onToggleStar = { onToggleStar(note) },
                        onToggleShare = { onToggleShare(note) }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    onToggleStar: () -> Unit,
    onToggleShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, SoftGray),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("note_card_${note.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Header: Title & Star Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = note.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleStar,
                    modifier = Modifier.size(24.dp).testTag("star_btn_${note.id}")
                ) {
                    Icon(
                        imageVector = if (note.isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Star button",
                        tint = if (note.isStarred) Color(0xFFFFB300) else OnSurfaceVariantGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Body: Content snippet
            Text(
                text = note.content.ifEmpty { "No written content yet." },
                fontSize = 12.sp,
                color = OnSurfaceVariantGray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Footer: Timestamp, Collaborator indicator, and Share Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Last: " + java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(note.lastUpdated)),
                    fontSize = 10.sp,
                    color = OnSurfaceVariantGray
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (note.isShared) {
                        Badge(
                            containerColor = PrimaryContainerLight,
                            contentColor = OnPrimaryContainerDark,
                            modifier = Modifier.size(16.dp)
                        ) {
                            Text("Co", fontSize = 8.sp)
                        }
                    }
                    IconButton(
                        onClick = onToggleShare,
                        modifier = Modifier.size(24.dp).testTag("share_btn_${note.id}")
                    ) {
                        Icon(
                            imageVector = if (note.isShared) Icons.Default.Share else Icons.Default.Share,
                            contentDescription = "Share board",
                            tint = if (note.isShared) PrimaryPurple else OnSurfaceVariantGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteDetailScreen(
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    val noteTitle by viewModel.noteTitle
    val noteContent by viewModel.noteContent
    val todoList = viewModel.todoList
    val sketchPaths = viewModel.sketchPaths
    val isStarred by viewModel.isStarred
    val isShared by viewModel.isShared

    // Brush State
    val brushColor by viewModel.brushColor
    val brushWidth by viewModel.brushWidth
    val isEraserMode by viewModel.isEraserMode

    // Editor View selection
    var selectedTool by viewModel.selectedEditorTool
    var isBreathingActive by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Top controls: Back & State indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.saveNote() },
                modifier = Modifier.testTag("back_and_save_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Save and go back",
                    tint = DarkPurple
                )
            }

            // Right Actions: Star, Share, Delete
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Focus Mode toggle (Breathing Mindfulness)
                IconButton(
                    onClick = { isBreathingActive = !isBreathingActive },
                    modifier = Modifier.testTag("mindful_focus_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Focus breathing helper",
                        tint = if (isBreathingActive) Color(0xFFE91E63) else DarkPurple
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleCurrentStarred() },
                    modifier = Modifier.testTag("detail_star_button")
                ) {
                    Icon(
                        imageVector = if (isStarred) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Starred status",
                        tint = if (isStarred) Color(0xFFFFB300) else DarkPurple
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleCurrentShared() },
                    modifier = Modifier.testTag("detail_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Collaboration status",
                        tint = if (isShared) PrimaryPurple else DarkPurple
                    )
                }

                IconButton(
                    onClick = { viewModel.deleteCurrentNote() },
                    modifier = Modifier.testTag("detail_delete_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete note",
                        tint = Color(0xFFBA1A1A)
                    )
                }

                Button(
                    onClick = { viewModel.saveNote() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple, contentColor = SurfaceWhite),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("save_button")
                ) {
                    Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Mindfulness Breathing focusing widget
        AnimatedVisibility(visible = isBreathingActive) {
            BreathingFocusWidget()
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Document Title
        OutlinedTextField(
            value = noteTitle,
            onValueChange = { viewModel.noteTitle.value = it },
            placeholder = { Text("Give this board a title...", color = OnSurfaceVariantGray) },
            textStyle = MaterialTheme.typography.titleLarge.copy(color = DarkPurple, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("title_field")
        )

        // Interactive View Splitter/Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceVariantLight)
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabTools = listOf(
                "text" to "Text",
                "draw" to "Sketch",
                "todo" to "Checklist",
                "calculator" to "Calculator",
                "voice" to "Voice",
                "images" to "Images"
            )
            tabTools.forEach { (tool, label) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selectedTool == tool) SurfaceWhite else Color.Transparent)
                        .clickable { selectedTool = tool }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (selectedTool == tool) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTool == tool) PrimaryPurple else OnSurfaceVariantGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dynamic Workspace Canvas Panel based on active selection
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(SurfaceWhite)
                .border(1.dp, SoftGray, RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            when (selectedTool) {
                "calculator" -> {
                    CalculatorWidget(
                        onInsertText = { textToInsert ->
                            viewModel.noteContent.value = viewModel.noteContent.value + textToInsert
                        }
                    )
                }
                "text" -> {
                    // Document rich text area
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { viewModel.noteContent.value = it },
                        placeholder = { Text("Begin writing clean, minimalistic meeting minutes, thoughts, or plans here...", color = OnSurfaceVariantGray) },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = OnBackgroundCharcoal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxSize().testTag("content_field")
                    )
                }
                "draw" -> {
                    // Collaborative Sketching Canvas
                    DrawingCanvas(
                        paths = sketchPaths,
                        onPathAdded = { viewModel.addSketchPath(it) },
                        brushColor = brushColor,
                        brushWidth = brushWidth,
                        isEraserMode = isEraserMode,
                        modifier = Modifier.fillMaxSize().testTag("sketch_drawing_canvas")
                    )
                }
                "todo" -> {
                    // Structured Action Checklist Builder
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "Structured Steps",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple
                        )
                        Text(
                            text = "Keep track of goals linked with your sketch design.",
                            fontSize = 11.sp,
                            color = OnSurfaceVariantGray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Add item field
                        var newTodoText by remember { mutableStateOf("") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newTodoText,
                                onValueChange = { newTodoText = it },
                                placeholder = { Text("Add critical task step...", fontSize = 12.sp, color = OnSurfaceVariantGray) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                textStyle = TextStyle(fontSize = 13.sp, color = OnBackgroundCharcoal),
                                modifier = Modifier.weight(1f).testTag("todo_input_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryPurple,
                                    unfocusedBorderColor = OutlineGray
                                )
                            )
                            IconButton(
                                onClick = {
                                    if (newTodoText.isNotBlank()) {
                                        viewModel.addTodoItem(newTodoText)
                                        newTodoText = ""
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(PrimaryContainerLight)
                                    .size(48.dp)
                                    .testTag("todo_add_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add todo item",
                                    tint = OnPrimaryContainerDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Render todos list
                        LazyColumn(
                            modifier = Modifier.weight(1f).testTag("todos_list_view")
                        ) {
                            items(todoList) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = item.isCompleted,
                                            onCheckedChange = { viewModel.toggleTodoCompleted(item.id) },
                                            colors = CheckboxDefaults.colors(checkedColor = PrimaryPurple),
                                            modifier = Modifier.testTag("todo_check_${item.id}")
                                        )
                                        Text(
                                            text = item.text,
                                            fontSize = 14.sp,
                                            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                            color = if (item.isCompleted) OnSurfaceVariantGray else OnBackgroundCharcoal
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeTodoItem(item.id) },
                                        modifier = Modifier.size(36.dp).testTag("todo_delete_${item.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove task",
                                            tint = OnSurfaceVariantGray
                                        )
                                    }
                                }
                            }
                            if (todoList.isEmpty()) {
                                item {
                                    Text(
                                        text = "No checklist items. Add structured steps above to organize your thoughts with the sketch!",
                                        fontSize = 13.sp,
                                        color = OnSurfaceVariantGray,
                                        modifier = Modifier.padding(top = 16.dp, start = 8.dp, end = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                "voice" -> {
                    val voiceNotes = viewModel.voiceNotes
                    var isRecording by remember { mutableStateOf(false) }
                    var recordingTimeSec by remember { mutableStateOf(0) }
                    var activePlayId by remember { mutableStateOf<String?>(null) }
                    var activePlayProgress by remember { mutableStateOf(0f) }

                    // Recording timer effect
                    LaunchedEffect(isRecording) {
                        if (isRecording) {
                            recordingTimeSec = 0
                            while (isRecording) {
                                delay(1000)
                                recordingTimeSec++
                            }
                        }
                    }

                    // Playing timer effect
                    LaunchedEffect(activePlayId) {
                        if (activePlayId != null) {
                            activePlayProgress = 0f
                            val duration = voiceNotes.find { it.id == activePlayId }?.durationMs ?: 5000L
                            val steps = 50
                            val stepDelay = duration / steps
                            for (i in 1..steps) {
                                if (activePlayId == null) break
                                delay(stepDelay)
                                activePlayProgress = i.toFloat() / steps
                            }
                            activePlayId = null
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Voice Board Notes",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkPurple
                                )
                                Text(
                                    text = "Record dynamic instructions or session summaries.",
                                    fontSize = 11.sp,
                                    color = OnSurfaceVariantGray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Voice Recorder Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = BackgroundLavender.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, PrimaryPurple.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isRecording) {
                                    // Animated Waveform Indicator
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.height(40.dp)
                                    ) {
                                        val infiniteTransition = rememberInfiniteTransition()
                                        for (i in 0..7) {
                                            val heightMultiplier by infiniteTransition.animateFloat(
                                                initialValue = 0.2f,
                                                targetValue = 1.0f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(durationMillis = (300..700).random(), easing = FastOutSlowInEasing),
                                                    repeatMode = RepeatMode.Reverse
                                                )
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .width(4.dp)
                                                    .height((10 + heightMultiplier * 30).dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(Color(0xFFBA1A1A))
                                            )
                                        }
                                    }

                                    val minutes = recordingTimeSec / 60
                                    val seconds = recordingTimeSec % 60
                                    Text(
                                        text = String.format("%02d:%02d", minutes, seconds),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFBA1A1A)
                                    )

                                    Button(
                                        onClick = {
                                            isRecording = false
                                            val totalDurationSec = if (recordingTimeSec > 0) recordingTimeSec else 5
                                            viewModel.addVoiceNote(
                                                title = "Audio Note #${voiceNotes.size + 1}",
                                                durationMs = totalDurationSec * 1000L,
                                                uri = "simulated_audio_${System.currentTimeMillis()}.mp3"
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop", modifier = Modifier.size(16.dp))
                                            Text("Stop & Save", fontSize = 12.sp)
                                        }
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Mic Icon",
                                        tint = PrimaryPurple,
                                        modifier = Modifier.size(36.dp)
                                    )

                                    Text(
                                        text = "Tap to Record New Idea",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DarkPurple
                                    )

                                    Button(
                                        onClick = { isRecording = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(imageVector = Icons.Default.Mic, contentDescription = "Record", modifier = Modifier.size(16.dp))
                                            Text("Record Voice Note", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "My Recorded Clips (${voiceNotes.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkPurple,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        if (voiceNotes.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No audio clips recorded for this board yet.",
                                    fontSize = 12.sp,
                                    color = OnSurfaceVariantGray
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(voiceNotes) { item ->
                                    val isPlaying = activePlayId == item.id
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    activePlayId = if (isPlaying) null else item.id
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = "Play/Pause",
                                                    tint = PrimaryPurple
                                                )
                                            }

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPurple)
                                                Spacer(modifier = Modifier.height(2.dp))
                                                if (isPlaying) {
                                                    LinearProgressIndicator(
                                                        progress = activePlayProgress,
                                                        color = PrimaryPurple,
                                                        trackColor = SoftGray,
                                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                                                    )
                                                } else {
                                                    val formattedDate = java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(item.timestamp))
                                                    Text(text = formattedDate, fontSize = 10.sp, color = OnSurfaceVariantGray)
                                                }
                                            }

                                            val durationSec = item.durationMs / 1000
                                            Text(
                                                text = String.format("%02d:%02d", durationSec / 60, durationSec % 60),
                                                fontSize = 11.sp,
                                                color = OnSurfaceVariantGray
                                            )

                                            IconButton(
                                                onClick = { viewModel.removeVoiceNote(item.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete audio",
                                                    tint = Color(0xFFBA1A1A),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "images" -> {
                    val attachments = viewModel.imageAttachments
                    var currentFolder by remember { mutableStateOf("root") }

                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (currentFolder != "root") {
                                    IconButton(
                                        onClick = { currentFolder = "root" },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkPurple)
                                    }
                                }
                                Column {
                                    Text(
                                        text = when (currentFolder) {
                                            "photos" -> "Google Photos"
                                            "drive" -> "Mobile Drive"
                                            else -> "Images Hub"
                                        },
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkPurple
                                    )
                                    Text(
                                        text = when (currentFolder) {
                                            "photos" -> "Select shared photos to attach."
                                            "drive" -> "Browse blueprints and schema sheets."
                                            else -> "Attach files from Drive or Google Photo."
                                        },
                                        fontSize = 11.sp,
                                        color = OnSurfaceVariantGray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (currentFolder == "root") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { currentFolder = "photos" },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, SoftGray)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryContainerLight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Image,
                                                contentDescription = "Photos folder",
                                                tint = PrimaryPurple
                                            )
                                        }
                                        Text(text = "Google Photo", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPurple)
                                        Text(text = "Cloud Backups", fontSize = 10.sp, color = OnSurfaceVariantGray)
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { currentFolder = "drive" },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantLight.copy(alpha = 0.5f)),
                                    border = BorderStroke(1.dp, SoftGray)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryContainerLight),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Folder,
                                                contentDescription = "Drive folder",
                                                tint = PrimaryPurple
                                            )
                                        }
                                        Text(text = "Mobile Drive", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkPurple)
                                        Text(text = "Synced Files", fontSize = 10.sp, color = OnSurfaceVariantGray)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Attached to this board (${attachments.size})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPurple,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            if (attachments.isEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "No images attached yet. Browse folders to attach.", fontSize = 11.sp, color = OnSurfaceVariantGray)
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(attachments) { item ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, SoftGray),
                                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                                        ) {
                                            Column {
                                                val imageResId = when (item.uri) {
                                                    "img_drive_schema" -> R.drawable.img_drive_schema_1783715165042
                                                    "img_photo_team" -> R.drawable.img_photo_team_1783715179368
                                                    else -> 0
                                                }
                                                if (imageResId != 0) {
                                                    Image(
                                                        painter = painterResource(id = imageResId),
                                                        contentDescription = item.name,
                                                        modifier = Modifier.fillMaxWidth().height(80.dp),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier.fillMaxWidth().height(80.dp).background(SoftGray),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(imageVector = Icons.Default.Image, contentDescription = "Placeholder", tint = OnSurfaceVariantGray)
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier.padding(6.dp).fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(text = item.name, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = DarkPurple)
                                                        Text(text = item.folderSource, fontSize = 8.sp, color = PrimaryPurple)
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.removeImageAttachment(item.id) },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete image", tint = Color(0xFFBA1A1A), modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            val folderName = if (currentFolder == "photos") "Google Photo" else "Mobile Drive"
                            
                            val photoItems = listOf(
                                Triple("img_photo_team", "Creative Team Launch.jpg", "1.2 MB"),
                                Triple("photo_sunset", "Scenic Golden Sunset.jpg", "2.1 MB"),
                                Triple("photo_workshop", "Aesthetic Workshop Sync.jpg", "1.5 MB"),
                                Triple("photo_office", "Minimalist Office Corner.jpg", "920 KB")
                            )

                            val driveItems = listOf(
                                Triple("img_drive_schema", "Architecture Blueprints.jpg", "840 KB"),
                                Triple("drive_diagram", "Database Design Draft.jpg", "650 KB"),
                                Triple("drive_wireframe", "Interactive Mockup Sheet.jpg", "1.1 MB"),
                                Triple("drive_notes", "Meeting Whiteboard Snap.jpg", "1.4 MB")
                            )

                            val displayItems = if (currentFolder == "photos") photoItems else driveItems

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(displayItems) { (uriCode, nameStr, sizeStr) ->
                                    val isAttached = attachments.any { it.uri == uriCode }
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (isAttached) PrimaryPurple else SoftGray),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                                    ) {
                                        Column {
                                            val imageResId = when (uriCode) {
                                                "img_drive_schema" -> R.drawable.img_drive_schema_1783715165042
                                                "img_photo_team" -> R.drawable.img_photo_team_1783715179368
                                                else -> 0
                                            }
                                            if (imageResId != 0) {
                                                Image(
                                                    painter = painterResource(id = imageResId),
                                                    contentDescription = nameStr,
                                                    modifier = Modifier.fillMaxWidth().height(80.dp),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(80.dp)
                                                        .background(
                                                            androidx.compose.ui.graphics.Brush.linearGradient(
                                                                colors = listOf(
                                                                    PrimaryPurple.copy(alpha = 0.3f),
                                                                    DarkPurple.copy(alpha = 0.1f)
                                                                )
                                                            )
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(imageVector = Icons.Default.Image, contentDescription = "Placeholder file", tint = PrimaryPurple.copy(alpha = 0.5f))
                                                }
                                            }

                                            Column(modifier = Modifier.padding(6.dp)) {
                                                Text(text = nameStr, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = DarkPurple)
                                                Text(text = sizeStr, fontSize = 8.sp, color = OnSurfaceVariantGray)
                                                
                                                Spacer(modifier = Modifier.height(4.dp))

                                                Button(
                                                    onClick = {
                                                        if (isAttached) {
                                                            attachments.find { it.uri == uriCode }?.let { viewModel.removeImageAttachment(it.id) }
                                                        } else {
                                                            viewModel.addImageAttachment(nameStr, uriCode, folderName)
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (isAttached) Color(0xFFE0E0E0) else PrimaryPurple,
                                                        contentColor = if (isAttached) DarkPurple else SurfaceWhite
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                                    modifier = Modifier.fillMaxWidth().height(26.dp),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(text = if (isAttached) "Attached" else "Attach", fontSize = 9.sp, fontWeight = FontWeight.Bold)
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
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Toolbar settings specifically for Drawing when selected
        AnimatedVisibility(
            visible = selectedTool == "draw",
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceVariantLight)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Brush Controls: Size Slider & Mode Toggles (Draw, Eraser, Undo, Clear)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Drawing Pen Tool mode button
                        IconButton(
                            onClick = { viewModel.isEraserMode.value = false },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (!isEraserMode) PrimaryContainerLight else Color.Transparent)
                                .size(36.dp)
                                .testTag("brush_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Brush drawing tool",
                                tint = if (!isEraserMode) OnPrimaryContainerDark else OnSurfaceVariantGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Eraser Tool mode button
                        IconButton(
                            onClick = { viewModel.isEraserMode.value = true },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isEraserMode) PrimaryContainerLight else Color.Transparent)
                                .size(36.dp)
                                .testTag("eraser_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eraser tool",
                                tint = if (isEraserMode) OnPrimaryContainerDark else OnSurfaceVariantGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.undoSketchPath() },
                            modifier = Modifier.size(36.dp).testTag("undo_sketch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow, // Back-arrow represents undo, using standard PlayArrow rotated
                                contentDescription = "Undo sketch path",
                                tint = DarkPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.clearSketch() },
                            modifier = Modifier.size(36.dp).testTag("clear_sketch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear all sketch data",
                                tint = Color(0xFFBA1A1A),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Slider & brush thickness indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Brush Weight", fontSize = 11.sp, color = OnSurfaceVariantGray)
                    Slider(
                        value = brushWidth,
                        onValueChange = { viewModel.brushWidth.value = it },
                        valueRange = 2f..40f,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryPurple,
                            activeTrackColor = PrimaryPurple
                        ),
                        modifier = Modifier.weight(1f).testTag("brush_width_slider")
                    )
                    Text("${brushWidth.toInt()}dp", fontSize = 11.sp, color = DarkPurple)
                }

                // Color Palette Dots picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pick Color", fontSize = 11.sp, color = OnSurfaceVariantGray)
                    val colorPalette = listOf(
                        0xFF6750A4, // Primary Purple
                        0xFF009688, // Teal
                        0xFFE91E63, // Hot Pink
                        0xFF3F51B5, // Royal Blue
                        0xFF4CAF50, // Grass Green
                        0xFFFF9800, // Amber Yellow
                        0xFF000000  // Jet Black
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        colorPalette.forEach { colorVal ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorVal))
                                    .border(
                                        width = if (brushColor == colorVal.toInt()) 2.dp else 0.dp,
                                        color = if (brushColor == colorVal.toInt()) OnSurfaceVariantGray else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { viewModel.brushColor.value = colorVal.toInt() }
                                    .testTag("color_palette_$colorVal")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BreathingFocusWidget() {
    val infiniteTransition = rememberInfiniteTransition(label = "breath_anim")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    val breathingStateText = if (scale > 1.05f) "Breathe Out..." else "Breathe In..."

    Card(
        colors = CardDefaults.cardColors(containerColor = PrimaryContainerLight),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("breathing_focus_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryPurple.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size((48 * scale).dp)
                        .clip(CircleShape)
                        .background(PrimaryPurple.copy(alpha = 0.45f))
                )
            }

            Column {
                Text(
                    text = breathingStateText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnPrimaryContainerDark
                )
                Text(
                    text = "A quick mindfulness exercise to help structure clean ideas.",
                    fontSize = 11.sp,
                    color = OnPrimaryContainerDark.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun DrawingCanvas(
    paths: List<DrawingPath>,
    onPathAdded: (DrawingPath) -> Unit,
    brushColor: Int,
    brushWidth: Float,
    isEraserMode: Boolean,
    modifier: Modifier = Modifier
) {
    val currentPoints = remember { mutableStateListOf<DrawingPoint>() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(brushColor, brushWidth, isEraserMode) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints.clear()
                        currentPoints.add(DrawingPoint(offset.x, offset.y))
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentPoints.add(DrawingPoint(change.position.x, change.position.y))
                    },
                    onDragEnd = {
                        if (currentPoints.isNotEmpty()) {
                            onPathAdded(
                                DrawingPath(
                                    points = currentPoints.toList(),
                                    color = if (isEraserMode) 0xFFFFFFFF.toInt() else brushColor,
                                    width = brushWidth
                                )
                            )
                            currentPoints.clear()
                        }
                    }
                )
            }
    ) {
        // Draw saved lines
        paths.forEach { drawPath ->
            if (drawPath.points.size > 1) {
                val path = Path().apply {
                    val first = drawPath.points.first()
                    moveTo(first.x, first.y)
                    for (i in 1 until drawPath.points.size) {
                        val pt = drawPath.points[i]
                        lineTo(pt.x, pt.y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color(drawPath.color),
                    style = Stroke(
                        width = drawPath.width,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Draw active drag line
        if (currentPoints.size > 1) {
            val activePath = Path().apply {
                val first = currentPoints.first()
                moveTo(first.x, first.y)
                for (i in 1 until currentPoints.size) {
                    val pt = currentPoints[i]
                    lineTo(pt.x, pt.y)
                }
            }
            drawPath(
                path = activePath,
                color = if (isEraserMode) Color.White else Color(brushColor),
                style = Stroke(
                    width = brushWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
fun SyncSettingsScreen(
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    val connectionMode by viewModel.connectionMode.collectAsState()
    val isCollabActive by viewModel.isCollabSessionActive.collectAsState()
    val syncLogs by viewModel.syncLogs.collectAsState()
    val connectedPeers by viewModel.connectedPeers.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Headline
        Column {
            Text(
                text = "Internet Connectivity & Collaborative Sync",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPurple
            )
            Text(
                text = "Share internet options and sync handwritten designs with peers.",
                fontSize = 13.sp,
                color = OnSurfaceVariantGray
            )
        }

        // Choose Connection Option card
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, SoftGray),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Active Peer-to-Peer Network Carrier",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                val modes = listOf(
                    "Local Mesh Network" to "Discovers and syncs via local offline Wi-Fi/Bluetooth signals (No Internet needed)",
                    "WebSockets Cloud Room" to "Fast global room server syncing edits instantly across the public Internet",
                    "WebRTC Peer-to-peer" to "Secures fully direct encrypted channels between matching design team members"
                )

                modes.forEach { (mode, desc) ->
                    val isSelected = connectionMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PrimaryContainerLight.copy(alpha = 0.5f) else Color.Transparent)
                            .clickable { viewModel.setConnectionMode(mode) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { viewModel.setConnectionMode(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple),
                            modifier = Modifier.testTag("radio_mode_$mode")
                        )
                        Column {
                            Text(
                                text = mode,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) DarkPurple else OnBackgroundCharcoal
                            )
                            Text(
                                text = desc,
                                fontSize = 11.sp,
                                color = OnSurfaceVariantGray
                            )
                        }
                    }
                }
            }
        }

        // Collaboration State Toggle Switch Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, SoftGray),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Real-Time Collaboration",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple
                    )
                    Text(
                        text = "Join or Host design rooms to allow other peers to contribute.",
                        fontSize = 12.sp,
                        color = OnSurfaceVariantGray
                    )
                }
                Switch(
                    checked = isCollabActive,
                    onCheckedChange = { viewModel.toggleCollabSession() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SurfaceWhite,
                        checkedTrackColor = PrimaryPurple
                    ),
                    modifier = Modifier.testTag("collab_switch")
                )
            }
        }

        // Active logs & peers card
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            border = BorderStroke(1.dp, SoftGray),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Live Peer Mesh Activity Logs",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )

                // List connected team peers
                if (isCollabActive && connectedPeers.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = "Connected Peers:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundCharcoal
                        )
                        connectedPeers.forEach { peer ->
                            Badge(
                                containerColor = PrimaryContainerLight,
                                contentColor = OnPrimaryContainerDark,
                                modifier = Modifier.testTag("peer_badge_$peer")
                            ) {
                                Text(peer, fontSize = 11.sp, modifier = Modifier.padding(2.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Logs Window container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceVariantLight)
                        .border(1.dp, OutlineGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(syncLogs) { log ->
                            Text(
                                text = log,
                                fontSize = 11.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = if (log.contains("Auto-synced")) PrimaryPurple else OnBackgroundCharcoal,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Dynamic Force Sync Button
                OutlinedButton(
                    onClick = { viewModel.triggerManualSync() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPurple),
                    border = BorderStroke(1.dp, PrimaryPurple),
                    modifier = Modifier.fillMaxWidth().testTag("trigger_manual_sync_btn")
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp, color = PrimaryPurple)
                        } else {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh", modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = if (isSyncing) "Synchronizing State..." else "Force Immediate Full Mesh Sync",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// CALCULATOR & VOICE ASSISTANT EXTENSIONS
// ==========================================

@Composable
fun CalculatorWidget(
    onInsertText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expression by remember { mutableStateOf("") }
    var calculatedResult by remember { mutableStateOf("") }

    // Live evaluate equations as the user types
    LaunchedEffect(expression) {
        if (expression.isNotBlank()) {
            val eval = evaluateExpression(expression)
            calculatedResult = if (eval.isNaN()) {
                ""
            } else {
                if (eval % 1.0 == 0.0) {
                    eval.toLong().toString()
                } else {
                    String.format("%.4f", eval).trimEnd('0').trimEnd('.')
                }
            }
        } else {
            calculatedResult = ""
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // High fidelity digital screen
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = BackgroundLavender.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, SoftGray)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (expression.isEmpty()) OnSurfaceVariantGray else DarkPurple,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (calculatedResult.isNotEmpty()) "= $calculatedResult" else " ",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPurple
                )
            }
        }

        // Direct note insert integration actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (calculatedResult.isNotEmpty()) {
                        onInsertText("\n[Calc] $expression = $calculatedResult\n")
                    }
                },
                enabled = calculatedResult.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryContainerLight,
                    contentColor = OnPrimaryContainerDark
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag("insert_formula_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Formula", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Insert Formula", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    if (calculatedResult.isNotEmpty()) {
                        onInsertText(" $calculatedResult ")
                    }
                },
                enabled = calculatedResult.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryPurple,
                    contentColor = SurfaceWhite
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag("insert_result_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = "Result", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Insert Result", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Beautiful Grid Keypad Layout
        val padButtons = listOf(
            listOf("C", "(", ")", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "%", "=")
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            padButtons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { char ->
                        val isOperator = char in listOf("+", "-", "*", "/", "%", "=")
                        val isClear = char == "C"
                        val isAction = char in listOf("C", "(", ")")

                        val btnBg = when {
                            isClear -> Color(0xFFFFDAD9)
                            isOperator -> PrimaryContainerLight
                            isAction -> SurfaceVariantLight
                            else -> SurfaceWhite
                        }
                        val btnTint = when {
                            isClear -> Color(0xFFBA1A1A)
                            isOperator -> OnPrimaryContainerDark
                            isAction -> DarkPurple
                            else -> OnBackgroundCharcoal
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(btnBg)
                                .clickable {
                                    when (char) {
                                        "C" -> {
                                            expression = ""
                                            calculatedResult = ""
                                        }
                                        "=" -> {
                                            if (calculatedResult.isNotEmpty()) {
                                                expression = calculatedResult
                                                calculatedResult = ""
                                            }
                                        }
                                        else -> {
                                            expression += char
                                        }
                                    }
                                }
                                .padding(vertical = 12.dp)
                                .testTag("calc_key_$char"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = btnTint
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Premium Voice Assistant panel that handles both Android SpeechRecognizer
 * and voice-command simulations.
 */
@Composable
fun PrinceVoiceAssistantConsole(
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }
    var assistantStatus by remember { mutableStateOf("Standby. Wake me up using 'Hey Prince'!") }
    var lastHeardText by remember { mutableStateOf("") }

    // Setup speech recognizer wrapper safely
    val speechManager = remember {
        PrinceSpeechManager(
            context = context,
            onReady = {
                isListening = true
                assistantStatus = "Listening closely, Prince..."
            },
            onListening = {
                isListening = true
                assistantStatus = "Listening closely, Prince..."
            },
            onResult = { result ->
                isListening = false
                lastHeardText = result
                handleVoiceCommand(result, viewModel) { status ->
                    assistantStatus = status
                }
            },
            onError = { error ->
                isListening = false
                if (error.contains("No speech")) {
                    assistantStatus = "Silent standby. Tap mic to speak."
                } else {
                    assistantStatus = "Status: $error"
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            speechManager.destroy()
        }
    }

    // Permission launcher for Speech Recognition
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                speechManager.startListening()
            } else {
                assistantStatus = "Mic access is required for real voice activation."
            }
        }
    )

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomEnd
    ) {
        if (!expanded) {
            // Pulse circle animation for minimized state
            val infiniteTransition = rememberInfiniteTransition()
            val pulseScale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.6f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                // Pulse halo
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(2.dp, PrimaryPurple.copy(alpha = pulseAlpha)), CircleShape)
                        .background(PrimaryPurple.copy(alpha = pulseAlpha * 0.15f))
                        .align(Alignment.Center)
                )

                // Main Floating trigger button
                FloatingActionButton(
                    onClick = {
                        expanded = true
                        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                            context,
                            android.Manifest.permission.RECORD_AUDIO
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            speechManager.startListening()
                        } else {
                            permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    containerColor = DarkPurple,
                    contentColor = SurfaceWhite,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp).testTag("prince_voice_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Activate Hey Prince assistant",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        } else {
            // Expanded voice console dialog
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .testTag("prince_voice_console"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkPurple),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Crown",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Prince Assistant",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = "Voice wake-word fully active",
                                    fontSize = 10.sp,
                                    color = SurfaceWhite.copy(alpha = 0.6f)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                speechManager.stopListening()
                                isListening = false
                                expanded = false
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = SurfaceWhite.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Simulated & recognized feedback visual panel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (lastHeardText.isNotEmpty()) {
                                Text(
                                    text = "Heard: \"$lastHeardText\"",
                                    fontSize = 11.sp,
                                    color = SurfaceWhite.copy(alpha = 0.7f),
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                            Text(
                                text = assistantStatus,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFE082)
                            )
                        }
                    }

                    // Waveform simulation bar
                    if (isListening) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val infiniteTransition = rememberInfiniteTransition()
                            for (i in 0..10) {
                                val heightMult by infiniteTransition.animateFloat(
                                    initialValue = 0.2f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween((200..600).random(), easing = FastOutLinearInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .width(3.dp)
                                        .height((4 + heightMult * 16).dp)
                                        .clip(RoundedCornerShape(1.5.dp))
                                        .background(PrimaryPurple)
                                )
                            }
                        }
                    }

                    // Simulator Quick Chips Row
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "🧪 Click a command to simulate voice input:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = SurfaceWhite.copy(alpha = 0.7f)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val simulatedCommands = listOf(
                                "Hey Prince, open app",
                                "Hey Prince, add note",
                                "Hey Prince, open calculator",
                                "Hey Prince, calculate 140 * 5",
                                "Hey Prince, star board",
                                "Hey Prince, save note"
                            )

                            simulatedCommands.forEach { command ->
                                Card(
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                                    modifier = Modifier.clickable {
                                        lastHeardText = command
                                        handleVoiceCommand(command, viewModel) { status ->
                                            assistantStatus = status
                                        }
                                    }.testTag("voice_simulate_chip_$command")
                                ) {
                                    Text(
                                        text = command,
                                        fontSize = 10.sp,
                                        color = SurfaceWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Real mic speaking trigger
                    Button(
                        onClick = {
                            if (isListening) {
                                speechManager.stopListening()
                                isListening = false
                                assistantStatus = "Paused. Tap below to speak!"
                            } else {
                                val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                    context,
                                    android.Manifest.permission.RECORD_AUDIO
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                if (hasPermission) {
                                    speechManager.startListening()
                                } else {
                                    permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening) Color(0xFFBA1A1A) else PrimaryPurple,
                            contentColor = SurfaceWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp).testTag("voice_toggle_listening_btn")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = if (isListening) "Stop" else "Listen",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isListening) "Stop Real Voice Listening" else "🎙️ Start Real Microphone Input",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Handles incoming spoken or simulated voice text and routes actions dynamically
 */
fun handleVoiceCommand(
    spokenText: String,
    viewModel: NoteViewModel,
    onStatusChange: (String) -> Unit
) {
    val text = spokenText.lowercase().trim()
    onStatusChange("Processing: \"$spokenText\"")

    when {
        // Voice-to-text hands-free note creation specifically triggered by 'Hey Prince'
        text.startsWith("hey prince") || text.contains("hey prince") -> {
            val commandBody = spokenText
                .replace("hey prince", "", ignoreCase = true)
                .trim()
                .replace("^[,.\\s]+".toRegex(), "") // Clean up punctuation

            if (commandBody.isEmpty()) {
                viewModel.navigateTo(AppScreen.NOTES_LIST)
                onStatusChange("Hello Prince! Speak clear commands or dictate your thoughts hands-free.")
                return
            }

            val lowerBody = commandBody.lowercase()
            when {
                lowerBody.contains("open calculator") || lowerBody.contains("calculator") -> {
                    if (viewModel.currentScreen.value != AppScreen.NOTE_DETAIL) {
                        viewModel.createNewNote()
                    }
                    viewModel.selectedEditorTool.value = "calculator"
                    onStatusChange("Opened Note and switched to Calculator!")
                }
                lowerBody.contains("add note") || lowerBody.contains("create note") || lowerBody.contains("new note") -> {
                    viewModel.createNewNote()
                    onStatusChange("Created a new board note for you!")
                }
                lowerBody.contains("star") || lowerBody.contains("bookmark") -> {
                    if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                        viewModel.isStarred.value = true
                        onStatusChange("Starred this active board note!")
                    } else {
                        onStatusChange("Please open a note to star it.")
                    }
                }
                lowerBody.contains("save") -> {
                    if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                        viewModel.saveNote()
                        onStatusChange("Saved and returned to home!")
                    } else {
                        onStatusChange("No active note to save.")
                    }
                }
                lowerBody.contains("calculate") || lowerBody.contains("compute") || lowerBody.contains("solve") -> {
                    val expressionOnly = commandBody
                        .replace("calculate", "", ignoreCase = true)
                        .replace("compute", "", ignoreCase = true)
                        .replace("solve", "", ignoreCase = true)
                        .trim()

                    val mathExpression = expressionOnly
                        .replace("times", "*", ignoreCase = true)
                        .replace("multiplied by", "*", ignoreCase = true)
                        .replace("x", "*", ignoreCase = true)
                        .replace("plus", "+", ignoreCase = true)
                        .replace("minus", "-", ignoreCase = true)
                        .replace("divided by", "/", ignoreCase = true)

                    val result = evaluateExpression(mathExpression)
                    if (!result.isNaN()) {
                        val formatted = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
                        if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                            viewModel.noteContent.value = viewModel.noteContent.value + "\n[Calc] $mathExpression = $formatted\n"
                            onStatusChange("Calculated $mathExpression = $formatted and inserted in note.")
                        } else {
                            onStatusChange("Heard math: $mathExpression = $formatted")
                        }
                    } else {
                        onStatusChange("Sorry, couldn't evaluate: \"$expressionOnly\"")
                    }
                }
                else -> {
                    // It's a direct voice dictation/text content command!
                    if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                        val currentText = viewModel.noteContent.value
                        viewModel.noteContent.value = if (currentText.isEmpty()) commandBody else "$currentText\n$commandBody"
                        onStatusChange("Hands-free appended note: \"$commandBody\"")
                    } else {
                        viewModel.createNewNote()
                        val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                        viewModel.noteTitle.value = "Voice Note (${sdf.format(java.util.Date())})"
                        viewModel.noteContent.value = commandBody
                        onStatusChange("Hands-free created note: \"$commandBody\"")
                    }
                }
            }
        }
        // Direct non-prefixed commands
        text.contains("add note") || text.contains("create note") || text.contains("new note") -> {
            viewModel.createNewNote()
            onStatusChange("Created a new board note for you!")
        }
        text.contains("open calculator") || text.contains("calculator") -> {
            if (viewModel.currentScreen.value != AppScreen.NOTE_DETAIL) {
                viewModel.createNewNote()
            }
            viewModel.selectedEditorTool.value = "calculator"
            onStatusChange("Opened Note and switched to Calculator!")
        }
        text.contains("star") || text.contains("bookmark") -> {
            if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                viewModel.isStarred.value = true
                onStatusChange("Starred this active board note!")
            } else {
                onStatusChange("Please open a note to star it.")
            }
        }
        text.contains("save") -> {
            if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                viewModel.saveNote()
                onStatusChange("Saved and returned to home!")
            } else {
                onStatusChange("No active note to save.")
            }
        }
        text.contains("calculate") || text.contains("compute") || text.contains("solve") -> {
            val expressionOnly = spokenText
                .replace("calculate", "", ignoreCase = true)
                .replace("compute", "", ignoreCase = true)
                .replace("solve", "", ignoreCase = true)
                .trim()

            val mathExpression = expressionOnly
                .replace("times", "*", ignoreCase = true)
                .replace("multiplied by", "*", ignoreCase = true)
                .replace("x", "*", ignoreCase = true)
                .replace("plus", "+", ignoreCase = true)
                .replace("minus", "-", ignoreCase = true)
                .replace("divided by", "/", ignoreCase = true)

            val result = evaluateExpression(mathExpression)
            if (!result.isNaN()) {
                val formatted = if (result % 1.0 == 0.0) result.toLong().toString() else result.toString()
                if (viewModel.currentScreen.value == AppScreen.NOTE_DETAIL) {
                    viewModel.noteContent.value = viewModel.noteContent.value + "\n[Calc] $mathExpression = $formatted\n"
                    onStatusChange("Calculated $mathExpression = $formatted and inserted in note.")
                } else {
                    onStatusChange("Heard math: $mathExpression = $formatted")
                }
            } else {
                onStatusChange("Sorry, couldn't evaluate: \"$expressionOnly\"")
            }
        }
        else -> {
            onStatusChange("Heard: \"$spokenText\". Try: 'Hey Prince, open calculator' or 'Hey Prince, write down shopping list'")
        }
    }
}

// ==========================================
// EXPENSE TRACKER & GYM ROUTINE DASHBOARD BOXES
// ==========================================

@Composable
fun InteractiveExpenseTrackerBox(
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    // Calculate totals
    val incomeTotal = viewModel.expensesList.filter { it.isIncome }.sumOf { it.amount }
    val expenseTotal = viewModel.expensesList.filter { !it.isIncome }.sumOf { it.amount }
    val netBalance = incomeTotal - expenseTotal

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, SoftGray),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("expense_tracker_box")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Money Tracker",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Expense & Money",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
            }

            // Balance Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (netBalance >= 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Net Balance: \$${String.format("%.2f", netBalance)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (netBalance >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
            }

            // Transaction list (scrollable up to 2 items for space constraint)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (viewModel.expensesList.isEmpty()) {
                    Text(
                        text = "No recorded transactions.",
                        fontSize = 11.sp,
                        color = OnSurfaceVariantGray,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    viewModel.expensesList.forEach { tx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(SurfaceVariantLight)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.title,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = DarkPurple
                                )
                                Text(
                                    text = if (tx.isIncome) "+ \$${tx.amount}" else "- \$${tx.amount}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.isIncome) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteExpenseTransaction(tx.id) },
                                modifier = Modifier.size(20.dp).testTag("delete_tx_${tx.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete transaction",
                                    tint = Color(0xFFBA1A1A).copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Inline inputs
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Item title", fontSize = 10.sp) },
                    textStyle = TextStyle(fontSize = 11.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = OutlineGray
                    ),
                    modifier = Modifier.fillMaxWidth().height(40.dp).testTag("tx_title_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    placeholder = { Text("Amount (\$)", fontSize = 10.sp) },
                    textStyle = TextStyle(fontSize = 11.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = OutlineGray
                    ),
                    modifier = Modifier.fillMaxWidth().height(40.dp).testTag("tx_amount_input"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (title.isNotBlank() && amt > 0.0) {
                                viewModel.addExpenseTransaction(title, amt, false)
                                title = ""
                                amountText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(28.dp).testTag("add_expense_btn"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Expense", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                    }

                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (title.isNotBlank() && amt > 0.0) {
                                viewModel.addExpenseTransaction(title, amt, true)
                                title = ""
                                amountText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(28.dp).testTag("add_income_btn"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Income", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveGymRoutineBox(
    viewModel: NoteViewModel,
    modifier: Modifier = Modifier
) {
    var exName by remember { mutableStateOf("") }
    var targetSetsText by remember { mutableStateOf("3") }

    val totalExercises = viewModel.gymRoutineList.size
    val completedExercises = viewModel.gymRoutineList.count { it.isCompleted }
    val progress = if (totalExercises > 0) completedExercises.toFloat() / totalExercises else 0f

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, SoftGray),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("gym_routine_box")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Gym Routine",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Gym Routine",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
            }

            // Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$completedExercises of $totalExercises Done",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = OnSurfaceVariantGray
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPurple
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(2.5.dp)),
                    color = PrimaryPurple,
                    trackColor = SurfaceVariantLight
                )
            }

            // Exercise Checklist (Scrollable up to 2 items)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (viewModel.gymRoutineList.isEmpty()) {
                    Text(
                        text = "No workouts yet.",
                        fontSize = 11.sp,
                        color = OnSurfaceVariantGray,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    viewModel.gymRoutineList.forEach { ex ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (ex.isCompleted) Color(0xFFE8F5E9) else SurfaceVariantLight)
                                .clickable { viewModel.toggleGymExerciseSet(ex.id) }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (ex.isCompleted) Color(0xFF2E7D32) else DarkPurple,
                                    textDecoration = if (ex.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Sets: ${ex.completedSets}/${ex.sets} (Tap to log)",
                                    fontSize = 9.sp,
                                    color = OnSurfaceVariantGray
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteGymExercise(ex.id) },
                                modifier = Modifier.size(20.dp).testTag("delete_ex_${ex.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Delete exercise",
                                    tint = Color(0xFFBA1A1A).copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick additions
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = exName,
                    onValueChange = { exName = it },
                    placeholder = { Text("Exercise", fontSize = 10.sp) },
                    textStyle = TextStyle(fontSize = 11.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = OutlineGray
                    ),
                    modifier = Modifier.fillMaxWidth().height(40.dp).testTag("ex_name_input"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OutlinedTextField(
                        value = targetSetsText,
                        onValueChange = { targetSetsText = it },
                        placeholder = { Text("Sets", fontSize = 10.sp) },
                        textStyle = TextStyle(fontSize = 11.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPurple,
                            unfocusedBorderColor = OutlineGray
                        ),
                        modifier = Modifier.weight(1f).height(40.dp).testTag("ex_sets_input"),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            val sets = targetSetsText.toIntOrNull() ?: 3
                            if (exName.isNotBlank() && sets > 0) {
                                viewModel.addGymExercise(exName, sets)
                                exName = ""
                                targetSetsText = "3"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.5f).height(32.dp).testTag("add_exercise_btn"),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("+ Workout", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                    }
                }
            }
        }
    }
}

@Composable
fun CollaborativeHubSocialHeader() {
    val context = LocalContext.current

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        border = BorderStroke(1.dp, SoftGray),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("collaborative_social_hub_card")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = PrimaryPurple,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Broadcast & Invite Peer Nodes",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
            }

            Text(
                text = "Invite friends to your offline-first local network mesh or broadcast active boards to your favorite social platforms instantly.",
                fontSize = 11.sp,
                color = OnSurfaceVariantGray
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // WhatsApp Button
                Button(
                    onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, "Hey! Let's collaborate live on this Note & Sketch board. Join my peer mesh room: ROOM_PRINCE_777! https://notesync.example.com/join")
                            setPackage("com.whatsapp")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Fallback: system share sheet
                            val chooser = android.content.Intent.createChooser(
                                android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, "Hey! Let's collaborate live on this Note & Sketch board. Join my peer mesh room: ROOM_PRINCE_777! https://notesync.example.com/join")
                                },
                                "Share via"
                            )
                            context.startActivity(chooser)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(36.dp).testTag("share_whatsapp_btn"),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(Icons.Default.Phone, contentDescription = "WhatsApp", modifier = Modifier.size(14.dp), tint = SurfaceWhite)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                }

                // Instagram Button
                Button(
                    onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, "Collaborating live on my new Note & Sketch board! Join my local mesh using ROOM_PRINCE_777!")
                            setPackage("com.instagram.android")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Fallback chooser
                            val chooser = android.content.Intent.createChooser(
                                android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(android.content.Intent.EXTRA_TEXT, "Collaborating live on my new Note & Sketch board! Join my local mesh using ROOM_PRINCE_777!")
                                },
                                "Share via"
                            )
                            context.startActivity(chooser)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE1306C)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(36.dp).testTag("share_instagram_btn"),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = "Instagram", modifier = Modifier.size(14.dp), tint = SurfaceWhite)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Instagram", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                }

                // Invite Friends General Share Button
                Button(
                    onClick = {
                        val sendIntent: android.content.Intent = android.content.Intent().apply {
                            action = android.content.Intent.ACTION_SEND
                            putExtra(android.content.Intent.EXTRA_TEXT, "Hey friend! I'm inviting you to collaborate on my Note & Sketch boards. Connect with my device in real-time. Room Key: ROOM_PRINCE_777.")
                            type = "text/plain"
                        }
                        val shareIntent = android.content.Intent.createChooser(sendIntent, "Invite friends via")
                        context.startActivity(shareIntent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.1f).height(36.dp).testTag("invite_friends_btn"),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Invite", modifier = Modifier.size(14.dp), tint = SurfaceWhite)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Invite Friends", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                }
            }
        }
    }
}


