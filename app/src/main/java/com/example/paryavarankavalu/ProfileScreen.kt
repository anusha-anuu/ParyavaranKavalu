package com.example.paryavarankavalu

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ProfileScreen(navController: NavController) {

    val context = LocalContext.current

    var userName by remember { mutableStateOf("Loading...") }
    var reportCount by remember { mutableStateOf(0) }
    var resolvedCount by remember { mutableStateOf(0) }
    var pointsCount by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        val userId = FirebaseAuthManager.currentUserId()

        if (userId != null) {
            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener {
                    userName = it.getString("name") ?: "Eco User"
                }

            db.collection("reports")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { result ->
                    reportCount = result.size()

                    resolvedCount = result.documents.count {
                        it.getString("status") == "resolved"
                    }

                    pointsCount = result.documents.sumOf {
                        it.getLong("points")?.toInt() ?: 0
                    }
                }
        }
    }

    Scaffold(
        bottomBar = { BottomNavigationBar(navController) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("report") },
                containerColor = Color(0xFF22C55E)
            ) {
                Icon(Icons.Default.Add, null)
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF021526))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        navController.navigate("community")
                    }
                ) {
                    Icon(Icons.Default.Groups, null, tint = Color.White)
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    "Profile",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.weight(1f))

                Icon(Icons.Default.Notifications, null, tint = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF08243A))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3B82F6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👤", fontSize = 48.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                userName,
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Green Guardian 🌿",
                                color = Color.LightGray,
                                fontSize = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileStat(reportCount.toString(), "Reports")
                        ProfileStat(resolvedCount.toString(), "Resolved")
                        ProfileStat(pointsCount.toString(), "Points")
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF062B45))
            ) {
                Column {

                    ProfileMenuItem(Icons.Default.List, "My Reports") {
                        navController.navigate("reports")
                    }

                    ProfileMenuItem(Icons.Default.EmojiEvents, "My Badges") {
                        navController.navigate("rewards")
                    }

                    ProfileMenuItem(Icons.Default.Edit, "Edit Profile") {
                        navController.navigate("editProfile")
                    }

                    ProfileMenuItem(Icons.Default.Settings, "Settings") {
                        navController.navigate("settings")
                    }

                    ProfileMenuItem(Icons.Default.Help, "Help & Support") {
                        navController.navigate("help")
                    }

                    ProfileMenuItem(Icons.Default.Info, "About Us") {
                        navController.navigate("about")
                    }
                        Toast.makeText(
                            context,
                            "Paryavaran-Kavalu Environment App",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            Spacer(modifier = Modifier.height(90.dp))
        }
    }


@Composable
fun ProfileStat(number: String, title: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            number,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            title,
            color = Color.LightGray,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color.White)

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.LightGray)
    }
}