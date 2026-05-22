package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*

// Style Constants for Cryptals Cyber theme
val ThemeDarkBg = Color(0xFF030A16)
val ThemeCardBg = Color(0xFF091629)
val ThemeCyan = Color(0xFF00FFCC)
val ThemeBlue = Color(0xFF33CCFF)
val ThemeGreen = Color(0xFF39FF14)
val ThemeRed = Color(0xFFFF3366)
val ThemeAmber = Color(0xFFFFB300)
val ThemeWhite = Color(0xFFE5EEFF)
val ThemeGray = Color(0xFF6B809E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptalsApp(viewModel: CryptalsViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()
    val alertLogs by viewModel.recentLogs.collectAsStateWithLifecycle()
    val toastMsg by viewModel.toastNotification.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Trigger platform synchronization on load or alerts
    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            android.widget.Toast.makeText(context, toastMsg, android.widget.Toast.LENGTH_LONG).show()
            viewModel.clearToast()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeDarkBg)
    ) {
        val isWide = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Adaptive Side Navigation for Widescreen (Desktop/Tablet) Layout
            if (isWide) {
                NavigationRailComponent(
                    currentTab = currentTab,
                    onSelectTab = { viewModel.selectTab(it) },
                    activeUser = activeUser,
                    onLogin = { viewModel.configureMockTokenAuth() },
                    onLogout = { viewModel.logoutMockUser() }
                )
            }

            // Main Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "CRYPTALS FORECAST NETWORK",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        letterSpacing = 2.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = ThemeCyan
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ThemeBlue.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "NODE LIVE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeBlue,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            },
                            actions = {
                                if (activeUser != null) {
                                    IconButton(
                                        onClick = { viewModel.logoutMockUser() },
                                        modifier = Modifier.testTag("app_logout_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ExitToApp,
                                            contentDescription = "Sync Logout",
                                            tint = ThemeRed
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.configureMockTokenAuth() },
                                        colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .height(34.dp)
                                            .testTag("app_login_btn")
                                    ) {
                                        Text(
                                            "CONNECT SECURE",
                                            color = Color.Black,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = ThemeCardBg,
                                titleContentColor = ThemeWhite
                            )
                        )
                    },
                    bottomBar = {
                        // Adaptive Bottom Navigation for Mobile Layout
                        if (!isWide) {
                            MobileBottomBarComponent(
                                currentTab = currentTab,
                                onSelectTab = { viewModel.selectTab(it) }
                            )
                        }
                    },
                    containerColor = ThemeDarkBg
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                            },
                            label = "TabTransition"
                        ) { targetTab ->
                            when (targetTab) {
                                MainTab.ANALYTICS -> AnalyticsDashboardScreen(viewModel)
                                MainTab.CRYPTO_BOT -> CryptoBotScreen(viewModel)
                                MainTab.WEB3_BOT -> Web3BotScreen(viewModel)
                                MainTab.REALESTATE_BOT -> RealEstateScreen(viewModel)
                                MainTab.SYNC_TERMINAL -> SyncTerminalLogsScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Side Navigation Component for Desktop/Tablet Viewports
@Composable
fun NavigationRailComponent(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    activeUser: UserAccount?,
    onLogin: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(220.dp)
            .fillMaxHeight()
            .background(ThemeCardBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "CRYPTALS V3.5",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = ThemeCyan,
            letterSpacing = 1.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        val navItems = listOf(
            MainTabItem(MainTab.ANALYTICS, "Dashboard", "📊"),
            MainTabItem(MainTab.CRYPTO_BOT, "Crypto Bot", "📈"),
            MainTabItem(MainTab.WEB3_BOT, "Web3 Desk", "🪂"),
            MainTabItem(MainTab.REALESTATE_BOT, "Lister RWA", "🏡"),
            MainTabItem(MainTab.SYNC_TERMINAL, "Node Syncs", "⚡")
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            navItems.forEach { item ->
                val isSelected = currentTab == item.tab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) ThemeDarkBg else Color.Transparent)
                        .clickable { onSelectTab(item.tab) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.emoji,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Text(
                        text = item.label,
                        color = if (isSelected) ThemeCyan else ThemeWhite,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Divider(color = ThemeGray.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))

        // Session Account Status in Sidebar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(ThemeDarkBg)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = "ACTIVE TERMINAL",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ThemeGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (activeUser != null) {
                    Text(
                        text = "@${activeUser.username}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "VIP PRO EXPIRED",
                        fontSize = 9.sp,
                        color = ThemeAmber,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    Text(
                        text = "GUEST_SESSION",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeRed,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("LOGIN KEY", color = ThemeCyan, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// Mobile Bottom Bar component
@Composable
fun MobileBottomBarComponent(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = ThemeCardBg,
        modifier = Modifier.navigationBarsPadding(),
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            MainTabItem(MainTab.ANALYTICS, "Stats", "📊"),
            MainTabItem(MainTab.CRYPTO_BOT, "Crypto", "📈"),
            MainTabItem(MainTab.WEB3_BOT, "Web3", "🪂"),
            MainTabItem(MainTab.REALESTATE_BOT, "Lister", "🏡"),
            MainTabItem(MainTab.SYNC_TERMINAL, "Node", "⚡")
        )

        navItems.forEach { item ->
            val isSelected = currentTab == item.tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                    Text(text = item.emoji, fontSize = 20.sp)
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) ThemeCyan else ThemeGray
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ThemeCyan,
                    selectedTextColor = ThemeCyan,
                    unselectedIconColor = ThemeGray,
                    unselectedTextColor = ThemeGray,
                    indicatorColor = ThemeDarkBg
                )
            )
        }
    }
}

data class MainTabItem(
    val tab: MainTab,
    val label: String,
    val emoji: String
)

// TAB 1: Real-time Analytics Dashboard View
@Composable
fun AnalyticsDashboardScreen(viewModel: CryptalsViewModel) {
    val members by viewModel.memberCount.collectAsStateWithLifecycle()
    val rate by viewModel.vipConversionRate.collectAsStateWithLifecycle()
    val views by viewModel.hourlyViews.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header & Brief Goal indicator
        Column {
            Text(
                text = "Cryptals Funnel analytics",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = ThemeWhite
            )
            Text(
                text = "Real-time metrics tracking channel, VIP conversions, and active listings.",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeGray
            )
        }

        // Row 1: High Level Numbers Layout (Asymmetric Multi-column Grid)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(110.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("TOTAL SUBSCRIBERS", fontSize = 10.sp, color = ThemeGray, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format("%,d", members),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = ThemeCyan
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE RISING",
                            fontSize = 9.sp,
                            color = ThemeGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 3.dp),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text("Goal Milestone: 5,000 users", fontSize = 9.sp, color = ThemeGray)
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(110.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("CONVERSION RATIO", fontSize = 10.sp, color = ThemeGray, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "${rate}%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = ThemeBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "▲ 0.3%",
                            fontSize = 10.sp,
                            color = ThemeGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                    Text("Target: 2.0% for 4.6k revenue", fontSize = 9.sp, color = ThemeGray)
                }
            }
        }

        // Big Rich Interactive Canvas Line Chart: Subscriber Growth Over Time
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "CONVERSION FUNNEL ENGINE TRAFFIC",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = ThemeGreyText(),
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Member Growth (3200 to $members)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeWhite
                    )
                    Text(
                        "7 Period Trend",
                        fontSize = 11.sp,
                        color = ThemeCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Line draw area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    val growthData = listOf(3200f, 3500f, 3850f, 4100f, 4400f, 4750f, members.toFloat())
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val maxPointsVal = 5000f
                        val minPointsVal = 3000f
                        val valueRange = maxPointsVal - minPointsVal

                        val path = Path()
                        val fillPath = Path()

                        val stepX = width / (growthData.size - 1)

                        growthData.forEachIndexed { index, value ->
                            val x = index * stepX
                            val normalizedValue = (value - minPointsVal) / valueRange
                            val y = height - (normalizedValue * height)

                            if (index == 0) {
                                path.moveTo(x, y)
                                fillPath.moveTo(x, height)
                                fillPath.lineTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }

                            if (index == growthData.size - 1) {
                                fillPath.lineTo(x, height)
                                fillPath.close()
                            }
                        }

                        // Shading underlying area
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(ThemeCyan.copy(alpha = 0.28f), Color.Transparent)
                            )
                        )

                        // Main curve
                        drawPath(
                            path = path,
                            color = ThemeCyan,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )

                        // Highlight latest coordinate circle
                        val lastNorm = (growthData.last() - minPointsVal) / valueRange
                        val lastY = height - (lastNorm * height)
                        drawCircle(
                            color = ThemeWhite,
                            radius = 6.dp.toPx(),
                            center = Offset(width, lastY)
                        )
                        drawCircle(
                            color = ThemeCyan,
                            radius = 4.dp.toPx(),
                            center = Offset(width, lastY)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("May 10", fontSize = 10.sp, color = ThemeGray)
                    Text("May 14", fontSize = 10.sp, color = ThemeGray)
                    Text("May 18", fontSize = 10.sp, color = ThemeGray)
                    Text("Today (Live)", fontSize = 10.sp, color = ThemeCyan, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Views bar chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "REAL-TIME LOGIC TRAFFIC VOLUME (HOURLY)",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ThemeGray
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barSpacing = 4.dp.toPx()
                        val barCount = views.size
                        val barWidth = (size.width - (barSpacing * (barCount - 1))) / barCount
                        val maxViews = 1000f

                        views.forEachIndexed { i, value ->
                            val left = i * (barWidth + barSpacing)
                            val barHeight = (value / maxViews) * size.height
                            val top = size.height - barHeight
                            drawRoundRect(
                                color = ThemeBlue.copy(alpha = if (i == barCount - 1) 1.0f else 0.45f),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Hourly activity on @CryptalsForecast showing robust engagement stats.",
                    fontSize = 11.sp,
                    color = ThemeGray
                )
            }
        }

        // Funnel Target breakdown & revenue details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "FUNNEL INCOME PROJECTIONS (5,000 MEMBERS)",
                    fontSize = 12.sp,
                    color = ThemeCyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1. Cryptals Crypto (/vip access $19/mo)", fontSize = 13.sp, color = ThemeWhite)
                    Text("$1,900/mo", fontWeight = FontWeight.Bold, color = ThemeGreen, fontFamily = FontFamily.Monospace)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("2. Sponsored updates (2x at $300)", fontSize = 13.sp, color = ThemeWhite)
                    Text("$600/mo", fontWeight = FontWeight.Bold, color = ThemeGreen, fontFamily = FontFamily.Monospace)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("3. Real Estate Referral Comms (3% / $50k asset)", fontSize = 13.sp, color = ThemeWhite)
                    Text("$1,500/mo", fontWeight = FontWeight.Bold, color = ThemeGreen, fontFamily = FontFamily.Monospace)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("4. Web2/Web3 Project listings & reviews", fontSize = 13.sp, color = ThemeWhite)
                    Text("$600/mo", fontWeight = FontWeight.Bold, color = ThemeGreen, fontFamily = FontFamily.Monospace)
                }

                Divider(color = ThemeGray.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PROSPECTIVE TOTAL REVENUE", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ThemeWhite)
                    Text(
                        "$4,600 / mo",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ThemeCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

// TAB 2: Cryptals Crypto Screen (Watches, Candlestick interactive, Alert Manager)
@Composable
fun CryptoBotScreen(viewModel: CryptalsViewModel) {
    val tickers by viewModel.marketTickers.collectAsStateWithLifecycle()
    val activeAlerts by viewModel.alerts.collectAsStateWithLifecycle()

    var coinSymbolInput by remember { mutableStateOf("BTC") }
    var priceTargetInput by remember { mutableStateOf("70000") }
    var alertCondition by remember { mutableStateOf("Above") } // Above, Below

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Cryptals Crypto Signal Engine",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ThemeWhite
            )
            Text(
                text = "Simulated `/price` watch, candlestick analysis, and instant price event triggers.",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeGray
            )
        }

        // Live prices listing
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "MARKET WATCHSTREAM (AUTO TICKING)",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = ThemeCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                tickers.values.forEach { ticker ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(ticker.symbol, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ThemeWhite)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ticker.name, fontSize = 12.sp, color = ThemeGray)
                            }
                            Text("Cap: ${ticker.marketCap}", fontSize = 10.sp, color = ThemeGray)
                        }

                        // Drawing minor sparkline in row
                        Box(
                            modifier = Modifier
                                .width(70.dp)
                                .height(26.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val min = ticker.sparkline.minOrNull() ?: 0f
                                val max = ticker.sparkline.maxOrNull() ?: 1f
                                val range = if (max == min) 1f else max - min
                                val stepX = size.width / (ticker.sparkline.size - 1)
                                val path = Path()
                                ticker.sparkline.forEachIndexed { i, pt ->
                                    val x = i * stepX
                                    val y = size.height - ((pt - min) / range * size.height)
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(
                                    path = path,
                                    color = if (ticker.change24h >= 0) ThemeGreen else ThemeRed,
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$${String.format("%,.2f", ticker.price)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = ThemeWhite,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = if (ticker.change24h >= 0) "+${ticker.change24h}%" else "${ticker.change24h}%",
                                color = if (ticker.change24h >= 0) ThemeGreen else ThemeRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Divider(color = ThemeGray.copy(alpha = 0.1f))
                }
            }
        }

        // Gorgeous drawn CandleStick Charts
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "BTC/USDT CANDLESTICK TIMEFRAME",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = ThemeGray
                        )
                        Text("Interactive Technicals (4H)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ThemeWhite)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ThemeGreen.copy(alpha = 0.1f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("BULLISH MACD", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = ThemeGreen, fontFamily = FontFamily.Monospace)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val spacing = 12.dp.toPx()
                        val cardCount = 12
                        val candleWidth = (size.width - (spacing * (cardCount - 1))) / cardCount

                        // List of mock candle structures (high, low, open, close)
                        val candles = listOf(
                            Pair(120f, 40f), Pair(100f, 60f), Pair(80f, 50f), Pair(90f, 20f),
                            Pair(110f, 75f), Pair(130f, 100f), Pair(140f, 95f), Pair(120f, 85f),
                            Pair(110f, 60f), Pair(130f, 100f), Pair(145f, 115f), Pair(150f, 125f)
                        )

                        candles.forEachIndexed { i, item ->
                            val x = i * (candleWidth + spacing)
                            val high = item.first
                            val low = item.second
                            val isGreen = high > low

                            val openVal = if (isGreen) low + (high - low) * 0.2f else high - (high - low) * 0.2f
                            val closeVal = if (isGreen) high - (high - low) * 0.2f else low + (high - low) * 0.2f

                            val topY = size.height - (if (isGreen) closeVal else openVal) / 160f * size.height
                            val bottomY = size.height - (if (isGreen) openVal else closeVal) / 160f * size.height
                            val highY = size.height - high / 160f * size.height
                            val lowY = size.height - low / 160f * size.height

                            val colorCandle = if (isGreen) ThemeGreen else ThemeRed

                            // Draw wick
                            drawLine(
                                color = colorCandle,
                                start = Offset(x + candleWidth / 2, highY),
                                end = Offset(x + candleWidth / 2, lowY),
                                strokeWidth = 2f
                            )

                            // Draw body
                            drawRect(
                                color = colorCandle,
                                topLeft = Offset(x, topY),
                                size = Size(candleWidth, (bottomY - topY).coerceAtLeast(4f))
                            )
                        }
                    }
                }
            }
        }

        // Price Alert Generator (Bot /alerts command equivalent)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "SET ACTIVE PRICE ALERT (/alerts)",
                    fontSize = 12.sp,
                    color = ThemeCyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Symbol
                    var expandedSymbol by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = coinSymbolInput,
                            onValueChange = { coinSymbolInput = it.uppercase() },
                            label = { Text("TOKEN") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ThemeWhite,
                                unfocusedTextColor = ThemeWhite,
                                focusedBorderColor = ThemeCyan,
                                unfocusedBorderColor = ThemeGray,
                                focusedLabelColor = ThemeCyan,
                                unfocusedLabelColor = ThemeGray
                            ),
                            placeholder = { Text("BTC", color = ThemeGray) },
                            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                            modifier = Modifier.testTag("alert_symbol_field")
                        )
                    }

                    // Condition Options
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedButton(
                            onClick = { alertCondition = if (alertCondition == "Above") "Below" else "Above" },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ThemeCyan),
                            border = BorderStroke(1.dp, ThemeGray),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .height(56.dp)
                        ) {
                            Text(
                                text = "IF PRICE IS [ ${alertCondition.uppercase()} ]",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("condition_select_btn")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = priceTargetInput,
                    onValueChange = { priceTargetInput = it },
                    label = { Text("Target Price ($ USD)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ThemeWhite,
                        unfocusedTextColor = ThemeWhite,
                        focusedBorderColor = ThemeCyan,
                        unfocusedBorderColor = ThemeGray,
                        focusedLabelColor = ThemeCyan,
                        unfocusedLabelColor = ThemeGray
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alert_target_field")
                )

                Button(
                    onClick = {
                        viewModel.addCryptoAlert(coinSymbolInput, alertCondition, priceTargetInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("alert_submit_btn")
                ) {
                    Text(
                        text = "SET ACTIVE PRICE SENSOR",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // List Active DB Alerts
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "ACTIVE TELEGRAM SENSOR ALERTS",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = ThemeGray,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (activeAlerts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No active price target alerts set yet.",
                            color = ThemeGray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    activeAlerts.forEach { alert ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = alert.symbol,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemeWhite,
                                        fontSize = 15.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(
                                                if (alert.condition.lowercase() == "above") ThemeGreen.copy(alpha = 0.15f)
                                                else ThemeRed.copy(alpha = 0.15f)
                                            )
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = alert.condition.uppercase(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (alert.condition.lowercase() == "above") ThemeGreen else ThemeRed
                                        )
                                    }
                                }
                                Text("Target limit: $${String.format("%,.2f", alert.targetPrice)}", fontSize = 12.sp, color = ThemeGray)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (alert.isTriggered) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ThemeGreen.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("TRIGGERED", fontSize = 10.sp, color = ThemeGreen, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(ThemeBlue.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("ACTIVE SCAN", fontSize = 10.sp, color = ThemeBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { viewModel.removeAlert(alert.id) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove alert",
                                        tint = ThemeRed.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                        Divider(color = ThemeGray.copy(alpha = 0.1f))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

// TAB 3: Web3 Active Airdrops Tracker screen
@Composable
fun Web3BotScreen(viewModel: CryptalsViewModel) {
    val airdrops by viewModel.airdrops.collectAsStateWithLifecycle()
    val walletResult by viewModel.walletCheckResult.collectAsStateWithLifecycle()
    var walletAddressInput by remember { mutableStateOf("") }

    var showSubmitProjectDialog by remember { mutableStateOf(false) }
    var submitProjectName by remember { mutableStateOf("") }
    var submitChain by remember { mutableStateOf("Scroll") }
    var submitReward by remember { mutableStateOf("$400 - $900") }
    var submitDesc by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Cryptals Web3 Alpha Desk",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ThemeWhite
            )
            Text(
                text = "Track high-intent airdrop farming checklists, check wallet eligibility, and submit new launch proposals.",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeGray
            )
        }

        // Web3 Multi-chain Eligibility checker widget
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌐", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "AIRDROP WALLET ELIGIBILITY CHECKER (/checkwallet)",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ThemeCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedTextField(
                    value = walletAddressInput,
                    onValueChange = { walletAddressInput = it },
                    label = { Text("EVM or Solana Wallet Destination Key") },
                    placeholder = { Text("e.g. 0x71C7656...547a") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = ThemeWhite,
                        unfocusedTextColor = ThemeWhite,
                        focusedBorderColor = ThemeCyan,
                        unfocusedBorderColor = ThemeGray,
                        focusedLabelColor = ThemeCyan,
                        unfocusedLabelColor = ThemeGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wallet_search_field")
                )

                Button(
                    onClick = { viewModel.testWalletCheck(walletAddressInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = ThemeBlue),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("wallet_search_btn")
                ) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Scan APIs", tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SCAN ELIGIBILITY LEDGERS", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (walletResult != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(ThemeDarkBg)
                            .padding(12.dp)
                            .testTag("wallet_search_result")
                    ) {
                        Text(
                            text = walletResult!!,
                            color = ThemeWhite,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Checklist of Web3 airdrops
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "ACTIVE AIRDROP CHECKLISTS (/airdrop)",
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = ThemeGray
            )

            Button(
                onClick = { showSubmitProjectDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(30.dp)
                    .testTag("prop_sub_btn")
            ) {
                Text("+ SUBMIT LAUNCH", color = ThemeCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        airdrops.forEach { drop ->
            var expanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Section: Checkbox & Name
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (drop.status == "completed") ThemeGreen.copy(alpha = 0.2f)
                                        else ThemeGray.copy(alpha = 0.15f)
                                    )
                                    .clickable { viewModel.toggleAirdropStatus(drop) }
                                    .border(
                                        1.dp,
                                        if (drop.status == "completed") ThemeGreen else ThemeGray,
                                        RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (drop.status == "completed") {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Completed step",
                                        tint = ThemeGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(drop.name, fontWeight = FontWeight.Bold, color = ThemeWhite, fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(ThemeBlue.copy(alpha = 0.15f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(drop.chain.uppercase(), fontSize = 9.sp, color = ThemeBlue, fontFamily = FontFamily.Monospace)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Reward: ${drop.estimatedReward}", fontSize = 11.sp, color = ThemeGray)
                                }
                            }
                        }

                        // Right section: Difficulty tag
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when (drop.difficulty.lowercase()) {
                                        "easy" -> ThemeGreen.copy(alpha = 0.15f)
                                        "medium" -> ThemeAmber.copy(alpha = 0.15f)
                                        else -> ThemeRed.copy(alpha = 0.15f)
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = drop.difficulty.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (drop.difficulty.lowercase()) {
                                    "easy" -> ThemeGreen
                                    "medium" -> ThemeAmber
                                    else -> ThemeRed
                                }
                            )
                        }
                    }

                    // Expanded instructions description
                    if (expanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = ThemeGray.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = drop.description,
                            fontSize = 12.sp,
                            color = ThemeWhite,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Deadline limit: ${drop.deadline}", fontSize = 11.sp, color = ThemeRed)
                            Text(
                                text = when (drop.status) {
                                    "completed" -> "Status: ✅ Claim Sync Finished"
                                    "in_progress" -> "Status: 🛰️ Active Questing"
                                    else -> "Status: 💤 Unbegun"
                                },
                                fontSize = 11.sp,
                                color = ThemeCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Submitter Dialog Drawer
        if (showSubmitProjectDialog) {
            AlertDialog(
                onDismissRequest = { showSubmitProjectDialog = false },
                containerColor = ThemeCardBg,
                title = {
                    Text(
                        "SUBMIT LAUNCH INTEGRATION",
                        color = ThemeCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Provide your active Web3 launch proposal detailing native rewards. Forwarding setup with @CryptalsForecast admins.",
                            fontSize = 12.sp,
                            color = ThemeWhite
                        )
                        OutlinedTextField(
                            value = submitProjectName,
                            onValueChange = { submitProjectName = it },
                            label = { Text("Project Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = submitChain,
                            onValueChange = { submitChain = it },
                            label = { Text("Chain Target") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = submitDesc,
                            onValueChange = { submitDesc = it },
                            label = { Text("Airdrop Checklist Formula") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (submitProjectName.isNotBlank()) {
                                viewModel.insertAirdrop(
                                    Web3Airdrop(
                                        name = submitProjectName,
                                        chain = submitChain,
                                        difficulty = "Medium",
                                        estimatedReward = submitReward,
                                        deadline = "2026-09-01",
                                        description = submitDesc,
                                        status = "not_started"
                                    )
                                )
                            }
                            showSubmitProjectDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan)
                    ) {
                        Text("SUBMIT FOR AUDIT", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSubmitProjectDialog = false }) {
                        Text("CANCEL", color = ThemeGray)
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

// TAB 4: Real Estate marketplace / listing engine (Lister RWA)
@Composable
fun RealEstateScreen(viewModel: CryptalsViewModel) {
    val items by viewModel.properties.collectAsStateWithLifecycle()
    val checkPendingItem by viewModel.selectedPropertyForPayment.collectAsStateWithLifecycle()

    var filterCity by remember { mutableStateOf("ALL") } // ALL, Lagos, Abuja, Accra
    var searchKeyword by remember { mutableStateOf("") }
    var showActiveWizardDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Cryptals RealEstate Market",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ThemeWhite
            )
            Text(
                text = "Browse physical fractionable RWA property listings, submit assets (/list wizard), and pay channels broadcast fees.",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeGray
            )
        }

        // Active checkout trigger drawer if there is a pending payment invoice
        if (checkPendingItem != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("payment_invoice_card"),
                colors = CardDefaults.cardColors(containerColor = ThemeAmber.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, ThemeAmber),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚠️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "PENDING PAYMENT INVOICE CREATED (/pay listing)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ThemeAmber
                        )
                    }

                    Text(
                        text = "Asset: '${checkPendingItem!!.title}' in ${checkPendingItem!!.city}\nPrice: $${String.format("%,.0f", checkPendingItem!!.price)}\nListing Admin Fee Required: $20 USDT TRC-20",
                        fontSize = 12.sp,
                        color = ThemeWhite,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 18.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.executeSimulatedPayment(checkPendingItem!!) },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeGreen),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("invoice_confirm_pay")
                        ) {
                            Text("PAY $20 USDT VIA CRYPTOBOT", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.selectedPropertyForPayment.value = null },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ThemeRed),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, ThemeRed),
                            modifier = Modifier
                                .height(38.dp)
                        ) {
                            Text("CLEAR", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Search and Filter controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchKeyword,
                onValueChange = { searchKeyword = it },
                label = { Text("Search city, description...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ThemeWhite,
                    unfocusedTextColor = ThemeWhite,
                    focusedBorderColor = ThemeCyan,
                    unfocusedBorderColor = ThemeGray,
                    focusedLabelColor = ThemeCyan,
                    unfocusedLabelColor = ThemeGray
                ),
                trailingIcon = { Icon(Icons.Default.Search, tint = ThemeGray, contentDescription = "Lookup") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("market_search_field")
            )

            Button(
                onClick = { showActiveWizardDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("launch_wizard_dialog")
            ) {
                Text("+ /LIST", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        }

        // Horizontal filter tags
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("ALL", "LAGOS", "ABUJA", "ACCRA").forEach { city ->
                val isSelected = filterCity.uppercase() == city.uppercase()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSelected) ThemeCyan else ThemeCardBg)
                        .clickable { filterCity = city }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = city,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.Black else ThemeWhite
                    )
                }
            }
        }

        // Scrollable List of core property items (cross-platform responsiveness - double columns if desktop)
        val filtered = items.filter { prop ->
            (filterCity == "ALL" || prop.city.uppercase() == filterCity.uppercase()) &&
                    (prop.title.contains(searchKeyword, ignoreCase = true) || prop.description.contains(searchKeyword, ignoreCase = true))
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching real estate RWA projects active on current registry.",
                    color = ThemeGray,
                    fontSize = 13.sp
                )
            }
        } else {
            filtered.forEach { prop ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = prop.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = ThemeWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(ThemeCyan.copy(alpha = 0.15f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(prop.city.uppercase(), fontSize = 8.sp, color = ThemeCyan, fontFamily = FontFamily.Monospace)
                                    }
                                }
                                Text("${prop.type} • ${prop.bedrooms} Bedrooms", fontSize = 12.sp, color = ThemeGray)
                            }
                            Text(
                                text = "$${String.format("%,.0f", prop.price)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = ThemeGreen,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = prop.description,
                            fontSize = 12.sp,
                            color = ThemeWhite,
                            lineHeight = 18.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (prop.status == "active") ThemeGreen else ThemeAmber)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (prop.status == "active") "Active Channel broadcast" else "Pending VIP Verification",
                                    fontSize = 11.sp,
                                    color = if (prop.status == "active") ThemeGreen else ThemeAmber
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.selectedPropertyForPayment.value = prop
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (prop.listingFeePaid) ThemeBlue.copy(alpha = 0.2f) else ThemeAmber
                                ),
                                shape = RoundedCornerShape(4.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    text = if (prop.listingFeePaid) "INQUIRE AGENT" else "PAY BROADCAST FEE",
                                    color = if (prop.listingFeePaid) ThemeBlue else Color.Black,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Multi-Step /list wizard dialog as outlined in PDF!
        if (showActiveWizardDialog) {
            var currentWizardStep by remember { mutableStateOf(1) } // Steps 1 to 5

            val inputCity by viewModel.listCity.collectAsStateWithLifecycle()
            val inputType by viewModel.listType.collectAsStateWithLifecycle()
            val inputBedrooms by viewModel.listBedrooms.collectAsStateWithLifecycle()
            val inputPrice by viewModel.listPrice.collectAsStateWithLifecycle()
            val inputTitle by viewModel.listTitle.collectAsStateWithLifecycle()
            val inputDescription by viewModel.listDescription.collectAsStateWithLifecycle()

            AlertDialog(
                onDismissRequest = { showActiveWizardDialog = false },
                containerColor = ThemeCardBg,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "REALESTATE /LIST WIZARD",
                            color = ThemeCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text("Step $currentWizardStep/5", fontSize = 12.sp, color = ThemeGray)
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when (currentWizardStep) {
                            1 -> {
                                Text("Select the primary African city location for this real estate listing:", fontSize = 12.sp, color = ThemeWhite)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Lagos", "Abuja", "Accra").forEach { city ->
                                        val isSelected = inputCity == city
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) ThemeCyan else ThemeDarkBg)
                                                .clickable { viewModel.listCity.value = city }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(city, color = if (isSelected) Color.Black else ThemeWhite, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            2 -> {
                                Text("Select the structural asset category:", fontSize = 12.sp, color = ThemeWhite)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Apartment", "House", "Land", "Office").forEach { type ->
                                        val isSelected = inputType == type
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isSelected) ThemeCyan else ThemeDarkBg)
                                                .clickable { viewModel.listType.value = type }
                                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Text(type, color = if (isSelected) Color.Black else ThemeWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                            3 -> {
                                Text("Input the total bedroom count (Enter 0 for land/offices):", fontSize = 12.sp, color = ThemeWhite)
                                OutlinedTextField(
                                    value = inputBedrooms,
                                    onValueChange = { viewModel.listBedrooms.value = it },
                                    label = { Text("Bedrooms Count") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            4 -> {
                                Text("Set your asset price in USD ($ equivalent):", fontSize = 12.sp, color = ThemeWhite)
                                OutlinedTextField(
                                    value = inputPrice,
                                    onValueChange = { viewModel.listPrice.value = it },
                                    label = { Text("Price ($)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            5 -> {
                                Text("Provide a public title name and descriptive particulars for buyers:", fontSize = 12.sp, color = ThemeWhite)
                                OutlinedTextField(
                                    value = inputTitle,
                                    onValueChange = { viewModel.listTitle.value = it },
                                    label = { Text("Title Heading") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = inputDescription,
                                    onValueChange = { viewModel.listDescription.value = it },
                                    label = { Text("Full Description Specifications") },
                                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = ThemeWhite, focusedLabelColor = ThemeCyan, focusedBorderColor = ThemeCyan),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (currentWizardStep < 5) {
                                currentWizardStep++
                            } else {
                                viewModel.createRealEstatePropertyFromWizard()
                                showActiveWizardDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan)
                    ) {
                        Text(
                            text = if (currentWizardStep < 5) "CONTINUE" else "FINALIZE LISTING",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    if (currentWizardStep > 1) {
                        TextButton(onClick = { currentWizardStep-- }) {
                            Text("BACK", color = ThemeWhite)
                        }
                    } else {
                        TextButton(onClick = { showActiveWizardDialog = false }) {
                            Text("CANCEL", color = ThemeGray)
                        }
                    }
                }
            )
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

// TAB 5: Sync Logs & Terminal node screens (Node terminal webhooks)
@Composable
fun SyncTerminalLogsScreen(viewModel: CryptalsViewModel) {
    val logs by viewModel.recentLogs.collectAsStateWithLifecycle()
    val activeUser by viewModel.activeUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Cryptals Unified synchronization Hub",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ThemeWhite
            )
            Text(
                text = "Secure authentication configurations and realtime cloud synchronized webhooks events streams.",
                style = MaterialTheme.typography.bodyMedium,
                color = ThemeGray
            )
        }

        // Account Auth Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "SECURE PROTOCOL ACCOUNT REGISTRY",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ThemeCyan
                )

                val user = activeUser
                if (user != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("PROFILE ID: ${user.userId}", fontSize = 13.sp, color = ThemeWhite, fontFamily = FontFamily.Monospace)
                            Text("TG USER: @${user.username}", fontSize = 13.sp, color = ThemeWhite, fontWeight = FontWeight.Bold)
                            Text("Access level: Crypto & Web3 VIP Pro Access", fontSize = 11.sp, color = ThemeGreen)
                        }
                        Button(
                            onClick = { viewModel.logoutMockUser() },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeRed),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("CLOSE KEY", fontSize = 11.sp)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Guest Mode: Secure remote synchronization terminal inactive.", fontSize = 13.sp, color = ThemeGray)
                        Button(
                            onClick = { viewModel.configureMockTokenAuth() },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemeCyan),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp)
                        ) {
                            Text("INITIATE REMOTE CONSOLE SECURE LINK", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Webhooks list stream (Monospace Green console layout!)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            border = BorderStroke(1.5.dp, ThemeCyan.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(ThemeGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "LIVE WEBHOOK TERMINAL STREAM",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = ThemeCyan
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ThemeCyan.copy(alpha = 0.15f))
                            .clickable { viewModel.logoutMockUser(); viewModel.configureMockTokenAuth() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("RESET CONSOLE", fontSize = 8.sp, color = ThemeCyan, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (logs.isEmpty()) {
                            Text(
                                ">> [node] Idle. Awaiting incoming transactions & alerts triggers...",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = ThemeGray
                            )
                        } else {
                            logs.forEach { log ->
                                val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "[$timeStr] >> ",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = ThemeGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${log.type}: ${log.message}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = when (log.type) {
                                            "PAYMENT" -> ThemeGreen
                                            "ALERT_TRIGGER" -> ThemeRed
                                            "NEW_PROPERTY" -> ThemeBlue
                                            "AUTH" -> ThemeCyan
                                            else -> ThemeWhite
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun ThemeGreyText(): Color {
    return ThemeGray
}
