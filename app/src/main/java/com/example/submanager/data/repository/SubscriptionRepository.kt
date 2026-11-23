package com.example.submanager.data.repository

import com.example.submanager.data.db.SubscriptionDao
import com.example.submanager.data.entity.SubscriptionEntity
import kotlinx.coroutines.flow.Flow

interface SubscriptionRepository {
    fun getSubscriptionsForUser(userId: Long): Flow<List<SubscriptionEntity>>
    fun getActiveSubscriptionsForUser(userId: Long): Flow<List<SubscriptionEntity>>
    fun getSubscriptionById(id: Long, userId: Long): Flow<SubscriptionEntity?>
    suspend fun insertSubscription(subscription: SubscriptionEntity): Long
    suspend fun updateSubscription(subscription: SubscriptionEntity)
    suspend fun deleteSubscription(subscriptionId: Long, userId: Long)
}

class SubscriptionRepositoryImpl(
    private val subscriptionDao: SubscriptionDao
) : SubscriptionRepository {

    override fun getSubscriptionsForUser(userId: Long): Flow<List<SubscriptionEntity>> {
        return subscriptionDao.getAllByUserId(userId)
    }

    override fun getActiveSubscriptionsForUser(userId: Long): Flow<List<SubscriptionEntity>> {
        return subscriptionDao.getActiveByUserId(userId)
    }

    override fun getSubscriptionById(id: Long, userId: Long): Flow<SubscriptionEntity?> {
        return subscriptionDao.getByIdFlow(id, userId)
    }

    override suspend fun insertSubscription(subscription: SubscriptionEntity): Long {
        return subscriptionDao.insert(subscription)
    }

    override suspend fun updateSubscription(subscription: SubscriptionEntity) {
        subscriptionDao.update(subscription)
    }

    override suspend fun deleteSubscription(subscriptionId: Long, userId: Long) {
        subscriptionDao.deleteById(subscriptionId, userId)
    }
}
