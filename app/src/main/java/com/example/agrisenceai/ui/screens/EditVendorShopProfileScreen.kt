package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.agrisenceai.ui.viewmodels.ShopProfileViewModel

import androidx.compose.ui.text.input.KeyboardType
import com.example.agrisenceai.ui.components.ErrorText

import com.example.agrisenceai.data.StaticData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditVendorShopProfileScreen(
    navController: NavController,
    viewModel: ShopProfileViewModel = hiltViewModel()
) {
    val shopProfile by viewModel.shopProfile.collectAsState()

    var shopName by remember { mutableStateOf(shopProfile.name) }
    var ownerName by remember { mutableStateOf(shopProfile.ownerName) }
    var phone by remember { mutableStateOf(shopProfile.phone) }
    var state by remember { mutableStateOf(shopProfile.state) }
    var district by remember { mutableStateOf(shopProfile.district) }
    var village by remember { mutableStateOf(shopProfile.village) }
    var address by remember { mutableStateOf(shopProfile.address) }

    var shopNameError by remember { mutableStateOf<String?>(null) }
    var ownerNameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    fun validateInputs(): Boolean {
        var isValid = true
        if (shopName.isBlank()) {
            shopNameError = "Shop name is required"
            isValid = false
        } else shopNameError = null

        if (ownerName.isBlank()) {
            ownerNameError = "Owner name is required"
            isValid = false
        } else if (!ownerName.all { it.isLetter() || it.isWhitespace() }) {
            ownerNameError = "Only characters are allowed"
            isValid = false
        } else ownerNameError = null


        if (phone.length != 10 || !phone.all { it.isDigit() }) {
            phoneError = "Enter a valid 10-digit phone number"
            isValid = false
        } else phoneError = null

        return isValid
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Shop Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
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
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section Title
            Text(
                text = "Shop Information",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B1B1B)
            )

            // Shop Name Field
            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it; shopNameError = null },
                label = { Text("Shop Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (shopNameError != null) Color.Red else Color(0xFF374936),
                    focusedLabelColor = if (shopNameError != null) Color.Red else Color(0xFF374936),
                    unfocusedBorderColor = if (shopNameError != null) Color.Red else Color(0xFFBDBDBD)
                ),
                isError = shopNameError != null
            )
            shopNameError?.let { ErrorText(it) }

            
            // Owner Name Field
            OutlinedTextField(
                value = ownerName,
                onValueChange = { ownerName = it; ownerNameError = null },
                label = { Text("Owner Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (ownerNameError != null) Color.Red else Color(0xFF374936),
                    focusedLabelColor = if (ownerNameError != null) Color.Red else Color(0xFF374936),
                    unfocusedBorderColor = if (ownerNameError != null) Color.Red else Color(0xFFBDBDBD)
                ),
                isError = ownerNameError != null
            )
            ownerNameError?.let { ErrorText(it) }


            // Phone Number Field
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; phoneError = null },
                label = { Text("Contact Number") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (phoneError != null) Color.Red else Color(0xFF374936),
                    focusedLabelColor = if (phoneError != null) Color.Red else Color(0xFF374936),
                    unfocusedBorderColor = if (phoneError != null) Color.Red else Color(0xFFBDBDBD)
                ),
                isError = phoneError != null,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            phoneError?.let { ErrorText(it) }


            // Location Section
            Text(
                text = "Location",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B1B1B),
                modifier = Modifier.padding(top = 8.dp)
            )

            // State Dropdown
            DropdownField(
                label = "State",
                value = state,
                onValueChange = { 
                    state = it
                    district = "" // Reset district when state changes
                },
                options = StaticData.states
            )

            // District Dropdown
            DropdownField(
                label = "District",
                value = district,
                onValueChange = { district = it },
                options = StaticData.stateDistrictMap[state] ?: emptyList()
            )

            // Village Field (Text selection/entry)
            OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                label = { Text("Village / Town") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Color(0xFF374936),
                    focusedLabelColor = Color(0xFF374936)
                )
            )

            // Address Field (Detailed)
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Detailed Address") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedBorderColor = Color(0xFF374936),
                    focusedLabelColor = Color(0xFF374936)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Save Button
            Button(
                onClick = {
                    if (validateInputs()) {
                        viewModel.updateAndSaveShopProfile(
                            shopProfile.copy(
                                name = shopName,
                                ownerName = ownerName,
                                phone = phone,
                                state = state,
                                district = district,
                                village = village,
                                address = address
                            )
                        )
                        navController.popBackStack()
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374936))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Save Changes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = Color(0xFF374936),
                focusedLabelColor = Color(0xFF374936)
            ),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
