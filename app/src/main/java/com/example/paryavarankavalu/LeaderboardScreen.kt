package com.example.paryavarankavalu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun LeaderboardScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF021526))
            .padding(16.dp)
    ) {

        IconButton(
            onClick = { navController.popBackStack() }
        ) {
            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Leaderboard",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        LeaderItem("1", "Rahul Kumar", "860 pts")
        LeaderItem("2", "Anjali Singh", "720 pts")
        LeaderItem("3", "You", "340 pts")
    }
}

@Composable
fun LeaderItem(rank: String, name: String, points: String) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(18.dp)
    ) {

        Row(
            modifier = Modifier.padding(18.dp)
        ) {

            Text(rank, modifier = Modifier.width(40.dp))

            Text(
                name,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Bold
            )

            Text(points)
        }
    }
}