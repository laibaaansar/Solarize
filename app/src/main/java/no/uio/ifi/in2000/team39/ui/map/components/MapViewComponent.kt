package no.uio.ifi.in2000.team39.ui.map.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import no.uio.ifi.in2000.team39.R
import no.uio.ifi.in2000.team39.ui.map.MapViewModel
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.plugins.annotation.SymbolManager
import org.maplibre.android.plugins.annotation.SymbolOptions
import org.maplibre.android.utils.BitmapUtils

@Composable
fun MapViewComponent(
    mapViewModel: MapViewModel,
    onMapClick: (LatLng) -> Unit
) {
    val context = LocalContext.current

    // Remember the MapView to preserve its state across recompositions
    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
            getMapAsync { map ->
                mapViewModel.setMapLibreMap(map, context)

                // Set up the SymbolManager for markers
                map.getStyle { style ->
                    val symbolManager = SymbolManager(this, map, style).apply {
                        iconAllowOverlap = true
                        iconIgnorePlacement = true
                    }

                    // Load the vector drawable as a bitmap
                    val markerBitmap = vectorToBitmap(context, R.drawable.marker)
                    if (markerBitmap != null) {
                        style.addImage("custom_marker", markerBitmap)
                    }

                    // Handle map clicks
                    map.addOnMapClickListener { latLng ->
                        val point = LatLng(latLng.latitude, latLng.longitude)

                        // Add a marker for each point
                        symbolManager.create(
                            SymbolOptions()
                                .withLatLng(point)
                                .withIconImage("custom_marker")
                                .withIconSize(0.8f)
                        )

                        // Call the map click handler
                        onMapClick(point)
                        true
                    }
                }
            }
        }
    }

    AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
}

fun vectorToBitmap(context: Context, @DrawableRes drawableId: Int): Bitmap? {
    val drawable = ContextCompat.getDrawable(context, drawableId) ?: return null
    val bitmap = Bitmap.createBitmap(
        drawable.intrinsicWidth,
        drawable.intrinsicHeight,
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}