package com.example.submanager

import android.content.ContextWrapper
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.data.entity.UserEntity
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.data.session.SessionManager
import com.example.submanager.ui.subscription.SubscriptionFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class DummyContext : ContextWrapper(null)

@OptIn(ExperimentalCoroutinesApi::class)
class SubscriptionFormViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRepository: FakeSubscriptionRepository
    private lateinit var fakeUserDao: FakeUserDao
    private lateinit var fakeSessionManager: SessionManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeSubscriptionRepository()
        fakeUserDao = FakeUserDao()
        fakeSessionManager = SessionManager(DummyContext())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testValidationBlankNameFails() = runTest {
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.onNameChanged("   ")
        viewModel.onPriceChanged("10.00")
        viewModel.onDurationChanged("1")
        viewModel.onStartDateChanged("2025-01-01")

        val isValid = viewModel.validateInputs()

        assertFalse(isValid)
        assertEquals(
            "Please fill in all required fields with valid values.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun testValidationInvalidPriceFails() = runTest {
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.onNameChanged("Netflix")
        viewModel.onPriceChanged("0") // Zero or negative is invalid
        viewModel.onDurationChanged("1")
        viewModel.onStartDateChanged("2025-01-01")

        assertFalse(viewModel.validateInputs())
        assertEquals(
            "Please fill in all required fields with valid values.",
            viewModel.uiState.value.errorMessage
        )

        viewModel.onPriceChanged("-5.0")
        assertFalse(viewModel.validateInputs())

        viewModel.onPriceChanged("abc")
        assertFalse(viewModel.validateInputs())
    }

    @Test
    fun testValidationInvalidDurationFails() = runTest {
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.onNameChanged("Netflix")
        viewModel.onPriceChanged("15.99")
        viewModel.onDurationChanged("0") // Less than 1 is invalid
        viewModel.onStartDateChanged("2025-01-01")

        assertFalse(viewModel.validateInputs())
        assertEquals(
            "Please fill in all required fields with valid values.",
            viewModel.uiState.value.errorMessage
        )

        viewModel.onDurationChanged("xyz")
        assertFalse(viewModel.validateInputs())
    }

    @Test
    fun testValidationInvalidStartDateFails() = runTest {
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.onNameChanged("Netflix")
        viewModel.onPriceChanged("15.99")
        viewModel.onDurationChanged("1")
        viewModel.onStartDateChanged("invalid-date")

        assertFalse(viewModel.validateInputs())
        assertEquals(
            "Please fill in all required fields with valid values.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun testValidationValidInputsPasses() = runTest {
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 1L
        )

        viewModel.onNameChanged("Spotify")
        viewModel.onPriceChanged("9.99")
        viewModel.onDurationChanged("1")
        viewModel.onStartDateChanged("2025-02-15")

        val isValid = viewModel.validateInputs()

        assertTrue(isValid)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun testSubmitAddModeInsertsAndNavigatesBack() = runTest {
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            userIdParam = 10L
        )

        viewModel.onNameChanged("Gym Membership")
        viewModel.onPriceChanged("49.99")
        viewModel.onCategoryChanged("Fitness")
        viewModel.onDurationChanged("6")
        viewModel.onUnitChanged("Months")
        viewModel.onStartDateChanged("2025-03-01")
        viewModel.onStatusChanged("Active")
        viewModel.onExcludeFromStatsChanged(true)
        viewModel.onEnableNotificationsChanged(false)

        viewModel.submitForm()

        assertEquals(1, fakeRepository.subscriptions.size)
        val inserted = fakeRepository.subscriptions.first()
        assertEquals("Gym Membership", inserted.name)
        assertEquals(49.99, inserted.price, 0.001)
        assertEquals("Fitness", inserted.category)
        assertEquals(6, inserted.duration_value)
        assertEquals("months", inserted.duration_unit)
        assertEquals("2025-03-01", inserted.start_date)
        assertEquals("active", inserted.status)
        assertTrue(inserted.exclude_from_stats)
        assertFalse(inserted.email_notifications)
        assertTrue(viewModel.uiState.value.shouldNavigateBack)
    }

    @Test
    fun testSubmitEditModeUpdatesAndShowsSnackbar() = runTest {
        val initialSub = SubscriptionEntity(
            id = 5L,
            user_id = 10L,
            name = "Old Name",
            price = 10.0,
            category = "Other",
            start_date = "2025-01-01",
            duration_value = 1,
            duration_unit = "months",
            status = "active"
        )
        fakeRepository.subscriptions.add(initialSub)

        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            subscriptionIdParam = 5L,
            userIdParam = 10L
        )

        // Verify loaded state
        assertEquals("Old Name", viewModel.uiState.value.name)
        assertTrue(viewModel.uiState.value.isEditMode)

        // Make edit
        viewModel.onNameChanged("Updated Name")
        viewModel.onPriceChanged("12.50")
        viewModel.submitForm()

        assertEquals("Subscription updated successfully!", viewModel.uiState.value.snackbarMessage)
        val updated = fakeRepository.updatedSubscription
        assertNotNull(updated)
        assertEquals("Updated Name", updated?.name)
        assertEquals(12.50, updated!!.price, 0.001)
    }

    @Test
    fun testEditModeWithInvalidUserNavigatesBack() = runTest {
        val subForUser20 = SubscriptionEntity(
            id = 5L,
            user_id = 20L,
            name = "Private Sub",
            price = 10.0,
            category = "Other",
            start_date = "2025-01-01",
            duration_value = 1,
            duration_unit = "months"
        )
        fakeRepository.subscriptions.add(subForUser20)

        // User 10 trying to edit User 20's subscription
        val viewModel = SubscriptionFormViewModel(
            repository = fakeRepository,
            userDao = fakeUserDao,
            sessionManager = fakeSessionManager,
            subscriptionIdParam = 5L,
            userIdParam = 10L
        )

        assertTrue(viewModel.uiState.value.shouldNavigateBack)
    }
}

