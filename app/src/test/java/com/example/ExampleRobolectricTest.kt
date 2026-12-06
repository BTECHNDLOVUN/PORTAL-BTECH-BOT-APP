package com.example

import android.app.NotificationManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.BtechPreferencesRepository
import com.example.data.PersistedBtechData
import com.example.data.local.BtechDatabase
import com.example.data.local.SavedAccountEntity
import com.example.model.BtechAppNotification
import com.example.model.NotificationCategory
import com.example.model.TradeDirection
import com.example.service.BtechNotificationHelper
import com.example.viewmodel.AppUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("BTECH FINANCE", appName)
    assertEquals("You're offline", context.getString(R.string.offline_screen_title))
  }

  @Test
  fun `default theme mode is light`() {
    assertFalse(AppUiState().isDarkTheme)
    assertFalse(PersistedBtechData().isDarkTheme)
    assertTrue(AppUiState().isDeviceOnline)
  }

  @Test
  fun `saving new active account removes previously saved account`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, BtechDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.btechDao()
      dao.saveActiveAccount(
        SavedAccountEntity(
          broker = "JustMarkets",
          platform = "MT5",
          login = "111111",
          encryptedPassword = "enc",
          server = "JustMarkets-Live",
          serverId = "jm-live",
          terminalUrl = "https://webtrader.justmarkets.com",
          authenticated = true,
          connectionStatus = "Authenticated",
          lastCheckedAt = "10:00:00",
          isActive = true,
        )
      )
      dao.saveActiveAccount(
        SavedAccountEntity(
          broker = "Exness",
          platform = "MT4",
          login = "222222",
          encryptedPassword = "enc2",
          server = "Exness-Real",
          serverId = "ex-real",
          terminalUrl = "https://webtrader.exness.com",
          authenticated = true,
          connectionStatus = "Authenticated",
          lastCheckedAt = "10:05:00",
          isActive = true,
        )
      )
      val saved = dao.observeAccounts().first()
      assertEquals(1, saved.size)
      assertEquals("Exness", saved.first().broker)
      assertEquals("222222", saved.first().login)
    } finally {
      db.close()
    }
  }

  @Test
  fun `notification formatting and channels use BTECH branding`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals(
      "SELL XAUUSD TP : 0 SL : 0",
      BtechNotificationHelper.formatTradeInformationBody(
        direction = TradeDirection.SELL,
        symbol = "xauusd",
        takeProfit = "",
        stopLoss = "",
      ),
    )
    assertEquals(
      "BUY EURUSD TP : 1.0950 SL : 1.0820",
      BtechNotificationHelper.formatTradeInformationBody(
        direction = TradeDirection.BUY,
        symbol = "EURUSD",
        takeProfit = "1.0950",
        stopLoss = "1.0820",
      ),
    )

    BtechNotificationHelper.ensureChannels(context)
    val nm = context.getSystemService(NotificationManager::class.java)
    val alerts = nm.getNotificationChannel(BtechNotificationHelper.CHANNEL_TRADING_ALERTS)
    val exec = nm.getNotificationChannel(BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION)
    assertEquals("Trading Alerts", alerts?.name?.toString())
    assertEquals("BTECH FINANCE Trading Notifications", exec?.name?.toString())
  }

  @Test
  fun `notification preferences and portal api key persist cleanly`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = BtechPreferencesRepository(context)
    val initial = repo.dataFlow.first()
    assertTrue(initial.portalApiKey.length >= 24)

    repo.setAllowTradingNotifications(false)
    repo.setActiveRobotAlertsEnabled(false)
    repo.appendNotification(
      BtechAppNotification(
        id = "test_sig_1",
        title = "Trade Information",
        body = "SELL XAUUSD TP : 0 SL : 0",
        category = NotificationCategory.SIGNAL,
        timestamp = "14:09",
        read = false,
      ),
    )

    val updated = repo.dataFlow.first()
    assertFalse(updated.allowTradingNotifications)
    assertFalse(updated.activeRobotAlertsEnabled)
    assertEquals("Trade Information", updated.notificationsHistory.first().title)
    assertEquals("SELL XAUUSD TP : 0 SL : 0", updated.notificationsHistory.first().body)

    repo.setAllowTradingNotifications(true)
    repo.setActiveRobotAlertsEnabled(true)
  }
}
