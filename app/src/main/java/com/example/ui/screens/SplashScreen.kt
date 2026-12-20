package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.HunterBackground
import com.example.ui.components.HunterLogoRing
import com.example.ui.theme.HunterThemeTokens
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isProfileLoaded: Boolean,
    isCatalogLoaded: Boolean,
    onFinished: () -> Unit
) {
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion
    var stepIndex by remember { mutableIntStateOf(0) }

    val statusMessages = listOf(
        "INITIALIZING HUNTER SYSTEM",
        "LOADING PERSONAL PROFILE",
        "SYNCHRONIZING FITNESS DATA",
        "AI SYSTEM READY"
    )

    // Advance status strictly as real startup checks complete
    LaunchedEffect(isProfileLoaded, isCatalogLoaded) {
        stepIndex = 0
        delay(if (reducedMotion) 120L else 320L)
        stepIndex = 1
        val waited = if (isProfileLoaded) 220L else 420L
        delay(waited)
        stepIndex = 2
        delay(if (isCatalogLoaded) 220L else 380L)
        stepIndex = 3
        delay(if (reducedMotion) 150L else 360L)
        onFinished()
    }

    val particles = remember {
        listOf(
            Offset(0.15f, 0.22f) to 3f,
            Offset(0.82f, 0.18f) to 2.5f,
            Offset(0.28f, 0.72f) to 2f,
            Offset(0.75f, 0.68f) to 3f,
            Offset(0.55f, 0.14f) to 2f,
            Offset(0.9f, 0.48f) to 2.5f,
            Offset(0.1f, 0.56f) to 2f
        )
    }
    val drift = if (reducedMotion) 0f else {
        rememberInfiniteTransition(label = "particles").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(4500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pDrift"
        ).value
    }

    HunterBackground {
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEachIndexed { idx, (pos, r) ->
                val yOffset = if (idx % 2 == 0) drift * 18f else -drift * 18f
                drawCircle(
                    color = (if (idx % 3 == 0) colors.tertiary else colors.primary).copy(alpha = 0.45f),
                    radius = r.dp.toPx(),
                    center = Offset(size.width * pos.x, size.height * pos.y + yOffset)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HunterLogoRing(size = 152.dp)
            Spacer(Modifier.height(28.dp))
            Text(
                text = "HUNTER AI",
                style = MaterialTheme.typography.displayLarge.copy(
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "EVOLVE BEYOND LIMITS",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                color = colors.primary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(42.dp))
            Box(
                modifier = Modifier.widthIn(max = 260.dp),
                contentAlignment = Alignment.Center
            ) {
                LinearProgressIndicator(
                    progress = { (stepIndex + 1) / statusMessages.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.border),
                    color = colors.primary,
                    trackColor = colors.border.copy(alpha = 0.4f)
                )
            }
            Spacer(Modifier.height(14.dp))
            AnimatedContent(
                targetState = statusMessages[stepIndex],
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                label = "initStatus"
            ) { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                    color = colors.silver,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
