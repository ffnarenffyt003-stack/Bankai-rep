package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.HunterRank
import com.example.data.LevelUpEvent
import com.example.ui.theme.HunterThemeTokens

@Composable
fun HunterBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion

    val drift = if (reducedMotion) 0f else {
        val transition = rememberInfiniteTransition(label = "bgDrift")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(14000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "driftPhase"
        ).value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (colors.hasAnimeBackdrop) {
            Image(
                painter = painterResource(id = R.drawable.img_anime_bg_1797646623414),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.45f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.background.copy(alpha = 0.52f),
                                colors.background.copy(alpha = 0.72f),
                                colors.background.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.primary.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * (0.85f - drift * 0.1f), size.height * 0.08f),
                        radius = size.maxDimension * 0.45f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.tertiary.copy(alpha = 0.07f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * (0.12f + drift * 0.08f), size.height * 0.85f),
                        radius = size.maxDimension * 0.48f
                    )
                )
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = HunterThemeTokens.colors
    val borderBrush = if (accentBorder) {
        Brush.linearGradient(
            listOf(
                colors.primary.copy(alpha = 0.55f),
                colors.secondary.copy(alpha = 0.25f),
                colors.tertiary.copy(alpha = 0.35f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                colors.border.copy(alpha = 0.85f),
                colors.border.copy(alpha = 0.45f)
            )
        )
    }

    val shape = RoundedCornerShape(18.dp)
    val baseModifier = modifier
        .clip(shape)
        .background(colors.surface.copy(alpha = 0.88f))
        .border(width = 1.dp, brush = borderBrush, shape = shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }
        .padding(padding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun HunterLogoRing(
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion

    val rotation: Float
    val pulse: Float
    if (reducedMotion) {
        rotation = 0f
        pulse = 0.65f
    } else {
        val transition = rememberInfiniteTransition(label = "logoRing")
        rotation = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(16000, easing = LinearEasing)
            ),
            label = "ringRotate"
        ).value
        pulse = transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ringPulse"
        ).value
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = this.size.minDimension * 0.032f
            val inset = strokeW * 1.5f
            val arcSize = Size(this.size.width - inset * 2, this.size.height - inset * 2)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.primary.copy(alpha = 0.22f * pulse),
                        Color.Transparent
                    )
                ),
                radius = this.size.minDimension * 0.52f
            )

            rotate(rotation) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            colors.primary,
                            colors.secondary,
                            Color.Transparent,
                            colors.tertiary.copy(alpha = 0.8f),
                            colors.primary
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }

            rotate(-rotation * 0.6f) {
                drawArc(
                    color = colors.silver.copy(alpha = 0.35f),
                    startAngle = 40f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(inset * 2.2f, inset * 2.2f),
                    size = Size(this.size.width - inset * 4.4f, this.size.height - inset * 4.4f),
                    style = Stroke(width = strokeW * 0.55f, cap = StrokeCap.Round)
                )
            }
        }

        Image(
            painter = painterResource(id = R.drawable.img_hunter_crest_1797646621267),
            contentDescription = "HUNTER AI emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.72f)
                .clip(CircleShape)
                .border(1.dp, colors.primary.copy(alpha = 0.4f), CircleShape)
        )
    }
}

@Composable
fun TelemetryProgressRing(
    progress: Float,
    valueText: String,
    label: String,
    accentColor: Color,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 7.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
                drawArc(
                    color = colors.border.copy(alpha = 0.55f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                if (animatedProgress > 0.005f) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(accentColor, colors.secondary, accentColor)
                        ),
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
            maxLines = 1
        )
    }
}

@Composable
fun XpProgressBar(
    currentInLevel: Int,
    levelSpan: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(if (reducedMotion) 0 else 700, easing = FastOutSlowInEasing),
        label = "xpBar"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "XP PROGRESSION",
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted
            )
            Text(
                text = "$currentInLevel / $levelSpan XP",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.border.copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated.coerceAtLeast(0.02f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(colors.primary, colors.secondary, colors.tertiary)
                        )
                    )
            )
        }
    }
}

@Composable
fun RankEmblemBadge(
    rank: HunterRank,
    level: Int,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val accent = Color(rank.accentHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.14f))
            .border(1.2.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = rank.code.substringBefore("-"),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = accent
            )
            Text(
                text = "L$level",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LevelUpOverlay(
    event: LevelUpEvent,
    onDismiss: () -> Unit
) {
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion
    val pulse = if (reducedMotion) 1f else {
        val transition = rememberInfiniteTransition(label = "lvlPulse")
        transition.animateFloat(
            initialValue = 0.7f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        ).value
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.84f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            accentBorder = true,
            padding = PaddingValues(28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "EVOLUTION MILESTONE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(18.dp))
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(120.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(
                                    colors.primary.copy(alpha = 0.35f),
                                    Color.Transparent
                                )
                            ),
                            radius = (size.minDimension / 2f) * pulse
                        )
                    }
                    HunterLogoRing(size = 104.dp)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "LEVEL ${event.newLevel}",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${event.rankName.uppercase()}  •  ${event.rankCode}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = event.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.silver,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "CONTINUE",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
