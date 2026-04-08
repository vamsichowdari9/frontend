package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.ProfileViewModel
import com.example.agrisenceai.data.StaticData
import com.example.agrisenceai.data.model.UserProfile
import com.example.agrisenceai.ui.components.ErrorText


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val userProfile by viewModel.userProfile.collectAsState()
    
    var name by remember { mutableStateOf(userProfile.name) }
    var phoneNumber by remember { mutableStateOf(userProfile.phoneNumber) }
    var state by remember { mutableStateOf(userProfile.state) }
    var district by remember { mutableStateOf(userProfile.district) }
    var village by remember { mutableStateOf(userProfile.village) }
    
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    fun validateInputs(): Boolean {
        var isValid = true
        if (name.isBlank()) {
            nameError = "Name is required"
            isValid = false
        } else if (!name.all { it.isLetter() || it.isWhitespace() }) {
            nameError = "Only characters are allowed"
            isValid = false
        } else nameError = null


        if (phoneNumber.length != 10 || !phoneNumber.all { it.isDigit() }) {
            phoneError = "Enter a valid 10-digit phone number"
            isValid = false
        } else phoneError = null

        return isValid
    }

    
    // Update local state when userProfile changes
    LaunchedEffect(userProfile) {
        name = userProfile.name
        phoneNumber = userProfile.phoneNumber
        state = userProfile.state
        district = userProfile.district
        village = userProfile.village
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Profile",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF0E1F2C)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7FA))
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Full Name Field
            Text(
                text = "Full Name",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0E1F2C)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { 
                    name = it
                    nameError = null
                },

                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF212121),
                    unfocusedTextColor = Color(0xFF212121),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = if (nameError != null) Color.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (nameError != null) Color.Red else Color(0xFF008955)
                ),
                isError = nameError != null,
                singleLine = true
            )
            nameError?.let { ErrorText(it) }


            Spacer(modifier = Modifier.height(20.dp))

            // Phone Number Field
            Text(
                text = "Phone Number",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0E1F2C)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { 
                    phoneNumber = it
                    phoneError = null
                },

                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF212121),
                    unfocusedTextColor = Color(0xFF212121),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = if (phoneError != null) Color.Red else Color(0xFFE0E0E0),
                    focusedBorderColor = if (phoneError != null) Color.Red else Color(0xFF008955)
                ),
                isError = phoneError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true
            )
            phoneError?.let { ErrorText(it) }


            Spacer(modifier = Modifier.height(20.dp))

            // State and District Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // State Field
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "State",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0E1F2C)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DropdownField(
                        value = state,
                        onValueChange = { state = it },
                        options = StaticData.states
                    )
                }

                // District Field
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "District",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0E1F2C)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    DropdownField(
                        value = district,
                        onValueChange = { district = it },
                        options = StaticData.stateDistrictMap[state] ?: emptyList()
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Village Field
            Text(
                text = "Village",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0E1F2C)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = village,
                onValueChange = { village = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color(0xFF212121),
                    unfocusedTextColor = Color(0xFF212121),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = Color(0xFF008955)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Save Changes Button
            Button(
                onClick = {
                    if (validateInputs()) {
                        val updatedProfile = UserProfile(
                            name = name,
                            phoneNumber = phoneNumber,
                            state = state,
                            district = district,
                            village = village,
                            role = userProfile.role
                        )
                        viewModel.updateUserProfile(updatedProfile)
                        navController.popBackStack()
                    }
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955))
            ) {
                Text(
                    text = "Save Changes",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cancel Button
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF008955)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF008955))
            ) {
                Text(
                    text = "Cancel",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF212121),
                unfocusedTextColor = Color(0xFF212121),
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = Color(0xFF008955)
            ),
            trailingIcon = {
                Icon(
                    imageVector = AgriIcons.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color(0xFF90A4AE)
                )
            },
            singleLine = true
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = Color(0xFF1B1B1B)) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
