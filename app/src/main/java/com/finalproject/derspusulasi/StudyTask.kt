package com.finalproject.derspusulasi

import org.json.JSONObject
import java.util.Calendar
import kotlin.math.min
import kotlin.math.roundToInt

data class StudyTask(
    val id: Long,
    val title: String,
    val course: String,
    val owner: String,
    val deadlineMillis: Long,
    val priority: Int,
    var progress: Int,
    var done: Boolean
) {
    /** Whole days until the deadline; negative when it has passed. */
    fun daysLeft(nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = startOfDay(deadlineMillis) - startOfDay(nowMillis)
        // Rounded, because a day is 23 or 25 hours long when the clocks change.
        return (diff / DAY_MILLIS.toDouble()).roundToInt()
    }

    /** 0-100: a close deadline, a high priority and little progress all raise it. */
    fun riskScore(nowMillis: Long = System.currentTimeMillis()): Int {
        if (done) return 0
        val left = daysLeft(nowMillis)
        val datePressure = when {
            left <= 0 -> 45
            left == 1 -> 36
            left <= 3 -> 28
            left <= 7 -> 18
            else -> 8
        }
        val priorityPressure = priority * 9
        val progressPressure = (100 - progress) / 3
        return min(100, datePressure + priorityPressure + progressPressure)
    }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("course", course)
        .put("owner", owner)
        .put("deadlineMillis", deadlineMillis)
        .put("priority", priority)
        .put("progress", progress)
        .put("done", done)

    companion object {
        private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

        private fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        fun fromJson(json: JSONObject): StudyTask = StudyTask(
            id = json.optLong("id"),
            title = json.optString("title"),
            course = json.optString("course"),
            owner = json.optString("owner"),
            deadlineMillis = json.optLong("deadlineMillis"),
            priority = json.optInt("priority", 3),
            progress = json.optInt("progress", 0),
            done = json.optBoolean("done", false)
        )
    }
}
