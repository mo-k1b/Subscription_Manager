package com.example.submanager.ui.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class SubscriptionFormUiState(
    val subscriptionId: Long? = null,
    val userId: Long = 0L,
    val name: String = "",
    val price: String = "",
    val category: String = "Entertainment",
    val account: String = "",
    val description: String = "",
    val duration: String = "1",
    val unit: String = "months",
    val startDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val status: String = "active",
    val excludeFromStats: Boolean = false,
    val enableNotifications: Boolean = true,
    val categories: List<String> = listOf("Entertainment", "Software", "Gaming", "Education", "Fitness", "Music", "Cloud Storage", "News", "Other"),
    val units: List<String> = listOf("Days", "Months", "Years"),
    val statuses: List<String> = listOf("Active", "Canceled", "Ended"),
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val isLoading: Boolean = false,
    val shouldNavigateBack: Boolean = false,
    val showDatePicker: Boolean = false,
    val isEditMode: Boolean = false
)

class SubscriptionFormViewModel(
    private val repository: SubscriptionRepository,
    private val userDao: UserDao,
    private val sessionManager: SessionManager,
    private val subscriptionIdParam: Long? = null,
    private val userIdParam: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubscriptionFormUiState())
    val uiState: StateFlow<SubscriptionFormUiState> = _uiState.asStateFlow()

    init {
        initializeData()
    }

    private fun initializeData() {
        viewModelScope.launch {
            val targetUserId = userIdParam ?: sessionManager.getUserId().first() ?: 0L
            _uiState.update { it.copy(userId = targetUserId) }

            if (subscriptionIdParam != null && subscriptionIdParam > 0) {
                // Edit Mode
                loadSubscription(subscriptionIdParam, targetUserId)
            } else {
                // Add Mode
                val user = if (targetUserId > 0) userDao.findById(targetUserId) else null
                val defaultAccount = user?.email ?: ""
                _uiState.update {
                    it.copy(
                        isEditMode = false,
                        account = if (it.account.isEmpty()) defaultAccount else it.account
                    )
                }
            }
        }
    }

    fun loadSubscription(id: Long, userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val subscription = repository.getSubscriptionById(id, userId).first()
            if (subscription == null || subscription.user_id != userId) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        shouldNavigateBack = true
                    )
                }
            } else {
                val formattedPrice = if (subscription.price % 1.0 == 0.0) {
                    subscription.price.toLong().toString()
                } else {
                    subscription.price.toString()
                }
                _uiState.update {
                    it.copy(
                        subscriptionId = subscription.id,
                        userId = userId,
                        isEditMode = true,
                        name = subscription.name,
                        price = formattedPrice,
                        category = subscription.category,
                        account = subscription.account ?: "",
                        description = subscription.description ?: "",
                        duration = subscription.duration_value.toString(),
                        unit = subscription.duration_unit,
                        startDate = subscription.start_date,
                        status = subscription.status,
                        excludeFromStats = subscription.exclude_from_stats,
                        enableNotifications = subscription.email_notifications,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun onPriceChanged(price: String) {
        _uiState.update { it.copy(price = price, errorMessage = null) }
    }

    fun onCategoryChanged(category: String) {
        _uiState.update { it.copy(category = category, errorMessage = null) }
    }

    fun onAccountChanged(account: String) {
        _uiState.update { it.copy(account = account, errorMessage = null) }
    }

    fun onDescriptionChanged(description: String) {
        _uiState.update { it.copy(description = description, errorMessage = null) }
    }

    fun onDurationChanged(duration: String) {
        _uiState.update { it.copy(duration = duration, errorMessage = null) }
    }

    fun onUnitChanged(unit: String) {
        _uiState.update { it.copy(unit = unit, errorMessage = null) }
    }

    fun onStartDateChanged(startDate: String) {
        _uiState.update { it.copy(startDate = startDate, errorMessage = null) }
    }

    fun onStatusChanged(status: String) {
        _uiState.update { it.copy(status = status, errorMessage = null) }
    }

    fun onExcludeFromStatsChanged(exclude: Boolean) {
        _uiState.update { it.copy(excludeFromStats = exclude) }
    }

    fun onEnableNotificationsChanged(enable: Boolean) {
        _uiState.update { it.copy(enableNotifications = enable) }
    }

    fun setDatePickerVisible(visible: Boolean) {
        _uiState.update { it.copy(showDatePicker = visible) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun validateInputs(): Boolean {
        val state = _uiState.value
        val isNameValid = state.name.trim().isNotBlank()

        val priceVal = state.price.trim().toDoubleOrNull()
        val isPriceValid = priceVal != null && priceVal > 0.0

        val durationVal = state.duration.trim().toIntOrNull()
        val isDurationValid = durationVal != null && durationVal >= 1

        val isDateValid = try {
            LocalDate.parse(state.startDate.trim(), DateTimeFormatter.ISO_LOCAL_DATE)
            true
        } catch (_: Exception) {
            false
        }

        val isValid = isNameValid && isPriceValid && isDurationValid && isDateValid

        if (!isValid) {
            _uiState.update {
                it.copy(errorMessage = "Please fill in all required fields with valid values.")
            }
        }
        return isValid
    }

    fun submitForm(onSuccess: (() -> Unit)? = null) {
        if (!validateInputs()) {
            return
        }

        val state = _uiState.value
        viewModelScope.launch {
            val targetUserId = if (state.userId != 0L) state.userId else sessionManager.getUserId().first() ?: 0L
            val priceVal = state.price.trim().toDouble()
            val durationVal = state.duration.trim().toInt()
            val unitVal = state.unit.trim().lowercase()
            val statusVal = state.status.trim().lowercase()

            if (state.isEditMode && state.subscriptionId != null && state.subscriptionId > 0) {
                val updatedEntity = SubscriptionEntity(
                    id = state.subscriptionId,
                    user_id = targetUserId,
                    name = state.name.trim(),
                    price = priceVal,
                    category = state.category.trim(),
                    start_date = state.startDate.trim(),
                    duration_value = durationVal,
                    duration_unit = unitVal,
                    description = state.description.trim().ifEmpty { null },
                    account = state.account.trim().ifEmpty { null },
                    status = statusVal,
                    exclude_from_stats = state.excludeFromStats,
                    email_notifications = state.enableNotifications
                )
                repository.updateSubscription(updatedEntity)
                _uiState.update {
                    it.copy(snackbarMessage = "Subscription updated successfully!")
                }
                onSuccess?.invoke()
            } else {
                val newEntity = SubscriptionEntity(
                    user_id = targetUserId,
                    name = state.name.trim(),
                    price = priceVal,
                    category = state.category.trim(),
                    start_date = state.startDate.trim(),
                    duration_value = durationVal,
                    duration_unit = unitVal,
                    description = state.description.trim().ifEmpty { null },
                    account = state.account.trim().ifEmpty { null },
                    status = statusVal,
                    exclude_from_stats = state.excludeFromStats,
                    email_notifications = state.enableNotifications
                )
                repository.insertSubscription(newEntity)
                _uiState.update {
                    it.copy(shouldNavigateBack = true)
                }
                onSuccess?.invoke()
            }
        }
    }
}
