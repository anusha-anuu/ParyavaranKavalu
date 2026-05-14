package com.example.paryavarankavalu

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(navController: NavController) {

    val context = LocalContext.current
    val reports = remember { mutableStateListOf<Map<String, Any>>() }

    var myLat by remember { mutableDoubleStateOf(12.2958) }
    var myLng by remember { mutableDoubleStateOf(76.6394) }

    LaunchedEffect(Unit) {

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            LocationServices.getFusedLocationProviderClient(context)
                .lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        myLat = location.latitude
                        myLng = location.longitude
                    }
                }
        }

        FirebaseFirestore.getInstance()
            .collection("reports")
            .addSnapshotListener { result, _ ->

                if (result != null) {
                    reports.clear()
                    reports.addAll(
                        result.documents.mapNotNull { it.data }
                    )
                }
            }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),

        factory = { ctx ->

            Configuration.getInstance().load(
                ctx,
                ctx.getSharedPreferences(
                    "osm",
                    Context.MODE_PRIVATE
                )
            )

            MapView(ctx).apply {

                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)

                controller.setZoom(15.0)

                controller.setCenter(
                    GeoPoint(myLat, myLng)
                )
            }
        },

        update = { mapView ->

            mapView.overlays.clear()

            val myMarker = Marker(mapView)
            myMarker.position = GeoPoint(myLat, myLng)
            myMarker.title = "My Current Location"
            myMarker.snippet = "You are here"
            myMarker.icon = createCircleMarker(Color.BLUE)
            myMarker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_CENTER
            )

            mapView.overlays.add(myMarker)

            reports.forEach { report ->

                val lat = report["latitude"] as? Double
                val lng = report["longitude"] as? Double
                val status = report["status"] as? String ?: "reported"
                val wasteType = report["wasteType"] as? String ?: "Waste Report"
                val location = report["location"] as? String ?: ""

                if (lat != null && lng != null) {

                    val marker = Marker(mapView)

                    marker.position = GeoPoint(lat, lng)
                    marker.title = wasteType
                    marker.snippet = location

                    marker.setAnchor(
                        Marker.ANCHOR_CENTER,
                        Marker.ANCHOR_CENTER
                    )

                    marker.icon =
                        when (status) {
                            "resolved" -> createCircleMarker(Color.GREEN)
                            "in_progress" -> createCircleMarker(Color.rgb(255, 165, 0))
                            else -> createCircleMarker(Color.RED)
                        }

                    mapView.overlays.add(marker)
                }
            }

            mapView.controller.setCenter(
                GeoPoint(myLat, myLng)
            )

            mapView.invalidate()
        }
    )
}

fun createCircleMarker(color: Int): GradientDrawable {

    return GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
        setStroke(4, Color.WHITE)
        setSize(48, 48)
    }
}