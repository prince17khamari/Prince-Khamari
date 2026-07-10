package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class TodoItem(
    val id: String,
    val text: String,
    val isCompleted: Boolean
)

data class DrawingPoint(
    val x: Float,
    val y: Float
)

data class DrawingPath(
    val points: List<DrawingPoint>,
    val color: Int,
    val width: Float
)

data class VoiceNote(
    val id: String,
    val title: String,
    val durationMs: Long,
    val timestamp: Long,
    val uri: String
)

data class ImageAttachment(
    val id: String,
    val name: String,
    val uri: String,
    val folderSource: String, // "Mobile Drive", "Google Photo", "Camera Uploads", etc.
    val timestamp: Long
)

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val todoListJson: String = "[]", // Serialized list of TodoItems
    val sketchData: String = "",     // Serialized list of DrawingPaths
    val voiceNotesJson: String = "[]", // Serialized list of VoiceNotes
    val imageAttachmentsJson: String = "[]", // Serialized list of ImageAttachments
    val isStarred: Boolean = false,
    val isShared: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val editorName: String = "You"
)
