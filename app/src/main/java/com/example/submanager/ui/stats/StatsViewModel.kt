package com.example.submanager.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.submanager.data.entity.SubscriptionEntity
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.data.session.SessionManager
import com.example.submanager.ui.components.CurrencyFormatter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class TopSubscriptionItem(
    val id: Long,
    val name: String,
    val priceFormatted: String,
    val category: String,
    val status: String
)

data class CategorySpendingItem(
    val category: String,
    val totalAmount: Double,
    val totalAmountFormatted: String,
    val count: Int
)

data class StatusBreakdownItem(
    val status: String,
    val count: Int,
    val totalAmount: Double,
    val totalAmountFormatted: String
)

data class StatsUiState(
    val pendingStatusFilter: String = "All",
    val pendingCategoryFilter: String = "All",
    val appliedStatusFilter: String = "All",
    val appliedCategoryFilter: String = "All",
    val availableCategories: List<String> = listOf("All"),
    val statusOptions: List<String> = listOf("All", "Active", "Canceled", "Ended"),

    val totalSpentFormatted: String = "$0.00",
    val activeTotalFormatted: String = "$0.00",
    val canceledTotalFormatted: String = "$0.00",
    val endedTotalFormatted: String = "$0.00",

    val top10Subscriptions: List<TopSubscriptionItem> = emptyList(),
    val categorySpendingList: List<CategorySpendingItem> = emptyList(),
    val statusBreakdownList: List<StatusBreakdownItem> = emptyList(),

    val hasSubscriptions: Boolean = false,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val sessionManager: SessionManager,
    private val userIdParam: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    private var allSubscriptionsCache: List<SubscriptionEntity> = emptyList()

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            val userIdFlow = if (userIdParam != null && userIdParam > 0) {
                flowOf(userIdParam)
            } else {
                sessionManager.getUserId()
            }

            userIdFlow.flatMapLatest { userId ->
                if (userId == null || userId <= 0L) {
                    flowOf(emptyList())
                } else {
                    subscriptionRepository.getSubscriptionsForUser(userId)
                }
            }.collect { subs ->
                allSubscriptionsCache = subs
                updateCategoriesAndStats(subs)
            }
        }
    }

    private fun updateCategoriesAndStats(subs: List<SubscriptionEntity>) {
        val categories = listOf("All") + subs.map { it.category }.distinct().sorted()
        val currentPendingCat = _uiState.value.pendingCategoryFilter
        val validPendingCat = if (currentPendingCat in categories) currentPendingCat else "All"
        val currentAppliedCat = _uiState.value.appliedCategoryFilter
        val validAppliedCat = if (currentAppliedCat in categories) currentAppliedCat else "All"

        _uiState.update {
            it.copy(
                availableCategories = categories,
                pendingCategoryFilter = validPendingCat,
                appliedCategoryFilter = validAppliedCat,
                hasSubscriptions = subs.isNotEmpty(),
                isLoading = false
            )
        }
        recalculateStats(subs, validAppliedCat, _uiState.value.appliedStatusFilter)
    }

    fun onPendingStatusFilterChanged(status: String) {
        _uiState.update { it.copy(pendingStatusFilter = status) }
    }

    fun onPendingCategoryFilterChanged(category: String) {
        _uiState.update { it.copy(pendingCategoryFilter = category) }
    }

    fun applyFilters() {
        val state = _uiState.value
        _uiState.update {
            it.copy(
                appliedStatusFilter = state.pendingStatusFilter,
                appliedCategoryFilter = state.pendingCategoryFilter
            )
        }
        recalculateStats(allSubscriptionsCache, state.pendingCategoryFilter, state.pendingStatusFilter)
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                pendingStatusFilter = "All",
                pendingCategoryFilter = "All",
                appliedStatusFilter = "All",
                appliedCategoryFilter = "All"
            )
        }
        recalculateStats(allSubscriptionsCache, "All", "All")
    }

    private fun recalculateStats(subs: List<SubscriptionEntity>, categoryFilter: String, statusFilter: String) {
        // Filter subscriptions respecting status & category filters
        val filteredSubs = subs.filter { sub ->
            val matchesStatus = if (statusFilter == "All") {
                true
            } else {
                sub.status.equals(statusFilter, ignoreCase = true) ||
                        (statusFilter.equals("Canceled", ignoreCase = true) && sub.status.equals("cancelled", ignoreCase = true))
            }
            val matchesCategory = if (categoryFilter == "All") {
                true
            } else {
                sub.category.equals(categoryFilter, ignoreCase = true)
            }
            matchesStatus && matchesCategory
        }

        // Filter out exclude_from_stats = 1 for summary totals, top 10, and category spending
        val filteredNonExcluded = filteredSubs.filter { !it.exclude_from_stats }

        // Summary Totals
        val totalSpent = filteredNonExcluded.sumOf { it.price }
        val activeTotal = filteredNonExcluded
            .filter { it.status.equals("active", ignoreCase = true) }
            .sumOf { it.price }
        val canceledTotal = filteredNonExcluded
            .filter { it.status.equals("canceled", ignoreCase = true) || it.status.equals("cancelled", ignoreCase = true) }
            .sumOf { it.price }
        val endedTotal = filteredNonExcluded
            .filter { it.status.equals("ended", ignoreCase = true) }
            .sumOf { it.price }

        // Section 1: Top 10 Subscriptions by price DESC (excluding exclude_from_stats = 1)
        val top10 = filteredNonExcluded
            .sortedByDescending { it.price }
            .take(10)
            .map { sub ->
                TopSubscriptionItem(
                    id = sub.id,
                    name = sub.name,
                    priceFormatted = CurrencyFormatter.format(sub.price),
                    category = sub.category,
                    status = sub.status
                )
            }

        // Section 2: Spending by Category (excluding exclude_from_stats = 1)
        val categorySpending = filteredNonExcluded
            .groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.price }
                CategorySpendingItem(
                    category = cat,
                    totalAmount = sum,
                    totalAmountFormatted = CurrencyFormatter.format(sum),
                    count = list.size
                )
            }
            .sortedByDescending { it.totalAmount }

        // Section 3: Subscriptions by Status
        // NOTE: The original PHP app does NOT apply exclude_from_stats = 1 rule here - keep this behavior and add a code comment explicitly noting it
        val statusBreakdown = filteredSubs
            .groupBy {
                val s = it.status.lowercase(Locale.ROOT)
                if (s == "cancelled") "canceled" else s
            }
            .map { (stat, list) ->
                val sum = list.sumOf { it.price }
                val displayStat = when (stat) {
                    "active" -> "Active"
                    "canceled" -> "Canceled"
                    "ended" -> "Ended"
                    else -> stat.replaceFirstChar { it.uppercase() }
                }
                StatusBreakdownItem(
                    status = displayStat,
                    count = list.size,
                    totalAmount = sum,
                    totalAmountFormatted = CurrencyFormatter.format(sum)
                )
            }
            .sortedByDescending { it.totalAmount }

        _uiState.update {
            it.copy(
                totalSpentFormatted = CurrencyFormatter.format(totalSpent),
                activeTotalFormatted = CurrencyFormatter.format(activeTotal),
                canceledTotalFormatted = CurrencyFormatter.format(canceledTotal),
                endedTotalFormatted = CurrencyFormatter.format(endedTotal),
                top10Subscriptions = top10,
                categorySpendingList = categorySpending,
                statusBreakdownList = statusBreakdown
            )
        }
    }
}
