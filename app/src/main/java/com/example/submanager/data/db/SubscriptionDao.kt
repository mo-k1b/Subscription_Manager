package com.example.submanager.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.submanager.data.entity.SubscriptionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubscriptionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(subscription: SubscriptionEntity): Long

    @Update
    suspend fun update(subscription: SubscriptionEntity)

    @Delete
    suspend fun delete(subscription: SubscriptionEntity)

    @Query("DELETE FROM subscriptions WHERE id = :id AND user_id = :userId")
    suspend fun deleteById(id: Long, userId: Long)

    @Query("SELECT * FROM subscriptions WHERE id = :id AND user_id = :userId LIMIT 1")
    suspend fun getById(id: Long, userId: Long): SubscriptionEntity?

    @Query("SELECT * FROM subscriptions WHERE id = :id AND user_id = :userId LIMIT 1")
    fun getByIdFlow(id: Long, userId: Long): Flow<SubscriptionEntity?>

    @Query("SELECT * FROM subscriptions WHERE status = 'active' AND email_notifications = 1")
    suspend fun getAllActiveWithNotifications(): List<SubscriptionEntity>

    @Query("SELECT * FROM subscriptions WHERE user_id = :userId ORDER BY id DESC")
    fun getAllByUserId(userId: Long): Flow<List<SubscriptionEntity>>

    @Query("SELECT * FROM subscriptions WHERE user_id = :userId AND status = 'active' ORDER BY id DESC")
    fun getActiveByUserId(userId: Long): Flow<List<SubscriptionEntity>>

    @Query("SELECT SUM(price) FROM subscriptions WHERE user_id = :userId AND status = 'active' AND exclude_from_stats = 0")
    fun getTotalActiveExpense(userId: Long): Flow<Double?>

    @Query("SELECT COUNT(*) FROM subscriptions WHERE user_id = :userId")
    fun getSubscriptionCountByUserId(userId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM subscriptions WHERE user_id = :userId AND status = 'active'")
    fun getActiveSubscriptionCountByUserId(userId: Long): Flow<Int>
}
