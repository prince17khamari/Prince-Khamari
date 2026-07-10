package com.example.data.model

import java.net.URLDecoder
import java.net.URLEncoder

object NoteConverters {

    // Serializes a TodoItem list to a robust string format
    fun serializeTodoList(list: List<TodoItem>): String {
        if (list.isEmpty()) return ""
        return list.joinToString("||") { item ->
            val encodedText = URLEncoder.encode(item.text, "UTF-8")
            "${item.id}##${encodedText}##${item.isCompleted}"
        }
    }

    // Deserializes a TodoItem list from string format
    fun deserializeTodoList(data: String?): List<TodoItem> {
        if (data.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<TodoItem>()
        try {
            val items = data.split("||")
            for (itemStr in items) {
                if (itemStr.isEmpty()) continue
                val parts = itemStr.split("##")
                if (parts.size >= 3) {
                    val id = parts[0]
                    val text = try {
                        URLDecoder.decode(parts[1], "UTF-8")
                    } catch (e: Exception) {
                        parts[1]
                    }
                    val isCompleted = parts[2].toBoolean()
                    list.add(TodoItem(id, text, isCompleted))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    // Serializes a DrawingPath list to a robust string format
    // Format: color:width:x1,y1;x2,y2|color:width:x1,y1;x2,y2
    fun serializeSketch(paths: List<DrawingPath>): String {
        if (paths.isEmpty()) return ""
        return paths.joinToString("||") { path ->
            val pointsStr = path.points.joinToString(";") { "${it.x},${it.y}" }
            "${path.color}##${path.width}##$pointsStr"
        }
    }

    // Deserializes a DrawingPath list from string format
    fun deserializeSketch(data: String?): List<DrawingPath> {
        if (data.isNullOrEmpty()) return emptyList()
        val paths = mutableListOf<DrawingPath>()
        try {
            val pathStrings = data.split("||")
            for (pathStr in pathStrings) {
                if (pathStr.isEmpty()) continue
                val parts = pathStr.split("##")
                if (parts.size >= 3) {
                    val color = parts[0].toInt()
                    val width = parts[1].toFloat()
                    val pointsStr = parts[2]
                    
                    val points = mutableListOf<DrawingPoint>()
                    if (pointsStr.isNotEmpty()) {
                        val pointStrings = pointsStr.split(";")
                        for (ptStr in pointStrings) {
                            val coords = ptStr.split(",")
                            if (coords.size == 2) {
                                val x = coords[0].toFloatOrNull() ?: 0f
                                val y = coords[1].toFloatOrNull() ?: 0f
                                points.add(DrawingPoint(x, y))
                            }
                        }
                    }
                    if (points.isNotEmpty()) {
                        paths.add(DrawingPath(points, color, width))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return paths
    }

    fun serializeVoiceNotes(list: List<VoiceNote>): String {
        if (list.isEmpty()) return ""
        return list.joinToString("||") { item ->
            val encodedTitle = URLEncoder.encode(item.title, "UTF-8")
            val encodedUri = URLEncoder.encode(item.uri, "UTF-8")
            "${item.id}##${encodedTitle}##${item.durationMs}##${item.timestamp}##${encodedUri}"
        }
    }

    fun deserializeVoiceNotes(data: String?): List<VoiceNote> {
        if (data.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<VoiceNote>()
        try {
            val items = data.split("||")
            for (itemStr in items) {
                if (itemStr.isEmpty()) continue
                val parts = itemStr.split("##")
                if (parts.size >= 5) {
                    val id = parts[0]
                    val title = try { URLDecoder.decode(parts[1], "UTF-8") } catch (e: Exception) { parts[1] }
                    val durationMs = parts[2].toLongOrNull() ?: 0L
                    val timestamp = parts[3].toLongOrNull() ?: 0L
                    val uri = try { URLDecoder.decode(parts[4], "UTF-8") } catch (e: Exception) { parts[4] }
                    list.add(VoiceNote(id, title, durationMs, timestamp, uri))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun serializeImageAttachments(list: List<ImageAttachment>): String {
        if (list.isEmpty()) return ""
        return list.joinToString("||") { item ->
            val encodedName = URLEncoder.encode(item.name, "UTF-8")
            val encodedUri = URLEncoder.encode(item.uri, "UTF-8")
            val encodedSource = URLEncoder.encode(item.folderSource, "UTF-8")
            "${item.id}##${encodedName}##${encodedUri}##${encodedSource}##${item.timestamp}"
        }
    }

    fun deserializeImageAttachments(data: String?): List<ImageAttachment> {
        if (data.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<ImageAttachment>()
        try {
            val items = data.split("||")
            for (itemStr in items) {
                if (itemStr.isEmpty()) continue
                val parts = itemStr.split("##")
                if (parts.size >= 5) {
                    val id = parts[0]
                    val name = try { URLDecoder.decode(parts[1], "UTF-8") } catch (e: Exception) { parts[1] }
                    val uri = try { URLDecoder.decode(parts[2], "UTF-8") } catch (e: Exception) { parts[2] }
                    val folderSource = try { URLDecoder.decode(parts[3], "UTF-8") } catch (e: Exception) { parts[3] }
                    val timestamp = parts[4].toLongOrNull() ?: 0L
                    list.add(ImageAttachment(id, name, uri, folderSource, timestamp))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
