package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BtechRoutes
import com.example.model.NavStyle
import com.example.service.ExecutionStepStatus
import com.example.service.OverlaySnapshot
import com.example.ui.theme.BtechTerminalBlue
import com.example.ui.theme.BtechTerminalBlueBorder
import com.example.ui.theme.BtechTerminalBlueDeep
import com.example.ui.theme.LocalBtechColors

@Composable
fun BtechTopBar(
    overHero: Boolean,
    onNotificationClick: () -> Unit,
    unreadNotificationsCount: Int = 0,
    modifier: Modifier = Modifier,
) {
    val extra = LocalBtechColors.current
    val bgBrush = if (overHero) {
        Brush.verticalGradient(
            listOf(Color.Black.copy(alpha = 0.62f), Color.Black.copy(alpha = 0.16f), Color.Transparent)
        )
    } else {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                shadowElevation = 3.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.btech_logo),
                        contentDescription = "BTECH FINANCE logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Text(
                text = "BTECH FINANCE",
                color = if (overHero) Color.White else MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    letterSpacing = 1.4.sp,
                    shadow = if (overHero) Shadow(
                        color = Color.Black.copy(alpha = 0.65f),
                        offset = Offset(0f, 1f),
                        blurRadius = 8f,
                    ) else null,
                ),
            )
        }

        Box {
            Surface(
                onClick = onNotificationClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("notifications_button"),
                shape = CircleShape,
                color = if (overHero) Color.Black.copy(alpha = 0.34f) else MaterialTheme.colorScheme.surface,
                shadowElevation = if (overHero) 0.dp else if (extra.isDark) 3.dp else 5.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = if (overHero) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (unreadNotificationsCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-3).dp, y = 3.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(1.5.dp, Color.White, CircleShape)
                        .testTag("notifications_unread_dot"),
                )
            }
        }
    }
}

