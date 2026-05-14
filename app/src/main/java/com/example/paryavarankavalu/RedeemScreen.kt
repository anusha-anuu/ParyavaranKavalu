package com.example.paryavarankavalu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@Composable
fun RedeemScreen(navController: NavController) {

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

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Redeem Rewards",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        RedeemCard("Coffee Coupon", "200 pts")
        RedeemCard("Movie Ticket", "500 pts")
        RedeemCard("Eco Bottle", "300 pts")
    }
}

@Composable
fun RedeemCard(title: String, points: String) {

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp)
    ) {

        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )

                Text(points)
            }

            Button(
                onClick = {
                    Toast.makeText(
                        context,
                        "$title redeemed successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Text("Redeem")
            }
        }
    }
}