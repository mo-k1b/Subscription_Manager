package com.example.submanager.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.repository.SubscriptionRepository

class DashboardViewModelFactory(
    private val subscriptionRepository: SubscriptionRepository,
    private val userDao: UserDao,
    private val userId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(
                subscriptionRepository,
                userDao,
                userId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