data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun BtechBottomNav(
    currentRoute: String,
    hasRobot: Boolean,
    navStyle: NavStyle,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalBtechColors.current
    val items = if (hasRobot) {
        listOf(
            NavDestination(BtechRoutes.HOME, "Home", Icons.Filled.Home),
            NavDestination(BtechRoutes.META, "Meta", Icons.Filled.BarChart),
            NavDestination(BtechRoutes.PROFILE, "Profile", Icons.Filled.Person),
            NavDestination(BtechRoutes.SETTINGS, "Settings", Icons.Filled.Settings),
        )
    } else {
        listOf(
            NavDestination(BtechRoutes.HOME, "Home", Icons.Filled.Home),
            NavDestination(BtechRoutes.META, "Meta", Icons.Filled.BarChart),
            NavDestination(BtechRoutes.ADD_ROBOT, "Add", Icons.Filled.Add),
            NavDestination(BtechRoutes.PROFILE, "Profile", Icons.Filled.Person),
            NavDestination(BtechRoutes.SETTINGS, "Settings", Icons.Filled.Settings),
        )
    }

    val activeIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (extra.isDark) 10.dp else 16.dp,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val itemWidth = maxWidth / items.size
                val indicatorOffset by animateDpAsState(
                    targetValue = itemWidth * activeIndex,
                    label = "nav_indicator",
                )

                // Top 40% header strip (34dp of 84dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .align(Alignment.TopStart)
                        .background(extra.navStrip),
                ) {
                    if (navStyle == NavStyle.INDICATOR) {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .width(itemWidth)
                                .height(2.5.dp)
                                .align(Alignment.BottomStart)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }

                // Bottom 60% nav items: inactive icons sit cleanly below 34dp (35..53dp),
                // active raised 32dp circle lifts by -10dp to span 18..50dp -> center EXACTLY at 34dp (50/50 split)
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 28.dp, start = 6.dp, end = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { dest ->
                        val isActive = dest.route == currentRoute
                        val tint = if (isActive) MaterialTheme.colorScheme.primary else extra.muted
                        val isRaised = isActive && navStyle != NavStyle.INDICATOR
                        val iconLift by animateDpAsState(
                            targetValue = if (isRaised) (-10).dp else 0.dp,
                            label = "icon_lift",
                        )
                        val circleFill = when {
                            !isRaised -> Color.Transparent
                            navStyle == NavStyle.RAISED_TOP -> MaterialTheme.colorScheme.surface
                            else -> extra.surface2
                        }
                        val ringColor = when {
                            !isRaised -> Color.Transparent
                            navStyle == NavStyle.RAISED_TOP -> extra.navStrip
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .minimumInteractiveComponentSize()
                                .clickable { onNavigate(dest.route) }
                                .testTag("nav_${dest.route}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(y = iconLift)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(circleFill)
                                    .border(
                                        width = if (isRaised) 3.dp else 0.dp,
                                        color = ringColor,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = dest.label,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = dest.label,
                                color = tint,
                                fontSize = 9.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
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
}

@Composable
fun BtechCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val extra = LocalBtechColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (extra.isDark) 3.dp else 6.dp,
    ) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

@Composable
fun BtechPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun BtechSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalBtechColors.current
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = extra.accentSoft,
            contentColor = MaterialTheme.colorScheme.primary,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun BtechStatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
fun PageHeader(title: String, subtitle: String) {
    val extra = LocalBtechColors.current
    Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.muted,
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
fun BtechToastBanner(
    message: String?,
    isError: Boolean,
    modifier: Modifier = Modifier,
) {
    val extra = LocalBtechColors.current
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier,
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isError) {
                extra.redContainer.copy(alpha = 0.94f)
            } else {
                extra.greenContainer.copy(alpha = 0.94f)
            },
            border = BorderStroke(
                width = 0.75.dp,
                color = (if (isError) extra.red else extra.green).copy(alpha = 0.28f),
            ),
            shadowElevation = 10.dp,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Text(
                text = message ?: "",
                color = if (isError) extra.red else extra.green,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
fun TradeExecutionTrackerCard(
    snapshot: OverlaySnapshot,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    blueTerminalStyle: Boolean = false,
) {
    val extra = LocalBtechColors.current
    val accentColor = MaterialTheme.colorScheme.primary
    val greenTick = if (blueTerminalStyle) Color(0xFF28D17C) else Color(0xFF28B463)
    val errorRed = if (blueTerminalStyle) Color(0xFFFF5263) else Color(0xFFE53935)
    val activeAccent = if (blueTerminalStyle) Color(0xFF7CE8FF) else accentColor

    val cardBg = if (darkSurface) Color(0xFF0E1726) else MaterialTheme.colorScheme.surface
    val cardBorder = when {
        blueTerminalStyle -> BtechTerminalBlueBorder
        darkSurface -> Color(0xFF25384E)
        else -> extra.line
    }
    val primaryText = when {
        blueTerminalStyle -> Color.White
        darkSurface -> Color(0xFFF1F5FB)
        else -> MaterialTheme.colorScheme.onSurface
    }
    val mutedText = when {
        blueTerminalStyle -> Color(0xFFDCEBFF)
        darkSurface -> Color(0xFF9FB1C8)
        else -> extra.muted
    }
    val trackBg = when {
        blueTerminalStyle -> Color(0x45FFFFFF)
        darkSurface -> Color(0xFF1F2D42)
        else -> extra.surface2
    }
    val detailBg = when {
        blueTerminalStyle -> Color(0x52021442)
        darkSurface -> Color(0xFF132033)
        else -> extra.surface2
    }
    val detailBorder = when {
        snapshot.executionFailed -> if (blueTerminalStyle) Color(0xFFFF6B78) else errorRed.copy(alpha = 0.45f)
        blueTerminalStyle -> Color(0xFF5A9BFF)
        else -> cardBorder
    }

    val animatedProgress by animateFloatAsState(
        targetValue = snapshot.executionProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 320),
        label = "trade_exec_progress",
    )

    val barColor = when {
        snapshot.executionFailed -> if (blueTerminalStyle) Color(0xFFFF6B78) else errorRed
        snapshot.executionCompleted -> if (blueTerminalStyle) Color(0xFF39E58C) else greenTick
        else -> activeAccent
    }

    val isIdle = !snapshot.hasExecutionTracker || snapshot.executionSteps.isEmpty()

    val headerRightText = if (isIdle) "" else snapshot.executionHeaderStatus
    val footerDetailText = snapshot.statusDetail

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("trade_execution_tracker"),
        shape = RoundedCornerShape(if (blueTerminalStyle) 10.dp else 16.dp),
        color = if (blueTerminalStyle) BtechTerminalBlueDeep else cardBg,
        border = if (blueTerminalStyle) BorderStroke(1.dp, BtechTerminalBlueBorder) else null,
        shadowElevation = if (blueTerminalStyle) 4.dp else if (extra.isDark) 3.dp else 5.dp,
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (blueTerminalStyle) {
                        Modifier.background(Brush.linearGradient(listOf(BtechTerminalBlue, BtechTerminalBlueDeep)))
                    } else {
                        Modifier
                    }
                )
                .padding(if (blueTerminalStyle) 10.dp else 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (blueTerminalStyle) Color.White else accentColor,
                        modifier = Modifier.size(if (blueTerminalStyle) 14.dp else 16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Trade Execution",
                        color = if (blueTerminalStyle) Color.White else accentColor,
                        fontSize = if (blueTerminalStyle) 11.sp else 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
                if (headerRightText.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = headerRightText,
                        color = when {
                            snapshot.executionFailed && blueTerminalStyle -> Color(0xFFFFB4BC)
                            snapshot.executionFailed -> errorRed
                            else -> mutedText
                        },
                        fontSize = if (blueTerminalStyle) 9.5.sp else 10.sp,
                        fontWeight = if (snapshot.executionFailed) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (blueTerminalStyle) 6.dp else 8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (blueTerminalStyle) 3.5.dp else 4.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(trackBg),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(if (blueTerminalStyle) 3.5.dp else 4.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(barColor),
                )
            }

            Spacer(modifier = Modifier.height(if (blueTerminalStyle) 8.dp else 10.dp))

            if (isIdle) {
                Text(
                    text = "Waiting for new signal",
                    color = if (blueTerminalStyle) Color(0xFFDCEBFF) else mutedText,
                    fontSize = if (blueTerminalStyle) 10.5.sp else 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .testTag("tracker_waiting_idle"),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(if (blueTerminalStyle) 4.dp else 7.dp)) {
                    snapshot.executionSteps.forEach { step ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier.size(if (blueTerminalStyle) 17.dp else 20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                when (step.status) {
                                    ExecutionStepStatus.COMPLETED -> {
                                        Box(
                                            modifier = Modifier
                                                .size(if (blueTerminalStyle) 15.dp else 17.dp)
                                                .clip(CircleShape)
                                                .background(greenTick),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Completed",
                                                tint = Color.White,
                                                modifier = Modifier.size(if (blueTerminalStyle) 10.dp else 12.dp),
                                            )
                                        }
                                    }
                                    ExecutionStepStatus.ACTIVE -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(if (blueTerminalStyle) 13.dp else 16.dp),
                                            color = if (blueTerminalStyle) Color.White else accentColor,
                                            trackColor = trackBg,
                                            strokeWidth = 2.dp,
                                        )
                                    }
                                    ExecutionStepStatus.ERROR -> {
                                        Box(
                                            modifier = Modifier
                                                .size(if (blueTerminalStyle) 15.dp else 17.dp)
                                                .clip(CircleShape)
                                                .background(errorRed),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Failed",
                                                tint = Color.White,
                                                modifier = Modifier.size(if (blueTerminalStyle) 10.dp else 12.dp),
                                            )
                                        }
                                    }
                                    ExecutionStepStatus.PENDING -> {
                                        Box(
                                            modifier = Modifier
                                                .size(if (blueTerminalStyle) 12.dp else 14.dp)
                                                .border(
                                                    1.5.dp,
                                                    if (blueTerminalStyle) Color(0x66FFFFFF) else mutedText.copy(alpha = 0.35f),
                                                    CircleShape,
                                                ),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(if (blueTerminalStyle) 7.dp else 9.dp))

                            val labelColor = when (step.status) {
                                ExecutionStepStatus.ACTIVE -> if (blueTerminalStyle) Color.White else accentColor
                                ExecutionStepStatus.ERROR -> if (blueTerminalStyle) Color(0xFFFFB4BC) else errorRed
                                ExecutionStepStatus.COMPLETED -> if (blueTerminalStyle) Color(0xFFEAF3FF) else primaryText
                                ExecutionStepStatus.PENDING -> if (blueTerminalStyle) Color(0x99DCEBFF) else mutedText.copy(alpha = 0.65f)
                            }
                            Text(
                                text = step.label,
                                color = labelColor,
                                fontSize = if (blueTerminalStyle) 10.sp else 11.sp,
                                fontWeight = if (step.status == ExecutionStepStatus.ACTIVE || step.status == ExecutionStepStatus.ERROR) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (blueTerminalStyle) 7.dp else 10.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = detailBg,
                ) {
                    Text(
                        text = footerDetailText,
                        color = when {
                            snapshot.executionFailed && blueTerminalStyle -> Color(0xFFFFB4BC)
                            snapshot.executionFailed -> errorRed
                            blueTerminalStyle -> Color(0xFFEAF3FF)
                            else -> primaryText.copy(alpha = 0.9f)
                        },
                        fontSize = if (blueTerminalStyle) 9.5.sp else 10.sp,
                        lineHeight = if (blueTerminalStyle) 13.sp else 14.sp,
                        maxLines = if (blueTerminalStyle) 2 else Int.MAX_VALUE,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = if (blueTerminalStyle) 6.dp else 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedSuccessCheckIcon(
    modifier: Modifier = Modifier,
) {
    val ringColor = Color(0xFF16A34A)
    val fillColor = Color(0xFF22C55E).copy(alpha = 0.14f)
    val progress = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 680,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            ),
        )
    }

    val p = progress.value
    val circleScale = (0.65f + 0.35f * (p / 0.45f).coerceIn(0f, 1f))
    val arcSweep = (p / 0.65f).coerceIn(0f, 1f) * 360f
    val checkPhase = ((p - 0.35f) / 0.65f).coerceIn(0f, 1f)

    androidx.compose.foundation.Canvas(
        modifier = modifier.size(64.dp),
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.044f
        val radius = (minOf(w, h) - strokeWidth) / 2f

        drawCircle(
            color = fillColor,
            radius = radius * circleScale,
            center = Offset(w / 2f, h / 2f),
        )

        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = arcSweep,
            useCenter = false,
            topLeft = Offset((w - radius * 2f) / 2f, (h - radius * 2f) / 2f),
            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
        )

        if (checkPhase > 0f) {
            val start = Offset(w * 0.29f, h * 0.52f)
            val elbow = Offset(w * 0.44f, h * 0.67f)
            val end = Offset(w * 0.72f, h * 0.35f)

            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(start.x, start.y)
                if (checkPhase <= 0.42f) {
                    val t = (checkPhase / 0.42f).coerceIn(0f, 1f)
                    lineTo(
                        start.x + (elbow.x - start.x) * t,
                        start.y + (elbow.y - start.y) * t,
                    )
                } else {
                    lineTo(elbow.x, elbow.y)
                    val t = ((checkPhase - 0.42f) / 0.58f).coerceIn(0f, 1f)
                    lineTo(
                        elbow.x + (end.x - elbow.x) * t,
                        elbow.y + (end.y - elbow.y) * t,
                    )
                }
            }
            drawPath(
                path = path,
                color = ringColor,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                    join = androidx.compose.ui.graphics.StrokeJoin.Round,
                ),
            )
        }
    }
}

@Composable
fun AnimatedFailureCrossIcon(
    modifier: Modifier = Modifier,
) {
    val ringColor = Color(0xFFDC2626)
    val fillColor = Color(0xFFEF4444).copy(alpha = 0.14f)
    val progress = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 650,
                easing = androidx.compose.animation.core.FastOutSlowInEasing,
            ),
        )
    }

    val p = progress.value
    val circleScale = (0.65f + 0.35f * (p / 0.45f).coerceIn(0f, 1f))
    val arcSweep = (p / 0.62f).coerceIn(0f, 1f) * 360f
    val crossPhase = ((p - 0.32f) / 0.68f).coerceIn(0f, 1f)

    androidx.compose.foundation.Canvas(
        modifier = modifier.size(64.dp),
    ) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.044f
        val radius = (minOf(w, h) - strokeWidth) / 2f

        drawCircle(
            color = fillColor,
            radius = radius * circleScale,
            center = Offset(w / 2f, h / 2f),
        )

        drawArc(
            color = ringColor,
            startAngle = -90f,
            sweepAngle = arcSweep,
            useCenter = false,
            topLeft = Offset((w - radius * 2f) / 2f, (h - radius * 2f) / 2f),
            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            ),
        )

        if (crossPhase > 0f) {
            val tl = Offset(w * 0.34f, h * 0.34f)
            val br = Offset(w * 0.66f, h * 0.66f)
            val tr = Offset(w * 0.66f, h * 0.34f)
            val bl = Offset(w * 0.34f, h * 0.66f)

            val firstStroke = (crossPhase / 0.5f).coerceIn(0f, 1f)
            drawLine(
                color = ringColor,
                start = tl,
                end = Offset(
                    tl.x + (br.x - tl.x) * firstStroke,
                    tl.y + (br.y - tl.y) * firstStroke,
                ),
                strokeWidth = strokeWidth,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )

            val secondStroke = ((crossPhase - 0.5f) / 0.5f).coerceIn(0f, 1f)
            if (secondStroke > 0f) {
                drawLine(
                    color = ringColor,
                    start = tr,
                    end = Offset(
                        tr.x + (bl.x - tr.x) * secondStroke,
                        tr.y + (bl.y - tr.y) * secondStroke,
                    ),
                    strokeWidth = strokeWidth,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
    }
}


