package com.example.submanager.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.data.session.SessionManager

class StatsViewModelFactory(
    private val subscriptionRepository: SubscriptionRepository,
    private val sessionManager: SessionManager,
    private val userId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatsViewModel::class.java)) {
            return StatsViewModel(
                subscriptionRepository,
                sessionManager,
                userId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
