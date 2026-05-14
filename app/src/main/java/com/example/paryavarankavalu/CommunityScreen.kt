package com.example.paryavarankavalu

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.firestore.FirebaseFirestore

data class VolunteerReport(
    val reportId: String = "",
    val wasteType: String = "",
    val location: String = "",
    val description: String = "",
    val imageUri: String = "",
    val status: String = "reported"
)

@Composable
fun CommunityScreen(navController: NavController) {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    val isVolunteer =
        FirebaseAuthManager.currentUserEmail() == "volunteer@gmail.com"

    var reports by remember {
        mutableStateOf<List<VolunteerReport>>(emptyList())
    }

    LaunchedEffect(Unit) {
        db.collection("reports")
            .addSnapshotListener { result, _ ->
                if (result != null) {
                    reports = result.documents.map { doc ->
                        VolunteerReport(
                            reportId = doc.id,
                            wasteType = doc.getString("wasteType") ?: "Waste Report",
                            location = doc.getString("location") ?: "",
                            description = doc.getString("description") ?: "",
                            imageUri = doc.getString("imageUri") ?: "",
                            status = doc.getString("status") ?: "reported"
                        )
                    }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF021526))
            .padding(16.dp)
    ) {

        Text(
            text = if (isVolunteer) "Volunteer Cleanup Panel" else "Community Reports",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = if (isVolunteer)
                "Swachh Bharat / Corporation team actions"
            else
                "Track cleanup status of public reports",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(reports.size) { index ->

                val report = reports[index]

                VolunteerReportCard(
                    report = report,
                    isVolunteer = isVolunteer,
                    onStatusChange = { newStatus ->

                        db.collection("reports")
                            .document(report.reportId)
                            .update("status", newStatus)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    context,
                                    "Status updated to $newStatus",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                )
            }
        }
    }
}

@Composable
fun VolunteerReportCard(
    report: VolunteerReport,
    isVolunteer: Boolean,
    onStatusChange: (String) -> Unit
) {
    val context = LocalContext.current

    val statusColor = when (report.status) {
        "seen" -> Color(0xFF2563EB)
        "in_progress" -> Color(0xFFF59E0B)
        "resolved" -> Color(0xFF16A34A)
        else -> Color(0xFFEF4444)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Icon(
                    Icons.Default.CleaningServices,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.wasteType,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Status: ${report.status.uppercase()}",
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (report.imageUri.isNotBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(report.imageUri),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(6.dp))
                Text(report.location, color = Color.Gray, fontSize = 13.sp)
            }

            if (report.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(report.description)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isVolunteer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onStatusChange("seen") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2563EB)
                        )
                    ) {
                        Text("Seen", fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onStatusChange("in_progress") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B)
                        )
                    ) {
                        Text("Progress", fontSize = 12.sp)
                    }

                    Button(
                        onClick = { onStatusChange("resolved") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A)
                        )
                    ) {
                        Text("Cleaned", fontSize = 12.sp)
                    }

                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        val gmmIntentUri = Uri.parse(
                            "google.navigation:q=${report.location}"
                        )

                        val mapIntent = Intent(
                            Intent.ACTION_VIEW,
                            gmmIntentUri
                        )

                        mapIntent.setPackage("com.google.android.apps.maps")
                        context.startActivity(mapIntent)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F766E)
                    )
                ) {
                    Text("Navigate")
                }
            }
        }
    }
}