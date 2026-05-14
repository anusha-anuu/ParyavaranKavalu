package com.example.paryavarankavalu

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

data class UserReport(
    val reportId: String = "",
    val wasteType: String = "",
    val description: String = "",
    val location: String = "",
    val status: String = "",
    val points: Long = 0,
    val imageUri: String = ""
)

@Composable
fun MyReportsScreen(navController: NavController) {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var reports by remember { mutableStateOf<List<UserReport>>(emptyList()) }

    LaunchedEffect(Unit) {
        val userId = FirebaseAuthManager.currentUserId()

        if (userId != null) {
            db.collection("reports")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { result, _ ->
                    if (result != null) {
                        reports = result.documents.map { doc ->
                            UserReport(
                                reportId = doc.id,
                                wasteType = doc.getString("wasteType") ?: "",
                                description = doc.getString("description") ?: "",
                                location = doc.getString("location") ?: "",
                                status = doc.getString("status") ?: "",
                                points = doc.getLong("points") ?: 0,
                                imageUri = doc.getString("imageUri") ?: ""
                            )
                        }
                    }
                }
        }
    }

    val totalReports = reports.size
    val clearedReports = reports.count { it.status == "resolved" }
    val pendingReports = reports.count { it.status != "resolved" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F7))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, null)
            }

            Spacer(modifier = Modifier.weight(1f))

            Text("My Reports", fontSize = 24.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.weight(1f))

            Icon(Icons.Default.Share, null)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReportCountCard(totalReports.toString(), "Submitted", Color(0xFF2563EB), Modifier.weight(1f))
            ReportCountCard(clearedReports.toString(), "Cleared", Color(0xFF22C55E), Modifier.weight(1f))
            ReportCountCard(pendingReports.toString(), "Pending", Color(0xFFEF4444), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (reports.isEmpty()) {
            Text("No reports submitted yet", fontSize = 18.sp, color = Color.Gray)
        } else {
            reports.forEach { report ->
                RealReportCard(
                    report = report,
                    onDelete = {
                        db.collection("reports")
                            .document(report.reportId)
                            .delete()
                            .addOnSuccessListener {
                                Toast.makeText(context, "Report deleted", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Delete failed", Toast.LENGTH_SHORT).show()
                            }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ReportCountCard(number: String, label: String, color: Color, modifier: Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(number, color = color, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(label, fontSize = 12.sp)
        }
    }
}

@Composable
fun RealReportCard(
    report: UserReport,
    onDelete: () -> Unit
) {
    val resolved = report.status == "resolved"
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Report?") },
            text = { Text("Are you sure you want to delete this report?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(
                    onClick = {},
                    label = { Text(if (resolved) "Resolved" else "Pending") },
                    leadingIcon = {
                        Icon(
                            if (resolved) Icons.Default.CheckCircle else Icons.Default.Warning,
                            null
                        )
                    }
                )

                Spacer(modifier = Modifier.weight(1f))

                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, null, tint = Color.Red)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                report.wasteType.ifBlank { "Waste Report" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (report.imageUri.isNotBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(report.imageUri),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            Row {
                Icon(Icons.Default.LocationOn, null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(6.dp))
                Text(report.location, color = Color.Gray)
            }

            if (report.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(report.description)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Status Timeline", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(10.dp))

            TimelineItem("Reported", "Submitted", Color(0xFF22C55E))

            if (resolved) {
                TimelineItem("Resolved", "Completed", Color(0xFF22C55E))
                Text("Thank you! This area is now clean.", color = Color.Gray)
            } else {
                TimelineItem("Pending", "Waiting", Color(0xFFEF4444))
                Text("Cleanup is not completed yet.", color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("You Earned", fontWeight = FontWeight.Bold)
                        Text(
                            "+${report.points} Eco-Karma Points",
                            color = Color(0xFF16A34A),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text("🌿", fontSize = 34.sp)
                }
            }
        }
    }
}

@Composable
fun TimelineItem(title: String, time: String, color: Color) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(time, color = Color.Gray, fontSize = 13.sp)
    }
}