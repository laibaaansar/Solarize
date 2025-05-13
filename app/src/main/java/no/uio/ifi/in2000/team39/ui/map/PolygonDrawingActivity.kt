import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.maplibre.android.geometry.LatLng
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.Polygon as JTSPolygon

@Composable
fun PolygonDrawingScreen(
    modifier: Modifier = Modifier,
    points: MutableList<LatLng>,
    onClear: () -> Unit,
    onUndo: () -> Unit // ← Add this line
) {
    var area by remember { mutableStateOf(0.0) }

    LaunchedEffect(points.size) {
        area = calculateArea(points)
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Area: ${"%.2f".format(area)} m²", modifier = Modifier.padding(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = onUndo) {
                Text("Undo Last Point")
            }
            Button(onClick = onClear) {
                Text("Finish Drawing")
            }
        }
    }
}

fun calculateArea(points: List<LatLng>): Double {
    if (points.size < 3) return 0.0

    val factory = GeometryFactory()
    val coordinates = points.map { Coordinate(it.longitude, it.latitude) }.toTypedArray()

    // Close the polygon loop
    val closedCoordinates = coordinates + coordinates.first()

    val polygon: JTSPolygon = factory.createPolygon(closedCoordinates)
    return polygon.area
}