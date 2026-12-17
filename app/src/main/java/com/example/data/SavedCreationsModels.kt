package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppThemeStyle(
    val id: String,
    val title: String,
    val emoji: String,
    val isDark: Boolean
) {
    SKY("sky", "Qielli", "🌤️", false),
    FOREST("forest", "Pylli", "🌿", false),
    SUNSET("sunset", "Dielli", "🌅", false),
    NIGHT("night", "Nata", "🌙", true);

    companion object {
        fun fromId(id: String?): AppThemeStyle =
            entries.firstOrNull { it.id == id } ?: SKY
    }
}

data class SavedPoint(
    val x: Float,
    val y: Float
)

data class SavedStroke(
    val points: List<SavedPoint>,
    val colorArgb: Long,
    val widthNorm: Float
)

data class SavedArtwork(
    val id: String,
    val templateId: String,
    val title: String,
    val strokes: List<SavedStroke>,
    val createdAtMillis: Long
)

data class SavedActor(
    val name: String,
    val emoji: String,
    val xNorm: Float,
    val yNorm: Float,
    val line: String
)

data class SavedTheaterScene(
    val id: String,
    val backdropId: String,
    val title: String,
    val actors: List<SavedActor>,
    val createdAtMillis: Long
)

object CreationsJsonCodec {
    private const val MAX_ITEMS = 20

