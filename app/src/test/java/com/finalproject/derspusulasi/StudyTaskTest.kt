package com.finalproject.derspusulasi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class StudyTaskTest {
    private val now = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 6, 15, 30, 0) }

    private fun task(days: Int, priority: Int = 3, progress: Int = 0, done: Boolean = false): StudyTask {
        val deadline = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, days) }
        return StudyTask(1, "Rapor", "Mobil Programlama", "Ece", deadline.timeInMillis, priority, progress, done)
    }

    private fun StudyTask.risk() = riskScore(now.timeInMillis)

    @Test
    fun daysLeftCountsCalendarDays() {
        assertEquals(0, task(0).daysLeft(now.timeInMillis))
        assertEquals(1, task(1).daysLeft(now.timeInMillis))
        assertEquals(-2, task(-2).daysLeft(now.timeInMillis))
    }

    @Test
    fun riskAddsDatePriorityAndProgress() {
        assertEquals(28 + 4 * 9 + 55 / 3, task(2, priority = 4, progress = 45).risk())
    }

    @Test
    fun riskRisesAsTheDeadlineComesCloser() {
        val risks = listOf(10, 7, 3, 1, 0).map { task(it).risk() }
        assertTrue(risks.zipWithNext().all { (far, near) -> near > far })
    }

    @Test
    fun riskNeverPassesOneHundred() {
        assertEquals(100, task(-5, priority = 5).risk())
    }

    @Test
    fun finishedTaskHasNoRisk() {
        assertEquals(0, task(-5, priority = 5, done = true).risk())
    }
}
