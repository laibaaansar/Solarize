package no.uio.ifi.in2000.team39.ui.userprofile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import no.uio.ifi.in2000.team39.R
import androidx.compose.ui.draw.clip               // <— clip

@Composable
fun SolarImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.solarpanelss),
        contentDescription = "Solar panels image",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .graphicsLayer { alpha = 0.99f }
            .drawWithCache {
                val center = size.center
                val radius = size.maxDimension / 2f

                val brush = Brush.radialGradient(
                    0f to Color.Black,
                    0.8f to Color.Black,
                    1f to Color.Transparent,
                    center = center,
                    radius = radius
                )

                onDrawWithContent {
                    drawContent()
                    drawRect(brush, blendMode = BlendMode.DstIn)
                }
            }

    )
}
