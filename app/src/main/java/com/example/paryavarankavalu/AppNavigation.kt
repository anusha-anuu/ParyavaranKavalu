package com.example.paryavarankavalu

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen(navController)
        }

        composable("register") {
            RegisterScreen(navController)
        }

        composable("login") {
            LoginScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable("report") {
            ReportScreen(navController)
        }
        composable("photo") {
            PhotoScreen(navController)
        }
        composable("submit") {
            SubmitScreen(navController)
        }
        composable("map") {
            MapScreen(navController)
        }
        composable("reports") {
            MyReportsScreen(navController)
        }
        composable("rewards") {
            EcoKarmaScreen(navController)
        }
        composable("rewards") {
            RewardsScreen(navController)
        }
        composable("redeem") {
            RedeemScreen(navController)
        }

        composable("leaderboard") {
            LeaderboardScreen(navController)
        }
        composable("profile") {
            ProfileScreen(navController)
        }
        composable("community") {
            CommunityScreen(navController)
        }
        composable("editProfile") {
            EditProfileScreen(navController)
        }
        composable("settings") {
            SimpleInfoScreen(navController, "Settings", "Notifications, language, and privacy settings will be available here.")
        }

        composable("help") {
            SimpleInfoScreen(navController, "Help & Support", "For help, contact the Paryavaran-Kavalu support team or report app issues here.")
        }

        composable("about") {
            SimpleInfoScreen(navController, "About Us", "Paryavaran-Kavalu is a geo-tagging tool for community cleanliness and environmental hazard reporting.")
        }
    }
}