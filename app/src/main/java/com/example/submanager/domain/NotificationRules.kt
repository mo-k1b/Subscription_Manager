package com.example.submanager.domain

import java.time.LocalDate

enum class BannerType {
    CRITICAL,
    URGENT,
    WARNING,
    NONE
}

object NotificationRules {
    fun getBannerType(daysRemaining: Long): BannerType {
        return when (daysRemaining) {
            0L -> BannerType.CRITICAL
            1L -> BannerType.URGENT
            2L, 3L -> BannerType.WARNING
            else -> BannerType.NONE
        }
    }

    fun getBannerType(endDate: LocalDate, currentDate: LocalDate = LocalDate.now()): BannerType {
        val days = EndDateCalculator.daysRemaining(endDate, currentDate)
        return getBannerType(days)
    }
}
