package com.example.submanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.submanager.data.db.AppDatabase
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.data.entity.UserEntity
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.domain.BannerType
import com.example.submanager.domain.EndDateCalculator
import com.example.submanager.domain.NotificationRules
import com.example.submanager.ui.components.AlertBannerType
import com.example.submanager.ui.components.CurrencyFormatter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class AlertBannerItem(
    val id: Long,
    val type: AlertBannerType,
    val message: String,
    val daysRemaining: Long
)

data class NearestEndingSubInfo(
    val name: String,
    val endDateFormatted: String, // e.g. "Ends on MMMM d, yyyy (N days left)"
    val daysRemaining: Long
)

data class SubscriptionItemUiState(
    val subscription: SubscriptionEntity,
    val formattedPrice: String,
    val endDateFormatted: String, // e.g. "MMM d, yyyy"
    val isExpired: Boolean,
    val daysRemaining: Long
)

data class DashboardUiState(
    val currentUser: UserEntity? = null,
    val totalSpentFormatted: String = "$0.00",
    val activeCount: Int = 0,
    val nearestEndingText: String = "N/A",
    val nearestEndingSub: NearestEndingSubInfo? = null,
    val alertBanners: List<AlertBannerItem> = emptyList(),
    val activeSubscriptions: List<SubscriptionItemUiState> = emptyList(),
    val isLoading: Boolean = true,
    val deleteConfirmationSubId: Long? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val userDao: UserDao,
    private val userIdParam: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val targetUserId: Long = userIdParam ?: AppDatabase.DEFAULT_USER_ID

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            combine(
                userDao.getUserByIdFlow(targetUserId),
                subscriptionRepository.getSubscriptionsForUser(targetUserId)
            ) { user, subs ->
                Pair(user, subs)
            }.collect { (user, allSubscriptions) ->
                processDashboardData(user, allSubscriptions)
            }
        }
    }

    private fun processDashboardData(user: UserEntity?, allSubs: List<SubscriptionEntity>) {
        val today = LocalDate.now()

        // Active subscriptions sorted newest first by created_at / id
        val activeSubs = allSubs
            .filter { it.status.equals("active", ignoreCase = true) }
            .sortedWith(compareByDescending<SubscriptionEntity> { it.created_at }.thenByDescending { it.id })

        // Map to SubscriptionItemUiState
        val activeSubItemStates = activeSubs.map { sub ->
            val endDate = EndDateCalculator.calculateEndDate(sub.start_date, sub.duration_value, sub.duration_unit)
            val days = EndDateCalculator.daysRemaining(endDate, today)
            val expired = EndDateCalculator.isExpired(endDate, today)
            val formattedPrice = CurrencyFormatter.format(sub.price)
            val endDateFormatted = endDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))

            SubscriptionItemUiState(
                subscription = sub,
                formattedPrice = formattedPrice,
                endDateFormatted = endDateFormatted,
                isExpired = expired,
                daysRemaining = days
            )
        }

        // Compute Total Spent: status = active AND exclude_from_stats = 0
        val totalSpentSum = activeSubs
            .filter { !it.exclude_from_stats }
            .sumOf { it.price }
        val totalSpentFormatted = CurrencyFormatter.format(totalSpentSum)

        // Compute Active Count
        val activeCount = activeSubs.size

        // Compute Nearest Ending subscription (active subscription with nearest non-negative days remaining)
        val validEndingItems = activeSubItemStates.filter { it.daysRemaining >= 0 }
        val nearestEndingItem = validEndingItems.minByOrNull { it.daysRemaining }

        val nearestEndingText = if (nearestEndingItem != null) {
            "${nearestEndingItem.daysRemaining} days"
        } else {
            "N/A"
        }

        val nearestEndingSubInfo = if (nearestEndingItem != null) {
            val sub = nearestEndingItem.subscription
            val endDate = EndDateCalculator.calculateEndDate(sub.start_date, sub.duration_value, sub.duration_unit)
            val daysLeftText = if (nearestEndingItem.daysRemaining == 1L) "1 day left" else "${nearestEndingItem.daysRemaining} days left"
            val formattedLongDate = endDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))
            NearestEndingSubInfo(
                name = sub.name,
                endDateFormatted = "Ends on $formattedLongDate ($daysLeftText)",
                daysRemaining = nearestEndingItem.daysRemaining
            )
        } else {
            null
        }

        // Compute alert banners for active subs
        val alertBanners = activeSubs
            .mapNotNull { sub ->
                val endDate = EndDateCalculator.calculateEndDate(sub.start_date, sub.duration_value, sub.duration_unit)
                val days = EndDateCalculator.daysRemaining(endDate, today)
                val bannerTypeDomain = NotificationRules.getBannerType(days)
                if (bannerTypeDomain != BannerType.NONE) {
                    val alertType = when (bannerTypeDomain) {
                        BannerType.CRITICAL -> AlertBannerType.CRITICAL
                        BannerType.URGENT -> AlertBannerType.URGENT
                        BannerType.WARNING -> AlertBannerType.WARNING
                        else -> AlertBannerType.WARNING
                    }
                    val msg = when (days) {
                        0L -> "Subscription '${sub.name}' expires today!"
                        1L -> "Subscription '${sub.name}' expires tomorrow (1 day left)!"
                        else -> "Subscription '${sub.name}' expires in $days days!"
                    }
                    AlertBannerItem(
                        id = sub.id,
                        type = alertType,
                        message = msg,
                        daysRemaining = days
                    )
                } else null
            }
            .sortedBy { it.daysRemaining }

        _uiState.update {
            it.copy(
                currentUser = user,
                totalSpentFormatted = totalSpentFormatted,
                activeCount = activeCount,
                nearestEndingText = nearestEndingText,
                nearestEndingSub = nearestEndingSubInfo,
                alertBanners = alertBanners,
                activeSubscriptions = activeSubItemStates,
                isLoading = false
            )
        }
    }

    fun toggleExcludeFromStats(sub: SubscriptionEntity) {
        viewModelScope.launch {
            val updated = sub.copy(exclude_from_stats = !sub.exclude_from_stats)
            subscriptionRepository.updateSubscription(updated)
        }
    }

    fun promptDeleteSubscription(subId: Long) {
        _uiState.update { it.copy(deleteConfirmationSubId = subId) }
    }

    fun dismissDeleteConfirmation() {
        _uiState.update { it.copy(deleteConfirmationSubId = null) }
    }

    fun confirmDeleteSubscription() {
        val subId = _uiState.value.deleteConfirmationSubId ?: return
        viewModelScope.launch {
            subscriptionRepository.deleteSubscription(subId, targetUserId)
            _uiState.update { it.copy(deleteConfirmationSubId = null) }
        }
    }
}