    fun encodeArtworks(list: List<SavedArtwork>): String {
        val trimmed = list.sortedByDescending { it.createdAtMillis }.take(MAX_ITEMS)
        val arr = JSONArray()
        trimmed.forEach { art ->
            val obj = JSONObject()
            obj.put("id", art.id)
            obj.put("templateId", art.templateId)
            obj.put("title", art.title)
            obj.put("createdAtMillis", art.createdAtMillis)
            val strokesArr = JSONArray()
            art.strokes.forEach { st ->
                val stObj = JSONObject()
                stObj.put("colorArgb", st.colorArgb)
                stObj.put("widthNorm", st.widthNorm.toDouble())
                val ptsArr = JSONArray()
                st.points.forEach { pt ->
                    val ptObj = JSONObject()
                    ptObj.put("x", pt.x.toDouble())
                    ptObj.put("y", pt.y.toDouble())
                    ptsArr.put(ptObj)
                }
                stObj.put("points", ptsArr)
                strokesArr.put(stObj)
            }
            obj.put("strokes", strokesArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeArtworks(json: String): List<SavedArtwork> {
        if (json.isBlank() || json == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val strokesArr = obj.optJSONArray("strokes") ?: JSONArray()
                    val strokes = buildList {
                        for (s in 0 until strokesArr.length()) {
                            val stObj = strokesArr.getJSONObject(s)
                            val ptsArr = stObj.optJSONArray("points") ?: JSONArray()
                            val points = buildList {
                                for (p in 0 until ptsArr.length()) {
                                    val ptObj = ptsArr.getJSONObject(p)
                                    add(
                                        SavedPoint(
                                            x = ptObj.optDouble("x", 0.5).toFloat(),
                                            y = ptObj.optDouble("y", 0.5).toFloat()
                                        )
                                    )
                                }
                            }
                            if (points.isNotEmpty()) {
                                add(
                                    SavedStroke(
                                        points = points,
                                        colorArgb = stObj.optLong("colorArgb", 0xFF0F172A),
                                        widthNorm = stObj.optDouble("widthNorm", 0.015).toFloat()
                                    )
                                )
                            }
                        }
                    }
                    add(
                        SavedArtwork(
                            id = obj.optString("id", "art_$i"),
                            templateId = obj.optString("templateId", "free"),
                            title = obj.optString("title", "Pikturë"),
                            strokes = strokes,
                            createdAtMillis = obj.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeTheaterScenes(list: List<SavedTheaterScene>): String {
        val trimmed = list.sortedByDescending { it.createdAtMillis }.take(MAX_ITEMS)
        val arr = JSONArray()
        trimmed.forEach { scene ->
            val obj = JSONObject()
            obj.put("id", scene.id)
            obj.put("backdropId", scene.backdropId)
            obj.put("title", scene.title)
            obj.put("createdAtMillis", scene.createdAtMillis)
            val actorsArr = JSONArray()
            scene.actors.forEach { act ->
                val aObj = JSONObject()
                aObj.put("name", act.name)
                aObj.put("emoji", act.emoji)
                aObj.put("xNorm", act.xNorm.toDouble())
                aObj.put("yNorm", act.yNorm.toDouble())
                aObj.put("line", act.line)
                actorsArr.put(aObj)
            }
            obj.put("actors", actorsArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeTheaterScenes(json: String): List<SavedTheaterScene> {
        if (json.isBlank() || json == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val actorsArr = obj.optJSONArray("actors") ?: JSONArray()
                    val actors = buildList {
                        for (a in 0 until actorsArr.length()) {
                            val aObj = actorsArr.getJSONObject(a)
                            add(
                                SavedActor(
                                    name = aObj.optString("name", "Personazhi"),
                                    emoji = aObj.optString("emoji", "🎭"),
                                    xNorm = aObj.optDouble("xNorm", 0.5).toFloat(),
                                    yNorm = aObj.optDouble("yNorm", 0.6).toFloat(),
                                    line = aObj.optString("line", "Përshëndetje!")
                                )
                            )
                        }
                    }
                    add(
                        SavedTheaterScene(
                            id = obj.optString("id", "scene_$i"),
                            backdropId = obj.optString("backdropId", "castle"),
                            title = obj.optString("title", "Përralla Ime"),
                            actors = actors,
                            createdAtMillis = obj.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

data class DayStreakDot(
    val dateStr: String,
    val shortLabel: String,
    val isCompleted: Boolean,
    val isToday: Boolean
)

data class WeeklyChallengeSpec(
    val weekKey: String,
    val title: String,
    val subtitle: String,
    val targetCount: Int,
    val rewardStars: Long
)

object StreakAndWeeklyHelper {
    private val dayLabels = listOf("H", "M", "M", "E", "P", "Sh", "D")

    fun formatDate(date: Date = Date()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)

    fun currentWeekKey(date: Date = Date()): String {
        val cal = Calendar.getInstance(Locale.US).apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            time = date
        }
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val year = cal.get(Calendar.YEAR)
        val weekStr = week.toString().padStart(2, '0')
        return "$year-W$weekStr"
    }

    fun currentStreakCount(activeDates: Set<String>, today: Date = Date()): Int {
        if (activeDates.isEmpty()) return 0
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance(Locale.US).apply { time = today }
        val todayStr = fmt.format(cal.time)

        if (todayStr !in activeDates) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

        var streak = 0
        while (true) {
            val dStr = fmt.format(cal.time)
            if (dStr in activeDates) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    fun weekDaysStatus(activeDates: Set<String>, today: Date = Date()): List<DayStreakDot> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayStr = fmt.format(today)
        val cal = Calendar.getInstance(Locale.US).apply {
            firstDayOfWeek = Calendar.MONDAY
            time = today
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }

        return List(7) { idx ->
            val dStr = fmt.format(cal.time)
            val dot = DayStreakDot(
                dateStr = dStr,
                shortLabel = dayLabels[idx],
                isCompleted = dStr in activeDates,
                isToday = dStr == todayStr
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            dot
        }
    }

    fun weeklyActivityCount(entries: Set<String>, weekKey: String): Int =
        entries.count { it.startsWith("$weekKey:") }

    fun weeklyChallengeForWeek(weekKey: String): WeeklyChallengeSpec {
        val weekNum = weekKey.substringAfter("-W", "1").toIntOrNull() ?: 1
        val specs = listOf(
            Triple("🏆 Sfida e Javës: Explorer 3x", "Përfundo 3 kuize, lojëra ose botë këtë javë!", 3),
            Triple("🚀 Maratona e Yjeve", "Plotëso 3 aktivitete mësimore gjatë javës!", 3),
            Triple("🧠 Kampion i Klasës së 4-t", "Bëj 3 sfida në lëndë ose arena këtë javë!", 3)
        )
        val picked = specs[weekNum % specs.size]
        return WeeklyChallengeSpec(
            weekKey = weekKey,
            title = picked.first,
            subtitle = picked.second,
            targetCount = picked.third,
            rewardStars = 15L
        )
    }
}
