package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team39.R
import kotlin.math.roundToInt

@Composable
fun AnimatedCat(
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val offsetY = remember { Animatable(300f) } // Starter under skjermen
    val scale = remember { Animatable(0.8f) }

    LaunchedEffect(Unit) {
        launch {
            offsetY.animateTo(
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
                animationSpec = tween(durationMillis = 800, easing = EaseOutCubic)
            )
        }
    }

    Image(
        painter = painterResource(id = R.drawable.cat),
        contentDescription = "Cat character",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .offset { IntOffset(x = 0, y = offsetY.value.roundToInt()) }
            .scale(scale.value)
    )
}
