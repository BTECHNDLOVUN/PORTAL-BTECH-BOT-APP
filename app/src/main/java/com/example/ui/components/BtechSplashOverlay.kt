package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max

/**
 * Netflix-inspired launch animation featuring the BTECH logo over the sky-blue to violet mist gradient.
 */
@Composable
fun BtechSplashOverlay(
    modifier: Modifier = Modifier,
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoEntryScale = remember { Animatable(0.72f) }
    val textReveal = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(-0.4f) }
    val zoomScale = remember { Animatable(1.0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            // Logo springy Netflix-style pop-in -> steady -> cinematic zoom exit
            launch {
                logoAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                )
            }
            launch {
                logoEntryScale.animateTo(
                    targetValue = 1.05f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                )
                logoEntryScale.animateTo(
                    targetValue = 1.0f,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                )
                delay(650)
                zoomScale.animateTo(
                    targetValue = 1.24f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                )
            }
            // Wordmark & horizon bar reveal
            launch {
                delay(380)
                textReveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                )
            }
            // Specular light-sweep across the logo badge
            launch {
                delay(520)
                sheenProgress.animateTo(
                    targetValue = 1.6f,
                    animationSpec = tween(durationMillis = 680, easing = LinearEasing),
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FF))
            .testTag("splash_screen_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        // Luminous mist-white -> sky-blue -> purple-violet atmospheric gradient
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseSpan = max(w, h) * 0.56f

            drawRect(color = Color(0xFFF7F9FF))

            // Sky-blue radial bloom (left-center)
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF5D9CFF).copy(alpha = 0.88f),
                        0.38f to Color(0xFF81B6FF).copy(alpha = 0.62f),
                        0.72f to Color(0xFFC2DBFF).copy(alpha = 0.24f),
                        1.0f to Color.Transparent,
                    ),
                    center = Offset(w * 0.28f, h * 0.48f),
                    radius = baseSpan * 0.88f,
                ),
            )

            // Purple-violet radial bloom (center-right)
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF7E3AF2).copy(alpha = 0.90f),
                        0.36f to Color(0xFF9333EA).copy(alpha = 0.66f),
                        0.70f to Color(0xFFD0A8FF).copy(alpha = 0.24f),
                        1.0f to Color.Transparent,
                    ),
                    center = Offset(w * 0.70f, h * 0.52f),
                    radius = baseSpan * 0.92f,
                ),
            )

            // Soft indigo merge glow behind center emblem
            drawRect(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF6B5CFF).copy(alpha = 0.44f),
                        0.55f to Color(0xFF8C7AFF).copy(alpha = 0.16f),
                        1.0f to Color.Transparent,
                    ),
                    center = Offset(w * 0.50f, h * 0.50f),
                    radius = baseSpan * 0.72f,
                ),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    val s = logoEntryScale.value * zoomScale.value
                    scaleX = s
                    scaleY = s
                },
        ) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .alpha(logoAlpha.value),
                contentAlignment = Alignment.Center,
            ) {
                // Soft ambient white halo behind the logo badge
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.18f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.minDimension * 0.52f,
                        ),
                    )
                }

                Surface(
                    modifier = Modifier.size(112.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    shadowElevation = 18.dp,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.btech_logo),
                            contentDescription = stringResource(id = R.string.app_name),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                        )

                        // Specular light-sweep sheen across the logo badge
                        val sp = sheenProgress.value
                        if (sp in -0.35f..1.55f) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(28.dp)),
                            ) {
                                val w = size.width
                                val h = size.height
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.44f to Color.White.copy(alpha = 0.0f),
                                            0.50f to Color.White.copy(alpha = 0.55f),
                                            0.56f to Color.White.copy(alpha = 0.0f),
                                            1.0f to Color.Transparent,
                                        ),
                                        start = Offset(w * (sp - 0.45f), 0f),
                                        end = Offset(w * (sp + 0.45f), h),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val t = textReveal.value
            val letterSpacingSp = 1.2f + (t * 2.4f)
            val translateY = (1f - t) * 14f

            Text(
                text = "BTECH FINANCE",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = letterSpacingSp.sp,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color(0x40181242),
                        offset = Offset(0f, 3f),
                        blurRadius = 12f,
                    ),
                ),
                modifier = Modifier
                    .alpha(t)
                    .graphicsLayer { translationY = translateY },
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Expanding horizon light bar beneath the wordmark
            Box(
                modifier = Modifier
                    .width((124f * t).dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .alpha(t * 0.85f)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.15f),
                                Color.White,
                                Color.White.copy(alpha = 0.15f),
                            ),
                        ),
                    ),
            )
        }
    }
}
