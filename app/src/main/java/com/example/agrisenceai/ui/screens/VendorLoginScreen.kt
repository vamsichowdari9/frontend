package com.example.agrisenceai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.agrisenceai.ui.theme.AgriIcons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
import com.example.agrisenceai.ui.components.ErrorText


@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun VendorLoginScreen(navController: NavController, viewModel: AuthViewModel = hiltViewModel()) {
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Vendor Login",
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
                    containerColor = Color(0xFF3A4D39) // Exact Olive Green
                )
            )
        },
        containerColor = Color(0xFFF9FAFB)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Vendor Portal",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B1B1B),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    // Phone Number Field
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Phone Number",
                            fontSize = 14.sp,
                            color = Color(0xFF424242),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { viewModel.onPhoneNumberChange(it) },
                            placeholder = { Text("+91 98765 43210", color = Color(0xFFBDBDBD)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { phoneAutofillNode.boundingBox = it.boundsInWindow() }
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) autofill?.requestAutofillForNode(phoneAutofillNode)
                                },
                            isError = phoneNumberError != null,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = if (phoneNumberError != null) Color.Red else Color(0xFFEEEEEE),
                                focusedBorderColor = if (phoneNumberError != null) Color.Red else Color(0xFF3A4D39)
                            )
                        )
                        phoneNumberError?.let { ErrorText(it) }
                    }


                    Spacer(modifier = Modifier.height(24.dp))

                    // Password Field
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Password",
                            fontSize = 14.sp,
                            color = Color(0xFF424242),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = password,
                            onValueChange = { 
                                password = it
                                viewModel.onPasswordChange()
                            },
                            placeholder = { Text("••••••••", color = Color(0xFFBDBDBD)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { passwordAutofillNode.boundingBox = it.boundsInWindow() }
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) autofill?.requestAutofillForNode(passwordAutofillNode)
                                },
                            isError = passwordError != null,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) AgriIcons.Visibility else AgriIcons.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color(0xFF424242)
                                    )
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = if (passwordError != null) Color.Red else Color(0xFFEEEEEE),
                                focusedBorderColor = if (passwordError != null) Color.Red else Color(0xFF3A4D39)
                            )
                        )
                        passwordError?.let { ErrorText(it) }
                    }


                    Spacer(modifier = Modifier.height(24.dp))

                    val context = androidx.compose.ui.platform.LocalContext.current
                    val loginState = viewModel.loginState

                    LaunchedEffect(loginState) {
                        when (loginState) {
                            is com.example.agrisenceai.ui.viewmodels.LoginState.Success -> {
                                navController.navigate(Screen.VendorDashboard.route) {
                                    popUpTo(Screen.Welcome.route) { inclusive = false }
                                }
                                viewModel.resetLoginState()
                            }
                            is com.example.agrisenceai.ui.viewmodels.LoginState.Error -> {
                                android.widget.Toast.makeText(context, (loginState as com.example.agrisenceai.ui.viewmodels.LoginState.Error).message, android.widget.Toast.LENGTH_LONG).show()
                                viewModel.resetLoginState()
                            }
                            else -> {}
                        }
                    }

                    Button(
                        onClick = { 
                            viewModel.login(password, role = "Vendor")
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = loginState !is com.example.agrisenceai.ui.viewmodels.LoginState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A4D39))
                    ) {
                        if (loginState is com.example.agrisenceai.ui.viewmodels.LoginState.Loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = "Login",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Footer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "New Vendor? ",
                            color = Color(0xFF757575),
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Register Shop",
                            color = Color(0xFF3A4D39),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { 
                                navController.navigate(Screen.RegisterShop.route)
                            }
                        )
                    }
                }
            }
        }
    }
}
