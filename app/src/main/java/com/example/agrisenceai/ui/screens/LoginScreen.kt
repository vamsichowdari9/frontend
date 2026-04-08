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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.agrisenceai.ui.viewmodels.AuthViewModel
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.agrisenceai.ui.viewmodels.LoginState
import androidx.compose.material3.CircularProgressIndicator
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.agrisenceai.ui.components.ErrorText


@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
    val phoneNumber = viewModel.phoneNumber
    val phoneNumberError = viewModel.phoneNumberError
    val passwordError = viewModel.passwordError
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }


    // Autofill setup
    val autofill = LocalAutofill.current
    val autofillTree = LocalAutofillTree.current
    
    val phoneAutofillNode = remember {
        AutofillNode(
            autofillTypes = listOf(AutofillType.PhoneNumber, AutofillType.Username),
            onFill = { viewModel.onPhoneNumberChange(it) }
        )
    }
    
    val passwordAutofillNode = remember {
        AutofillNode(
            autofillTypes = listOf(AutofillType.Password),
            onFill = { password = it }
        )
    }
    
    LaunchedEffect(Unit) {
        autofillTree += phoneAutofillNode
        autofillTree += passwordAutofillNode
    }
    
    val context = LocalContext.current
    val loginState = viewModel.loginState

    LaunchedEffect(loginState) {
        when (loginState) {
            is LoginState.Success -> {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
                viewModel.resetLoginState()
            }
            is LoginState.Error -> {
                Toast.makeText(context, loginState.message, Toast.LENGTH_LONG).show()
                viewModel.resetLoginState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F7F8) // Light Grey background for the screen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Custom Top Bar to match image exactly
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
                Spacer(modifier = Modifier.width(16.dp)) // Specific spacing
                Text(
                    text = "Login",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF0E1F2C)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Image looks flat or very subtle shadow. Let's stick to flat white on grey.
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Text(
                                text = "Welcome Back",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0E1F2C)
                            )
    
                            Spacer(modifier = Modifier.height(24.dp))
    
                            // Phone Number
                            Text(
                                text = "Phone Number",
                                fontSize = 14.sp,
                                color = Color(0xFF546E7A),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { viewModel.onPhoneNumberChange(it) },
                                placeholder = { Text("+91 98765 43210", color = Color.LightGray) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { phoneAutofillNode.boundingBox = it.boundsInWindow() }
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) autofill?.requestAutofillForNode(phoneAutofillNode)
                                    },
                                isError = phoneNumberError != null,
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedTextColor = Color(0xFF2C3E50),
                                    unfocusedTextColor = Color(0xFF2C3E50),
                                    focusedBorderColor = if (phoneNumberError != null) Color.Red else Color(0xFF008955),
                                    unfocusedBorderColor = if (phoneNumberError != null) Color.Red else Color(0xFFE0E0E0),
                                    containerColor = Color.White
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )
                            phoneNumberError?.let { ErrorText(it) }

    
                            Spacer(modifier = Modifier.height(16.dp))
    
                            // Password
                            Text(
                                text = "Password",
                                fontSize = 14.sp,
                                color = Color(0xFF546E7A),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { 
                                    password = it
                                    viewModel.onPasswordChange()
                                },
                                placeholder = { Text("•••••••••", color = Color.LightGray, fontWeight = FontWeight.Black) }, // Dots placeholder
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { passwordAutofillNode.boundingBox = it.boundsInWindow() }
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) autofill?.requestAutofillForNode(passwordAutofillNode)
                                    },
                                isError = passwordError != null,
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true,
                                visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    androidx.compose.material3.IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) AgriIcons.Visibility else AgriIcons.VisibilityOff,
                                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                            tint = Color(0xFF546E7A)
                                        )
                                    }
                                },
                                colors = TextFieldDefaults.outlinedTextFieldColors(
                                    focusedTextColor = Color(0xFF2C3E50),
                                    unfocusedTextColor = Color(0xFF2C3E50),
                                    focusedBorderColor = if (passwordError != null) Color.Red else Color(0xFF008955),
                                    unfocusedBorderColor = if (passwordError != null) Color.Red else Color(0xFFE0E0E0),
                                    containerColor = Color.White
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                            passwordError?.let { ErrorText(it) }

    
                            Spacer(modifier = Modifier.height(32.dp))

    
                            Button(
                                onClick = { 
                                    viewModel.login(password, role = "Farmer")
                                },

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF008955)), // Green
                                shape = RoundedCornerShape(8.dp),
                                enabled = loginState !is LoginState.Loading
                            ) {
                                if (loginState is LoginState.Loading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "Login",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
    
                            Spacer(modifier = Modifier.height(24.dp))
    
                            // Signup Footer
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                val annotatedString = buildAnnotatedString {
                                    withStyle(style = SpanStyle(color = Color(0xFF546E7A), fontSize = 14.sp)) {
                                        append("Don't have an account? ")
                                    }
                                    withStyle(style = SpanStyle(color = Color(0xFF008955), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)) {
                                        append("Sign up")
                                    }
                                }
                                Text(
                                    text = annotatedString,
                                    modifier = Modifier.clickable { navController.navigate(Screen.Signup.route) } // Navigate to Signup
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
