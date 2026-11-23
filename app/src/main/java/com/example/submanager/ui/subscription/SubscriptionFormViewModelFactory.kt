package com.example.submanager.ui.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.submanager.data.db.UserDao
import com.example.submanager.data.repository.SubscriptionRepository
import com.example.submanager.data.session.SessionManager

class SubscriptionFormViewModelFactory(
    private val subscriptionRepository: SubscriptionRepository,
    private val userDao: UserDao,
    private val sessionManager: SessionManager,
    private val subscriptionId: Long? = null,
    private val userId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SubscriptionFormViewModel::class.java)) {
            return SubscriptionFormViewModel(
                subscriptionRepository,
                userDao,
                sessionManager,
                subscriptionId,
                userId
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
