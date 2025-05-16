package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import no.uio.ifi.in2000.team39.R

@Composable
fun SolarImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.solarpanels),
        contentDescription = "Solar panels image",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .graphicsLayer { alpha = 0.99f }
            .drawWithCache {
                val brush = Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.2f to Color.Black,
                    0.8f to Color.Black,
                    1f to Color.Transparent
                )
                val horizontal = Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.2f to Color.Black,
                    0.8f to Color.Black,
                    1f to Color.Transparent
                )
                onDrawWithContent {
                    drawContent()
                    drawRect(brush, blendMode = BlendMode.DstIn)
                    drawRect(horizontal, blendMode = BlendMode.DstIn)
                }
            }

    )
}
