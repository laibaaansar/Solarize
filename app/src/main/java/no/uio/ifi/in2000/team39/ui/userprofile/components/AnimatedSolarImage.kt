package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.animation.core.*
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.R

@Composable
fun AnimatedSolarImage() {
    val offsetX = remember { Animatable(-600f) }
    val scale = remember { Animatable(0.8f) }

    LaunchedEffect(Unit) {
        launch {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 1000,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    Image(
        painter = painterResource(id = R.drawable.solarpanelss),
        contentDescription = "Solar panels image",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .offset(x = offsetX.value.dp)
            .scale(scale.value)
            .fillMaxWidth()
            .aspectRatio(1.4f)
            .graphicsLayer { alpha = 0.99f }
            .drawWithCache {
                val gradient = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black,
                        Color.Black,
                        Color.Transparent
                    ),
                    startY = size.height * 0.05f,
                    endY = size.height * 0.95f
                )
                onDrawWithContent {
                    drawContent()
                    drawRect(brush = gradient, blendMode = BlendMode.DstIn)
                }
            }
    )
}

