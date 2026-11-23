package com.example.submanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.data.session.SessionManager

class DashboardViewModelFactory(
    private val subscriptionRepository: SubscriptionRepository,
    private val userDao: UserDao,
    private val sessionManager: SessionManager,
    private val userId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(
                subscriptionRepository,
                userDao,
                sessionManager,
                userId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
