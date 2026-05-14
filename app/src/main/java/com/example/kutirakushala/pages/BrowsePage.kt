package com.example.kutirakushala.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

@Composable
fun BrowsePage(
    modifier: Modifier = Modifier,
    navController: NavController
) {

    val db = FirebaseFirestore.getInstance()

    var productList by remember {
        mutableStateOf(listOf<BuyerProduct>())
    }

    var searchText by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf("All")
    }

    val filteredProducts = productList.filter { product ->

        val matchesSearch =

            product.name.contains(searchText, ignoreCase = true) ||

                    product.category.contains(searchText, ignoreCase = true)

        val matchesCategory =

            selectedCategory == "All" ||

                    product.category.equals(selectedCategory, ignoreCase = true)

        matchesSearch && matchesCategory
    }

    // 🔥 Fetch products
    LaunchedEffect(Unit) {

        db.collection("products")
            .get()
            .addOnSuccessListener { result ->

                val list = mutableListOf<BuyerProduct>()

                for (document in result.documents) {

                    val product = BuyerProduct(

                        id = document.id,

                        name = document.getString("name") ?: "",

                        category = document.getString("category") ?: "",

                        price = document.getString("price") ?: "",

                        capacity = document.getString("capacity") ?: "",

                        sellerName = document.getString("sellerName") ?: "",

                        phone = document.getString("phone") ?: "",

                        availability =
                            document.getBoolean("availability") ?: false,

                        imageUrl = document.getString("imageUrl") ?: ""

                    )

                    list.add(product)
                }

                productList = list
            }
    }
    Column(
        modifier = modifier.fillMaxSize().background(Color(0xFFFFE0B2))
    ) {

        // 🔍 Search Bar
        OutlinedTextField(

            value = searchText,

            onValueChange = {
                searchText = it
            },

            label = {
                Text("Search Products")
            },

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            val categories = listOf(
                "All",
                "Food",
                "Craft",
                "Handmade"
            )

            categories.forEach { category ->

                FilterChip(
                    selected = selectedCategory == category,

                    onClick = {
                        selectedCategory = category
                    },

                    label = {
                        Text(category)
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {

            items(filteredProducts) { product ->

                ProductCard(
                    product = product
                )
            }
        }
    }
}