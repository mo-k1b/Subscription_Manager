package com.example.submanager

import com.example.submanager.data.db.DurationUnit
import com.example.submanager.domain.EndDateCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EndDateCalculatorTest {

    @Test
    fun testCalculateEndDateDays() {
        val startDate = "2025-01-01"
        val endDate = EndDateCalculator.calculateEndDate(startDate, 10, DurationUnit.DAYS)
        assertEquals(LocalDate.of(2025, 1, 11), endDate)
    }

    @Test
    fun testCalculateEndDateMonths() {
        val startDate = "2025-01-15"
        val endDate = EndDateCalculator.calculateEndDate(startDate, 3, DurationUnit.MONTHS)
        assertEquals(LocalDate.of(2025, 4, 15), endDate)
    }

    @Test
    fun testCalculateEndDateYears() {
        val startDate = "2025-01-15"
        val endDate = EndDateCalculator.calculateEndDate(startDate, 1, DurationUnit.YEARS)
        assertEquals(LocalDate.of(2026, 1, 15), endDate)
    }

    @Test
    fun testCalculateEndDateStringUnit() {
        val startDate = "2025-05-10"
        val endDate = EndDateCalculator.calculateEndDate(startDate, 15, "days")
        assertEquals(LocalDate.of(2025, 5, 25), endDate)
    }

    @Test
    fun testDaysRemaining() {
        val currentDate = LocalDate.of(2025, 1, 1)
        val endDate = LocalDate.of(2025, 1, 5)
        val remaining = EndDateCalculator.daysRemaining(endDate, currentDate)
        assertEquals(4L, remaining)
    }

    @Test
    fun testDaysRemainingSameDay() {
        val currentDate = LocalDate.of(2025, 1, 1)
        val endDate = LocalDate.of(2025, 1, 1)
        val remaining = EndDateCalculator.daysRemaining(endDate, currentDate)
        assertEquals(0L, remaining)
    }

    @Test
    fun testDaysRemainingPast() {
        val currentDate = LocalDate.of(2025, 1, 10)
        val endDate = LocalDate.of(2025, 1, 5)
        val remaining = EndDateCalculator.daysRemaining(endDate, currentDate)
        assertEquals(-5L, remaining)
    }

    @Test
    fun testIsExpired() {
        val currentDate = LocalDate.of(2025, 1, 10)
        val pastEndDate = LocalDate.of(2025, 1, 5)
        val futureEndDate = LocalDate.of(2025, 1, 15)

        assertTrue(EndDateCalculator.isExpired(pastEndDate, currentDate))
        assertFalse(EndDateCalculator.isExpired(futureEndDate, currentDate))
        assertFalse(EndDateCalculator.isExpired(currentDate, currentDate))
    }
}
