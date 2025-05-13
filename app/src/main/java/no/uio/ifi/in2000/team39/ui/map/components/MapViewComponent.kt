package no.uio.ifi.in2000.team39.ui.map.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.runtime.rememberUpdatedState
import org.maplibre.android.annotations.PolygonOptions
import org.maplibre.android.plugins.annotation.FillManager


@Composable
fun MapViewComponent(
    mapViewModel: MapViewModel,
    isDrawingMode: Boolean,
    onMapClick: (LatLng) -> Unit
) {
    val context = LocalContext.current
    val currentDrawingMode by rememberUpdatedState(isDrawingMode) // tracks latest value

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
            getMapAsync { map ->
                mapViewModel.setMapLibreMap(map, context)

                map.getStyle { style ->
                    val symbolManager = SymbolManager(this, map, style).apply {
                    iconAllowOverlap = true
                    iconIgnorePlacement = true
                }
                    mapViewModel.setSymbolManager(symbolManager)

                    val fillManager = FillManager(this, map, style)
                    mapViewModel.setFillManager(fillManager)



                    val markerBitmap = vectorToBitmap(context, R.drawable.marker)
                    if (markerBitmap != null) {
                        Log.d("MapViewComponent", "Bitmap loaded successfully, adding to style.")
                        style.addImage("custom_marker", markerBitmap)
                    }

                    map.addOnMapClickListener { latLng ->
                        val point = LatLng(latLng.latitude, latLng.longitude)
                        Log.d("MapViewComponent", "Map clicked at: $point")

                        if (currentDrawingMode) {
                            Log.d("MapViewComponent", "Drawing mode is active. Adding marker.")
                            val symbol = symbolManager.create(
                                SymbolOptions()
                                    .withLatLng(point)
                                    .withIconImage("custom_marker")
                                    .withIconSize(0.8f)
                            )
                            mapViewModel.addSymbol(symbol)


                            // Store the point
                            mapViewModel.addPolygonPoint(point)
                            onMapClick(point)

                            // Clear and draw polygon if enough points
                            if (mapViewModel.getCurrentPolygonPoints().size >= 3) {
                                mapViewModel.drawPolygonWithFill(mapViewModel.getCurrentPolygonPoints())
                            }
                        } else {
                            Log.d("MapViewComponent", "Drawing mode is NOT active. Ignoring click.")
                        }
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