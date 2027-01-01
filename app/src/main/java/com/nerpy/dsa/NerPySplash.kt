package com.nerpy.dsa

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import kotlin.math.max

private const val TOTAL_MS = 3500
private const val ART = 2048f // coordinate space of the original artwork

private val DropEase = CubicBezierEasing(0.3f, 0.7f, 0.3f, 1f)
private val StickEase = CubicBezierEasing(0.5f, 0f, 0.8f, 0.6f)
private val OutEase = CubicBezierEasing(0f, 0f, 0.58f, 1f)
private val InOutEase = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

private fun progress(t: Float, start: Float, duration: Float) =
    ((t - start) / duration).coerceIn(0f, 1f)

/** CSS-like keyframes: easing is applied to each segment. */
private fun frames(p: Float, easing: Easing, vararg keys: Pair<Float, Float>): Float {
    if (p <= keys.first().first) return keys.first().second
    for (i in 1 until keys.size) {
        val (t1, v1) = keys[i]
        if (p <= t1) {
            val (t0, v0) = keys[i - 1]
            return v0 + (v1 - v0) * easing.transform((p - t0) / (t1 - t0))
        }
    }
    return keys.last().second
}

/** 0 -> 1 -> 0 loop that begins at [start]. */
private fun loop(t: Float, start: Float, period: Float): Float {
    if (t < start) return 0f
    val p = ((t - start) % period) / period
    return frames(p, InOutEase, 0f to 0f, 0.5f to 1f, 1f to 0f)
}

@Composable
fun NerPySplash(onFinished: () -> Unit) {
    val time = remember { Animatable(0f) }
    val finished by rememberUpdatedState(onFinished)

    val hasFinished = remember { booleanArrayOf(false) }

    LaunchedEffect(Unit) {
        time.animateTo(TOTAL_MS.toFloat(), tween(TOTAL_MS, easing = LinearEasing))
        if (!hasFinished[0]) {
            hasFinished[0] = true
            finished()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFEAF5FF)),
        contentAlignment = Alignment.Center
    ) {
        val stage: Dp = min(maxWidth * 0.7f, 300.dp)
        val shadowWidth: Dp = min(maxWidth * 0.45f, 190.dp)
        val screenHeight = maxHeight

        // Soft white glow behind the mascot
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.4f)
            drawRect(
                Brush.radialGradient(
                    listOf(Color.White, Color(0xFFEAF5FF)),
                    center = center,
                    radius = max(size.width, size.height) * 0.75f
                )
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Drop in with jelly bounce
            Box(
                Modifier
                    .size(stage)
                    .graphicsLayer {
                        val p = progress(time.value, 0f, 1000f)
                        translationY = frames(
                            p, DropEase,
                            0f to -screenHeight.toPx() * 0.7f,
                            0.55f to 0f,
                            0.72f to -26.dp.toPx(),
                            0.86f to 0f,
                            1f to 0f
                        )
                        scaleX = frames(p, DropEase, 0f to 0.9f, 0.55f to 1.14f, 0.72f to 0.95f, 0.86f to 1.05f, 1f to 1f)
                        scaleY = frames(p, DropEase, 0f to 1.1f, 0.55f to 0.84f, 0.72f to 1.05f, 0.86f to 0.95f, 1f to 1f)
                    }
            ) {
                // Gentle float
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationY = -10.dp.toPx() * loop(time.value, 1100f, 2400f) }
                ) {
                    // Squish when the code symbol hits the belly
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.5f, 0.85f)
                                val p = progress(time.value, 1710f, 600f)
                                scaleX = frames(p, OutEase, 0f to 1f, 0.25f to 1.1f, 0.55f to 0.95f, 0.8f to 1.03f, 1f to 1f)
                                scaleY = frames(p, OutEase, 0f to 1f, 0.25f to 0.9f, 0.55f to 1.05f, 0.8f to 0.97f, 1f to 1f)
                            }
                    ) {
                        Image(
                            painter = painterResource(R.drawable.nerpy_body),
                            contentDescription = "Nerdsa mascot",
                            modifier = Modifier.fillMaxSize()
                        )
                        Eye(R.drawable.nerpy_eye_left, stage, 707f) { time.value }
                        Eye(R.drawable.nerpy_eye_right, stage, 1173f) { time.value }
                        CodeSymbol(stage) { time.value }
                    }
                }
            }

            // Ground shadow
            Canvas(Modifier.size(shadowWidth, 14.dp)) {
                val t = time.value
                val intro = progress(t, 0f, 1000f)
                val s = if (t < 1100f) {
                    frames(intro, InOutEase, 0f to 0.2f, 0.55f to 1.15f, 1f to 1f)
                } else {
                    1f - 0.12f * loop(t, 1100f, 2400f)
                }
                val alpha = 0.14f * frames(intro, InOutEase, 0f to 0f, 0.55f to 1f, 1f to 1f)
                val radius = size.width / 2f * s
                scale(scaleX = 1f, scaleY = size.height / size.width, pivot = center) {
                    drawCircle(
                        Brush.radialGradient(
                            0.7f to Color(0xFF1E3A5F).copy(alpha = alpha),
                            1f to Color.Transparent,
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
        }
    }
}

@Composable
private fun Eye(drawable: Int, stage: Dp, left: Float, time: () -> Float) {
    Image(
        painter = painterResource(drawable),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        modifier = Modifier
            .offset(x = stage * (left / ART), y = stage * (930f / ART))
            .size(stage * (166f / ART), stage * (264f / ART))
            .graphicsLayer {
                val p = progress(time(), 2400f, 240f)
                scaleY = frames(p, InOutEase, 0f to 1f, 0.5f to 0.08f, 1f to 1f)
            }
    )
}

@Composable
private fun CodeSymbol(stage: Dp, time: () -> Float) {
    val brightness by remember {
        derivedStateOf {
            frames(progress(time(), 1150f, 700f), StickEase, 0f to 0.25f, 0.75f to 0.25f, 1f to 1f)
        }
    }
    Image(
        painter = painterResource(R.drawable.nerpy_code),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
        colorFilter = ColorFilter.colorMatrix(
            ColorMatrix().apply { setToScale(brightness, brightness, brightness, 1f) }
        ),
        modifier = Modifier
            .offset(x = stage * (885f / ART), y = stage * (1575f / ART))
            .size(stage * (280f / ART), stage * (200f / ART))
            .graphicsLayer {
                val p = progress(time(), 1150f, 700f)
                alpha = frames(p, StickEase, 0f to 0f, 0.15f to 1f)
                translationY = frames(p, StickEase, 0f to size.height * 2.6f, 0.8f to 0f)
                rotationZ = frames(p, StickEase, 0f to -25f, 0.8f to 4f, 0.9f to 0f)
                scaleX = frames(p, StickEase, 0f to 3.4f, 0.8f to 0.8f, 0.9f to 1.25f, 1f to 1f)
                scaleY = frames(p, StickEase, 0f to 3.4f, 0.8f to 0.8f, 0.9f to 0.85f, 1f to 1f)
            }
    )
}
