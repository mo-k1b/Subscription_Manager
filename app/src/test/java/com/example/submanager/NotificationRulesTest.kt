package com.example.submanager

import com.example.submanager.domain.BannerType
import com.example.submanager.domain.NotificationRules
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class NotificationRulesTest {

    @Test
    fun testBannerTypeCriticalFor0Days() {
        val bannerType = NotificationRules.getBannerType(0L)
        assertEquals(BannerType.CRITICAL, bannerType)
    }

    @Test
    fun testBannerTypeUrgentFor1Day() {
        val bannerType = NotificationRules.getBannerType(1L)
        assertEquals(BannerType.URGENT, bannerType)
    }

    @Test
    fun testBannerTypeWarningFor2Days() {
        val bannerType = NotificationRules.getBannerType(2L)
        assertEquals(BannerType.WARNING, bannerType)
    }

    @Test
    fun testBannerTypeWarningFor3Days() {
        val bannerType = NotificationRules.getBannerType(3L)
        assertEquals(BannerType.WARNING, bannerType)
    }

    @Test
    fun testBannerTypeNoneForMoreThan3Days() {
        val bannerType = NotificationRules.getBannerType(4L)
        assertEquals(BannerType.NONE, bannerType)
    }

    @Test
    fun testBannerTypeNoneForNegativeDays() {
        val bannerType = NotificationRules.getBannerType(-1L)
        assertEquals(BannerType.NONE, bannerType)
    }

    @Test
    fun testBannerTypeWithDates() {
        val currentDate = LocalDate.of(2025, 6, 1)
        val endDateCritical = LocalDate.of(2025, 6, 1)
        val endDateUrgent = LocalDate.of(2025, 6, 2)
        val endDateWarning = LocalDate.of(2025, 6, 3)
        val endDateNone = LocalDate.of(2025, 6, 10)

        assertEquals(BannerType.CRITICAL, NotificationRules.getBannerType(endDateCritical, currentDate))
        assertEquals(BannerType.URGENT, NotificationRules.getBannerType(endDateUrgent, currentDate))
        assertEquals(BannerType.WARNING, NotificationRules.getBannerType(endDateWarning, currentDate))
        assertEquals(BannerType.NONE, NotificationRules.getBannerType(endDateNone, currentDate))
    }
}
