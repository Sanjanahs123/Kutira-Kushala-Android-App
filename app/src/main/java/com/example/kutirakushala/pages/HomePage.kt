package com.example.kutirakushala.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.kutirakushala.AuthState
import com.example.kutirakushala.AuthViewModel
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color



@Composable
fun HomePage(
    modifier: Modifier = Modifier,
    navController: NavController,
    authViewModel: AuthViewModel
) {

    val authState = authViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        when (authState.value) {
            is AuthState.Unauthenticated -> {
                navController.navigate("login")
            }
            else -> Unit
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize().background(Color(0xFFFFE0B2))
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Kutira Kushala",
            fontSize = 28.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                navController.navigate("browse")
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
            ),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("🛍️ Browse Products")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                navController.navigate("sellerDashboard")
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
            ),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("➕ Sell Your Product")
        }

    }
}