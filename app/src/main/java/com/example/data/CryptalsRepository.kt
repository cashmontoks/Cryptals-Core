package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CryptalsRepository(private val dao: CryptalsDao) {
    val activeUser: Flow<UserAccount?> = dao.getActiveUserFlow()
    val allAlerts: Flow<List<CryptoAlert>> = dao.getAllAlertsFlow()
    val allAirdrops: Flow<List<Web3Airdrop>> = dao.getAllAirdropsFlow()
    val allProperties: Flow<List<RealEstateProperty>> = dao.getAllPropertiesFlow()
    val recentLogs: Flow<List<SystemEventLog>> = dao.getRecentLogsFlow()

    suspend fun insertUser(user: UserAccount) = dao.insertUser(user)
    suspend fun updateUser(user: UserAccount) = dao.updateUser(user)
    suspend fun getUserById(userId: Long): UserAccount? = dao.getUserById(userId)

    suspend fun insertAlert(alert: CryptoAlert) {
        dao.insertAlert(alert)
        addLog("ALERT_SETTINGS", "New alert set: ${alert.symbol} ${alert.condition} $${alert.targetPrice}")
    }

    suspend fun deleteAlert(id: Long) {
        dao.deleteAlertById(id)
        addLog("ALERT_SETTINGS", "Alert removed (ID: $id)")
    }

    suspend fun triggerAlert(id: Long, symbol: String, condition: String, price: Double) {
        dao.setAlertTriggered(id, true)
        addLog("ALERT_TRIGGER", "🔔 Price Alert Triggered! $symbol is $condition target, current is $$price")
    }

    suspend fun insertAirdrop(airdrop: Web3Airdrop) {
        dao.insertAirdrop(airdrop)
        addLog("NEW_AIRDROP", "Submitting Web3 Project: ${airdrop.name} on ${airdrop.chain}")
    }

    suspend fun updateAirdrop(airdrop: Web3Airdrop) = dao.updateAirdrop(airdrop)

    suspend fun insertProperty(property: RealEstateProperty): Long {
        val id = dao.insertProperty(property)
        addLog("NEW_PROPERTY", "Listed new property: ${property.title} in ${property.city} ($${property.price})")
        return id
    }

    suspend fun payListingFee(id: Long) {
        dao.updatePropertyPaymentStatus(id, true, "active")
        addLog("PAYMENT", "✅ Payment Verified! Listing ID $id is now active on channels (Paid $20 USDT equivalent)")
    }

    suspend fun addLog(type: String, message: String) {
        dao.insertLog(SystemEventLog(type = type, message = message))
    }

    suspend fun clearAllLogs() = dao.clearLogs()

    suspend fun prepopulateIfEmpty() {
        val currentAirdrops = dao.getAllAirdropsFlow().first()
        if (currentAirdrops.isEmpty()) {
            val airdrops = listOf(
                Web3Airdrop(
                    name = "Base Gasless Swaps Phase 3",
                    chain = "Base",
                    difficulty = "Easy",
                    estimatedReward = "$150 - $400",
                    deadline = "2026-06-30",
                    description = "Perform 5 gasless swaps on certified decentralized exchange partners using the Base sub-layer protocol.",
                    status = "not_started"
                ),
                Web3Airdrop(
                    name = "Sui Liquid Staking Epoch 46",
                    chain = "Sui",
                    difficulty = "Medium",
                    estimatedReward = "$500 - $1200",
                    deadline = "2026-07-15",
                    description = "Stake a minimum of 50 SUI with designated validation pools to qualify for the liquid native token drop.",
                    status = "in_progress"
                ),
                Web3Airdrop(
                    name = "Scroll zkEVM Epoch Alpha",
                    chain = "Scroll",
                    difficulty = "Hard",
                    estimatedReward = "$800 - $2500",
                    deadline = "2026-06-12",
                    description = "Bridge at least 0.1 ETH and complete interaction with 3 separate dApps on native Scroll zkEVM L2 chain.",
                    status = "not_started"
                ),
                Web3Airdrop(
                    name = "Solana Jupiter LFG Launchpad Quest",
                    chain = "Solana",
                    difficulty = "Easy",
                    estimatedReward = "$100 - $300",
                    deadline = "2026-05-28",
                    description = "Vote on active governance proposals on the LFG launchpad, proving wallet liveness and community interaction.",
                    status = "completed"
                ),
                Web3Airdrop(
                    name = "Linea Proof of Humanity & Verification",
                    chain = "Linea",
                    difficulty = "Medium",
                    estimatedReward = "$300 - $700",
                    deadline = "2026-08-01",
                    description = "Verify wallet ownership through the Linea central hub, gaining high score multipliers for season rewards.",
                    status = "not_started"
                )
            )
            airdrops.forEach { dao.insertAirdrop(it) }
        }

        val currentProperties = dao.getAllPropertiesFlow().first()
        if (currentProperties.isEmpty()) {
            val properties = listOf(
                RealEstateProperty(
                    ownerUserId = 1001,
                    title = "Eko Atlantic Waterfront Penthouse",
                    city = "Lagos",
                    type = "Apartment",
                    bedrooms = 4,
                    price = 850000.0,
                    description = "Luxury smart penthouse towering over Victoria Island waterfront. Features private helipad, divinity infinity pool, 24/7 solar backups, projection of 14% ROI annually.",
                    status = "active",
                    listingFeePaid = true
                ),
                RealEstateProperty(
                    ownerUserId = 1002,
                    title = "Modernist Duplex in Gwarinpa Estate",
                    city = "Abuja",
                    type = "House",
                    bedrooms = 5,
                    price = 320000.0,
                    description = "Stunning architectural gem located in the heart of Abuja. Custom home theater, automated smart grid connection, premium internal finishings, high shortlet returns.",
                    status = "active",
                    listingFeePaid = true
                ),
                RealEstateProperty(
                    ownerUserId = 1003,
                    title = "Oceanview Commercial Land Tract",
                    city = "Accra",
                    type = "Land",
                    bedrooms = 0,
                    price = 150000.0,
                    description = "Exceptional commercial land parcel located directly on beach drive in Accra, perfect for hotel boutique structures or private health center development.",
                    status = "active",
                    listingFeePaid = true
                ),
                RealEstateProperty(
                    ownerUserId = 1004,
                    title = "High-Rise Retail Space in Victoria Island",
                    city = "Lagos",
                    type = "Office",
                    bedrooms = 0,
                    price = 450000.0,
                    description = "Prime financial suite workspace on a high floor, pre-wired for dual-comms backup, server hubs, and clean panoramic waterfront view lines.",
                    status = "pending",
                    listingFeePaid = false
                )
            )
            properties.forEach { dao.insertProperty(it) }
        }

        // Prepopulate event logs
        val currentLogs = dao.getRecentLogsFlow().first()
        if (currentLogs.size <= 1) {
            addLog("AUTH", "Cryptals Node initialized successfully.")
            addLog("SYNC", "Synchronized 5 active Web3 airdrops from @CryptalsWeb3Bot.")
            addLog("SYNC", "Validated 4 high-yield physical RWA real estate offerings.")
            addLog("PAYMENT", "Setup verification pipelines for Binance TRC-20 and Telegram Stars.")
        }
    }
}
