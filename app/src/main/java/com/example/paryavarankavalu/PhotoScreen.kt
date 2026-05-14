package com.example.paryavarankavalu

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.android.gms.location.LocationServices
import java.io.ByteArrayOutputStream
import java.io.File

@Composable
fun PhotoScreen(navController: NavController) {

    val context = LocalContext.current

    var photoUri by remember { mutableStateOf<Uri?>(null) }
    val currentLocation = remember { mutableStateOf("Fetching GPS...") }

    var latitude by remember { mutableDoubleStateOf(0.0) }
    var longitude by remember { mutableDoubleStateOf(0.0) }

    fun fetchLatLong() {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val fused = LocationServices.getFusedLocationProviderClient(context)

            fused.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    latitude = location.latitude
                    longitude = location.longitude
                }
            }
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                fetchCurrentCity(context, currentLocation)
                fetchLatLong()
            } else {
                currentLocation.value = "Location permission denied"
            }
        }

    LaunchedEffect(Unit) {
        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fetchCurrentCity(context, currentLocation)
            fetchLatLong()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    fun createImageUri(): Uri {
        val imageFile = File(
            context.cacheDir,
            "report_${System.currentTimeMillis()}.jpg"
        )

        return FileProvider.getUriForFile(
            context,
            "com.example.paryavarankavalu.provider",
            imageFile
        )
    }

    fun compressImage(uri: Uri): ByteArray {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)

        val outputStream = ByteArrayOutputStream()
        var quality = 100

        do {
            outputStream.reset()

            bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                quality,
                outputStream
            )

            quality -= 5

        } while (
            outputStream.toByteArray().size > 500 * 1024 &&
            quality > 10
        )

        return outputStream.toByteArray()
    }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->
            if (!success) {
                photoUri = null
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                photoUri = uri
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF061827))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.clickable {
                    navController.popBackStack()
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                "Upload Photo",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StepCirclePhoto("✓", true, "Location")
            StepCirclePhoto("✓", true, "Details")
            StepCirclePhoto("3", true, "Photo")
            StepCirclePhoto("4", false, "Submit")
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clickable {
                    val uri = createImageUri()
                    photoUri = uri
                    cameraLauncher.launch(uri)
                },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF08243A))
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(photoUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(70.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            "Tap to capture photo",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "or choose from gallery",
                            color = Color.LightGray
                        )
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF08243A))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    "📍 GPS Location: ${currentLocation.value}",
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    "Lat: $latitude, Long: $longitude",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }

        Button(
            onClick = {
                context.startActivity(
                    Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Turn On Location")
        }

        Text(
            "Tips for better reports",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        TipText("Take photo at exact garbage location")
        TipText("Image will be compressed below 500KB")
        TipText("For presentation, gallery upload is allowed")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    galleryLauncher.launch("image/*")
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.Photo, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gallery")
            }

            Button(
                onClick = {
                    val uri = createImageUri()
                    photoUri = uri
                    cameraLauncher.launch(uri)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Default.CameraAlt, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Camera")
            }
        }

        Button(
            onClick = {

                if (latitude == 0.0 || longitude == 0.0) {
                    Toast.makeText(
                        context,
                        "Please turn ON location",
                        Toast.LENGTH_LONG
                    ).show()
                    return@Button
                }

                if (photoUri == null) {
                    Toast.makeText(
                        context,
                        "Please upload photo",
                        Toast.LENGTH_LONG
                    ).show()
                    return@Button
                }

                val compressedImage = compressImage(photoUri!!)
                val imageSizeKB = compressedImage.size / 1024

                Toast.makeText(
                    context,
                    "Compressed Image: ${imageSizeKB}KB",
                    Toast.LENGTH_SHORT
                ).show()

                val description =
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("description") ?: ""

                val location =
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("location") ?: currentLocation.value

                ReportRepository.saveReport(
                    wasteType = navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("wasteType") ?: "Garbage",
                    description = description,
                    location = location,
                    latitude = latitude,
                    longitude = longitude,
                    imageUri = photoUri.toString(),
                    onSuccess = {
                        navController.navigate("submit")
                    },
                    onFailure = {
                        Toast.makeText(
                            context,
                            "Report submit failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            enabled = photoUri != null,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF22C55E), Color(0xFF2563EB))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Submit Report",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
        }
    }
}

@Composable
fun StepCirclePhoto(number: String, active: Boolean, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) Color(0xFF22C55E) else Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text(number, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(label, color = Color.White, fontSize = 12.sp)
    }
}

@Composable
fun TipText(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.Check,
            contentDescription = null,
            tint = Color(0xFF22C55E)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(text, color = Color.White)
    }
}