package com.example.submanager.domain

import com.example.submanager.data.db.DurationUnit
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object EndDateCalculator {
    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun calculateEndDate(startDate: String, durationValue: Int, durationUnit: DurationUnit): LocalDate {
        val start = LocalDate.parse(startDate, DATE_FORMATTER)
        return when (durationUnit) {
            DurationUnit.DAYS -> start.plusDays(durationValue.toLong())
            DurationUnit.MONTHS -> start.plusMonths(durationValue.toLong())
            DurationUnit.YEARS -> start.plusYears(durationValue.toLong())
        }
    }

    fun calculateEndDate(startDate: String, durationValue: Int, durationUnitStr: String): LocalDate {
        val unit = DurationUnit.fromValue(durationUnitStr)
        return calculateEndDate(startDate, durationValue, unit)
    }

    fun daysRemaining(endDate: LocalDate, currentDate: LocalDate = LocalDate.now()): Long {
        return ChronoUnit.DAYS.between(currentDate, endDate)
    }

    fun isExpired(endDate: LocalDate, currentDate: LocalDate = LocalDate.now()): Boolean {
        return endDate.isBefore(currentDate)
    }
}
