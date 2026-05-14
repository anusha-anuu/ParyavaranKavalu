package com.example.paryavarankavalu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun RewardsScreen(navController: NavController) {

    var totalPoints by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        val userId = FirebaseAuthManager.currentUserId()

        if (userId != null) {
            FirebaseFirestore.getInstance()
                .collection("reports")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener { result ->
                    totalPoints = result.documents.sumOf {
                        it.getLong("points")?.toInt() ?: 0
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF021526))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {},
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) {
                Text("Badges", color = Color.Black)
            }

            Button(
                onClick = { navController.navigate("redeem") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B2D2E))
            ) {
                Text("Redeem", color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "Your Badges",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BadgeItem("🏆", "Green Beginner", totalPoints >= 20)
            BadgeItem("🏆", "Eco Reporter", totalPoints >= 100)
            BadgeItem("🛡️", "Clean Warrior", totalPoints >= 300)
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BadgeItem("🔒", "Eco Hero\n(500 pts)", totalPoints >= 500)
            BadgeItem("⭐", "Green Champion\n(1000 pts)", totalPoints >= 1000)
            BadgeItem("🔒", "Planet Saver\n(2000 pts)", totalPoints >= 2000)
        }

        Spacer(modifier = Modifier.height(35.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Leaderboard",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            TextButton(
                onClick = { navController.navigate("leaderboard") }
            ) {
                Text(
                    "View All",
                    color = Color(0xFF22C55E),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LeaderboardItem("1", "Rahul Kumar", "860 pts", false)
        LeaderboardItem("2", "Anjali Singh", "720 pts", false)
        LeaderboardItem("3", "You", "$totalPoints pts", true)

        Spacer(modifier = Modifier.height(90.dp))
    }
}

@Composable
fun BadgeItem(
    emoji: String,
    title: String,
    unlocked: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(105.dp)
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(
                    if (unlocked) Color(0xFF123D35)
                    else Color(0xFF1F2A2A)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                emoji,
                fontSize = 38.sp,
                color = if (unlocked) Color.White else Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            title,
            color = if (unlocked) Color.White else Color.Gray,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LeaderboardItem(
    rank: String,
    name: String,
    points: String,
    highlight: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                if (highlight) Color(0xFF064E3B)
                else Color(0xFF062B45)
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                rank,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(32.dp)
            )

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                name,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                points,
                color = if (highlight) Color(0xFF84FF00) else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}