package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey val userId: Long,
    val username: String,
    val firstName: String,
    val vipStatus: String = "free", // free, crypto_vip, web3_vip
    val vipExpiresAt: Long? = null,
    val isLoggedIn: Boolean = false,
    val lastActive: Long = System.currentTimeMillis()
)

@Entity(tableName = "crypto_alerts")
data class CryptoAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val symbol: String,
    val condition: String, // "above", "below"
    val targetPrice: Double,
    val isTriggered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "web3_airdrops")
data class Web3Airdrop(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val chain: String,
    val difficulty: String, // "Easy", "Medium", "Hard"
    val estimatedReward: String,
    val deadline: String,
    val description: String,
    val status: String = "not_started", // "not_started", "in_progress", "completed"
    val tasksDone: String = "[]" // Comma-separated or serialized tasks
)

@Entity(tableName = "real_estate_properties")
data class RealEstateProperty(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerUserId: Long,
    val title: String,
    val city: String,
    val type: String, // "Apartment", "House", "Land", "Office", "Shop"
    val bedrooms: Int,
    val price: Double,
    val currency: String = "USD",
    val description: String,
    val status: String = "pending", // "pending", "active", "sold"
    val listingFeePaid: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "system_event_logs")
data class SystemEventLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "PAYMENT", "ALERT_TRIGGER", "NEW_PROPERTY", "SYNC", "AUTH"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
