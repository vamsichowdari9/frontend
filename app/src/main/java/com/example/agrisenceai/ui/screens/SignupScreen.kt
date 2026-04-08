package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.agrisenceai.ui.navigation.Screen

import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.SignupViewModel
import androidx.compose.runtime.LaunchedEffect
import com.example.agrisenceai.ui.components.LabelText
import com.example.agrisenceai.ui.components.ErrorText
import com.example.agrisenceai.ui.components.CustomTextField
import com.example.agrisenceai.ui.components.DropdownField

import com.example.agrisenceai.data.StaticData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(
    navController: NavController,
    viewModel: SignupViewModel = hiltViewModel()
) {
    var fullName        by remember { mutableStateOf("") }
    var phoneNumber     by remember { mutableStateOf("") }
    var selectedState   by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("") }
    var village         by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val signupSuccess   = viewModel.signupSuccess
    val isLoading       = viewModel.isLoading
    val apiErrorMessage = viewModel.errorMessage

    LaunchedEffect(signupSuccess) {
        if (signupSuccess) {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Signup.route) { inclusive = true }
            }
        }
    }

    // Error states
    var fullNameError       by remember { mutableStateOf<String?>(null) }
    var phoneNumberError    by remember { mutableStateOf<String?>(null) }
    var stateError          by remember { mutableStateOf<String?>(null) }
    var districtError       by remember { mutableStateOf<String?>(null) }
    var villageError        by remember { mutableStateOf<String?>(null) }
    var passwordError       by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    fun validateInputs(): Boolean {
        var isValid = true
        if (fullName.isBlank()) { 
            fullNameError = "Full name is required"
            isValid = false 
        } else if (!fullName.all { it.isLetter() || it.isWhitespace() }) {
            fullNameError = "Only characters are allowed"
            isValid = false
        } else fullNameError = null

        if (phoneNumber.length != 10 || !phoneNumber.all { it.isDigit() }) { phoneNumberError = "Enter a valid 10-digit phone number"; isValid = false } else phoneNumberError = null
        if (selectedState.isEmpty()) { stateError = "Select a state"; isValid = false } else stateError = null
        if (selectedDistrict.isEmpty()) { districtError = "Select a district"; isValid = false } else districtError = null
        if (village.isBlank()) { villageError = "Village name is required"; isValid = false } else villageError = null
        if (password.length < 6) { passwordError = "Password must be at least 6 characters"; isValid = false } else passwordError = null
        if (confirmPassword != password) { confirmPasswordError = "Passwords do not match"; isValid = false } else confirmPasswordError = null
        return isValid
    }

    // Dropdown open/close state
    var expandedState    by remember { mutableStateOf(false) }
    var expandedDistrict by remember { mutableStateOf(false) }

    // Derived district list based on selected state
    val districtList = StaticData.stateDistrictMap[selectedState] ?: emptyList()

    Scaffold(
        containerColor = Color(0xFFF5F7F8)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { navController.popBackStack() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Create Account",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0E1F2C)
                )
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {

                            // ── Full Name ──────────────────────────────────
                            LabelText("Full Name")
                            CustomTextField(
                                value = fullName,
                                onValueChange = { fullName = it; fullNameError = null },
                                placeholder = "John Doe",
                                isError = fullNameError != null,
                                errorMessage = fullNameError
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── Phone Number ──────────────────────────────
                            LabelText("Phone Number")
                            CustomTextField(
                                value = phoneNumber,
                                onValueChange = {
                                    if (it.length <= 10 && it.all { c -> c.isDigit() }) {
                                        phoneNumber = it; phoneNumberError = null
                                    }
                                },
                                placeholder = "9876543210",
                                keyboardType = KeyboardType.Phone,
                                isError = phoneNumberError != null,
                                errorMessage = phoneNumberError
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── State Dropdown ────────────────────────────
                            LabelText("State")
                            DropdownField(
                                value = selectedState.ifEmpty { "Select State" },
                                expanded = expandedState,
                                onExpandedChange = { expandedState = it },
                                options = StaticData.states,
                                onOptionSelected = {
                                    selectedState    = it
                                    selectedDistrict = "" // reset district when state changes
                                    expandedState    = false
                                    stateError       = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                isError = stateError != null
                            )
                            stateError?.let { ErrorText(it) }

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── District Dropdown ─────────────────────────
                            LabelText("District")
                            DropdownField(
                                value = selectedDistrict.ifEmpty { "Select District" },
                                expanded = expandedDistrict,
                                onExpandedChange = { expandedDistrict = it },
                                options = districtList,
                                onOptionSelected = {
                                    selectedDistrict = it
                                    expandedDistrict = false
                                    districtError    = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                                isError = districtError != null
                            )
                            districtError?.let { ErrorText(it) }

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── Village (free-text) ───────────────────────
                            LabelText("Village / Town")
                            CustomTextField(
                                value = village,
                                onValueChange = { village = it; villageError = null },
                                placeholder = "Enter your village or town",
                                isError = villageError != null,
                                errorMessage = villageError
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── Password ──────────────────────────────────
                            LabelText("Password")
                            CustomTextField(
                                value = password,
                                onValueChange = { password = it; passwordError = null },
                                placeholder = "Create a password",
                                isPassword = true,
                                isError = passwordError != null,
                                errorMessage = passwordError
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // ── Confirm Password ──────────────────────────
                            LabelText("Confirm Password")
                            CustomTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it; confirmPasswordError = null },
                                placeholder = "Confirm password",
                                isPassword = true,
                                isError = confirmPasswordError != null,
                                errorMessage = confirmPasswordError
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // ── API error message ─────────────────────────
                            if (apiErrorMessage != null) {
                                ErrorText(apiErrorMessage)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // ── Sign Up Button ────────────────────────────
                            Button(
                                onClick = {
                                    if (validateInputs() && !isLoading) {
                                        viewModel.signup(
                                            fullName    = fullName,
                                            phoneNumber = phoneNumber,
                                            state       = selectedState,
                                            district    = selectedDistrict,
                                            village     = village,
                                            password    = password
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLoading) Color.Gray else Color(0xFF008955)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    androidx.compose.material3.CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "Sign Up",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // ── Already have account link ─────────────────
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                val annotatedString = buildAnnotatedString {
                                    withStyle(style = SpanStyle(color = Color(0xFF546E7A), fontSize = 14.sp)) {
                                        append("Already have an account? ")
                                    }
                                    withStyle(style = SpanStyle(color = Color(0xFF008955), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)) {
                                        append("Login")
                                    }
                                }
                                Text(
                                    text = annotatedString,
                                    modifier = Modifier.clickable { navController.navigate(Screen.Login.route) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
