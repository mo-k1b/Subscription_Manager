package com.example.submanager

import android.content.ContextWrapper
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.data.session.SessionManager
import com.example.submanager.ui.stats.StatsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class StatsDummyContext : ContextWrapper(null)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRepository: FakeSubscriptionRepository
    private lateinit var fakeSessionManager: SessionManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeSubscriptionRepository()
        fakeSessionManager = SessionManager(StatsDummyContext())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testStatsRecalculationAndExcludeFromStatsRule() = runTest {
        val sub1 = SubscriptionEntity(
            id = 1L, user_id = 1L, name = "Expensive Active", price = 100.0, category = "Entertainment",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months",
            status = "active", exclude_from_stats = false
        )
        val sub2 = SubscriptionEntity(
            id = 2L, user_id = 1L, name = "Excluded Active", price = 50.0, category = "Entertainment",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months",
            status = "active", exclude_from_stats = true
        )
        val sub3 = SubscriptionEntity(
            id = 3L, user_id = 1L, name = "Canceled Sub", price = 30.0, category = "Software",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months",
            status = "canceled", exclude_from_stats = false
        )
        val sub4 = SubscriptionEntity(
            id = 4L, user_id = 1L, name = "Ended Sub", price = 20.0, category = "Gaming",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months",
            status = "ended", exclude_from_stats = false
        )

        fakeRepository.subscriptions.addAll(listOf(sub1, sub2, sub3, sub4))

        val viewModel = StatsViewModel(
            subscriptionRepository = fakeRepository,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        val state = viewModel.uiState.value
        assertTrue(state.hasSubscriptions)

        // Total Spent excludes sub2 ($50) -> $100 + $30 + $20 = $150.00
        assertTrue(state.totalSpentFormatted.contains("150"))
        assertTrue(state.activeTotalFormatted.contains("100"))
        assertTrue(state.canceledTotalFormatted.contains("30"))
        assertTrue(state.endedTotalFormatted.contains("20"))

        // Section 1: Top 10 Subscriptions (excluding exclude_from_stats = 1) -> should NOT contain "Excluded Active"
        assertEquals(3, state.top10Subscriptions.size)
        assertEquals("Expensive Active", state.top10Subscriptions[0].name)

        // Section 2: Category Spending (excluding exclude_from_stats = 1)
        val entCat = state.categorySpendingList.find { it.category == "Entertainment" }
        assertEquals(100.0, entCat?.totalAmount ?: 0.0, 0.001)

        // Section 3: Subscriptions by Status (NOTE: PHP original does NOT apply exclude_from_stats = 1 rule here!)
        val activeStat = state.statusBreakdownList.find { it.status == "Active" }
        assertEquals(2, activeStat?.count) // Includes both Expensive Active and Excluded Active!
        assertEquals(150.0, activeStat?.totalAmount ?: 0.0, 0.001)
    }

    @Test
    fun testFiltersApplication() = runTest {
        val sub1 = SubscriptionEntity(
            id = 1L, user_id = 1L, name = "Netflix", price = 15.0, category = "Entertainment",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months", status = "active"
        )
        val sub2 = SubscriptionEntity(
            id = 2L, user_id = 1L, name = "Photoshop", price = 20.0, category = "Software",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months", status = "active"
        )
        fakeRepository.subscriptions.addAll(listOf(sub1, sub2))

        val viewModel = StatsViewModel(
            subscriptionRepository = fakeRepository,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.onPendingCategoryFilterChanged("Software")
        viewModel.applyFilters()

        val state = viewModel.uiState.value
        assertEquals("Software", state.appliedCategoryFilter)
        assertEquals(1, state.top10Subscriptions.size)
        assertEquals("Photoshop", state.top10Subscriptions[0].name)

        viewModel.clearFilters()
        val clearedState = viewModel.uiState.value
        assertEquals("All", clearedState.appliedCategoryFilter)
        assertEquals(2, clearedState.top10Subscriptions.size)
    }
}
