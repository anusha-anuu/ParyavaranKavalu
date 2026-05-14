package com.example.paryavarankavalu

import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

object ReportRepository {

    private val db = FirebaseFirestore.getInstance()

    fun saveReport(
        wasteType: String,
        description: String,
        location: String,
        latitude: Double,
        longitude: Double,
        imageUri: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val reportId = UUID.randomUUID().toString()
        val userId = FirebaseAuthManager.currentUserId()

        if (userId == null) {
            onFailure("User not logged in")
            return
        }

        val report = hashMapOf(
            "reportId" to reportId,
            "userId" to userId,
            "wasteType" to wasteType,
            "description" to description,
            "location" to location,
            "latitude" to latitude,
            "longitude" to longitude,
            "imageUri" to imageUri,
            "status" to "reported",
            "points" to 20,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("reports")
            .document(reportId)
            .set(report)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onFailure(it.message ?: "Report save failed")
            }
    }
}