package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt
import com.example.R
import com.example.model.BrokerCatalog
import com.example.model.BubbleGlowStyle
import com.example.model.NavStyle
import com.example.model.NotificationCategory
import com.example.model.RobotScheduleConfig
import com.example.service.BtechNotificationHelper
import com.example.model.RobotScheduleMode
import com.example.model.SimulatedSignalRequest
import com.example.model.TradeDirection
import android.os.Build
import com.example.service.BtechOverlayService
import com.example.service.OverlayStateBus
import com.example.service.RobotScheduleManager
import java.util.Calendar
import com.example.ui.components.BtechCard
import com.example.ui.components.BtechPrimaryButton
import com.example.ui.components.BtechSecondaryButton
import com.example.ui.components.BtechStatusPill
import com.example.ui.components.GlowingBubbleAvatar
import com.example.ui.components.PageHeader
import com.example.ui.components.TradeExecutionTrackerCard
import com.example.ui.theme.AccentSwatches
import com.example.ui.theme.BtechTerminalBlue
import com.example.ui.theme.BtechTerminalBlueBorder
import com.example.ui.theme.BtechTerminalBlueDeep
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalBtechColors
import com.example.viewmodel.AppUiState
import com.example.webterminal.WebTerminalEngine
import com.example.webterminal.WebTerminalHeartbeat
import com.example.webterminal.WebTerminalStatus