class FakeSubscriptionRepository : SubscriptionRepository {
    val subscriptions = mutableListOf<SubscriptionEntity>()
    var nextId = 1L
    var updatedSubscription: SubscriptionEntity? = null

    override fun getSubscriptionsForUser(userId: Long): Flow<List<SubscriptionEntity>> = flow {
        emit(subscriptions.filter { it.user_id == userId })
    }

    override fun getActiveSubscriptionsForUser(userId: Long): Flow<List<SubscriptionEntity>> = flow {
        emit(subscriptions.filter { it.user_id == userId && it.status == "active" })
    }

    override fun getSubscriptionById(id: Long, userId: Long): Flow<SubscriptionEntity?> = flow {
        emit(subscriptions.find { it.id == id && it.user_id == userId })
    }

    override suspend fun insertSubscription(subscription: SubscriptionEntity): Long {
        val newSub = subscription.copy(id = nextId++)
        subscriptions.add(newSub)
        return newSub.id
    }

    override suspend fun updateSubscription(subscription: SubscriptionEntity) {
        updatedSubscription = subscription
        val index = subscriptions.indexOfFirst { it.id == subscription.id }
        if (index != -1) {
            subscriptions[index] = subscription
        }
    }

    override suspend fun deleteSubscription(subscriptionId: Long, userId: Long) {
        subscriptions.removeAll { it.id == subscriptionId && it.user_id == userId }
    }
}

class FakeUserDao : UserDao {
    val users = mutableListOf<UserEntity>()

    override suspend fun insert(user: UserEntity): Long {
        users.add(user)
        return user.id
    }

    override suspend fun findByEmail(email: String): UserEntity? {
        return users.find { it.email.equals(email, ignoreCase = true) }
    }

    override suspend fun findById(id: Long): UserEntity? {
        return users.find { it.id == id }
    }

    override fun getUserByIdFlow(id: Long): Flow<UserEntity?> = flow {
        emit(findById(id))
    }
}
