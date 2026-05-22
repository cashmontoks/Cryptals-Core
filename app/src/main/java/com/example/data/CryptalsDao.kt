package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CryptalsDao {
    // Users
    @Query("SELECT * FROM user_accounts WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveUserFlow(): Flow<UserAccount?>

    @Query("SELECT * FROM user_accounts WHERE userId = :userId")
    suspend fun getUserById(userId: Long): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccount)

    @Update
    suspend fun updateUser(user: UserAccount)

    // Crypto Alerts
    @Query("SELECT * FROM crypto_alerts ORDER BY createdAt DESC")
    fun getAllAlertsFlow(): Flow<List<CryptoAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: CryptoAlert)

    @Query("DELETE FROM crypto_alerts WHERE id = :id")
    suspend fun deleteAlertById(id: Long)

    @Query("UPDATE crypto_alerts SET isTriggered = :triggered WHERE id = :id")
    suspend fun setAlertTriggered(id: Long, triggered: Boolean)

    // Web3 Airdrops
    @Query("SELECT * FROM web3_airdrops")
    fun getAllAirdropsFlow(): Flow<List<Web3Airdrop>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAirdrop(airdrop: Web3Airdrop)

    @Update
    suspend fun updateAirdrop(airdrop: Web3Airdrop)

    // Real Estate Properties
    @Query("SELECT * FROM real_estate_properties ORDER BY createdAt DESC")
    fun getAllPropertiesFlow(): Flow<List<RealEstateProperty>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: RealEstateProperty): Long

    @Query("UPDATE real_estate_properties SET listingFeePaid = :paid, status = :status WHERE id = :id")
    suspend fun updatePropertyPaymentStatus(id: Long, paid: Boolean, status: String)

    // Logs
    @Query("SELECT * FROM system_event_logs ORDER BY timestamp DESC LIMIT 30")
    fun getRecentLogsFlow(): Flow<List<SystemEventLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SystemEventLog)

    @Query("DELETE FROM system_event_logs")
    suspend fun clearLogs()
}
