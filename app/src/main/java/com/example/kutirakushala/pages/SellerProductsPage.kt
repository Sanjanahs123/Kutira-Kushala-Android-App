package com.example.kutirakushala.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

data class Product(
    val id: String = "",
    val name: String = "",
    val price: String = "",
    val category: String = ""
)

@Composable
fun SellerProductsPage(
    modifier: Modifier = Modifier,
    navController: NavController
) {

    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    var productList by remember {
        mutableStateOf(listOf<Product>())
    }

    LaunchedEffect(Unit) {

        val userId = auth.currentUser?.uid

        db.collection("products")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->

                val list = mutableListOf<Product>()

                for (document in result.documents) {

                    val product = Product(
                        id = document.id,
                        name = document.getString("name") ?: "",
                        price = document.getString("price") ?: "",
                        category = document.getString("category") ?: ""
                    )

                    list.add(product)
                }

                productList = list
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFE0B2))
            .padding(16.dp)
    ) {

        items(productList) { product ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFE0B2))
                    .padding(bottom = 12.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(product.name)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(product.price)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row {

                        Button(
                            onClick = {
                                navController.navigate("updateProduct/${product.id}")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
                            )
                        ) {
                            Text("Edit")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        val context = LocalContext.current

                        OutlinedButton(
                            onClick = {

                                db.collection("products")
                                    .document(product.id)
                                    .delete()
                                    .addOnSuccessListener {

                                        Toast.makeText(
                                            context,
                                            "Product deleted successfully",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        // ✅ Navigate to Seller Dashboard
                                        navController.navigate("sellerDashboard") {
                                            popUpTo("sellerProducts") { inclusive = true }
                                        }
                                    }
                                    .addOnFailureListener {

                                        Toast.makeText(
                                            context,
                                            "Failed to delete product",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
                            )
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}