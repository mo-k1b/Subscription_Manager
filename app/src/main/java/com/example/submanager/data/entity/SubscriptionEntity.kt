package com.example.submanager.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "subscriptions",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["user_id"])]
)
data class SubscriptionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "user_id")
    val user_id: Long,
    val name: String,
    val price: Double,
    val category: String,
    @ColumnInfo(name = "start_date")
    val start_date: String,
    @ColumnInfo(name = "duration_value")
    val duration_value: Int,
    @ColumnInfo(name = "duration_unit")
    val duration_unit: String,
    val description: String? = null,
    val account: String? = null,
    val status: String = "active",
    @ColumnInfo(name = "exclude_from_stats")
    val exclude_from_stats: Boolean = false,
    @ColumnInfo(name = "email_notifications")
    val email_notifications: Boolean = true,
    @ColumnInfo(name = "created_at")
    val created_at: Long = System.currentTimeMillis()
)
