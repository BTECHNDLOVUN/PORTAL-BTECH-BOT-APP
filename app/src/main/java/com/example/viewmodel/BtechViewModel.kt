package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BtechPreferencesRepository
import com.example.model.AllowedSymbolConfig
import com.example.model.AuthErrorClassifier
import com.example.model.AuthFailureReason
import com.example.model.BrokerCatalog
import com.example.model.BrokerSymbolResolver
import com.example.model.BtechAppNotification
import com.example.model.BubbleGlowStyle
import com.example.model.DiscoveredBrokerCatalog
import com.example.model.ExecutionStepLog
import com.example.model.NavStyle
import com.example.model.NotificationCategory
import com.example.model.PlatformType
import com.example.model.RobotScheduleConfig
import com.example.model.SavedAccount
import com.example.model.SimulatedSignalRequest
import com.example.model.TradeChannelSignal
import com.example.model.TradeDirection
import com.example.service.BtechNotificationHelper
import com.example.service.BtechOverlayService
import com.example.service.FloatingOverlayMonitor
import com.example.service.OverlayActionEvent
import com.example.service.OverlayStateBus
import com.example.service.RobotScheduleManager
import com.example.webterminal.WebTerminalEngine
import com.example.webterminal.WebTerminalStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppUiState(
    val hasRobot: Boolean = false,
    val isRunning: Boolean = false,
    val botName: String = "BTECH SCALPER V2.3",
    val botOwner: String = "Bee Blessings",
    val allowedSymbols: List<AllowedSymbolConfig> = emptyList(),
    val symbolTabIndex: Int = 1, // 0 = All Symbols, 1 = Allowed Symbols
    val editingSymbol: String? = null,
    val selectedBroker: String = "JustMarkets",
    val selectedPlatform: PlatformType = PlatformType.MT5,
    val loginInput: String = "",
    val passwordInput: String = "",
    val selectedServerId: String = "jm-live",
    val mt5ServerInput: String = "JustMarkets-Live",
    val mt4ServerInput: String = "",
    val customTerminalUrl: String = "",
    val savedAccount: SavedAccount? = null,
    val savedAccountsByBroker: Map<String, SavedAccount> = emptyMap(),
    val isAuthBusy: Boolean = false,
    val authDialogSuccess: Boolean = false,
    val authDialogMessage: String? = null,
    val authFailureReason: AuthFailureReason? = null,
    val isDarkTheme: Boolean = false,
    val accentHex: String = "#9138EE",
    val customColors: List<String> = List(16) { "" },
    val navStyle: NavStyle = NavStyle.INDICATOR,
    val bubbleGlowStyle: BubbleGlowStyle = BubbleGlowStyle.AUTO,
    val profileName: String = "BTECH Client",
    val showWebInspector: Boolean = false,
    val showOverlayPermissionPrompt: Boolean = false,
    val showSimulateDialog: Boolean = false,
    val isSimulatingTrade: Boolean = false,
    val logs: List<ExecutionStepLog> = emptyList(),
    val lastStatusDetail: String = "Ready — press Start or Simulate Trade to test.",
    val isBalanceMonitorRunning: Boolean = false,
    val showInAppFloatingOverlay: Boolean = false,
    val accountBalance: String = "—",
    val accountEquity: String = "—",
    val accountFloatingPl: String = "—",
    val balanceUpdatedAt: String = "",
    val balanceStatus: String = "Waiting for Web Terminal",
    val discoveredSymbols: List<String> = emptyList(),
    val isDiscoveringSymbols: Boolean = false,
    val discoveredCatalogsByKey: Map<String, DiscoveredBrokerCatalog> = emptyMap(),
    val toastMessage: String? = null,
    val toastIsError: Boolean = false,
    val autoAdjustMinLot: Boolean = false,
    val autoAdjustMinLotMaxCap: String = "",
    val maxDeviationPoints: Int = 20,
    val bubbleTapOpensApp: Boolean = true,
    val robotSchedule: RobotScheduleConfig = RobotScheduleConfig(),
    val isDeviceOnline: Boolean = true,
    val allowTradingNotifications: Boolean = true,
    val activeRobotAlertsEnabled: Boolean = true,
    val portalApiKey: String = "",
    val notifications: List<BtechAppNotification> = emptyList(),
    val unreadNotificationsCount: Int = 0,
)

private enum class PendingOverlayTarget {
    NONE,
    BOT,
    BALANCE_MONITOR,
}

class BtechViewModel(application: Application) : AndroidViewModel(application) {

    private var pendingOverlayTarget = PendingOverlayTarget.NONE

    private val repo = BtechPreferencesRepository(application)
    val webEngine = WebTerminalEngine.getInstance(application)

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState = _uiState.asStateFlow()

