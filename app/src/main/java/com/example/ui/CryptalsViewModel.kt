package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class MainTab {
    ANALYTICS, CRYPTO_BOT, WEB3_BOT, REALESTATE_BOT, SYNC_TERMINAL
}

// Simulated active prices
data class CryptoTicker(
    val symbol: String,
    val name: String,
    val price: Double,
    val change24h: Double,
    val marketCap: String,
    val sparkline: List<Float>
)

class CryptalsViewModel(private val repository: CryptalsRepository) : ViewModel() {

    // Current Navigation Tab
    private val _currentTab = MutableStateFlow(MainTab.ANALYTICS)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    // Real-time market state
    private val _marketTickers = MutableStateFlow<Map<String, CryptoTicker>>(emptyMap())
    val marketTickers: StateFlow<Map<String, CryptoTicker>> = _marketTickers.asStateFlow()

    // Active User State
    val activeUser: StateFlow<UserAccount?> = repository.activeUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // DB States
    val alerts: StateFlow<List<CryptoAlert>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val airdrops: StateFlow<List<Web3Airdrop>> = repository.allAirdrops
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val properties: StateFlow<List<RealEstateProperty>> = repository.allProperties
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentLogs: StateFlow<List<SystemEventLog>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated channel stats
    private val _memberCount = MutableStateFlow(4920)
    val memberCount: StateFlow<Int> = _memberCount.asStateFlow()

    private val _vipConversionRate = MutableStateFlow(2.2)
    val vipConversionRate: StateFlow<Double> = _vipConversionRate.asStateFlow()

    private val _hourlyViews = MutableStateFlow(List(24) { Random.nextInt(200, 800) })
    val hourlyViews: StateFlow<List<Int>> = _hourlyViews.asStateFlow()

    // Alert Notification Toast Queue
    private val _toastNotification = MutableStateFlow<String?>(null)
    val toastNotification: StateFlow<String?> = _toastNotification.asStateFlow()

    // Property Wizard form states
    var listCity = MutableStateFlow("Lagos")
    var listType = MutableStateFlow("Apartment")
    var listBedrooms = MutableStateFlow("3")
    var listPrice = MutableStateFlow("250000")
    var listTitle = MutableStateFlow("")
    var listDescription = MutableStateFlow("")
    var selectedPropertyForPayment = MutableStateFlow<RealEstateProperty?>(null)

    // Wallet checker search output
    private val _walletCheckResult = MutableStateFlow<String?>(null)
    val walletCheckResult: StateFlow<String?> = _walletCheckResult.asStateFlow()

