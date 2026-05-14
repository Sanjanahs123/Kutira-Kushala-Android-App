package com.example.kutirakushala

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.kutirakushala.pages.HomePage
import com.example.kutirakushala.pages.LoginPage
import com.example.kutirakushala.pages.SignupPage
import com.example.kutirakushala.pages.WelcomePage
import com.example.kutirakushala.pages.AddProductPage
import com.example.kutirakushala.pages.BrowsePage
import com.example.kutirakushala.pages.SellerDashboardPage
import com.example.kutirakushala.pages.SellerProductsPage
import com.example.kutirakushala.pages.UpdateProductPage

@Composable
fun MyAppNavigation(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {

        // ✅ ADD THIS BLOCK
        composable("welcome") {
            WelcomePage(modifier, navController)
        }

        composable("login") {
            LoginPage(modifier, navController, authViewModel)
        }

        composable("signup") {
            SignupPage(modifier, navController, authViewModel)
        }

        composable("home") {
            HomePage(modifier, navController, authViewModel)
        }

        composable("browse") {
            BrowsePage(modifier, navController)
        }

        composable("sellerDashboard") {
            SellerDashboardPage(modifier, navController, authViewModel)
        }

        composable("sellerProducts") {
            SellerProductsPage(modifier, navController)
        }

        composable("updateProduct/{productId}") { backStackEntry ->

            val productId =
                backStackEntry.arguments?.getString("productId") ?: ""

            UpdateProductPage(
                modifier,
                navController,
                productId
            )
        }

        composable("addProduct") {
            AddProductPage(modifier, navController)
        }
    }
}
