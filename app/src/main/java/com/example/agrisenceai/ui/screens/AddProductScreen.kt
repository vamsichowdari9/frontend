package com.example.agrisenceai.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.ProductViewModel
import com.example.agrisenceai.data.model.Product
import coil.compose.rememberAsyncImagePainter
import com.example.agrisenceai.ui.navigation.Screen
import com.example.agrisenceai.ui.components.ErrorText


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    navController: NavController,
    productId: String? = null,
    viewModel: ProductViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsState()
    val isEditMode = productId != null
    val existingProduct = if (isEditMode) products.find { it.id == productId } else null

    var productName by remember { mutableStateOf(existingProduct?.name ?: "") }
    var price by remember { mutableStateOf(existingProduct?.price?.replace("₹", "") ?: "") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(existingProduct?.category ?: "Select Category") }
    var categoryExpanded by remember { mutableStateOf(false) }
    
    var productNameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var imageError by remember { mutableStateOf<String?>(null) }

    // Image Picker State
    var selectedImageUri by remember { mutableStateOf<Uri?>(existingProduct?.imageUri?.let { Uri.parse(it) }) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    fun validateInputs(): Boolean {

        var isValid = true
        if (productName.isBlank()) {
            productNameError = "Product name is required"
            isValid = false
        } else productNameError = null

        if (price.isBlank()) {
            priceError = "Price is required"
            isValid = false
        } else if (price.toDoubleOrNull() == null || price.toDouble() <= 0) {
            priceError = "Enter a valid positive price"
            isValid = false
        } else priceError = null

        if (selectedCategory == "Select Category") {
            categoryError = "Please select a category"
            isValid = false
        } else categoryError = null

        if (selectedImageUri == null) {
            imageError = "Product image is required"
            isValid = false
        } else imageError = null

        return isValid
    }

    val categories = listOf("Seeds", "Fertilizers", "Pesticides", "Tools", "Irrigation", "Others")


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Product" else "Add New Product",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF374936)
                )
            )
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Product Photo Upload
                    Text(
                        text = "Product Photo",
                        fontSize = 14.sp,
                        color = Color(0xFF424242),
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .border(
                                border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .background(Color(0xFFFCFCFC), shape = RoundedCornerShape(12.dp))
                            .clickable { galleryLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selectedImageUri == null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = AgriIcons.FileUpload,
                                    contentDescription = null,
                                    tint = Color(0xFF9E9E9E),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (isEditMode) "Update Product Image" else "Upload Product Image",
                                    fontSize = 15.sp,
                                    color = Color(0xFF424242),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else {
                            Image(
                                painter = rememberAsyncImagePainter(selectedImageUri),
                                contentDescription = "Product Image",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    imageError?.let { ErrorText(it) }


                    // Product Name
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Product Name", fontSize = 14.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = productName,
                            onValueChange = { 
                                productName = it
                                productNameError = null
                            },

                            placeholder = { Text("e.g. Organic Urea", color = Color(0xFFBDBDBD)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = if (productNameError != null) Color.Red else Color(0xFFEEEEEE),
                                focusedBorderColor = if (productNameError != null) Color.Red else Color(0xFF3A4D39)
                            ),
                            isError = productNameError != null
                        )
                        productNameError?.let { ErrorText(it) }
                    }


                    // Category & Price Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(text = "Category", fontSize = 14.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            ProductDropdownField(
                                text = selectedCategory,
                                expanded = categoryExpanded,
                                onExpandedChange = { categoryExpanded = it },
                                items = categories,
                                onItemSelected = {
                                    selectedCategory = it
                                    categoryExpanded = false
                                    categoryError = null
                                },
                                isError = categoryError != null
                            )
                            categoryError?.let { ErrorText(it) }
                        }

                        Column(modifier = Modifier.weight(0.8f)) {
                            Text(text = "Price (₹)", fontSize = 14.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = price,
                                onValueChange = { 
                                    price = it
                                    priceError = null
                                },

                                placeholder = { Text("500", color = Color(0xFFBDBDBD)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color(0xFF212121),
                                    unfocusedTextColor = Color(0xFF212121),
                                    unfocusedBorderColor = if (priceError != null) Color.Red else Color(0xFFEEEEEE),
                                    focusedBorderColor = if (priceError != null) Color.Red else Color(0xFF3A4D39),
                                    unfocusedContainerColor = Color.White,
                                    focusedContainerColor = Color.White
                                ),
                                isError = priceError != null
                            )
                            priceError?.let { ErrorText(it) }
                        }

                    }

                    // Description
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Description", fontSize = 14.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text(if (isEditMode) "Update product description..." else "Tell us more about the product...", color = Color(0xFFBDBDBD)) },
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Color(0xFFEEEEEE),
                                focusedBorderColor = Color(0xFF3A4D39)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Add/Save Button
                    Button(
                        onClick = { 
                            if (validateInputs()) {
                                if (isEditMode && existingProduct != null) {
                                    viewModel.updateProduct(
                                        existingProduct.copy(
                                            name = productName,
                                            category = selectedCategory,
                                            price = "₹$price",
                                            imageUri = selectedImageUri?.toString()
                                        )
                                    )
                                } else {
                                    viewModel.addProduct(
                                        Product(
                                            id = System.currentTimeMillis().toString(),
                                            name = productName,
                                            category = selectedCategory,
                                            price = "₹$price",
                                            inStock = true,
                                            imageUri = selectedImageUri?.toString()
                                        )
                                    )
                                }
                                navController.popBackStack()
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A4D39))
                    ) {
                        Text(
                            text = if (isEditMode) "Save Changes" else "Add Product",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductDropdownField(
    text: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<String>,
    onItemSelected: (String) -> Unit,
    isError: Boolean = false
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { onExpandedChange(true) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, if (isError) Color.Red else Color(0xFFEEEEEE)),
            color = Color.White
        ) {

            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    fontSize = 15.sp,
                    color = if (text.startsWith("Select")) Color(0xFF424242) else Color(0xFF1B1B1B)
                )
                Icon(
                    imageVector = AgriIcons.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color(0xFF757575),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(Color.White)
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item, color = Color(0xFF1B1B1B)) },
                    onClick = { onItemSelected(item) }
                )
            }
        }
    }
}