    val webStatus: kotlinx.coroutines.flow.StateFlow<WebTerminalStatus> = webEngine.status

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        BtechNotificationHelper.ensureChannels(getApplication())
        registerConnectivityObserver()
        viewModelScope.launch {
            repo.dataFlow.collectLatest { saved ->
                _uiState.update { state ->
                    state.copy(
                        hasRobot = saved.hasRobot,
                        botName = saved.botName,
                        botOwner = saved.botOwner,
                        allowedSymbols = saved.allowedSymbols,
                        savedAccount = saved.savedAccount,
                        savedAccountsByBroker = saved.savedAccountsByBroker,
                        discoveredCatalogsByKey = saved.discoveredCatalogsByKey,
                        discoveredSymbols = saved.savedAccount?.let { acc ->
                            val key = BrokerSymbolResolver.cacheKey(acc.broker, acc.platform, acc.server)
                            saved.discoveredCatalogsByKey[key]?.symbols.orEmpty()
                        }.orEmpty(),
                        accentHex = saved.accentHex,
                        customColors = saved.customColors,
                        isDarkTheme = saved.isDarkTheme,
                        navStyle = saved.navStyle,
                        bubbleGlowStyle = saved.bubbleGlowStyle,
                        profileName = saved.profileName,
                        loginInput = state.loginInput.ifEmpty {
                            saved.savedAccountsByBroker[state.selectedBroker]?.login ?: ""
                        },
                        customTerminalUrl = state.customTerminalUrl.ifEmpty {
                            saved.savedAccountsByBroker[state.selectedBroker]?.terminalUrl ?: ""
                        },
                        autoAdjustMinLot = saved.autoAdjustMinLot,
                        autoAdjustMinLotMaxCap = saved.autoAdjustMinLotMaxCap,
                        maxDeviationPoints = saved.maxDeviationPoints,
                        bubbleTapOpensApp = saved.bubbleTapOpensApp,
                        robotSchedule = saved.robotSchedule,
                        allowTradingNotifications = saved.allowTradingNotifications,
                        activeRobotAlertsEnabled = saved.activeRobotAlertsEnabled,
                        portalApiKey = saved.portalApiKey,
                        notifications = saved.notificationsHistory,
                        unreadNotificationsCount = saved.notificationsHistory.count { !it.read },
                    )
                }
                syncOverlayMetadata()
                if (saved.hasRobot && saved.robotSchedule.enabled && saved.robotSchedule.mode == com.example.model.RobotScheduleMode.AUTO) {
                    RobotScheduleManager.applySchedule(getApplication(), saved.robotSchedule)
                    if (!OverlayStateBus.snapshot.value.isRunning &&
                        RobotScheduleManager.isCurrentlyWithinWindow(saved.robotSchedule) &&
                        BtechOverlayService.canDrawOverlays(getApplication())
                    ) {
                        startOverlayServiceInternal()
                    }
                }
            }
        }

        viewModelScope.launch {
            OverlayStateBus.snapshot.collectLatest { snap ->
                _uiState.update {
                    it.copy(
                        isRunning = snap.isRunning,
                        isBalanceMonitorRunning = snap.isBalanceMonitorRunning,
                        logs = snap.logs,
                        isSimulatingTrade = snap.isExecuting,
                        lastStatusDetail = snap.statusDetail,
                        accountBalance = snap.accountBalance,
                        accountEquity = snap.accountEquity,
                        accountFloatingPl = snap.accountFloatingPl,
                        balanceUpdatedAt = snap.balanceUpdatedAt,
                        balanceStatus = snap.balanceStatus,
                    )
                }
            }
        }

