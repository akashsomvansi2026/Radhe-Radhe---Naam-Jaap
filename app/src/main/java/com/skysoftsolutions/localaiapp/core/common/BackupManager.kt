package com.skysoftsolutions.localaiapp.core.common

import com.skysoftsolutions.localaiapp.core.database.dao.ChantDao
import com.skysoftsolutions.localaiapp.core.database.dao.FavoriteDao
import com.skysoftsolutions.localaiapp.core.database.dao.ReminderDao
import com.skysoftsolutions.localaiapp.core.database.dao.SankalpDao
import com.skysoftsolutions.localaiapp.core.database.entity.ChantSessionEntity
import com.skysoftsolutions.localaiapp.core.database.entity.DailyChantSummaryEntity
import com.skysoftsolutions.localaiapp.core.database.entity.FavoriteEntity
import com.skysoftsolutions.localaiapp.core.database.entity.ReminderEntity
import com.skysoftsolutions.localaiapp.core.database.entity.SankalpEntity
import com.skysoftsolutions.localaiapp.core.datastore.UserPreferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    private val chantDao: ChantDao,
    private val sankalpDao: SankalpDao,
    private val reminderDao: ReminderDao,
    private val favoriteDao: FavoriteDao,
    private val preferencesDataStore: UserPreferencesDataStore
) {
    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val summaries = chantDao.getAllDailySummariesOnce()
        val sessions = chantDao.getAllSessionsOnce()
        val sankalps = sankalpDao.getAllSankalpsOnce()
        val reminders = reminderDao.getAllRemindersOnce()
        val favorites = favoriteDao.getAllFavoritesOnce()
        val prefs = preferencesDataStore.preferencesFlow.first()

        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("app", "RadheRadheNaamJaap")
            put("exportedAtMillis", System.currentTimeMillis())
            put("dailyGoal", prefs.dailyGoal)

            put("dailySummaries", JSONArray().apply {
                summaries.forEach { s ->
                    put(JSONObject().apply {
                        put("dateKey", s.dateKey)
                        put("totalChants", s.totalChants)
                        put("completedMalas", s.completedMalas)
                        put("dailyGoal", s.dailyGoal)
                        put("goalCompleted", s.goalCompleted)
                        put("updatedAtMillis", s.updatedAtMillis)
                    })
                }
            })

            put("sessions", JSONArray().apply {
                sessions.forEach { s ->
                    put(JSONObject().apply {
                        put("dateKey", s.dateKey)
                        put("startedAtMillis", s.startedAtMillis)
                        put("endedAtMillis", s.endedAtMillis)
                        put("chantCount", s.chantCount)
                        put("malasCompleted", s.malasCompleted)
                        put("sessionTarget", s.sessionTarget)
                        put("notes", s.notes)
                    })
                }
            })

            put("sankalps", JSONArray().apply {
                sankalps.forEach { s ->
                    put(JSONObject().apply {
                        put("dailyTarget", s.dailyTarget)
                        put("effectiveFromDateKey", s.effectiveFromDateKey)
                        put("createdAtMillis", s.createdAtMillis)
                        put("isActive", s.isActive)
                    })
                }
            })

            put("reminders", JSONArray().apply {
                reminders.forEach { r ->
                    put(JSONObject().apply {
                        put("label", r.label)
                        put("hour", r.hour)
                        put("minute", r.minute)
                        put("isEnabled", r.isEnabled)
                        put("soundEnabled", r.soundEnabled)
                        put("type", r.type)
                        put("createdAtMillis", r.createdAtMillis)
                    })
                }
            })

            put("favorites", JSONArray().apply {
                favorites.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("title", f.title)
                        put("category", f.category)
                        put("createdAtMillis", f.createdAtMillis)
                    })
                }
            })
        }
        root.toString(2)
    }

    suspend fun importFromJson(jsonString: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonString)
            if (root.optString("app") != "RadheRadheNaamJaap") {
                throw IllegalArgumentException("Invalid backup file format")
            }

            val summariesArr = root.optJSONArray("dailySummaries") ?: JSONArray()
            val summaries = buildList {
                for (i in 0 until summariesArr.length()) {
                    val o = summariesArr.getJSONObject(i)
                    add(
                        DailyChantSummaryEntity(
                            dateKey = o.getString("dateKey"),
                            totalChants = o.getLong("totalChants").coerceAtLeast(0L),
                            completedMalas = o.getInt("completedMalas").coerceAtLeast(0),
                            dailyGoal = o.getLong("dailyGoal").coerceAtLeast(1L),
                            goalCompleted = o.getBoolean("goalCompleted"),
                            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val sessionsArr = root.optJSONArray("sessions") ?: JSONArray()
            val sessions = buildList {
                for (i in 0 until sessionsArr.length()) {
                    val o = sessionsArr.getJSONObject(i)
                    add(
                        ChantSessionEntity(
                            dateKey = o.getString("dateKey"),
                            startedAtMillis = o.getLong("startedAtMillis"),
                            endedAtMillis = o.getLong("endedAtMillis"),
                            chantCount = o.getLong("chantCount").coerceAtLeast(0L),
                            malasCompleted = o.getInt("malasCompleted").coerceAtLeast(0),
                            sessionTarget = o.optInt("sessionTarget", 108),
                            notes = o.optString("notes", "")
                        )
                    )
                }
            }

            chantDao.replaceBackupDataTransaction(summaries = summaries, sessions = sessions)

            val sankalpsArr = root.optJSONArray("sankalps") ?: JSONArray()
            sankalpDao.clearAll()
            for (i in 0 until sankalpsArr.length()) {
                val o = sankalpsArr.getJSONObject(i)
                sankalpDao.insertSankalp(
                    SankalpEntity(
                        dailyTarget = o.getLong("dailyTarget").coerceAtLeast(1L),
                        effectiveFromDateKey = o.getString("effectiveFromDateKey"),
                        createdAtMillis = o.getLong("createdAtMillis"),
                        isActive = o.optBoolean("isActive", false)
                    )
                )
            }

            val remindersArr = root.optJSONArray("reminders") ?: JSONArray()
            reminderDao.clearAll()
            for (i in 0 until remindersArr.length()) {
                val o = remindersArr.getJSONObject(i)
                reminderDao.insertReminder(
                    ReminderEntity(
                        label = o.getString("label"),
                        hour = o.getInt("hour").coerceIn(0, 23),
                        minute = o.getInt("minute").coerceIn(0, 59),
                        isEnabled = o.optBoolean("isEnabled", true),
                        soundEnabled = o.optBoolean("soundEnabled", true),
                        type = o.optString("type", "CUSTOM"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }

            val favoritesArr = root.optJSONArray("favorites") ?: JSONArray()
            favoriteDao.clearAll()
            for (i in 0 until favoritesArr.length()) {
                val o = favoritesArr.getJSONObject(i)
                favoriteDao.insertFavorite(
                    FavoriteEntity(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        category = o.getString("category"),
                        createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                    )
                )
            }

            val goal = root.optLong("dailyGoal", 108L).coerceAtLeast(1L)
            preferencesDataStore.setDailyGoal(goal)

            summaries.size + sessions.size
        }
    }
}