@Composable
fun ProfileScreen(
    state: AppUiState,
    onEditName: (String) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onSelectAccentHex: (String) -> Unit,
    onSaveCustomColors: (List<String>) -> Unit = {},
    onSelectNavStyle: (NavStyle) -> Unit,
    onSelectBubbleGlowStyle: (BubbleGlowStyle) -> Unit = {},
    onToggleAutoAdjustMinLot: (Boolean) -> Unit = {},
    onSetAutoAdjustMinLotMaxCap: (String) -> Unit = {},
    onAutoApplyMinLotMaxCap: (String) -> Unit = {},
    onSetMaxDeviationPoints: (Int) -> Unit = {},
    onAutoApplyMaxDeviationPoints: (Int) -> Unit = {},
    onSetBubbleTapOpensApp: (Boolean) -> Unit = {},
    onSaveRobotSchedule: (RobotScheduleConfig) -> Unit = {},
    onRequestOverlayPermission: () -> Unit = {},
) {
    val extra = LocalBtechColors.current
    val context = LocalContext.current
    var showEditName by remember { mutableStateOf(false) }
    var showCustomColor by remember { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        PageHeader(
            title = "My profile",
            subtitle = "Client details, appearance, and robot execution controls.",
        )

        BtechCard(padding = PaddingValues(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(extra.accentSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.profileName.take(2).uppercase(),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.profileName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Client profile", fontSize = 11.sp, color = extra.muted)
                }
                TextButton(onClick = { showEditName = true }) {
                    Text("EDIT", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (extra.isDark) 3.dp else 5.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val tabs = listOf(
                    Triple(0, "APPEARANCE", "profile_tab_appearance"),
                    Triple(1, "ROBOT & TRADE", "profile_tab_robot_trade"),
                )
                tabs.forEach { (tabIdx, label, tag) ->
                    val active = selectedTab == tabIdx
                    Surface(
                        onClick = { selectedTab = tabIdx },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(tag),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shadowElevation = if (active) 2.dp else 0.dp,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        if (selectedTab == 0) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("App appearance", style = MaterialTheme.typography.titleMedium)
            BtechStatusPill("PERSONAL THEME", extra.accentSoft, MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(10.dp))

        BtechCard {
            Text("Display mode", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onToggleTheme(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("light_mode_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!state.isDarkTheme) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (!state.isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (!state.isDarkTheme) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Icon(Icons.Filled.LightMode, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LIGHT", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
                Button(
                    onClick = { onToggleTheme(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("dark_mode_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isDarkTheme) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (state.isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (state.isDarkTheme) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Icon(Icons.Filled.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("DARK", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text("Theme colour", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(
                text = "Recolours main buttons, active navigation, tabs, and highlights across the app.",
                fontSize = 11.sp,
                color = extra.muted,
            )
            Spacer(modifier = Modifier.height(12.dp))

            AccentSwatches.chunked(4).forEach { rowColors ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    rowColors.forEach { color ->
                        val hex = String.format("#%06X", 0xFFFFFF and color.toArgb())
                        val active = state.accentHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (active) 3.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.onSurface else extra.line,
                                    shape = CircleShape,
                                )
                                .clickable { onSelectAccentHex(hex) }
                                .testTag("swatch_$hex"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onSelectAccentHex("#9138EE") }) {
                    Text("Restore BTECH default")
                }
                Button(
                    onClick = { showCustomColor = true },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.surface2,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text("CUSTOM COLOUR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = extra.line)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Floating bubble glow", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = "Outer glowing aura when the robot is running. Choose Auto Cycle, Prime Color (follows theme), or a fixed colour.",
                        fontSize = 11.sp,
                        color = extra.muted,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                BubbleGlowMiniPreview(
                    glowStyle = state.bubbleGlowStyle,
                    primeColor = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            BubbleGlowStyle.entries.chunked(2).forEach { rowStyles ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowStyles.forEach { style ->
                        val active = state.bubbleGlowStyle == style
                        val dotBrush = when (style) {
                            BubbleGlowStyle.AUTO -> Brush.sweepGradient(
                                BubbleGlowStyle.CYCLE_HEX_COLORS.map { Color(it.toColorInt()) } +
                                    Color(BubbleGlowStyle.LIME.hex.toColorInt())
                            )
                            BubbleGlowStyle.PRIME -> SolidColor(MaterialTheme.colorScheme.primary)
                            else -> SolidColor(Color(style.hex.toColorInt()))
                        }
                        Surface(
                            onClick = { onSelectBubbleGlowStyle(style) },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("bubble_glow_${style.id}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) extra.accentSoft else extra.surface2,
                            shadowElevation = if (extra.isDark) 2.dp else 3.dp,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 0.75.dp,
                                color = if (active) MaterialTheme.colorScheme.primary else extra.line,
                            ),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(dotBrush)
                                        .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                                )
                                Text(
                                    text = style.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 18.dp),
                                )
                            }
                        }
                    }
                    if (rowStyles.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Bottom navigation style", style = MaterialTheme.typography.titleMedium)
            BtechStatusPill("3 OPTIONS", extra.accentSoft, MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(10.dp))

        NavStyle.entries.forEach { style ->
            val selected = state.navStyle == style
            Surface(
                onClick = { onSelectNavStyle(style) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .testTag("nav_style_${style.id}"),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) extra.accentSoft else MaterialTheme.colorScheme.surface,
                shadowElevation = if (extra.isDark) 2.dp else 4.dp,
                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(style.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = if (selected) "✓ SELECTED" else "SELECT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(style.description, fontSize = 11.sp, color = extra.muted)
                    Spacer(modifier = Modifier.height(8.dp))
                    NavStyleMiniPreview(style = style, hasRobot = state.hasRobot)
                }
            }
        }
        } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Minimum lot adjustment", style = MaterialTheme.typography.titleMedium)
            BtechStatusPill(
                text = if (state.autoAdjustMinLot) "AUTO" else "OFF",
                containerColor = if (state.autoAdjustMinLot) extra.green.copy(alpha = 0.14f) else extra.surface2,
                contentColor = if (state.autoAdjustMinLot) extra.green else extra.muted,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        BtechCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "Minimum lot adjustment",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Lot volume behaviour", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (state.autoAdjustMinLot) {
                    "Auto: If your symbol lot is below the broker's minimum allowed volume, the robot automatically raises it to that symbol's minimum (within your safety cap)."
                } else {
                    "Off (Default): The robot uses your exact entered lot and rejects the order if it is below the broker's minimum volume."
                },
                fontSize = 11.sp,
                color = extra.muted,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onToggleAutoAdjustMinLot(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("min_lot_mode_off"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!state.autoAdjustMinLot) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (!state.autoAdjustMinLot) Color.White else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (!state.autoAdjustMinLot) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Text("OFF", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
                Button(
                    onClick = { onToggleAutoAdjustMinLot(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("min_lot_mode_auto"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.autoAdjustMinLot) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (state.autoAdjustMinLot) Color.White else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (state.autoAdjustMinLot) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Text("AUTO", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }

            if (state.autoAdjustMinLot) {
                var capInput by rememberSaveable {
                    mutableStateOf(state.autoAdjustMinLotMaxCap)
                }
                LaunchedEffect(state.autoAdjustMinLotMaxCap) {
                    val inputNum = capInput.trim().toDoubleOrNull()
                    val stateNum = state.autoAdjustMinLotMaxCap.trim().toDoubleOrNull()
                    if (!capInput.endsWith(".") && (capInput.isBlank() != state.autoAdjustMinLotMaxCap.isBlank() || inputNum != stateNum)) {
                        capInput = state.autoAdjustMinLotMaxCap
                    }
                }
                LaunchedEffect(capInput, state.autoAdjustMinLot) {
                    if (!state.autoAdjustMinLot) return@LaunchedEffect
                    val trimmed = capInput.trim()
                    if (trimmed.endsWith(".")) return@LaunchedEffect
                    val parsed = trimmed.toDoubleOrNull()
                    val valid = trimmed.isEmpty() || (parsed != null && parsed > 0.0)
                    if (!valid) return@LaunchedEffect
                    val normalized = if (trimmed.isEmpty()) "" else trimmed
                    if (normalized == state.autoAdjustMinLotMaxCap) return@LaunchedEffect
                    kotlinx.coroutines.delay(400L)
                    onAutoApplyMinLotMaxCap(normalized)
                }
                val capPresets = listOf("" to "UNLIMITED", "0.05" to "0.05", "0.10" to "0.10", "0.20" to "0.20", "0.50" to "0.50")

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = extra.line)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Safety max lot cap", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = if (state.autoAdjustMinLotMaxCap.isBlank()) "Unlimited" else "Max ${state.autoAdjustMinLotMaxCap} lots",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Prevents auto-adjustment from placing orders larger than your risk limit when a symbol requires a high minimum lot.",
                    fontSize = 11.sp,
                    color = extra.muted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    capPresets.forEach { (value, label) ->
                        val active = state.autoAdjustMinLotMaxCap == value ||
                            (value.isNotEmpty() && state.autoAdjustMinLotMaxCap.toDoubleOrNull() != null &&
                                state.autoAdjustMinLotMaxCap.toDoubleOrNull() == value.toDoubleOrNull())
                        Button(
                            onClick = {
                                capInput = value
                                onSetAutoAdjustMinLotMaxCap(value)
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("min_lot_cap_${if (value.isEmpty()) "unlimited" else value}"),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) MaterialTheme.colorScheme.primary else extra.surface2,
                                contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            ),
                            border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else extra.line),
                        ) {
                            Text(label, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = capInput,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() || it == '.' }
                            if (filtered.count { it == '.' } <= 1) {
                                capInput = filtered
                            }
                        },
                        singleLine = true,
                        label = { Text("Custom cap (lots)") },
                        placeholder = { Text("e.g. 0.15") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("min_lot_cap_input"),
                    )
                    val parsedCap = capInput.trim().toDoubleOrNull()
                    val canApplyCap = capInput.isBlank() || (parsedCap != null && parsedCap > 0.0)
                    Button(
                        onClick = {
                            val normalized = if (capInput.isBlank()) "" else capInput.trim()
                            onSetAutoAdjustMinLotMaxCap(normalized)
                        },
                        enabled = canApplyCap,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("min_lot_cap_apply_button"),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text("APPLY", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Max execution deviation", style = MaterialTheme.typography.titleMedium)
            BtechStatusPill(
                text = if (state.maxDeviationPoints <= 0) "OFF (0 PTS)" else "${state.maxDeviationPoints} PTS",
                containerColor = if (state.maxDeviationPoints > 0) extra.accentSoft else extra.surface2,
                contentColor = if (state.maxDeviationPoints > 0) MaterialTheme.colorScheme.primary else extra.muted,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        BtechCard {
            var deviationInput by rememberSaveable {
                mutableStateOf(state.maxDeviationPoints.toString())
            }
            LaunchedEffect(state.maxDeviationPoints) {
                if (deviationInput.toIntOrNull() != state.maxDeviationPoints) {
                    deviationInput = state.maxDeviationPoints.toString()
                }
            }
            LaunchedEffect(deviationInput) {
                val parsed = deviationInput.toIntOrNull() ?: return@LaunchedEffect
                val clamped = parsed.coerceIn(0, 500)
                if (clamped == state.maxDeviationPoints) return@LaunchedEffect
                kotlinx.coroutines.delay(400L)
                onAutoApplyMaxDeviationPoints(clamped)
            }
            val deviationPresets = listOf(0 to "OFF", 10 to "10", 20 to "20", 35 to "35", 50 to "50")

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = "Max execution deviation",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Instant execution slippage tolerance", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Applied to order deviation fields during execution and Instant Execution requote retries (0–500 points).",
                fontSize = 11.sp,
                color = extra.muted,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                deviationPresets.forEach { (pts, label) ->
                    val active = state.maxDeviationPoints == pts
                    Button(
                        onClick = {
                            deviationInput = pts.toString()
                            onSetMaxDeviationPoints(pts)
                        },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("deviation_preset_$pts"),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) MaterialTheme.colorScheme.primary else extra.surface2,
                            contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        ),
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else extra.line),
                    ) {
                        Text(label, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = deviationInput,
                    onValueChange = { raw ->
                        deviationInput = raw.filter { it.isDigit() }.take(3)
                    },
                    singleLine = true,
                    label = { Text("Custom points (0–500)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deviation_custom_input"),
                )
                val parsedPts = deviationInput.toIntOrNull()
                Button(
                    onClick = {
                        parsedPts?.let { onSetMaxDeviationPoints(it.coerceIn(0, 500)) }
                    },
                    enabled = parsedPts != null && parsedPts in 0..500,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("deviation_apply_button"),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("APPLY", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Floating bubble tap", style = MaterialTheme.typography.titleMedium)
            BtechStatusPill(
                text = if (state.bubbleTapOpensApp) "OPEN + MONITOR" else "MONITOR ONLY",
                containerColor = extra.accentSoft,
                contentColor = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        BtechCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.OpenInBrowser,
                    contentDescription = "Floating bubble tap behaviour",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Floating avatar tap action", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (state.bubbleTapOpensApp) {
                    "Open App + Monitor: Tapping the floating robot avatar brings BTECH FINANCE to the front and opens the live execution monitor."
                } else {
                    "Monitor Only: Tapping the floating avatar expands the live monitor over whatever app you are using without switching apps."
                },
                fontSize = 11.sp,
                color = extra.muted,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onSetBubbleTapOpensApp(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bubble_tap_open_app"),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.bubbleTapOpensApp) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (state.bubbleTapOpensApp) Color.White else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (state.bubbleTapOpensApp) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Text(
                        "OPEN + MONITOR",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = { onSetBubbleTapOpensApp(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bubble_tap_monitor_only"),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!state.bubbleTapOpensApp) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (!state.bubbleTapOpensApp) Color.White else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (!state.bubbleTapOpensApp) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Text(
                        "MONITOR ONLY",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        val sched = state.robotSchedule
        val isAutoSchedule = sched.mode == RobotScheduleMode.AUTO
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Robot schedule", style = MaterialTheme.typography.titleMedium)
            BtechStatusPill(
                text = when {
                    !isAutoSchedule -> "MANUAL"
                    sched.enabled -> "AUTO ACTIVE"
                    else -> "AUTO PAUSED"
                },
                containerColor = if (isAutoSchedule && sched.enabled) extra.green.copy(alpha = 0.14f) else extra.accentSoft,
                contentColor = if (isAutoSchedule && sched.enabled) extra.green else MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        BtechCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = "Robot schedule",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start & stop mode", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isAutoSchedule) {
                    "Auto: The robot starts and stops on your scheduled time even when the app is closed or screen is locked."
                } else {
                    "Manual: Start and stop the robot yourself from the Home screen."
                },
                fontSize = 11.sp,
                color = extra.muted,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onSaveRobotSchedule(sched.copy(mode = RobotScheduleMode.MANUAL, enabled = false))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("schedule_mode_manual"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isAutoSchedule) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (!isAutoSchedule) Color.White else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (!isAutoSchedule) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Text("MANUAL", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
                Button(
                    onClick = {
                        onSaveRobotSchedule(sched.copy(mode = RobotScheduleMode.AUTO, enabled = true))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("schedule_mode_auto"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAutoSchedule) MaterialTheme.colorScheme.primary else extra.surface2,
                        contentColor = if (isAutoSchedule) Color.White else MaterialTheme.colorScheme.onSurface,
                    ),
                    border = BorderStroke(1.dp, if (isAutoSchedule) MaterialTheme.colorScheme.primary else extra.line),
                ) {
                    Text("AUTO", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                }
            }

            if (isAutoSchedule) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = extra.line)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable auto schedule", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = if (sched.enabled) "Scheduled alarms armed" else "Paused — alarms cancelled",
                            fontSize = 11.sp,
                            color = extra.muted,
                        )
                    }
                    Switch(
                        checked = sched.enabled,
                        onCheckedChange = { checked ->
                            onSaveRobotSchedule(sched.copy(enabled = checked))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("schedule_enabled_switch"),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    onSaveRobotSchedule(sched.copy(startHour = h, startMinute = m, enabled = true))
                                },
                                sched.startHour,
                                sched.startMinute,
                                true,
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("schedule_start_time_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = if (extra.isDark) 2.dp else 4.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Pick start time",
                                tint = extra.green,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("START TIME", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = extra.muted)
                                Text(
                                    text = RobotScheduleManager.formatTime(sched.startHour, sched.startMinute),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    onSaveRobotSchedule(sched.copy(stopHour = h, stopMinute = m, enabled = true))
                                },
                                sched.stopHour,
                                sched.stopMinute,
                                true,
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("schedule_stop_time_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = if (extra.isDark) 2.dp else 4.dp,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = "Pick stop time",
                                tint = extra.red,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("STOP TIME", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = extra.muted)
                                Text(
                                    text = RobotScheduleManager.formatTime(sched.stopHour, sched.stopMinute),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSaveRobotSchedule(sched.copy(repeatDaily = true)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("schedule_cadence_daily"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sched.repeatDaily) MaterialTheme.colorScheme.primary else extra.surface2,
                            contentColor = if (sched.repeatDaily) Color.White else MaterialTheme.colorScheme.onSurface,
                        ),
                        border = BorderStroke(1.dp, if (sched.repeatDaily) MaterialTheme.colorScheme.primary else extra.line),
                    ) {
                        Text("REPEAT DAILY", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                    }
                    Button(
                        onClick = {
                            val cal = Calendar.getInstance().apply {
                                val savedDate = sched.specificDateMillis
                                if (savedDate != null && savedDate > 0L) {
                                    timeInMillis = savedDate
                                }
                            }
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val picked = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, y)
                                        set(Calendar.MONTH, m)
                                        set(Calendar.DAY_OF_MONTH, d)
                                        set(Calendar.HOUR_OF_DAY, 0)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                    onSaveRobotSchedule(
                                        sched.copy(
                                            repeatDaily = false,
                                            specificDateMillis = picked.timeInMillis,
                                            enabled = true,
                                        )
                                    )
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH),
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("schedule_cadence_date"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!sched.repeatDaily) MaterialTheme.colorScheme.primary else extra.surface2,
                            contentColor = if (!sched.repeatDaily) Color.White else MaterialTheme.colorScheme.onSurface,
                        ),
                        border = BorderStroke(1.dp, if (!sched.repeatDaily) MaterialTheme.colorScheme.primary else extra.line),
                    ) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = "Pick specific date", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (sched.repeatDaily) "PICK DATE" else RobotScheduleManager.formatDate(sched.specificDateMillis),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val summaryWindow = "${RobotScheduleManager.formatTime(sched.startHour, sched.startMinute)} – ${RobotScheduleManager.formatTime(sched.stopHour, sched.stopMinute)}"
                val summaryCadence = if (sched.repeatDaily) "Daily" else RobotScheduleManager.formatDate(sched.specificDateMillis)
                Text(
                    text = if (sched.enabled) {
                        "Active window: $summaryWindow · $summaryCadence"
                    } else {
                        "Saved window: $summaryWindow · $summaryCadence (paused)"
                    },
                    fontSize = 11.sp,
                    color = if (sched.enabled) extra.green else extra.muted,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("schedule_summary_text"),
                )

                var exactAlarmGranted by remember { mutableStateOf(RobotScheduleManager.canScheduleExactAlarms(context)) }
                var overlayGranted by remember { mutableStateOf(BtechOverlayService.canDrawOverlays(context)) }
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, context) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            exactAlarmGranted = RobotScheduleManager.canScheduleExactAlarms(context)
                            overlayGranted = BtechOverlayService.canDrawOverlays(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                if (!exactAlarmGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = extra.redContainer.copy(alpha = 0.72f),
                        shadowElevation = 2.dp,
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Exact Alarms & Reminders permission is required so the schedule wakes the phone when offline, closed, or locked.",
                                fontSize = 11.sp,
                                color = extra.red,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { RobotScheduleManager.openExactAlarmSettings(context) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("schedule_allow_exact_alarms_button"),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text("ALLOW EXACT ALARMS", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            }
                        }
                    }
                }

                if (!overlayGranted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = extra.redContainer.copy(alpha = 0.72f),
                        shadowElevation = 2.dp,
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Display Over Other Apps permission is needed for the floating robot bubble to launch automatically on schedule.",
                                fontSize = 11.sp,
                                color = extra.red,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onRequestOverlayPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("schedule_allow_overlay_button"),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text("ALLOW OVERLAY PERMISSION", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showEditName) {
        var nameInput by remember { mutableStateOf(state.profileName) }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            title = { Text("Client display name") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    singleLine = true,
                    label = { Text("Display name") },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditName(nameInput)
                        showEditName = false
                    },
                ) { Text("SAVE") }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) { Text("CANCEL") }
            },
        )
    }

    if (showCustomColor) {
        CustomColorPickerDialog(
            initialHex = state.accentHex,
            savedCustomColors = state.customColors,
            onSaveCustomColors = onSaveCustomColors,
            onDismiss = { showCustomColor = false },
            onApply = { hex ->
                onSelectAccentHex(hex)
                showCustomColor = false
            },
        )
    }
}

@Composable
private fun BubbleGlowMiniPreview(glowStyle: BubbleGlowStyle, primeColor: Color) {
    val extra = LocalBtechColors.current
    GlowingBubbleAvatar(
        glowEnabled = true,
        glowStyle = glowStyle,
        primeColor = primeColor,
        bubbleBg = if (extra.isDark) Color(0xFF102743) else Color.White,
        idleBorderColor = extra.line,
        coreSize = 40.dp,
        outerSize = 58.dp,
        contentDescription = "Floating bubble glow preview",
        modifier = Modifier.testTag("bubble_glow_preview"),
    )
}

@Composable
private fun NavStyleMiniPreview(style: NavStyle, hasRobot: Boolean) {
    val extra = LocalBtechColors.current
    val previewItems = if (hasRobot) {
        listOf(
            "Home" to Icons.Filled.Home,
            "Meta" to Icons.Filled.BarChart,
            "Profile" to Icons.Filled.Person,
            "Settings" to Icons.Filled.Settings,
        )
    } else {
        listOf(
            "Home" to Icons.Filled.Home,
            "Meta" to Icons.Filled.BarChart,
            "Add" to Icons.Filled.Add,
            "Profile" to Icons.Filled.Person,
            "Settings" to Icons.Filled.Settings,
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Top 40% header strip (27dp of 68dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(27.dp)
                    .align(Alignment.TopStart)
                    .background(extra.navStrip),
            ) {
                if (style == NavStyle.INDICATOR) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(1f / previewItems.size)
                            .height(2.5.dp)
                            .align(Alignment.BottomStart)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
            // Bottom 60% preview items: active 24dp circle lifts -7dp from 22dp (15..39dp -> center 27dp exact 50/50 split)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 22.dp, start = 4.dp, end = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                previewItems.forEachIndexed { idx, (label, icon) ->
                    val active = idx == 0
                    val isRaised = active && style != NavStyle.INDICATOR
                    val tint = if (active) MaterialTheme.colorScheme.primary else extra.muted
                    val fill = when {
                        !isRaised -> Color.Transparent
                        style == NavStyle.RAISED_TOP -> MaterialTheme.colorScheme.surface
                        else -> extra.surface2
                    }
                    val ring = when {
                        !isRaised -> Color.Transparent
                        style == NavStyle.RAISED_TOP -> extra.navStrip
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = if (isRaised) (-7).dp else 0.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(fill)
                                .border(if (isRaised) 2.5.dp else 0.dp, ring, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 8.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

private val BasicPaletteHexes = listOf(
    "#FF8080", "#FFFF80", "#80FF80", "#00FF80", "#80FFFF", "#0080FF", "#FF80C0", "#FF80FF",
    "#FF0000", "#FFFF00", "#80FF00", "#00FF40", "#00FFFF", "#0080C0", "#8080C0", "#FF00FF",
    "#804040", "#FF8040", "#00FF00", "#008080", "#004080", "#8080FF", "#800040", "#FF0080",
    "#800000", "#FF8000", "#008000", "#008040", "#0000FF", "#0000A0", "#800080", "#8000FF",
    "#400000", "#804000", "#004000", "#004040", "#000080", "#000040", "#400040", "#400080",
    "#000000", "#808000", "#808040", "#808080", "#408080", "#C0C0C0", "#400040", "#FFFFFF",
)

@Composable
private fun CustomColorPickerDialog(
    initialHex: String,
    savedCustomColors: List<String>,
    onSaveCustomColors: (List<String>) -> Unit,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit,
) {
    val extra = LocalBtechColors.current
    val initialArgb = runCatching { initialHex.toColorInt() }.getOrDefault(0xFF3BBBC2.toInt())
    val initialHsl = remember(initialArgb) {
        FloatArray(3).also { ColorUtils.colorToHSL(initialArgb, it) }
    }

    var hueDeg by remember { mutableFloatStateOf(initialHsl[0]) } // 0..360
    var sat by remember { mutableFloatStateOf(initialHsl[1]) }    // 0..1
    var lum by remember { mutableFloatStateOf(initialHsl[2]) }    // 0..1

    var customSlots by remember(savedCustomColors) {
        mutableStateOf(List(16) { idx -> savedCustomColors.getOrNull(idx).orEmpty() })
    }
    var selectedCustomIndex by remember { mutableIntStateOf(0) }
    var selectedBasicHex by remember { mutableStateOf<String?>(null) }

    val currentArgb = ColorUtils.HSLToColor(floatArrayOf(hueDeg.coerceIn(0f, 359.9f), sat.coerceIn(0f, 1f), lum.coerceIn(0f, 1f)))
    val previewColor = Color(currentArgb)
    val red = android.graphics.Color.red(currentArgb)
    val green = android.graphics.Color.green(currentArgb)
    val blue = android.graphics.Color.blue(currentArgb)
    val hex = String.format("#%02X%02X%02X", red, green, blue)

    val hue240 = ((hueDeg / 360f) * 240f).roundToInt().coerceIn(0, 239)
    val sat240 = (sat * 240f).roundToInt().coerceIn(0, 240)
    val lum240 = (lum * 240f).roundToInt().coerceIn(0, 240)

    fun setFromRgb(newR: Int, newG: Int, newB: Int) {
        val out = FloatArray(3)
        ColorUtils.RGBToHSL(newR.coerceIn(0, 255), newG.coerceIn(0, 255), newB.coerceIn(0, 255), out)
        hueDeg = out[0]
        sat = out[1]
        lum = out[2]
        selectedBasicHex = null
    }

    fun setFromHex(hexStr: String) {
        val argb = runCatching { hexStr.toColorInt() }.getOrNull() ?: return
        val out = FloatArray(3)
        ColorUtils.colorToHSL(argb, out)
        hueDeg = out[0]
        sat = out[1]
        lum = out[2]
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 560.dp)
                .testTag("custom_color_dialog"),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
            ) {
                // Top Header matching classic Color dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Color",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("color_picker_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close color picker",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 460.dp

                    val palettePane: @Composable (Modifier) -> Unit = { mod ->
                        Column(modifier = mod) {
                            Text(
                                text = "Basic colors:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BasicPaletteHexes.chunked(8).forEach { rowHexes ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    rowHexes.forEach { swatchHex ->
                                        val isSelected = selectedBasicHex.equals(swatchHex, ignoreCase = true)
                                        val swatchColor = Color(swatchHex.toColorInt())
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(22.dp)
                                                .background(swatchColor)
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color(0xFF7A8594),
                                                )
                                                .clickable {
                                                    selectedBasicHex = swatchHex
                                                    setFromHex(swatchHex)
                                                },
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Custom colors:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            (0 until 16).chunked(8).forEach { rowIndices ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    rowIndices.forEach { slotIndex ->
                                        val slotHex = customSlots.getOrElse(slotIndex) { "" }
                                        val slotColor = runCatching {
                                            if (slotHex.isNotBlank()) Color(slotHex.toColorInt()) else Color.White
                                        }.getOrDefault(Color.White)
                                        val isSlotSelected = selectedCustomIndex == slotIndex
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(22.dp)
                                                .background(if (slotHex.isNotBlank()) slotColor else extra.surface2)
                                                .border(
                                                    width = if (isSlotSelected) 2.dp else 1.dp,
                                                    color = if (isSlotSelected) MaterialTheme.colorScheme.primary else Color(0xFF7A8594),
                                                )
                                                .clickable {
                                                    selectedCustomIndex = slotIndex
                                                    if (slotHex.isNotBlank()) {
                                                        selectedBasicHex = null
                                                        setFromHex(slotHex)
                                                    }
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val spectrumPane: @Composable (Modifier) -> Unit = { mod ->
                        Column(modifier = mod) {
                            // 2D Rainbow Spectrum + Vertical Luminance Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(168.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                // Rainbow Hue x Saturation Spectrum
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .border(1.dp, Color(0xFF7A8594))
                                        .testTag("color_spectrum_canvas"),
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(Unit) {
                                                detectTapGestures { pos ->
                                                    hueDeg = ((pos.x / size.width).coerceIn(0f, 0.999f)) * 360f
                                                    sat = 1f - (pos.y / size.height).coerceIn(0f, 1f)
                                                    selectedBasicHex = null
                                                }
                                            }
                                            .pointerInput(Unit) {
                                                detectDragGestures { change, _ ->
                                                    change.consume()
                                                    hueDeg = ((change.position.x / size.width).coerceIn(0f, 0.999f)) * 360f
                                                    sat = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                                    selectedBasicHex = null
                                                }
                                            },
                                    ) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(
                                                    Color(0xFFFF0000),
                                                    Color(0xFFFFFF00),
                                                    Color(0xFF00FF00),
                                                    Color(0xFF00FFFF),
                                                    Color(0xFF0000FF),
                                                    Color(0xFFFF00FF),
                                                    Color(0xFFFF0000),
                                                ),
                                            ),
                                        )
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color(0xFF808080),
                                                ),
                                            ),
                                        )

                                        val cx = (hueDeg / 360f).coerceIn(0f, 1f) * size.width
                                        val cy = (1f - sat.coerceIn(0f, 1f)) * size.height
                                        val gap = 3.dp.toPx()
                                        val arm = 8.dp.toPx()
                                        val stroke = 2.dp.toPx()
                                        // Crosshair matching screenshot
                                        drawLine(Color.Black, Offset(cx - arm, cy), Offset(cx - gap, cy), strokeWidth = stroke)
                                        drawLine(Color.Black, Offset(cx + gap, cy), Offset(cx + arm, cy), strokeWidth = stroke)
                                        drawLine(Color.Black, Offset(cx, cy - arm), Offset(cx, cy - gap), strokeWidth = stroke)
                                        drawLine(Color.Black, Offset(cx, cy + gap), Offset(cx, cy + arm), strokeWidth = stroke)
                                    }
                                }

                                // Vertical Luminance Bar + Pointer Triangle
                                val midColor = Color(ColorUtils.HSLToColor(floatArrayOf(hueDeg.coerceIn(0f, 359.9f), sat.coerceIn(0f, 1f), 0.5f)))
                                Canvas(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .fillMaxHeight()
                                        .testTag("color_lum_bar")
                                        .pointerInput(Unit) {
                                            detectTapGestures { pos ->
                                                lum = 1f - (pos.y / size.height).coerceIn(0f, 1f)
                                                selectedBasicHex = null
                                            }
                                        }
                                        .pointerInput(Unit) {
                                            detectDragGestures { change, _ ->
                                                change.consume()
                                                lum = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                                                selectedBasicHex = null
                                            }
                                        },
                                ) {
                                    val barW = 20.dp.toPx()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            0.0f to Color.White,
                                            0.5f to midColor,
                                            1.0f to Color.Black,
                                        ),
                                        size = androidx.compose.ui.geometry.Size(barW, size.height),
                                    )
                                    drawRect(
                                        color = Color(0xFF7A8594),
                                        size = androidx.compose.ui.geometry.Size(barW, size.height),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                                    )

                                    val py = (1f - lum.coerceIn(0f, 1f)) * size.height
                                    val tipX = barW + 2.dp.toPx()
                                    val tri = Path().apply {
                                        moveTo(tipX, py)
                                        lineTo(size.width, py - 5.dp.toPx())
                                        lineTo(size.width, py + 5.dp.toPx())
                                        close()
                                    }
                                    drawPath(tri, color = Color.Black)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Color|Solid Swatch + Hue/Sat/Lum + Red/Green/Blue
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(74.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .background(previewColor)
                                            .border(1.dp, Color(0xFF7A8594)),
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Color|Solid",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = hex,
                                        fontSize = 9.sp,
                                        fontFamily = JetBrainsMono,
                                        color = extra.muted,
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    ColorNumericField(
                                        label = "Hue:",
                                        value = hue240,
                                        maxValue = 239,
                                    ) { v ->
                                        hueDeg = (v / 240f) * 360f
                                        selectedBasicHex = null
                                    }
                                    ColorNumericField(
                                        label = "Sat:",
                                        value = sat240,
                                        maxValue = 240,
                                    ) { v ->
                                        sat = v / 240f
                                        selectedBasicHex = null
                                    }
                                    ColorNumericField(
                                        label = "Lum:",
                                        value = lum240,
                                        maxValue = 240,
                                    ) { v ->
                                        lum = v / 240f
                                        selectedBasicHex = null
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    ColorNumericField(
                                        label = "Red:",
                                        value = red,
                                        maxValue = 255,
                                    ) { v -> setFromRgb(v, green, blue) }
                                    ColorNumericField(
                                        label = "Green:",
                                        value = green,
                                        maxValue = 255,
                                    ) { v -> setFromRgb(red, v, blue) }
                                    ColorNumericField(
                                        label = "Blue:",
                                        value = blue,
                                        maxValue = 255,
                                    ) { v -> setFromRgb(red, green, v) }
                                }
                            }
                        }
                    }

                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            palettePane(Modifier.weight(1f))
                            spectrumPane(Modifier.weight(1.1f))
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            spectrumPane(Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(12.dp))
                            palettePane(Modifier.fillMaxWidth())
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Add to Custom Colors button matching screenshot
                Button(
                    onClick = {
                        val updated = customSlots.toMutableList()
                        updated[selectedCustomIndex] = hex
                        customSlots = updated
                        onSaveCustomColors(updated)
                        selectedCustomIndex = (selectedCustomIndex + 1) % 16
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("add_to_custom_colors_button"),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.surface2,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Text("Add to Custom Colors", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // OK / Cancel Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BtechSecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_custom_color_button"),
                    )
                    BtechPrimaryButton(
                        text = "OK",
                        onClick = { onApply(hex) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("apply_custom_color_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorNumericField(
    label: String,
    value: Int,
    maxValue: Int,
    onValueChanged: (Int) -> Unit,
) {
    val extra = LocalBtechColors.current
    var text by remember(value) { mutableStateOf(value.toString()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = extra.muted,
            modifier = Modifier.width(38.dp),
            textAlign = TextAlign.End,
        )
        Spacer(modifier = Modifier.width(4.dp))
        BasicTextField(
            value = text,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(3)
                text = digits
                val parsed = digits.toIntOrNull()
                if (parsed != null) {
                    onValueChanged(parsed.coerceIn(0, maxValue))
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 11.sp,
                fontFamily = JetBrainsMono,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .weight(1f)
                .height(26.dp)
                .background(extra.surface2, RoundedCornerShape(4.dp))
                .border(1.dp, extra.line, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun SettingsScreen(
    onOpenNotifications: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenWebTerminal: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val extra = LocalBtechColors.current
    val items = listOf(
        Triple(Icons.Filled.Notifications, "Notifications", "Trading alerts, robot channels & API key") to onOpenNotifications,
        Triple(Icons.Filled.Terminal, "Execution Log & Simulator", "View real-time signal & WebView automation steps") to onOpenLogs,
        Triple(Icons.Filled.Info, "Inspect Live Web Terminal", "View the embedded MT4/MT5 WebView directly") to onOpenWebTerminal,
        Triple(Icons.AutoMirrored.Filled.HelpOutline, "Help & Support", "Overlay & Web Terminal setup tips") to {
            onShowMessage("Grant 'Display over other apps' permission when prompted so the floating robot stays on top of MT5.")
        },
        Triple(Icons.Filled.Description, "Terms & Conditions", "Review BTECH Portal client usage terms") to {
            onShowMessage("BTECH FINANCE standalone test build — Portal terms apply in production.")
        },
        Triple(Icons.Filled.PrivacyTip, "Privacy Policy", "Credentials stay on-device in this test build") to {
            onShowMessage("Your broker credentials are stored only on this device for WebView testing.")
        },
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        PageHeader(
            title = "Settings",
            subtitle = "Notifications, diagnostics, live WebView inspection, and help for your BTECH app.",
        )

        BtechCard(padding = PaddingValues(6.dp)) {
            items.forEachIndexed { idx, (meta, action) ->
                val testTagName = when (meta.second) {
                    "Notifications" -> "settings_notifications_row"
                    "Execution Log & Simulator" -> "settings_logs_row"
                    else -> "settings_row_$idx"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = action)
                        .padding(horizontal = 10.dp, vertical = 14.dp)
                        .testTag(testTagName),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(extra.surface3),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = meta.first,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(meta.second, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(meta.third, fontSize = 11.sp, color = extra.muted)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = extra.muted)
                }
                if (idx < items.lastIndex) {
                    HorizontalDivider(color = extra.line)
                }
            }
        }
    }
}

@Composable
fun NotificationSettingsScreen(
    state: AppUiState,
    onToggleAllowTradingNotifications: (Boolean) -> Unit,
    onToggleActiveRobotAlerts: (Boolean) -> Unit,
    onRegenerateApiKey: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val extra = LocalBtechColors.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("notification_settings_back"),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back")
        }

        PageHeader(
            title = "Notifications",
            subtitle = "Manage trading signal alerts, robot execution channels, and system sound controls.",
        )

        BtechCard(padding = PaddingValues(18.dp)) {
            Text(
                text = "Trading notifications",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Allow trading notifications",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = state.allowTradingNotifications,
                    onCheckedChange = onToggleAllowTradingNotifications,
                    modifier = Modifier.testTag("allow_trading_notifications_switch"),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = { BtechNotificationHelper.openAppNotificationSettings(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("android_notification_settings_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = if (extra.isDark) 2.dp else 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Android notification settings",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Open the system controls for channels, sound and alert importance.",
                            fontSize = 12.sp,
                            color = extra.muted,
                            lineHeight = 16.sp,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Android notification settings",
                        tint = extra.muted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Current trading channels",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(12.dp))

            val apiKeyDisplay = state.portalApiKey.ifBlank { "Generating API key..." }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = if (extra.isDark) 2.dp else 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = state.portalApiKey.isNotBlank()) {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("BTECH Portal API Key", state.portalApiKey))
                                onShowMessage("Portal API key copied")
                            },
                    ) {
                        Text(
                            text = state.botName.ifBlank { "BTECH SCALPER V2.3" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = apiKeyDisplay,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = extra.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (state.portalApiKey.isNotBlank()) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy API key",
                                    tint = extra.muted,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onRegenerateApiKey,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("regenerate_portal_api_key_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Regenerate API key",
                            tint = extra.muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = state.activeRobotAlertsEnabled,
                        onCheckedChange = onToggleActiveRobotAlerts,
                        modifier = Modifier.testTag("active_robot_channel_switch"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = {
                    BtechNotificationHelper.openChannelNotificationSettings(
                        context = context,
                        channelId = BtechNotificationHelper.CHANNEL_TRADING_ALERTS,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("trading_alerts_channel_row"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = if (extra.isDark) 2.dp else 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Trading alerts channel",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Manage",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extra.muted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                onClick = {
                    BtechNotificationHelper.openChannelNotificationSettings(
                        context = context,
                        channelId = BtechNotificationHelper.CHANNEL_ROBOT_EXECUTION,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("robot_execution_channel_row"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = if (extra.isDark) 2.dp else 4.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Robot execution channel",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Manage",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extra.muted,
                    )
                }
            }
        }
    }
}

@Composable
fun NotificationsInboxScreen(
    state: AppUiState,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val extra = LocalBtechColors.current

    LaunchedEffect(Unit) {
        onMarkAllRead()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("notifications_inbox_back"),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back")
        }

        PageHeader(
            title = "Notifications",
            subtitle = "Signal alerts, trade updates, and BTECH FINANCE announcements.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BtechSecondaryButton(
                text = "NOTIFICATION SETTINGS",
                onClick = onOpenNotificationSettings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("inbox_open_notification_settings"),
            )
            if (state.notifications.isNotEmpty()) {
                BtechSecondaryButton(
                    text = "CLEAR ALL",
                    onClick = onClearAll,
                    modifier = Modifier.testTag("inbox_clear_notifications"),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (state.notifications.isEmpty()) {
            BtechCard(padding = PaddingValues(24.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(extra.surface3),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsNone,
                            contentDescription = "No notifications",
                            tint = extra.muted,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No notifications yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Incoming trading signals, execution updates, and BTECH FINANCE notices will appear here.",
                        fontSize = 12.sp,
                        color = extra.muted,
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.notifications.forEach { item ->
                    val (pillBg, pillFg) = when (item.category) {
                        NotificationCategory.SIGNAL -> extra.accentSoft to MaterialTheme.colorScheme.primary
                        NotificationCategory.EXECUTION -> extra.green.copy(alpha = 0.14f) to extra.green
                        NotificationCategory.ANNOUNCEMENT -> extra.surface3 to MaterialTheme.colorScheme.onSurface
                    }
                    BtechCard(padding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BtechStatusPill(
                                text = item.category.label.uppercase(),
                                containerColor = pillBg,
                                contentColor = pillFg,
                            )
                            Text(
                                text = item.timestamp,
                                fontSize = 11.sp,
                                color = extra.muted,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = item.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.body,
                            fontSize = 12.5.sp,
                            color = extra.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExecutionLogsScreen(
    state: AppUiState,
    onSimulateClick: () -> Unit,
    onInspectWebTerminal: () -> Unit,
    onClearLogs: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val extra = LocalBtechColors.current
    val context = LocalContext.current
    val overlaySnap by OverlayStateBus.snapshot.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        TextButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back")
        }

        PageHeader(
            title = "Execution log",
            subtitle = "Live WebView DOM pipeline from signal reception to order submission.",
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BtechPrimaryButton(
                text = "TRADE TESTING",
                onClick = onSimulateClick,
                modifier = Modifier.weight(1f),
            )
            BtechSecondaryButton(
                text = "WEB TERMINAL",
                onClick = onInspectWebTerminal,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        BtechSecondaryButton(
            text = "COPY DIAGNOSTICS (${state.logs.takeLast(100).size} LINES)",
            onClick = {
                val recent = state.logs.takeLast(100)
                val payload = if (recent.isEmpty()) {
                    "No diagnostic logs recorded yet."
                } else {
                    recent.joinToString("\n") { "[${it.timestamp}] ${it.message}" }
                }
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("BTECH Diagnostics", payload))
                onShowMessage("Copied ${recent.size} diagnostic log lines")
            },
            modifier = Modifier.testTag("copy_diagnostics_button"),
        )

        Spacer(modifier = Modifier.height(14.dp))
        TradeExecutionTrackerCard(
            snapshot = overlaySnap,
            darkSurface = false,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = BtechTerminalBlue,
            shadowElevation = if (extra.isDark) 4.dp else 6.dp,
            border = BorderStroke(1.dp, BtechTerminalBlueBorder),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(BtechTerminalBlue, BtechTerminalBlueDeep)))
                    .padding(14.dp),
            ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "WEBVIEW AUTOMATION CONSOLE",
                        color = Color(0xFFBBD7FF),
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    TextButton(onClick = onClearLogs) {
                        Text("CLEAR", color = Color.White, fontSize = 10.sp)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (state.logs.isEmpty()) {
                    Text(
                        text = ">> No events yet.\n>> 1. Authenticate broker login under Meta.\n>> 2. Add a symbol under Symbols.\n>> 3. Tap TRADE TESTING.",
                        color = Color(0xFFE9F3FF),
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        lineHeight = 17.sp,
                    )
                } else {
                    state.logs.forEach { entry ->
                        val color = when {
                            entry.isError -> Color(0xFFFFB0B8)
                            entry.isSuccess -> Color(0xFF80FFB0)
                            else -> Color(0xFFE9F3FF)
                        }
                        Text(
                            text = "[${entry.timestamp}] ${entry.message}",
                            color = color,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            lineHeight = 17.sp,
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun SimulateTradeDialog(
    state: AppUiState,
    onDismiss: () -> Unit,
    onConfirmSimulate: (SimulatedSignalRequest) -> Unit,
) {
    val extra = LocalBtechColors.current
    val first = state.allowedSymbols.firstOrNull { it.live } ?: state.allowedSymbols.firstOrNull()
    var symbol by remember { mutableStateOf(first?.symbol ?: "XAUUSD") }
    var direction by remember {
        mutableStateOf(
            if (first?.direction == TradeDirection.SELL) TradeDirection.SELL else TradeDirection.BUY
        )
    }
    var lot by remember { mutableStateOf(first?.lot ?: "0.01") }
    var stopLoss by remember { mutableStateOf("") }
    var takeProfit by remember { mutableStateOf("") }
    val defaultComment = remember(state.botName) { state.botName.trim().ifBlank { "BTECH SCALPER V2.3" } }
    var comment by remember(defaultComment) { mutableStateOf(defaultComment) }
    var tradeCount by remember { mutableStateOf(first?.trades ?: "1") }

    val activePlatform = state.savedAccount?.platform ?: first?.platform ?: com.example.model.PlatformType.MT5
    val cleanSym = symbol.trim().ifEmpty { "XAUUSD" }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extra.line,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = extra.muted,
        cursorColor = MaterialTheme.colorScheme.primary,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = "Simulate Signal Trade (${activePlatform.label})",
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "Simulates receiving a BTECH Portal trade signal and automates ${activePlatform.label} Symbol Discovery → Verify Order Form → Set Volume/SL/TP/Comment → Submit on your connected Web Terminal.",
                    fontSize = 11.sp,
                    color = extra.muted,
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (state.allowedSymbols.size > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.allowedSymbols.take(4).forEach { cfg ->
                            val selected = symbol == cfg.symbol
                            Button(
                                onClick = {
                                    symbol = cfg.symbol
                                    lot = cfg.lot
                                    tradeCount = cfg.trades
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) MaterialTheme.colorScheme.primary else extra.surface2,
                                    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Text(cfg.symbol, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it },
                    label = { Text("SYMBOL (EXACT CASE)") },
                    placeholder = { Text("e.g. XAUUSD.s or XAUUSD.m") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    val baseSym = symbol.replace(Regex("(\\.[a-zA-Z]+|[mc])$"), "")
                    listOf("" to "Std", ".m" to ".m", ".s" to ".s", ".c" to ".c", ".ecn" to ".ecn").forEach { (sfx, label) ->
                        val target = baseSym + sfx
                        val active = symbol == target
                        Button(
                            onClick = { symbol = target },
                            modifier = Modifier.weight(1f).height(34.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) MaterialTheme.colorScheme.primary else extra.surface2,
                                contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(TradeDirection.BUY, TradeDirection.SELL).forEach { dir ->
                        val active = direction == dir
                        Button(
                            onClick = { direction = dir },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) {
                                    if (dir == TradeDirection.BUY) extra.green else extra.red
                                } else extra.surface2,
                                contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            Text(dir.label, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lot,
                        onValueChange = { lot = it },
                        label = { Text("LOT") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = tradeCount,
                        onValueChange = { tradeCount = it },
                        label = { Text("TRADES") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.autoAdjustMinLot) {
                        "Auto lot adjust is ON: lots below your broker's minimum will be adjusted up automatically."
                    } else {
                        "Make sure you enter your broker's minimum lot for this symbol to avoid errors."
                    },
                    fontSize = 10.sp,
                    color = extra.muted,
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stopLoss,
                        onValueChange = { stopLoss = it },
                        label = { Text("STOP LOSS") },
                        placeholder = { Text("Optional") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = takeProfit,
                        onValueChange = { takeProfit = it },
                        label = { Text("TAKE PROFIT") },
                        placeholder = { Text("Optional") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("ORDER COMMENT") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            BtechPrimaryButton(
                text = "TEST TRADE",
                onClick = {
                    onConfirmSimulate(
                        SimulatedSignalRequest(
                            symbol = cleanSym,
                            direction = direction,
                            lot = lot.trim().ifEmpty { "0.01" },
                            stopLoss = stopLoss.trim(),
                            takeProfit = takeProfit.trim(),
                            comment = comment.trim().ifEmpty { defaultComment },
                            tradeCount = tradeCount.toIntOrNull()?.coerceIn(1, 10) ?: 1,
                            platform = activePlatform,
                        )
                    )
                },
                modifier = Modifier.testTag("confirm_simulate_trade_button"),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = MaterialTheme.colorScheme.primary)
            }
        },
    )
}

@Composable
fun WebTerminalInspectorDialog(
    webEngine: WebTerminalEngine,
    webStatus: WebTerminalStatus,
    webHeartbeat: WebTerminalHeartbeat = WebTerminalHeartbeat(),
    onConfirmSession: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val extra = LocalBtechColors.current
    var hostContainer by remember { mutableStateOf<FrameLayout?>(null) }
    var urlBarText by remember { mutableStateOf(webStatus.currentUrl) }

    LaunchedEffect(webStatus.currentUrl) {
        if (webStatus.currentUrl.isNotBlank()) {
            urlBarText = webStatus.currentUrl
        }
    }

    DisposableEffect(hostContainer) {
        val container = hostContainer
        onDispose {
            webEngine.setInspectMode(false)
            if (container != null) {
                webEngine.detachIfParent(container)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = 16.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(extra.surface2)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(onClick = { webEngine.goBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = { webEngine.reload() }) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "Reload page",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(onClick = { webEngine.toggleDesktopMode() }) {
                        Icon(
                            imageVector = Icons.Filled.DesktopWindows,
                            contentDescription = "Toggle Desktop Mode",
                            tint = if (webStatus.isDesktopMode) MaterialTheme.colorScheme.primary else extra.muted,
                        )
                    }
                    IconButton(
                        onClick = {
                            val target = urlBarText.ifBlank { webStatus.currentUrl }
                            if (target.isNotBlank()) {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, target.toUri()))
                                }
                            }
                        },
                    ) {
                        Icon(
                            Icons.Filled.OpenInBrowser,
                            contentDescription = "Open in Chrome",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = {
                            val target = urlBarText.ifBlank { webStatus.currentUrl }
                            webEngine.resetSession {
                                if (target.isNotBlank()) {
                                    webEngine.navigateToUrl(target)
                                }
                            }
                        },
                        modifier = Modifier.testTag("clear_web_session_button"),
                    ) {
                        Icon(
                            Icons.Filled.DeleteSweep,
                            contentDescription = "Clear Web Session",
                            tint = extra.red,
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (webStatus.isDesktopMode) "DESKTOP UA" else "CHROME UA",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Close Web Terminal",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                HorizontalDivider(color = extra.line)
                Spacer(modifier = Modifier.height(8.dp))

                // Editable URL bar + Go button (matched 42.dp compact height)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extra.line),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (urlBarText.isEmpty()) {
                                Text("Enter terminal URL...", fontSize = 11.sp, color = extra.muted)
                            }
                            BasicTextField(
                                value = urlBarText,
                                onValueChange = { urlBarText = it },
                                singleLine = true,
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.sp,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    Button(
                        onClick = { webEngine.navigateToUrl(urlBarText) },
                        modifier = Modifier.height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text("GO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Quick terminal shortcuts + inline I'M LOGGED IN button below GO
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            "JM MT5" to BrokerCatalog.JUSTMARKETS_MT5_URL,
                            "MT4 Web" to BrokerCatalog.METAQUOTES_MT4_URL,
                            "MQ MT5" to BrokerCatalog.METAQUOTES_MT5_URL,
                        ).forEach { (label, endpoint) ->
                            val selected = webStatus.currentUrl.startsWith(endpoint)
                            Button(
                                onClick = {
                                    urlBarText = endpoint
                                    webEngine.navigateToUrl(endpoint)
                                },
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else extra.line,
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) extra.accentSoft else extra.surface2,
                                    contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Button(
                        onClick = onConfirmSession,
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("confirm_manual_session_button"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text("I'M LOGGED IN", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                webStatus.lastError?.let { err ->
                    Text(
                        text = "WebView Notice: $err",
                        fontSize = 10.sp,
                        color = extra.red,
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(extra.redContainer)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }

                if (webStatus.isLoading) {
                    LinearProgressIndicator(
                        progress = { (webStatus.progress / 100f).coerceIn(0.05f, 1f) },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = extra.surface2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (webHeartbeat.lastHeartbeat > 0L || webHeartbeat.currentStage != "IDLE") {
                    val hbLabel = buildString {
                        append(if (webHeartbeat.javascriptRunning) "JS LIVE" else "JS STALLED")
                        append(" · ")
                        append(if (webHeartbeat.authenticated) "AUTH OK" else if (webHeartbeat.terminalLoaded) "LOADED" else "INIT")
                        if (webHeartbeat.currentStage.isNotBlank() && webHeartbeat.currentStage != "IDLE") {
                            append(" · ")
                            append(webHeartbeat.currentStage)
                        }
                    }
                    Text(
                        text = hbLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (webHeartbeat.javascriptRunning) extra.green else extra.red,
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(extra.surface2)
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                    )
                }

                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).also { container ->
                            hostContainer = container
                            webEngine.attachToContainer(container, ctx)
                        }
                    },
                    update = { container ->
                        webEngine.attachToContainer(container, container.context)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }
    }
}