    init {
        viewModelScope.launch {
            repository.clearAllLogs()
            repository.prepopulateIfEmpty()
            initializeTickers()
            startRealTimeEngine()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun clearToast() {
        _toastNotification.value = null
    }

    private fun initializeTickers() {
        _marketTickers.value = mapOf(
            "BTC" to CryptoTicker(
                symbol = "BTC",
                name = "Bitcoin",
                price = 69420.0,
                change24h = 2.4,
                marketCap = "1.36 Trillion",
                sparkline = generateSparkline(69420.0, 15)
            ),
            "ETH" to CryptoTicker(
                symbol = "ETH",
                name = "Ethereum",
                price = 3650.0,
                change24h = -0.8,
                marketCap = "440.2 Billion",
                sparkline = generateSparkline(3650.0, 15)
            ),
            "SOL" to CryptoTicker(
                symbol = "SOL",
                name = "Solana",
                price = 148.5,
                change24h = 4.1,
                marketCap = "66.4 Billion",
                sparkline = generateSparkline(148.5, 15)
            ),
            "TON" to CryptoTicker(
                symbol = "TON",
                name = "Toncoin",
                price = 6.42,
                change24h = 8.7,
                marketCap = "22.5 Billion",
                sparkline = generateSparkline(6.42, 15)
            )
        )
    }

    private fun generateSparkline(basePrice: Double, points: Int): List<Float> {
        val list = mutableListOf<Float>()
        var cur = basePrice
        for (i in 0 until points) {
            cur += cur * (Random.nextDouble(-0.02, 0.025))
            list.add(cur.toFloat())
        }
        return list
    }

    private fun startRealTimeEngine() {
        // Price fluctuations & live alert scanner
        viewModelScope.launch {
            while (true) {
                delay(3000)
                val currentTickers = _marketTickers.value
                val updated = currentTickers.mapValues { (_, ticker) ->
                    val fluctuation = Random.nextDouble(-0.005, 0.006)
                    val newPrice = ticker.price * (1 + fluctuation)
                    val newChange = ticker.change24h + (fluctuation * 100)
                    val newSparkline = ticker.sparkline.drop(1) + newPrice.toFloat()
                    ticker.copy(
                        price = (newPrice * 100).toInt() / 100.0,
                        change24h = (newChange * 100).toInt() / 100.0,
                        sparkline = newSparkline
                    )
                }
                _marketTickers.value = updated

                // Member counter rises slowly
                if (Random.nextDouble() > 0.6) {
                    val countGrowth = Random.nextInt(1, 3)
                    _memberCount.value = _memberCount.value + countGrowth
                    if (Random.nextDouble() > 0.8) {
                        repository.addLog(
                            "SYNC",
                            "New organic user joined chat! Channel size updated to ${_memberCount.value} subscribers."
                        )
                    }
                }

                // Simulate views graph update
                val currentViews = _hourlyViews.value.toMutableList()
                currentViews.removeAt(0)
                currentViews.add(Random.nextInt(200, 850))
                _hourlyViews.value = currentViews

                // Check alerts
                alerts.value.forEach { alert ->
                    if (!alert.isTriggered) {
                        val ticker = updated[alert.symbol.uppercase()]
                        if (ticker != null) {
                            val triggered = when (alert.condition.lowercase()) {
                                "above" -> ticker.price >= alert.targetPrice
                                "below" -> ticker.price <= alert.targetPrice
                                else -> false
                            }
                            if (triggered) {
                                repository.triggerAlert(alert.id, alert.symbol, alert.condition, ticker.price)
                                _toastNotification.value = "🔔 Price Alert: ${alert.symbol} is now $${String.format("%.2f", ticker.price)}!"
                            }
                        }
                    }
                }
            }
        }
    }

    // Toggle specific Web3 check
    fun testWalletCheck(addr: String) {
        viewModelScope.launch {
            if (addr.length < 8) {
                _walletCheckResult.value = "❌ Address too short. Enter a valid Web3 hexadecimal wallet address."
                return@launch
            }
            repository.addLog("SYNC", "Querying Base and Scroll explorer APIs for address $addr...")
            delay(1200)
            val isEligible = Random.nextBoolean()
            if (isEligible) {
                val reward = Random.nextInt(120, 650)
                _walletCheckResult.value = "🎉 WALLET ELIGIBLE! Found 1 active reward claim: Base Swaps Season. Claimable Amount: ~$reward USDT equivalent."
                repository.addLog("SYNC", "Claimable eligibility confirmed: $reward USDT for $addr")
            } else {
                _walletCheckResult.value = "ℹ️ NOT ELIGIBLE yet on scanned lists. Check again soon or finish remaining testnet checklist details."
                repository.addLog("SYNC", "No claim records found for address $addr on Scroll / Linea.")
            }
        }
    }

    // Insert new Web3 airdrop proposal
    fun insertAirdrop(airdrop: Web3Airdrop) {
        viewModelScope.launch {
            repository.insertAirdrop(airdrop)
        }
    }

    // Toggling room completion checkboxes for Web3 checklists
    fun toggleAirdropStatus(airdrop: Web3Airdrop) {
        viewModelScope.launch {
            val nextStatus = when (airdrop.status) {
                "not_started" -> "in_progress"
                "in_progress" -> "completed"
                else -> "not_started"
            }
            val desc = when (nextStatus) {
                "in_progress" -> "Started tasks for ${airdrop.name}"
                "completed" -> "Completed all task parameters for ${airdrop.name}! Sent to Cryptals ledger sync."
                else -> "Reset ${airdrop.name} progress"
            }
            repository.addLog("SYNC", desc)
            repository.updateAirdrop(airdrop.copy(status = nextStatus))
        }
    }

    // Creating lists
    fun createRealEstatePropertyFromWizard() {
        viewModelScope.launch {
            val bedNum = listBedrooms.value.toIntOrNull() ?: 3
            val priceVal = listPrice.value.toDoubleOrNull() ?: 200000.0
            val titleText = if (listTitle.value.isNotBlank()) listTitle.value else "Suburban ${listType.value} development"
            val descText = if (listDescription.value.isNotBlank()) listDescription.value else "High end development with superb amenities, 24/7 solar backup grid, luxury finishings, high ROI projection."

            val prop = RealEstateProperty(
                ownerUserId = 1005,
                title = titleText,
                city = listCity.value,
                type = listType.value,
                bedrooms = bedNum,
                price = priceVal,
                description = descText,
                status = "pending",
                listingFeePaid = false
            )
            val id = repository.insertProperty(prop)
            selectedPropertyForPayment.value = prop.copy(id = id)

            // Clear inputs
            listTitle.value = ""
            listDescription.value = ""
        }
    }

    // Simulate list checkout fee payment
    fun executeSimulatedPayment(property: RealEstateProperty) {
        viewModelScope.launch {
            repository.addLog("PAYMENT", "Initiating payment invoice for '${property.title}' ($20 USDT listing fee via @CryptoBot TRC-20)...")
            delay(1500)
            repository.payListingFee(property.id)
            selectedPropertyForPayment.value = null
            _toastNotification.value = "✅ Successful Listing! Prop is now broadcasting live on Forecast Channels."
        }
    }

    // Manage Alerts Setting
    fun addCryptoAlert(symbol: String, condition: String, priceStr: String) {
        viewModelScope.launch {
            val target = priceStr.toDoubleOrNull()
            if (target == null || target <= 0) {
                _toastNotification.value = "❌ Invalid target price point."
                return@launch
            }
            val alert = CryptoAlert(
                userId = 2026,
                symbol = symbol.uppercase(),
                condition = condition,
                targetPrice = target,
                isTriggered = false
            )
            repository.insertAlert(alert)
        }
    }

    fun removeAlert(id: Long) {
        viewModelScope.launch {
            repository.deleteAlert(id)
        }
    }

    // User Simulation actions
    fun configureMockTokenAuth() {
        viewModelScope.launch {
            val user = UserAccount(
                userId = 2026117,
                username = "CryptalsPro_Member",
                firstName = "Chief Analyst",
                vipStatus = "crypto_vip",
                vipExpiresAt = System.currentTimeMillis() + (86400000L * 30),
                isLoggedIn = true
            )
            repository.insertUser(user)
            repository.addLog("AUTH", "🔑 Unified login established. Initialized security session key 080b6d97")
        }
    }

    fun logoutMockUser() {
        viewModelScope.launch {
            activeUser.value?.let { current ->
                repository.insertUser(current.copy(isLoggedIn = false))
                repository.addLog("AUTH", "Logged out. Authentication session closed.")
            }
        }
    }
}

class CryptalsViewModelFactory(private val repository: CryptalsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CryptalsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CryptalsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
