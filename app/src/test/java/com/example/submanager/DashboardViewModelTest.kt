package com.example.submanager

import android.content.ContextWrapper
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.data.entity.UserEntity
import com.example.submanager.data.session.SessionManager
import com.example.submanager.ui.components.AlertBannerType
import com.example.submanager.ui.dashboard.DashboardViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private class DashboardDummyContext : ContextWrapper(null)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRepository: FakeSubscriptionRepository
    private lateinit var fakeUserDao: FakeUserDao
    private lateinit var fakeSessionManager: SessionManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeSubscriptionRepository()
        fakeUserDao = FakeUserDao()
        fakeSessionManager = SessionManager(DashboardDummyContext())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testDashboardComputesTotalSpentAndActiveCount() = runTest {
        val user = UserEntity(id = 1L, name = "Alice", email = "alice@example.com", password = "hash", birthdate = "1995-05-05", gender = "female")
        fakeUserDao.users.add(user)

        val sub1 = SubscriptionEntity(
            id = 1L, user_id = 1L, name = "Netflix", price = 15.0, category = "Entertainment",
            start_date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), duration_value = 1, duration_unit = "months",
            status = "active", exclude_from_stats = false
        )
        val sub2 = SubscriptionEntity(
            id = 2L, user_id = 1L, name = "Spotify", price = 10.0, category = "Music",
            start_date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), duration_value = 1, duration_unit = "months",
            status = "active", exclude_from_stats = true // excluded
        )
        val sub3 = SubscriptionEntity(
            id = 3L, user_id = 1L, name = "Old Sub", price = 50.0, category = "Software",
            start_date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), duration_value = 1, duration_unit = "months",
            status = "ended", exclude_from_stats = false // ended
        )

        fakeRepository.subscriptions.addAll(listOf(sub1, sub2, sub3))

        val viewModel = DashboardViewModel(
            subscriptionRepository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        val state = viewModel.uiState.value
        assertEquals("Alice", state.currentUser?.name)
        assertEquals(2, state.activeCount)
        // Total spent should only include active sub1 ($15.0) because sub2 is excluded and sub3 is ended
        assertTrue(state.totalSpentFormatted.contains("15"))
    }

    @Test
    fun testDashboardComputesAlertBanners() = runTest {
        val user = UserEntity(id = 1L, name = "Bob", email = "bob@example.com", password = "hash", birthdate = "1990-01-01", gender = "male")
        fakeUserDao.users.add(user)

        val today = LocalDate.now()

        // Sub 1 expires today (0 days left) -> Critical
        val sub1 = SubscriptionEntity(
            id = 1L, user_id = 1L, name = "Gym", price = 20.0, category = "Fitness",
            start_date = today.minusMonths(1).format(DateTimeFormatter.ISO_LOCAL_DATE), duration_value = 1, duration_unit = "months",
            status = "active", email_notifications = true
        )
        // Sub 2 expires tomorrow (1 day left) -> Urgent
        val sub2 = SubscriptionEntity(
            id = 2L, user_id = 1L, name = "Cloud", price = 5.0, category = "Cloud Storage",
            start_date = today.plusDays(1).minusMonths(1).format(DateTimeFormatter.ISO_LOCAL_DATE), duration_value = 1, duration_unit = "months",
            status = "active", email_notifications = true
        )

        fakeRepository.subscriptions.addAll(listOf(sub1, sub2))

        val viewModel = DashboardViewModel(
            subscriptionRepository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        val state = viewModel.uiState.value
        assertEquals(2, state.alertBanners.size)
        assertEquals(AlertBannerType.CRITICAL, state.alertBanners[0].type)
        assertEquals(AlertBannerType.URGENT, state.alertBanners[1].type)
    }

    @Test
    fun testQuickTogglesAndUpdateRepository() = runTest {
        val sub = SubscriptionEntity(
            id = 1L, user_id = 1L, name = "Sub", price = 10.0, category = "Gaming",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months",
            status = "active", exclude_from_stats = false, email_notifications = true
        )
        fakeRepository.subscriptions.add(sub)

        val viewModel = DashboardViewModel(
            subscriptionRepository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.toggleExcludeFromStats(sub)
        val updated1 = fakeRepository.updatedSubscription
        assertNotNull(updated1)
        assertTrue(updated1!!.exclude_from_stats)

        viewModel.toggleEmailNotifications(sub)
        val updated2 = fakeRepository.updatedSubscription
        assertNotNull(updated2)
        assertTrue(!updated2!!.email_notifications)
    }

    @Test
    fun testDeleteSubscriptionConfirmationFlow() = runTest {
        val sub = SubscriptionEntity(
            id = 99L, user_id = 1L, name = "ToDelete", price = 10.0, category = "Gaming",
            start_date = "2025-01-01", duration_value = 1, duration_unit = "months"
        )
        fakeRepository.subscriptions.add(sub)

        val viewModel = DashboardViewModel(
            subscriptionRepository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.promptDeleteSubscription(99L)
        assertEquals(99L, viewModel.uiState.value.deleteConfirmationSubId)

        viewModel.confirmDeleteSubscription()
        assertNull(viewModel.uiState.value.deleteConfirmationSubId)
        assertTrue(fakeRepository.subscriptions.isEmpty())
    }
}
