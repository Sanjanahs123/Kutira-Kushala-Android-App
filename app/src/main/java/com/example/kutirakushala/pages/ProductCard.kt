package com.example.kutirakushala.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.rememberAsyncImagePainter
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip

data class BuyerProduct(

    val id: String = "",
    val name: String = "",
    val category: String = "",
    val price: String = "",
    val capacity: String = "",
    val sellerName: String = "",
    val phone: String = "",
    val availability: Boolean = true,
    val imageUrl: String = ""
)

@Composable
fun ProductCard(
    product: BuyerProduct,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Image(
                painter = rememberAsyncImagePainter(product.imageUrl),

                contentDescription = null,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp)),

                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🛍 Product Name
            Text(
                text = product.name,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 💰 Price
            Text(
                text = "Price: ${product.price}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 📦 Capacity
            Text(
                text = "Capacity: ${product.capacity}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 🏪 Seller Name
            Text(
                text = "Seller: ${product.sellerName}"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ✅ Availability
            Text(
                text =
                    if (product.availability)
                        "Available this week ✅"
                    else
                        "Not Available ❌"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 📞 Contact Seller Button
            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:${product.phone}")
                    )

                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Contact Seller")
            }
        }
    }
}