        viewModelScope.launch {
            OverlayStateBus.actions.collect { event ->
                when (event) {
                    is OverlayActionEvent.StopBotRequested -> stopBot()
                    is OverlayActionEvent.StopBalanceMonitorRequested -> stopFloatingBalanceMonitor()
                    is OverlayActionEvent.RefreshBalanceRequested -> webEngine.pollBalanceOnce()
                    is OverlayActionEvent.SkipTradingChanged -> {
                        if (event.skipTrading) {
                            webEngine.cancelActiveTradeRun(
                                reason = "Skip Trades activated — pending discovery and queued trades cancelled.",
                                markAsStopped = false,
                            )
                        }
                    }
                    is OverlayActionEvent.SimulateTradeRequested -> {
                        val firstSymbol = _uiState.value.allowedSymbols.firstOrNull { it.live }
                            ?: _uiState.value.allowedSymbols.firstOrNull()
                        if (firstSymbol == null) {
                            showToast("Choose an allowed symbol first", isError = true)
                            OverlayStateBus.appendLog("Simulation skipped: no allowed symbol configured.", isError = true)
                        } else {
                            val dir = if (firstSymbol.direction == TradeDirection.SELL) TradeDirection.SELL else TradeDirection.BUY
                            executeSimulatedTrade(
                                SimulatedSignalRequest(
                                    symbol = firstSymbol.symbol,
                                    direction = dir,
                                    lot = firstSymbol.lot,
                                    stopLoss = "",
                                    takeProfit = "",
                                    comment = _uiState.value.botName.trim().ifBlank { "BTECH SCALPER V2.3" },
                                    tradeCount = firstSymbol.trades.toIntOrNull()?.coerceIn(1, 10) ?: 1,
                                    platform = _uiState.value.savedAccount?.platform ?: firstSymbol.platform,
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun syncOverlayMetadata() {
        val state = _uiState.value
        val account = state.savedAccount
        OverlayStateBus.updateSnapshot {
            it.copy(
                botName = state.botName,
                botOwner = state.botOwner,
                serverName = account?.server ?: "Not connected",
                accentHex = state.accentHex,
                isConnected = account?.authenticated == true,
                isDarkTheme = state.isDarkTheme,
                bubbleGlowStyle = state.bubbleGlowStyle,
                autoAdjustMinLot = state.autoAdjustMinLot,
                autoAdjustMinLotMaxCap = state.autoAdjustMinLotMaxCap,
                maxDeviationPoints = state.maxDeviationPoints,
                bubbleTapOpensApp = state.bubbleTapOpensApp,
            )
        }
    }

    fun showToast(message: String, isError: Boolean = false) {
        _uiState.update { it.copy(toastMessage = message, toastIsError = isError) }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun authenticateRobot(key: String, onSuccess: () -> Unit) {
        val trimmed = key.trim()
        if (trimmed.length < 8) {
            showToast("Please enter a valid licence key (8+ characters)", isError = true)
            return
        }
        viewModelScope.launch {
            repo.setRobotConnected(true, trimmed)
            OverlayStateBus.appendLog("EA Licence authenticated: ${trimmed.take(4)}****", isSuccess = true)
            onSuccess()
        }
    }

    fun removeRobot(onRemoved: () -> Unit) {
        stopBot()
        viewModelScope.launch {
            repo.setRobotConnected(false)
            showToast("Robot disconnected and removed")
            onRemoved()
        }
    }

    fun setSymbolTab(index: Int) {
        _uiState.update { it.copy(symbolTabIndex = index) }
    }

    fun startEditingSymbol(symbol: String) {
        _uiState.update { it.copy(editingSymbol = symbol) }
    }

    fun saveSymbolConfig(config: AllowedSymbolConfig, onDone: () -> Unit) {
        val lotVal = config.lot.toDoubleOrNull()
        val tradesVal = config.trades.toIntOrNull()
        if (lotVal == null || lotVal <= 0.0 || tradesVal == null || tradesVal < 1) {
            showToast("Check lot volume (>0) and number of trades (>=1)", isError = true)
            return
        }
        viewModelScope.launch {
            val current = _uiState.value.allowedSymbols.toMutableList()
            val idx = current.indexOfFirst { it.symbol == config.symbol }
            val updated = if (idx >= 0) {
                current[idx] = config
                true
            } else {
                current.add(config)
                false
            }
            repo.saveAllowedSymbols(current)
            _uiState.update { it.copy(symbolTabIndex = 1) }
            showToast("${config.symbol} ${if (updated) "updated" else "added to Allowed Symbols"}")
            onDone()
        }
    }

    fun removeAllowedSymbol(symbol: String) {
        viewModelScope.launch {
            val updated = _uiState.value.allowedSymbols.filterNot { it.symbol == symbol }
            repo.saveAllowedSymbols(updated)
            showToast("$symbol removed from Allowed Symbols")
        }
    }

    fun selectBroker(brokerName: String) {
        val broker = BrokerCatalog.findBroker(brokerName)
        val savedForBroker = _uiState.value.savedAccountsByBroker[brokerName]
        val defaultServer = broker?.mt5Servers?.firstOrNull()
        val chosenPlatform = savedForBroker?.platform ?: PlatformType.MT5
        val prefilledUrl = savedForBroker?.terminalUrl?.takeIf { it.isNotBlank() }
            ?: if (chosenPlatform == PlatformType.MT5) {
                defaultServer?.terminalUrl.orEmpty()
            } else {
                broker?.defaultMt4TerminalUrl.orEmpty()
            }
        _uiState.update {
            it.copy(
                selectedBroker = brokerName,
                selectedPlatform = chosenPlatform,
                selectedServerId = savedForBroker?.serverId?.ifEmpty { defaultServer?.id ?: "" }
                    ?: (defaultServer?.id ?: ""),
                mt5ServerInput = if (chosenPlatform == PlatformType.MT5) {
                    savedForBroker?.server?.ifEmpty { defaultServer?.name ?: "" } ?: (defaultServer?.name ?: "")
                } else {
                    defaultServer?.name ?: ""
                },
                mt4ServerInput = if (chosenPlatform == PlatformType.MT4) {
                    savedForBroker?.server.orEmpty()
                } else {
                    ""
                },
                loginInput = savedForBroker?.login.orEmpty(),
                passwordInput = savedForBroker?.password.orEmpty(),
                customTerminalUrl = prefilledUrl,
            )
        }
    }

    fun setPlatform(platform: PlatformType) {
        _uiState.update { state ->
            val broker = BrokerCatalog.findBroker(state.selectedBroker)
            val savedForBroker = state.savedAccountsByBroker[state.selectedBroker]
            val firstMt5 = broker?.mt5Servers?.firstOrNull()
            val serverId = if (platform == PlatformType.MT5) {
                firstMt5?.id ?: ""
            } else {
                ""
            }
            val nextUrl = if (savedForBroker != null && savedForBroker.platform == platform && savedForBroker.terminalUrl.isNotBlank()) {
                savedForBroker.terminalUrl
            } else if (platform == PlatformType.MT5) {
                firstMt5?.terminalUrl.orEmpty()
            } else {
                broker?.defaultMt4TerminalUrl.orEmpty()
            }
            state.copy(
                selectedPlatform = platform,
                selectedServerId = serverId,
                mt5ServerInput = if (platform == PlatformType.MT5) firstMt5?.name ?: "" else state.mt5ServerInput,
                customTerminalUrl = nextUrl,
            )
        }
    }

    fun setLoginInput(v: String) = _uiState.update { it.copy(loginInput = v) }
    fun setPasswordInput(v: String) = _uiState.update { it.copy(passwordInput = v) }
    fun setSelectedServerId(id: String) {
        _uiState.update { state ->
            val broker = BrokerCatalog.findBroker(state.selectedBroker)
            val srv = broker?.mt5Servers?.firstOrNull { it.id == id }
            val nextUrl = state.customTerminalUrl.ifBlank { srv?.terminalUrl.orEmpty() }
            state.copy(
                selectedServerId = id,
                mt5ServerInput = srv?.name ?: state.mt5ServerInput,
                customTerminalUrl = nextUrl,
            )
        }
    }
    fun setMt5ServerInput(v: String) = _uiState.update { it.copy(mt5ServerInput = v) }
    fun setMt4ServerInput(v: String) = _uiState.update { it.copy(mt4ServerInput = v) }
    fun setCustomTerminalUrl(v: String) = _uiState.update { it.copy(customTerminalUrl = v) }

    fun resolvedTerminalInfo(): Triple<String, String, String>? {
        val s = _uiState.value
        val broker = BrokerCatalog.findBroker(s.selectedBroker)
        return if (s.selectedPlatform == PlatformType.MT5) {
            val srv = broker?.mt5Servers?.firstOrNull { it.id == s.selectedServerId }
                ?: broker?.mt5Servers?.firstOrNull()
                ?: return null
            val resolvedServerName = s.mt5ServerInput.trim().ifEmpty { srv.name }
            val dynamicUrl = BrokerCatalog.resolveDefaultTerminalUrl(
                brokerName = s.selectedBroker,
                platform = PlatformType.MT5,
                serverName = resolvedServerName,
                fallbackServerUrl = srv.terminalUrl,
            )
            val candidateUrl = s.customTerminalUrl.trim()
                .takeIf {
                    it.isNotEmpty() &&
                        !BrokerCatalog.isUrlPlatformMismatch(it, PlatformType.MT5) &&
                        !(s.selectedBroker.equals("Exness", ignoreCase = true) && it == BrokerCatalog.METAQUOTES_MT5_URL)
                }
            val url = candidateUrl ?: dynamicUrl
            Triple(srv.id, resolvedServerName, url)
        } else {
            val mt4Srv = s.mt4ServerInput.trim()
            if (mt4Srv.isEmpty()) return null
            val candidateUrl = s.customTerminalUrl.trim()
                .takeIf { it.isNotEmpty() && !BrokerCatalog.isUrlPlatformMismatch(it, PlatformType.MT4) }
            val url = candidateUrl
                ?: broker?.defaultMt4TerminalUrl?.ifEmpty { BrokerCatalog.METAQUOTES_MT4_URL }
                ?: BrokerCatalog.METAQUOTES_MT4_URL
            Triple("mt4-custom", mt4Srv, url)
        }
    }

    fun authenticateBrokerAccount() {
        val s = _uiState.value
        if (s.isAuthBusy) return
        val login = s.loginInput.trim()
        val password = s.passwordInput
        if (login.isEmpty() || password.isEmpty()) {
            showToast("Enter your account login and trading password", isError = true)
            return
        }
        val target = resolvedTerminalInfo()
        if (target == null) {
            showToast(
                if (s.selectedPlatform == PlatformType.MT5) "Select an MT5 server first"
                else "Enter the exact MT4 server name",
                isError = true,
            )
            return
        }
        val (serverId, serverName, rawUrl) = target
        val terminalUrl = rawUrl.trim()
        if (terminalUrl.isEmpty()) {
            showToast("Use your broker's own WebTrader URL", isError = true)
            return
        }
        if (BrokerCatalog.isUrlPlatformMismatch(terminalUrl, s.selectedPlatform)) {
            val mismatchHint = if (s.selectedPlatform == PlatformType.MT4) {
                "$terminalUrl is an MT5 terminal. Select MT5 or use https://metatraderweb.app/trade for MT4."
            } else {
                "$terminalUrl is an MT4 terminal. Select MT4 or use your broker's MT5 URL (e.g. https://live.justmarkets.com)."
            }
            showToast(mismatchHint, isError = true)
            _uiState.update {
                it.copy(authDialogSuccess = false, authDialogMessage = mismatchHint)
            }
            return
        }
        val normalizedUrl = BrokerCatalog.buildLaunchUrl(
            rawUrl = terminalUrl,
            platform = s.selectedPlatform,
            login = login,
            server = serverName,
        )

        val existing = s.savedAccount
        if (existing != null) {
            if (_uiState.value.isRunning) stopBot()
            if (_uiState.value.isBalanceMonitorRunning) stopFloatingBalanceMonitor()
            viewModelScope.launch {
                repo.saveAccount(null)
            }
            OverlayStateBus.updateSnapshot {
                it.copy(
                    isConnected = false,
                    serverName = "Not connected",
                    accountBalance = "—",
                    accountEquity = "—",
                    accountFloatingPl = "—",
                    accountMargin = "—",
                    balanceUpdatedAt = "",
                    balanceStatus = "Switching to new account...",
                )
            }
            OverlayStateBus.appendLog("Removed previous saved account (${existing.broker} · ${existing.login}) before new login")
        }

        if (!isDeviceOnline()) {
            val classified = AuthErrorClassifier.classify(
                rawMessage = "no internet",
                isOnline = false,
                server = serverName,
                broker = s.selectedBroker,
                platform = s.selectedPlatform.label,
            )
            _uiState.update {
                it.copy(
                    isAuthBusy = false,
                    authDialogSuccess = false,
                    authDialogMessage = classified.message,
                    authFailureReason = classified.reason,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isAuthBusy = true,
                authDialogMessage = null,
                authFailureReason = null,
            )
        }

        webEngine.authenticateInBackground(
            terminalUrl = normalizedUrl,
            login = login,
            password = password,
            server = serverName,
            platform = s.selectedPlatform,
            clearPreviousSession = true,
        ) { success, message ->
            val now = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
            val classifiedError = if (success) {
                null
            } else {
                AuthErrorClassifier.classify(
                    rawMessage = message,
                    isOnline = isDeviceOnline(),
                    server = serverName,
                    broker = s.selectedBroker,
                    platform = s.selectedPlatform.label,
                )
            }
            val displayMessage = if (success) message else classifiedError!!.message
            val account = SavedAccount(
                broker = s.selectedBroker,
                platform = s.selectedPlatform,
                login = login,
                password = if (success) password else "",
                server = serverName,
                serverId = serverId,
                terminalUrl = normalizedUrl,
                authenticated = success,
                connectionStatus = if (success) "Authenticated (${s.selectedPlatform.label})" else "Authentication Failed",
                lastCheckedAt = now,
            )
            viewModelScope.launch {
                if (success) {
                    repo.saveAccount(account)
                }
                _uiState.update {
                    it.copy(
                        isAuthBusy = false,
                        authDialogSuccess = success,
                        authDialogMessage = displayMessage,
                        authFailureReason = classifiedError?.reason,
                    )
                }
                syncOverlayMetadata()
            }
        }
    }

    private fun registerConnectivityObserver() {
        runCatching {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return
            connectivityManager = cm
            _uiState.update { it.copy(isDeviceOnline = isDeviceOnline()) }

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    _uiState.update { it.copy(isDeviceOnline = true) }
                }

                override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                    val netOnline = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                    _uiState.update { it.copy(isDeviceOnline = netOnline || isDeviceOnline()) }
                }

                override fun onLost(network: Network) {
                    _uiState.update { it.copy(isDeviceOnline = isDeviceOnline(excludingNetwork = network)) }
                }

                override fun onUnavailable() {
                    _uiState.update { it.copy(isDeviceOnline = isDeviceOnline()) }
                }
            }
            networkCallback = callback
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, callback)
        }
    }

    fun recheckNetworkConnectivity() {
        val online = isDeviceOnline()
        _uiState.update { it.copy(isDeviceOnline = online) }
        if (!online) {
            showToast("Still offline — check Wi-Fi or mobile data", isError = true)
        }
    }

    override fun onCleared() {
        runCatching {
            val cb = networkCallback
            if (cb != null) {
                connectivityManager?.unregisterNetworkCallback(cb)
            }
        }
        networkCallback = null
        super.onCleared()
    }

    private fun isDeviceOnline(excludingNetwork: Network? = null): Boolean {
        return runCatching {
            val cm = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val networks = buildList {
                cm.activeNetwork?.let { add(it) }
                @Suppress("DEPRECATION")
                runCatching { cm.allNetworks }.getOrNull()?.forEach { add(it) }
            }.distinct().filter { it != excludingNetwork }
            if (networks.isEmpty()) return false
            networks.any { net ->
                val caps = cm.getNetworkCapabilities(net) ?: return@any false
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            }
        }.getOrDefault(true)
    }

    fun removeSavedAccount(clearInputs: Boolean = true, showFeedback: Boolean = true) {
        val current = _uiState.value
        if (current.isRunning) stopBot()
        if (current.isBalanceMonitorRunning) stopFloatingBalanceMonitor()
        viewModelScope.launch {
            repo.saveAccount(null)
        }
        webEngine.resetSession()
        if (clearInputs) {
            val broker = BrokerCatalog.findBroker(current.selectedBroker)
            val defaultServer = broker?.mt5Servers?.firstOrNull()
            val defaultUrl = if (current.selectedPlatform == PlatformType.MT5) {
                defaultServer?.terminalUrl.orEmpty()
            } else {
                broker?.defaultMt4TerminalUrl.orEmpty()
            }
            _uiState.update {
                it.copy(
                    savedAccount = null,
                    savedAccountsByBroker = emptyMap(),
                    loginInput = "",
                    passwordInput = "",
                    mt4ServerInput = "",
                    mt5ServerInput = if (it.selectedPlatform == PlatformType.MT5) defaultServer?.name ?: "" else it.mt5ServerInput,
                    customTerminalUrl = defaultUrl,
                )
            }
        }
        syncOverlayMetadata()
        if (showFeedback) {
            showToast("Previous saved account removed — ready for a new login")
        }
    }

    fun dismissAuthDialog() {
        _uiState.update { it.copy(authDialogMessage = null, authFailureReason = null) }
    }

    fun cancelAuthBusy() {
        webEngine.cancelAuthentication()
        _uiState.update { it.copy(isAuthBusy = false) }
    }

    fun confirmManualWebSession() {
        val s = _uiState.value
        val target = resolvedTerminalInfo()
        val sameBrokerSaved = s.savedAccount?.takeIf { it.broker == s.selectedBroker }
        val login = s.loginInput.trim().ifEmpty { sameBrokerSaved?.login ?: "WebSession" }
        val serverName = target?.second ?: sameBrokerSaved?.server ?: s.selectedBroker
        val serverId = target?.first ?: sameBrokerSaved?.serverId ?: "web-session"
        val url = webEngine.status.value.currentUrl.ifBlank {
            target?.third?.ifBlank { null } ?: sameBrokerSaved?.terminalUrl.orEmpty()
        }
        val now = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val account = SavedAccount(
            broker = s.selectedBroker,
            platform = s.selectedPlatform,
            login = login,
            password = s.passwordInput,
            server = serverName,
            serverId = serverId,
            terminalUrl = url,
            authenticated = true,
            connectionStatus = "Active WebView Session",
            lastCheckedAt = now,
        )
        viewModelScope.launch {
            repo.saveAccount(account)
            val safeUrl = BrokerCatalog.sanitizeTerminalUrlForDisplay(url)
            OverlayStateBus.appendLog("Saved active WebView session for $serverName ($safeUrl)", isSuccess = true)
            _uiState.update {
                it.copy(
                    isAuthBusy = false,
                    authDialogMessage = null,
                    showWebInspector = false,
                    customTerminalUrl = url,
                )
            }
            webEngine.setInspectMode(false)
            syncOverlayMetadata()
            showToast("Web Terminal session saved ($serverName)")
        }
    }

    fun openWebInspector(customUrl: String? = null) {
        val explicitUrl = customUrl?.trim()?.takeIf { it.isNotBlank() }
        val curStatus = webEngine.status.value
        val hasExistingPage = webEngine.hasWebView() &&
            curStatus.currentUrl.isNotBlank() &&
            !curStatus.currentUrl.equals("about:blank", ignoreCase = true) &&
            curStatus.lastError == null

        val targetUrl = explicitUrl ?: if (hasExistingPage) {
            null
        } else {
            _uiState.value.customTerminalUrl.takeIf { it.isNotBlank() }
                ?: _uiState.value.savedAccount?.terminalUrl?.takeIf { it.isNotBlank() }
                ?: resolvedTerminalInfo()?.third?.takeIf { it.isNotBlank() }
        }

        webEngine.setInspectMode(true)
        webEngine.loadUrlForInspection(targetUrl, forceReload = false)
        _uiState.update { it.copy(showWebInspector = true) }
    }

    fun closeWebInspector() {
        webEngine.setInspectMode(false)
        _uiState.update { it.copy(showWebInspector = false) }
    }

    fun toggleBot() {
        val state = _uiState.value
        if (state.isRunning) {
            stopBot()
            return
        }

        if (state.allowedSymbols.isEmpty()) {
            showToast("Choose at least one Allowed Symbol first", isError = true)
            return
        }
        val account = state.savedAccount
        if (account == null || account.login.isBlank()) {
            showToast("Please enter and authenticate your broker login details first", isError = true)
            return
        }

        val context = getApplication<Application>()
        if (!BtechOverlayService.canDrawOverlays(context)) {
            pendingOverlayTarget = PendingOverlayTarget.BOT
            _uiState.update { it.copy(showOverlayPermissionPrompt = true) }
            return
        }

        startOverlayServiceInternal()
    }

    fun toggleFloatingBalanceMonitor() {
        val state = _uiState.value
        if (state.isBalanceMonitorRunning) {
            stopFloatingBalanceMonitor()
            return
        }
        val context = getApplication<Application>()
        if (!FloatingOverlayMonitor.canDrawOverlays(context)) {
            pendingOverlayTarget = PendingOverlayTarget.BALANCE_MONITOR
            _uiState.update { it.copy(showOverlayPermissionPrompt = true) }
            return
        }
        startFloatingBalanceMonitorInternal()
    }

    fun dismissOverlayPermissionPrompt() {
        pendingOverlayTarget = PendingOverlayTarget.NONE
        _uiState.update { it.copy(showOverlayPermissionPrompt = false) }
    }

    fun enableInAppFloatingFallback() {
        val target = pendingOverlayTarget
        pendingOverlayTarget = PendingOverlayTarget.NONE
        val account = _uiState.value.savedAccount
        OverlayStateBus.updateSnapshot {
            it.copy(
                isRunning = if (target == PendingOverlayTarget.BOT) true else it.isRunning,
                botName = _uiState.value.botName,
                botOwner = _uiState.value.botOwner,
                serverName = account?.server ?: "Demo",
                isConnected = account?.authenticated == true,
                statusTitle = "Trade Channel monitor",
                statusDetail = "In-app floating monitor enabled",
                statusPill = "ONLINE",
            )
        }
        webEngine.startBalancePolling(account)
        _uiState.update {
            it.copy(
                showOverlayPermissionPrompt = false,
                showInAppFloatingOverlay = true,
            )
        }
        showToast("Floating bubble enabled inside app")
    }

    fun dismissInAppFloatingOverlay() {
        val snap = OverlayStateBus.snapshot.value
        if (!snap.isRunning && !snap.isBalanceMonitorRunning) {
            webEngine.stopBalancePolling()
        }
        _uiState.update { it.copy(showInAppFloatingOverlay = false) }
    }

    fun onOverlayPermissionReturned() {
        val target = pendingOverlayTarget
        pendingOverlayTarget = PendingOverlayTarget.NONE
        _uiState.update { it.copy(showOverlayPermissionPrompt = false) }
        val context = getApplication<Application>()
        if (BtechOverlayService.canDrawOverlays(context)) {
            if (target == PendingOverlayTarget.BALANCE_MONITOR) {
                startFloatingBalanceMonitorInternal()
            } else {
                startOverlayServiceInternal()
            }
        } else {
            showToast("Display over other apps permission is required for overlay over other apps", isError = true)
        }
    }

    private fun startFloatingBalanceMonitorInternal() {
        val account = _uiState.value.savedAccount
        OverlayStateBus.updateSnapshot {
            it.copy(
                isBalanceMonitorRunning = true,
                botName = _uiState.value.botName,
                botOwner = _uiState.value.botOwner,
                serverName = account?.server ?: it.serverName,
                isConnected = account?.authenticated == true || it.isConnected,
            )
        }
        OverlayStateBus.appendLog("Floating balance monitor started", isSuccess = true)
        FloatingOverlayMonitor.start(getApplication())
        webEngine.startBalancePolling(account)
        showToast("Floating balance monitor enabled")
    }

    fun stopFloatingBalanceMonitor() {
        FloatingOverlayMonitor.stop(getApplication())
        val stillRunningBot = OverlayStateBus.snapshot.value.isRunning
        if (!stillRunningBot) {
            webEngine.stopBalancePolling()
        }
        OverlayStateBus.updateSnapshot {
            it.copy(isBalanceMonitorRunning = false)
        }
        OverlayStateBus.appendLog("Floating balance monitor stopped")
        showToast("Balance monitor stopped")
    }

    private fun startOverlayServiceInternal() {
        val account = _uiState.value.savedAccount
        OverlayStateBus.updateSnapshot {
            it.copy(
                isRunning = true,
                botName = _uiState.value.botName,
                botOwner = _uiState.value.botOwner,
                serverName = account?.server ?: "Demo",
                isConnected = account?.authenticated == true,
                statusTitle = "Trade Channel monitor",
                statusDetail = "Robot active — floating bubble enabled over other apps.",
                statusPill = "ONLINE",
            )
        }
        OverlayStateBus.appendLog("Robot started — floating overlay active", isSuccess = true)
        BtechOverlayService.start(getApplication())
        webEngine.startBalancePolling(account)
        _uiState.update { it.copy(showInAppFloatingOverlay = false) }
        showToast("Robot started — floating monitor enabled")
    }

    fun stopBot() {
        webEngine.cancelActiveTradeRun(
            reason = "Robot stopped (queued/pending executions cancelled; already submitted broker orders are unaffected).",
            markAsStopped = true,
        )
        BtechOverlayService.stop(getApplication())
        val keepPolling = OverlayStateBus.snapshot.value.isBalanceMonitorRunning
        if (!keepPolling) {
            webEngine.stopBalancePolling()
        }
        OverlayStateBus.updateSnapshot {
            it.copy(
                isRunning = false,
                isExecuting = false,
                statusPill = "STOPPED",
                statusDetail = "Robot stopped.",
            )
        }
        _uiState.update { it.copy(showInAppFloatingOverlay = false) }
        OverlayStateBus.appendLog("Robot stopped — pending discovery and queued trades cancelled")
        showToast("Robot stopped")
    }

    fun openSimulateDialog() {
        val state = _uiState.value
        if (!state.isRunning) {
            showToast("Press START first to run the robot before trade testing", isError = true)
            return
        }
        if (state.allowedSymbols.isEmpty()) {
            showToast("Add at least one symbol in Symbols first", isError = true)
            return
        }
        val account = state.savedAccount
        if (account == null || account.login.isBlank()) {
            showToast("Set and authenticate your broker login in Meta first", isError = true)
            return
        }
        _uiState.update { it.copy(showSimulateDialog = true) }
    }

    fun closeSimulateDialog() {
        _uiState.update { it.copy(showSimulateDialog = false) }
    }

    fun executeSimulatedTrade(request: SimulatedSignalRequest) {
        val state = _uiState.value
        if (!state.isRunning) {
            showToast("Press START first to run the robot before trade testing", isError = true)
            OverlayStateBus.appendLog("Trade Testing blocked: start the robot first.", isError = true)
            return
        }
        val account = state.savedAccount
        if (account == null || account.login.isBlank()) {
            showToast("No broker login details saved", isError = true)
            return
        }
        if (OverlayStateBus.snapshot.value.skipTrading) {
            OverlayStateBus.appendLog("Signal ignored because SKIP TRADES is active", isError = true)
            showToast("Resume trading in the floating monitor first", isError = true)
            return
        }

        _uiState.update { it.copy(showSimulateDialog = false) }
        dispatchTradeInformationNotification(
            symbol = request.symbol,
            direction = request.direction,
            takeProfit = request.takeProfit,
            stopLoss = request.stopLoss,
        )
        val botComment = state.botName.trim().ifBlank { "BTECH SCALPER V2.3" }
        val resolvedComment = request.comment.trim().let { raw ->
            if (raw.isEmpty() || raw.equals("BTECH-EA", ignoreCase = true)) botComment else raw
        }
        webEngine.executeSimulatedTrade(
            account = account,
            signal = request.copy(
                platform = request.platform ?: account.platform,
                comment = resolvedComment,
            ),
            autoAdjustMinLot = state.autoAdjustMinLot,
            autoAdjustMinLotMaxCap = state.autoAdjustMinLotMaxCap,
            maxDeviationPoints = state.maxDeviationPoints,
        ) { success, summary ->
            showToast(summary, isError = !success)
            dispatchExecutionResultNotification(
                robotName = _uiState.value.botName,
                summary = summary,
                success = success,
            )
        }
    }

    fun executeTradeChannelSignal(rawJson: String): Boolean {
        val signal = TradeChannelSignal.fromJson(rawJson) ?: run {
            OverlayStateBus.appendLog("Rejected malformed Trade Channel payload", isError = true)
            return false
        }
        val state = _uiState.value
        val account = state.savedAccount
        if (account == null || !account.authenticated || account.login.isBlank()) {
            OverlayStateBus.appendLog("Signal ${signal.signalId} rejected: no authenticated broker account", isError = true)
            return false
        }
        if (!state.isRunning || OverlayStateBus.snapshot.value.skipTrading) {
            OverlayStateBus.appendLog("Signal ${signal.signalId} skipped: robot stopped or Skip Trades active", isError = true)
            return false
        }
        if (signal.platform != account.platform) {
            OverlayStateBus.appendLog(
                "Signal ${signal.signalId} skipped: expects ${signal.platform.label}, active account is ${account.platform.label}",
                isError = true,
            )
            return false
        }
        val authorizedConfig = state.allowedSymbols.firstOrNull { cfg ->
            cfg.platform == signal.platform &&
                cfg.live &&
                BrokerSymbolResolver.matchRank(cfg.symbol, signal.symbol) > 0 &&
                (cfg.direction == TradeDirection.BOTH || cfg.direction == signal.direction)
        }
        if (authorizedConfig == null) {
            OverlayStateBus.appendLog(
                "Signal ${signal.signalId} skipped: ${signal.symbol} (${signal.platform.label} ${signal.direction.label}) is not enabled in Allowed Symbols.",
                isError = true,
            )
            return false
        }
        val botComment = state.botName.trim().ifBlank { "BTECH SCALPER V2.3" }
        executeSimulatedTrade(signal.toSignalRequest(defaultComment = botComment))
        return true
    }

    fun refreshBrokerSymbols(targetSymbol: String = "XAUUSD") {
        val account = _uiState.value.savedAccount
        if (account == null || account.login.isBlank()) {
            showToast("Connect a broker account in Meta first", isError = true)
            return
        }
        _uiState.update { it.copy(isDiscoveringSymbols = true) }
        webEngine.discoverSymbolsOnTerminal(account, targetSymbol) { res ->
            _uiState.update { cur ->
                val merged = if (res.discoveredSymbols.isNotEmpty()) res.discoveredSymbols else cur.discoveredSymbols
                cur.copy(isDiscoveringSymbols = false, discoveredSymbols = merged)
            }
            if (res.discoveredSymbols.isNotEmpty()) {
                showToast("Discovered ${res.discoveredSymbols.size} symbols on ${account.platform.label}")
            } else {
                showToast(res.message.ifBlank { "No symbols read yet — open Web Terminal workspace first" }, isError = !res.success)
            }
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { repo.setTheme(isDark) }
    }

    fun setAccentHex(hex: String) {
        viewModelScope.launch { repo.setAccent(hex) }
    }

    fun saveCustomColors(colors: List<String>) {
        viewModelScope.launch { repo.saveCustomColors(colors) }
    }

    fun setNavStyle(style: NavStyle) {
        viewModelScope.launch { repo.setNavStyle(style) }
        showToast("Navigation style updated")
    }

    fun setBubbleGlowStyle(style: BubbleGlowStyle) {
        viewModelScope.launch { repo.setBubbleGlowStyle(style) }
        OverlayStateBus.updateSnapshot { it.copy(bubbleGlowStyle = style) }
        showToast("Bubble glow: ${style.label}")
    }

    fun setProfileName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            viewModelScope.launch { repo.setProfileName(trimmed) }
        }
    }

    fun setAutoAdjustMinLot(enabled: Boolean) {
        viewModelScope.launch { repo.setAutoAdjustMinLot(enabled) }
        OverlayStateBus.updateSnapshot { it.copy(autoAdjustMinLot = enabled) }
        showToast(
            if (enabled) "Minimum lot auto-adjust: Auto"
            else "Minimum lot auto-adjust: Off"
        )
    }

    fun setAutoAdjustMinLotMaxCap(cap: String, silent: Boolean = false) {
        val trimmed = cap.trim()
        val parsed = trimmed.toDoubleOrNull()
        val normalized = if (parsed != null && parsed > 0.0) trimmed else ""
        if (normalized == _uiState.value.autoAdjustMinLotMaxCap && silent) return
        viewModelScope.launch { repo.setAutoAdjustMinLotMaxCap(normalized) }
        OverlayStateBus.updateSnapshot { it.copy(autoAdjustMinLotMaxCap = normalized) }
        if (!silent) {
            showToast(
                if (normalized.isEmpty()) "Auto lot safety cap: No limit"
                else "Auto lot safety cap: max $normalized lots"
            )
        }
    }

    fun setMaxDeviationPoints(points: Int, silent: Boolean = false) {
        val clamped = points.coerceIn(0, 500)
        if (clamped == _uiState.value.maxDeviationPoints && silent) return
        viewModelScope.launch { repo.setMaxDeviationPoints(clamped) }
        OverlayStateBus.updateSnapshot { it.copy(maxDeviationPoints = clamped) }
        if (!silent) {
            showToast(
                if (clamped == 0) "Max deviation: Off (exact price)"
                else "Max deviation set to $clamped points"
            )
        }
    }

    fun setBubbleTapOpensApp(opensApp: Boolean) {
        viewModelScope.launch { repo.setBubbleTapOpensApp(opensApp) }
        OverlayStateBus.updateSnapshot { it.copy(bubbleTapOpensApp = opensApp) }
        showToast(
            if (opensApp) "Bubble tap: Opens app + monitor"
            else "Bubble tap: Expands monitor only"
        )
    }

    fun saveRobotSchedule(schedule: RobotScheduleConfig) {
        viewModelScope.launch { repo.saveRobotSchedule(schedule) }
        RobotScheduleManager.applySchedule(getApplication(), schedule)
        if (schedule.enabled && schedule.mode == com.example.model.RobotScheduleMode.AUTO) {
            if (!BtechOverlayService.canDrawOverlays(getApplication())) {
                _uiState.update { it.copy(showOverlayPermissionPrompt = true) }
            } else if (
                RobotScheduleManager.isCurrentlyWithinWindow(schedule) &&
                _uiState.value.hasRobot &&
                !_uiState.value.isRunning
            ) {
                startOverlayServiceInternal()
            }
        }
        val needsExactPerm = schedule.enabled &&
            schedule.mode == com.example.model.RobotScheduleMode.AUTO &&
            !RobotScheduleManager.canScheduleExactAlarms(getApplication())
        val msg = when {
            schedule.mode == com.example.model.RobotScheduleMode.MANUAL ->
                "Robot schedule set to Manual (Start/Stop yourself)"
            !schedule.enabled ->
                "Auto schedule saved (currently paused)"
            needsExactPerm -> {
                val window = "${RobotScheduleManager.formatTime(schedule.startHour, schedule.startMinute)} - ${RobotScheduleManager.formatTime(schedule.stopHour, schedule.stopMinute)}"
                "Auto schedule saved ($window) — allow Exact Alarms below for locked-screen timing"
            }
            else -> {
                val window = "${RobotScheduleManager.formatTime(schedule.startHour, schedule.startMinute)} - ${RobotScheduleManager.formatTime(schedule.stopHour, schedule.stopMinute)}"
                val cadence = if (schedule.repeatDaily) "Daily" else RobotScheduleManager.formatDate(schedule.specificDateMillis)
                "Auto schedule active: $window ($cadence)"
            }
        }
        showToast(msg)
    }

    fun setAllowTradingNotifications(enabled: Boolean) {
        viewModelScope.launch { repo.setAllowTradingNotifications(enabled) }
        showToast(
            if (enabled) "Trading notifications enabled"
            else "Trading notifications paused",
        )
    }

    fun setActiveRobotAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setActiveRobotAlertsEnabled(enabled) }
        val bot = _uiState.value.botName
        showToast(
            if (enabled) "$bot alert channel enabled"
            else "$bot alert channel muted",
        )
    }

    fun regeneratePortalApiKey() {
        viewModelScope.launch {
            repo.regeneratePortalApiKey()
            showToast("New Portal API key generated")
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repo.markAllNotificationsRead() }
    }

    fun clearNotifications() {
        viewModelScope.launch { repo.clearNotifications() }
        showToast("Notifications cleared")
    }

    private fun dispatchTradeInformationNotification(
        symbol: String,
        direction: TradeDirection,
        takeProfit: String,
        stopLoss: String,
    ) {
        val state = _uiState.value
        val title = getApplication<Application>().getString(com.example.R.string.notif_trade_info_title)
        val body = BtechNotificationHelper.formatTradeInformationBody(
            direction = direction,
            symbol = symbol,
            takeProfit = takeProfit,
            stopLoss = stopLoss,
        )
        val timestamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        viewModelScope.launch {
            repo.appendNotification(
                BtechAppNotification(
                    id = "sig_${System.currentTimeMillis()}",
                    title = title,
                    body = body,
                    category = NotificationCategory.SIGNAL,
                    timestamp = timestamp,
                    read = false,
                ),
            )
        }
        if (state.allowTradingNotifications && state.activeRobotAlertsEnabled) {
            BtechNotificationHelper.postSignalNotification(
                context = getApplication(),
                title = title,
                body = body,
                channelId = BtechNotificationHelper.CHANNEL_TRADING_ALERTS,
            )
        }
    }

    private fun dispatchExecutionResultNotification(
        robotName: String,
        summary: String,
        success: Boolean,
    ) {
        val state = _uiState.value
        val title = if (success) "$robotName · Trade Executed" else "$robotName · Execution Notice"
        val cleanBody = summary.trim().ifBlank {
            if (success) "Trade order executed." else "Trade order could not be completed."
        }
        val timestamp = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        viewModelScope.launch {
            repo.appendNotification(
                BtechAppNotification(
                    id = "exec_${System.currentTimeMillis()}",
                    title = title,
                    body = cleanBody,
                    category = NotificationCategory.EXECUTION,
                    timestamp = timestamp,
                    read = false,
                ),
            )
        }
        if (state.allowTradingNotifications && state.activeRobotAlertsEnabled) {
            BtechNotificationHelper.postSignalNotification(
                context = getApplication(),
                title = title,
                body = cleanBody,
                channelId = BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION,
            )
        }
    }
}
