package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.agrisenceai.ui.navigation.Screen
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.RegisterShopViewModel
import com.example.agrisenceai.ui.components.ErrorText
import com.example.agrisenceai.data.StaticData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterShopScreen(
    navController: NavController,
    viewModel: RegisterShopViewModel = hiltViewModel()
) {
    var shopName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    
    // Dropdown states
    var stateSelected by remember { mutableStateOf("Select State") }
    var districtSelected by remember { mutableStateOf("Select District") }
    var villageSelected by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // Dropdown menu expansion states
    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }

    // Use centralized StaticData
    val states = StaticData.states
    val districts = StaticData.stateDistrictMap[stateSelected] ?: emptyList()

    val isLoading = viewModel.isLoading
    val registerSuccess = viewModel.registerSuccess
    val errorMessage = viewModel.errorMessage

    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            navController.navigate(Screen.VendorDashboard.route) {
                popUpTo(Screen.Welcome.route) { inclusive = false }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Register Shop",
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
                    // Shop Name
                    RegistrationField(
                        label = "Shop Name",
                        value = shopName,
                        onValueChange = { 
                            shopName = it
                            viewModel.clearError("name")
                        },
                        placeholder = "Kisan Agro Center",
                        error = viewModel.shopNameError
                    )


                    // Owner Name
                    RegistrationField(
                        label = "Owner Name",
                        value = ownerName,
                        onValueChange = { 
                            ownerName = it
                            viewModel.clearError("owner")
                        },
                        placeholder = "Rajesh Kumar",
                        error = viewModel.ownerNameError
                    )


                    // Phone Number
                    RegistrationField(
                        label = "Phone Number",
                        value = phoneNumber,
                        onValueChange = { 
                            if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                                phoneNumber = it
                                viewModel.clearError("phone")
                            }
                        },
                        placeholder = "Enter 10-digit number",
                        keyboardType = KeyboardType.Phone,
                        error = viewModel.phoneError
                    )


                    // State and District Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "State", fontSize = 14.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            DropdownField(
                                text = stateSelected,
                                expanded = stateExpanded,
                                onExpandedChange = { stateExpanded = it },
                                items = states,
                                onItemSelected = {
                                    stateSelected = it
                                    districtSelected = "Select District" // reset district
                                    stateExpanded = false
                                    viewModel.clearError("state")
                                },

                                isError = viewModel.stateError != null
                            )
                            if (viewModel.stateError != null) {
                                ErrorText(viewModel.stateError!!)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "District", fontSize = 14.sp, color = Color(0xFF424242), fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            DropdownField(
                                text = districtSelected,
                                expanded = districtExpanded,
                                onExpandedChange = { districtExpanded = it },
                                items = districts,
                                onItemSelected = {
                                    districtSelected = it
                                    districtExpanded = false
                                    viewModel.clearError("district")
                                },

                                isError = viewModel.districtError != null
                            )
                            if (viewModel.districtError != null) {
                                ErrorText(viewModel.districtError!!)
                            }
                        }
                    }

                    // Village
                    RegistrationField(
                        label = "Village / Town",
                        value = villageSelected,
                        onValueChange = { 
                            villageSelected = it
                            viewModel.clearError("village")
                        },
                        placeholder = "Enter your village or town",
                        error = viewModel.villageError
                    )


                    // Password
                    RegistrationField(
                        label = "Password",
                        value = password,
                        onValueChange = { 
                            password = it
                            viewModel.clearError("password")
                        },
                        placeholder = "••••••••",
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onPasswordVisibleChange = { passwordVisible = it },
                        error = viewModel.passwordError
                    )


                    // Confirm Password
                    RegistrationField(
                        label = "Confirm Password",
                        value = confirmPassword,
                        onValueChange = { 
                            confirmPassword = it
                            viewModel.clearError("confirmPassword")
                        },
                        placeholder = "••••••••",
                        isPassword = true,
                        passwordVisible = confirmPasswordVisible,
                        onPasswordVisibleChange = { confirmPasswordVisible = it },
                        error = viewModel.confirmPasswordError
                    )


                    if (errorMessage != null) {
                        ErrorText(errorMessage!!)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Register Button
                    Button(
                        onClick = { 
                            viewModel.registerShop(
                                name = shopName,
                                ownerName = ownerName,
                                phone = phoneNumber,
                                state = stateSelected,
                                district = districtSelected,
                                village = villageSelected,
                                password = password,
                                confirmPass = confirmPassword
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLoading) Color.Gray else Color(0xFF3A4D39)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Register Shop",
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
}

@Composable
fun RegistrationField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordVisibleChange: (Boolean) -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF424242),
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color(0xFF9E9E9E)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF212121),
                unfocusedTextColor = Color(0xFF212121),
                unfocusedBorderColor = if (error != null) Color.Red else Color(0xFFEEEEEE),
                focusedBorderColor = if (error != null) Color.Red else Color(0xFF3A4D39),
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White
            ),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { onPasswordVisibleChange(!passwordVisible) }) {
                        Icon(
                            imageVector = if (passwordVisible) AgriIcons.Visibility else AgriIcons.VisibilityOff,
                            contentDescription = null,
                            tint = Color(0xFF757575)
                        )
                    }
                }
            } else null
        )
        if (error != null) {
            ErrorText(error)
        }
    }
}

@Composable
fun DropdownField(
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
                .fillMaxWidth(0.9f) // Slightly smaller than field width for padding look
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
