package no.uio.ifi.in2000.team39.model.map

import android.content.Context
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import no.uio.ifi.in2000.team39.R
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.maps.Style

object MapStyleInitializer {

    fun setupRasterLayers(style: Style): Pair<RasterLayer, RasterLayer> {
        val osmSource = RasterSource(
            "osm-source",
            TileSet("osm-tiles", "https://tile.openstreetmap.org/{z}/{x}/{y}.png"),
            256
        )

        val esriSource = RasterSource(
            "esri-source",
            TileSet("esri-tiles", "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"),
            256
        )

        val osmLayer = RasterLayer("osm-layer", "osm-source")
        val esriLayer = RasterLayer("esri-layer", "esri-source")

        style.addSource(osmSource)
        style.addLayer(osmLayer)

        style.addSource(esriSource)
        style.addLayer(esriLayer)

        return Pair(osmLayer, esriLayer)
    }

    fun setupMarkerLayer(style: Style, context: Context) {
        val markerSource = GeoJsonSource("marker-source")

        val markerLayer = SymbolLayer("marker-layer", "marker-source").withProperties(
            iconImage("marker-icon"),
            iconAllowOverlap(true),
            iconIgnorePlacement(true)
        )

        style.addSource(markerSource)
        style.addLayer(markerLayer)

        val drawable = AppCompatResources.getDrawable(context, R.drawable.location)
        val bitmap = drawable?.toBitmap(width = 96, height = 96)
        if (bitmap != null) {
            style.addImage("marker-icon", bitmap)
        }
    }
}