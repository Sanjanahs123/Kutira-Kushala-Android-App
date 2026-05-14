package com.example.kutirakushala.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.background
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import coil.compose.rememberAsyncImagePainter


@Composable
fun AddProductPage(
    modifier: Modifier = Modifier,
    navController: NavController
) {

    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val context = LocalContext.current
    var imageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var imageUrl by remember {
        mutableStateOf("")
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        imageUri = uri
    }

    // 🔹 State variables
    var productName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Select Category") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }
    var isAvailable by remember { mutableStateOf(true) }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val categories = listOf("Food", "Craft", "Handmade", "Others")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFE0B2))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .navigationBarsPadding()
            .imePadding()
    ){

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.LightGray)
                .clickable {
                    launcher.launch("image/*")
                },

            contentAlignment = Alignment.Center
        ) {

            if (imageUri != null) {

                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = null,

                    modifier = Modifier.fillMaxSize(),

                    contentScale = ContentScale.Crop
                )

            } else {

                Text("Tap to upload image")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 📝 Product Name
        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text("Product Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 📝 Category Dropdown
        var expanded by remember { mutableStateOf(false) }

        Box {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                label = { Text("Category") },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categories.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            category = it
                            expanded = false
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 💰 Price
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price (per unit/kg)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 📝 Description
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ⚙️ Capacity Section
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Available this week")

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = isAvailable,
                onCheckedChange = { isAvailable = it }
            )
        }

        if (isAvailable) {
            OutlinedTextField(
                value = capacity,
                onValueChange = { capacity = it },
                label = { Text("Capacity (units/week)") },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text("Not Available", color = Color.Red)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 📍 Location
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 📞 Phone
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 💾 Submit Button
        Button(
            onClick = {
                val userId = auth.currentUser?.uid

                if (userId == null) {
                    Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                // ✅ Validation
                if (productName.isEmpty() || price.isEmpty() || category == "Select Category") {
                    Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                // ✅ Create product data
                val product = hashMapOf(

                    "userId" to userId,
                    "name" to productName,
                    "category" to category,
                    "price" to price,
                    "description" to description,
                    "capacity" to capacity,
                    "location" to location,
                    "phone" to phone,

                    // NEW
                    "sellerName" to "Kutira Seller",
                    "availability" to isAvailable,
                    "timestamp" to System.currentTimeMillis()
                )

                // 🔥 Save to Firestore
                if (imageUri == null) {

                    Toast.makeText(
                        context,
                        "Please select image",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@Button
                }

                uploadImageToCloudinary(

                    imageUri = imageUri!!,

                    context = context,

                    onSuccess = { uploadedImageUrl ->

                        product["imageUrl"] = uploadedImageUrl

                        db.collection("products")

                            .add(product)

                            .addOnSuccessListener {

                                Toast.makeText(
                                    context,
                                    "Product uploaded successfully",
                                    Toast.LENGTH_SHORT
                                ).show()

                                productName = ""
                                category = "Select Category"
                                price = ""
                                description = ""
                                capacity = ""
                                location = ""
                                phone = ""
                                imageUri = null

                                navController.navigate("home") {
                                    popUpTo("addProduct") {
                                        inclusive = true
                                    }
                                }
                            }

                            .addOnFailureListener {

                                Toast.makeText(
                                    context,
                                    "Firestore error",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    },

                    onError = {

                        Toast.makeText(
                            context,
                            "Image upload failed",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )

            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFFBF360C)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Upload Product", fontSize = 18.sp)
        }
    }
}

fun uploadImageToCloudinary(
    imageUri: Uri,
    context: android.content.Context,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {

    CoroutineScope(Dispatchers.IO).launch {

        try {

            val inputStream =
                context.contentResolver.openInputStream(imageUri)

            val file = File.createTempFile(
                "upload",
                ".jpg",
                context.cacheDir
            )

            file.outputStream().use { output ->
                inputStream?.copyTo(output)
            }

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)

                .addFormDataPart(
                    "file",
                    file.name,
                    file.asRequestBody(
                        "image/*".toMediaTypeOrNull()
                    )
                )

                // ✅ Your Upload Preset
                .addFormDataPart(
                    "upload_preset",
                    "Cloudinary_Setup"
                )

                .build()

            val request = Request.Builder()

                // ✅ Your Cloud Name
                .url("https://api.cloudinary.com/v1_1/dlmeyfjop/image/upload")

                .post(requestBody)

                .build()

            val client = OkHttpClient()

            val response = client.newCall(request).execute()

            val responseData = response.body?.string()

            val json = JSONObject(responseData ?: "")

            val imageUrl = json.getString("secure_url")

            onSuccess(imageUrl)

        } catch (e: Exception) {

            onError(e.message ?: "Upload failed")
        }
    }
}