package com.joel.resolutions.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ResolutionBackup {
    private const val FORMAT_VERSION = 4

    suspend fun export(context: Context, uri: Uri, dao: ResolutionDao, lifeReviewDao: LifeReviewDao? = null, todoDao: TodoDao? = null) = withContext(Dispatchers.IO) {
        val root = JSONObject()
            .put("format", "resolutions-backup")
            .put("version", FORMAT_VERSION)
            .put("exportedAt", System.currentTimeMillis())
        val resolutions = JSONArray()
        dao.getAllResolutions().forEach { item ->
            resolutions.put(
                JSONObject()
                    .put("id", item.id)
                    .put("title", item.title)
                    .put("note", item.note)
                    .put("category", item.category)
                    .put("targetDate", item.targetDate)
                    .put("deadlineType", item.deadlineType)
                    .put("birthdayMonth", item.birthdayMonth ?: JSONObject.NULL)
                    .put("birthdayDay", item.birthdayDay ?: JSONObject.NULL)
                    .put("reminderEnabled", item.reminderEnabled)
                    .put("reminderHour", item.reminderHour)
                    .put("reminderMinute", item.reminderMinute)
                    .put("createdAt", item.createdAt)
                    .put("archived", item.archived)
                    .put("completedAt", item.completedAt ?: JSONObject.NULL)
                    .put("pinned", item.pinned)
                    .put("priority", item.priority)
                    .put("repeatType", item.repeatType)
                    .put("repeatInterval", item.repeatInterval)
                    .put("repeatDays", item.repeatDays)
            )
        }
        val checkIns = JSONArray()
        dao.getAllCheckIns().forEach { item ->
            checkIns.put(
                JSONObject()
                    .put("resolutionId", item.resolutionId)
                    .put("day", item.day)
                    .put("completed", item.completed)
                    .put("note", item.note)
            )
        }
        root.put("resolutions", resolutions).put("checkIns", checkIns)
        if (lifeReviewDao != null) {
            val ratings = JSONArray()
            lifeReviewDao.getAllRatings().forEach { item ->
                ratings.put(
                    JSONObject()
                        .put("areaKey", item.areaKey)
                        .put("score", item.score)
                        .put("ratedAt", item.ratedAt)
                )
            }
            val notes = JSONArray()
            lifeReviewDao.getAllNotes().forEach { item ->
                notes.put(
                    JSONObject()
                        .put("kind", item.kind)
                        .put("text", item.text)
                        .put("done", item.done)
                        .put("createdAt", item.createdAt)
                )
            }
            root.put("lifeRatings", ratings).put("reviewNotes", notes)
        }
        if (todoDao != null) {
            val todos = JSONArray()
            todoDao.getAllTodos().forEach { item ->
                todos.put(
                    JSONObject()
                        .put("text", item.text)
                        .put("done", item.done)
                        .put("createdAt", item.createdAt)
                )
            }
            root.put("todos", todos)
        }
        val output = requireNotNull(context.contentResolver.openOutputStream(uri)) { "Could not open backup destination" }
        output.bufferedWriter(Charsets.UTF_8).use { it.write(root.toString(2)) }
    }

    suspend fun restore(context: Context, uri: Uri, dao: ResolutionDao, lifeReviewDao: LifeReviewDao? = null, todoDao: TodoDao? = null): Int = withContext(Dispatchers.IO) {
        val input = requireNotNull(context.contentResolver.openInputStream(uri)) { "Could not open backup file" }
        val json = input.bufferedReader(Charsets.UTF_8).use { reader ->
            val text = reader.readText()
            require(text.toByteArray(Charsets.UTF_8).size <= 5 * 1024 * 1024) { "Backup file is too large" }
            text
        }
        val root = JSONObject(json)
        require(root.optString("format") == "resolutions-backup") { "This is not a Resolutions backup file" }
        val version = root.optInt("version", 1)
        require(version in 1..FORMAT_VERSION) { "This backup version is not supported" }

        val resolutionArray = root.getJSONArray("resolutions")
        val resolutions = buildList {
            val seenIds = mutableSetOf<Long>()
            for (i in 0 until resolutionArray.length()) {
                val item = resolutionArray.getJSONObject(i)
                val id = item.getLong("id")
                require(id > 0 && seenIds.add(id)) { "Backup contains duplicate or invalid resolution IDs" }
                val title = item.getString("title").trim()
                require(title.isNotEmpty() && title.length <= 200) { "A resolution title is missing or too long" }
                add(
                    Resolution(
                        id = id,
                        title = title,
                        note = item.optString("note", "").take(2000),
                        category = item.optString("category", "Personal"),
                        targetDate = item.getLong("targetDate"),
                        deadlineType = item.optString("deadlineType", ResolutionDeadlineType.BEFORE_DEADLINE.storageKey),
                        birthdayMonth = if (item.isNull("birthdayMonth")) null else item.getInt("birthdayMonth"),
                        birthdayDay = if (item.isNull("birthdayDay")) null else item.getInt("birthdayDay"),
                        reminderEnabled = item.optBoolean("reminderEnabled", false),
                        reminderHour = item.optInt("reminderHour", 9).coerceIn(0, 23),
                        reminderMinute = item.optInt("reminderMinute", 0).coerceIn(0, 59),
                        createdAt = item.optLong("createdAt", System.currentTimeMillis()),
                        // Calendar IDs are local to a device and may identify unrelated events elsewhere.
                        deviceCalendarEventId = null,
                        deviceCalendarId = null,
                        archived = item.optBoolean("archived", false),
                        completedAt = if (item.has("completedAt") && !item.isNull("completedAt")) item.getLong("completedAt") else null,
                        pinned = item.optBoolean("pinned", false),
                        priority = item.optInt("priority", 2).coerceIn(1, 3),
                        repeatType = RepeatType.fromStorageKey(item.optString("repeatType", RepeatType.NONE.storageKey)).storageKey,
                        repeatInterval = item.optInt("repeatInterval", 1).coerceIn(1, 365),
                        repeatDays = item.optString("repeatDays", "").take(80)
                    )
                )
            }
        }
        val checkInArray = root.optJSONArray("checkIns") ?: JSONArray()
        val checkIns = buildList {
            val seenCheckIns = mutableSetOf<String>()
            for (i in 0 until checkInArray.length()) {
                val item = checkInArray.getJSONObject(i)
                val resolutionId = item.getLong("resolutionId")
                val day = item.getString("day")
                require(runCatching { java.time.LocalDate.parse(day) }.isSuccess) { "Backup contains an invalid check-in date" }
                require(seenCheckIns.add("$resolutionId|$day")) { "Backup contains duplicate check-ins" }
                add(
                    CheckIn(
                        resolutionId = resolutionId,
                        day = day,
                        completed = item.optBoolean("completed", true),
                        note = item.optString("note", "")
                    )
                )
            }
        }
        val validIds = resolutions.map { it.id }.toSet()
        require(checkIns.all { it.resolutionId in validIds }) { "Backup contains check-ins for missing resolutions" }
        dao.restoreBackup(resolutions, checkIns)
        if (lifeReviewDao != null) {
            val ratingArray = root.optJSONArray("lifeRatings") ?: JSONArray()
            val ratings = buildList {
                for (i in 0 until ratingArray.length()) {
                    val item = ratingArray.getJSONObject(i)
                    val areaKey = item.optString("areaKey", "")
                    if (areaKey !in LifeAreas.ALL) continue
                    val ratedAt = item.getString("ratedAt")
                    require(runCatching { java.time.LocalDate.parse(ratedAt) }.isSuccess) { "Backup contains an invalid rating date" }
                    add(
                        LifeAreaRating(
                            areaKey = areaKey,
                            score = item.optInt("score", 5).coerceIn(1, 10),
                            ratedAt = ratedAt
                        )
                    )
                }
            }
            val noteArray = root.optJSONArray("reviewNotes") ?: JSONArray()
            val notes = buildList {
                for (i in 0 until noteArray.length()) {
                    val item = noteArray.getJSONObject(i)
                    val kind = item.optString("kind", "")
                    if (kind !in listOf(ReviewNoteKind.STOP_DOING, ReviewNoteKind.OPEN_LOOP, ReviewNoteKind.RULE)) continue
                    add(
                        ReviewNote(
                            kind = kind,
                            text = item.optString("text", "").take(500),
                            done = item.optBoolean("done", false),
                            createdAt = item.optString("createdAt", "")
                        )
                    )
                }
            }
            lifeReviewDao.restoreLifeReview(ratings, notes)
        }
        if (todoDao != null) {
            val todoArray = root.optJSONArray("todos") ?: JSONArray()
            val todos = buildList {
                for (i in 0 until todoArray.length()) {
                    val item = todoArray.getJSONObject(i)
                    val text = item.optString("text", "").trim()
                    if (text.isEmpty()) continue
                    add(
                        TodoItem(
                            text = text.take(500),
                            done = item.optBoolean("done", false),
                            createdAt = item.optString("createdAt", "")
                        )
                    )
                }
            }
            todoDao.restoreTodos(todos)
        }
        resolutions.size
    }
}
