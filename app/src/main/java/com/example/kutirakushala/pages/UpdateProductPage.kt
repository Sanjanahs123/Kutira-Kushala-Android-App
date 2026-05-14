package com.example.kutirakushala.pages

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

@Composable
fun UpdateProductPage(
    modifier: Modifier = Modifier,
    navController: NavController,
    productId: String
) {

    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var productName by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }

    // 🔥 Fetch existing data
    LaunchedEffect(Unit) {

        db.collection("products")
            .document(productId)
            .get()
            .addOnSuccessListener { document ->

                productName = document.getString("name") ?: ""
                price = document.getString("price") ?: ""
                description = document.getString("description") ?: ""
                capacity = document.getString("capacity") ?: ""
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFFFE0B2))
            .padding(16.dp)
    ) {

        Text(
            text = "Update Product",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text("Product Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = capacity,
            onValueChange = { capacity = it },
            label = { Text("Capacity") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                val updatedProduct = hashMapOf<String, Any>(
                    "name" to productName,
                    "price" to price,
                    "description" to description,
                    "capacity" to capacity
                )

                db.collection("products")
                    .document(productId)
                    .update(updatedProduct)
                    .addOnSuccessListener {

                        Toast.makeText(
                            context,
                            "Product Updated",
                            Toast.LENGTH_SHORT
                        ).show()

                        navController.popBackStack()
                    }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Product")
        }
    }
}