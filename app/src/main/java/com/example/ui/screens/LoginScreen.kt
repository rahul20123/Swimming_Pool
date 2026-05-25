package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.PoolBookingViewModel
import com.example.ui.theme.AccentRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: PoolBookingViewModel,
    onLoginSuccess: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    
    // Toggle between Login & Registration (Sign Up) Modes
    var isSignUpMode by remember { mutableStateOf(false) }
    
    // OTP State Orchestrator
    var userPhone by remember { mutableStateOf("") }
    var userOtp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    
    // Registration Inputs
    var userName by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf("") } // optional
    var userPassword by remember { mutableStateOf("") } // optional
    var selectedRole by remember { mutableStateOf("Swimmer/User") } // Options: "Swimmer/User", "Pool Manager", "Admin", "Pool Owner"
    
    // Local errors
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                )
            )
            .padding(16.dp)
            .testTag("login_screen_container")
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pool Header Branding Element
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Pool,
                    contentDescription = "BAU Swimming Icon",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "BAU Swimming Lounge",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Unified Slot booking, Revenue & Management Center",
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            AnimatedContent(
                targetState = isSignUpMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "AuthFormToggler"
            ) { signUpMode ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (!signUpMode) {
                        // ==========================================
                        // A. PORTAL LOGIN (OTP INPUTS ONLY)
                        // ==========================================
                        Text(
                            text = "लॉगिन करें (OTP Verification)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        
                        Text(
                            text = "लॉगिन करने के लिए अपना रजिस्टर्ड मोबाइल नंबर दर्ज करें।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        
                        OutlinedTextField(
                            value = userPhone,
                            onValueChange = { 
                                userPhone = it
                                errorMessage = null
                            },
                            label = { Text("मोबाइल नंबर / Mobile Number") },
                            placeholder = { Text("e.g. 9999911111") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Mobile") },
                            singleLine = true,
                            enabled = !otpSent,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("user_phone_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        if (otpSent) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "Sandbox Info",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Verification OTP Sent! Sandbox Simulator Code is: 123456",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            OutlinedTextField(
                                value = userOtp,
                                onValueChange = { 
                                    userOtp = it
                                    errorMessage = null
                                },
                                label = { Text("OTP Verification Pin") },
                                placeholder = { Text("123456") },
                                leadingIcon = { Icon(Icons.Default.LockOpen, contentDescription = "Security Code") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("user_otp_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                val rawPhone = userPhone.trim()
                                if (rawPhone.isEmpty() || rawPhone.length < 10) {
                                    errorMessage = "कृपया एक सही 10-अंकों का मोबाइल नंबर दर्ज करें।"
                                    return@Button
                                }
                                
                                if (!otpSent) {
                                    // Simulate sending OTP Secure Code
                                    coroutineScope.launch {
                                        isVerifying = true
                                        delay(800)
                                        otpSent = true
                                        isVerifying = false
                                        viewModel.uiMessage.value = "OTP sent successfully to +91 $rawPhone"
                                    }
                                } else {
                                    // Verify Simulated OTP Secure Code
                                    if (userOtp.trim() != "123456") {
                                        errorMessage = "अवैध OTP! कृपया परीक्षण के लिए 123456 का उपयोग करें।"
                                        return@Button
                                    }
                                    
                                    viewModel.loginWithPhone(
                                        phone = rawPhone,
                                        onSuccess = onLoginSuccess,
                                        onFailure = { errorMessage = it }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("user_login_submit_button"),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isVerifying
                        ) {
                            if (isVerifying) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                            } else {
                                Text(
                                    text = if (!otpSent) "OTP कोड भेजें / Get Verification OTP" else "Verify & Securely Login",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        if (otpSent) {
                            TextButton(
                                onClick = {
                                    otpSent = false
                                    userOtp = ""
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Change Mobile Number", fontSize = 12.sp)
                            }
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isSignUpMode = true
                                    errorMessage = null
                                    otpSent = false
                                    userOtp = ""
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("नया अकाउंट बनाना है? ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("यहाँ रजिस्टर करें / Create Account", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        // ==========================================
                        // B. SECURE REGISTRATION (CHOOSE ROLE ON SIGNUP)
                        // ==========================================
                        Text(
                            text = "नया अकाउंट बनाएं (Create Account)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        
                        // Select Role Cards Grid
                        Text(
                            text = "Select Account Role:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RoleChoiceSelector(
                                roleTitle = "Swimmer/User",
                                roleDesc = "Register as a daily swimmer to book pool slots or manage monthly membership.",
                                icon = Icons.Default.Pool,
                                isSelected = selectedRole == "Swimmer/User",
                                onClick = { selectedRole = "Swimmer/User" }
                            )
                            RoleChoiceSelector(
                                roleTitle = "Pool Manager",
                                roleDesc = "Lounge operator workspace: check schedule, approve entry, mark attendance.",
                                icon = Icons.Default.Security,
                                isSelected = selectedRole == "Pool Manager",
                                onClick = { selectedRole = "Pool Manager" }
                            )
                            RoleChoiceSelector(
                                roleTitle = "Admin",
                                roleDesc = "Manage booking logs, slot rules, prices, and user approved memberships.",
                                icon = Icons.Default.AdminPanelSettings,
                                isSelected = selectedRole == "Admin",
                                onClick = { selectedRole = "Admin" }
                            )
                            RoleChoiceSelector(
                                roleTitle = "Pool Owner",
                                roleDesc = "Full access: aggregate revenue graph, business growth charts, master controls.",
                                icon = Icons.Default.Stars,
                                isSelected = selectedRole == "Pool Owner",
                                onClick = { selectedRole = "Pool Owner" }
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = userName,
                            onValueChange = { 
                                userName = it
                                errorMessage = null
                            },
                            label = { Text("पूरा नाम / Full Name") },
                            placeholder = { Text("e.g. Rahul Raj") },
                            leadingIcon = { Icon(Icons.Default.PersonOutline, contentDescription = "Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("user_name_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        OutlinedTextField(
                            value = userPhone,
                            onValueChange = { 
                                userPhone = it
                                errorMessage = null
                            },
                            label = { Text("मोबाइल नंबर / Mobile Number") },
                            placeholder = { Text("e.g. 9999911111") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Mobile") },
                            singleLine = true,
                            enabled = !otpSent,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("user_phone_signup_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        // Extra Registration Fields as Mockups (Optional)
                        OutlinedTextField(
                            value = userEmail,
                            onValueChange = { userEmail = it },
                            label = { Text("ईमेल / Email (Optional)") },
                            placeholder = { Text("rahul@example.com") },
                            leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = "Email") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        if (otpSent) {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Key,
                                        contentDescription = "Sandbox Info",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "OTP Generated! Code is: 123456",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            OutlinedTextField(
                                value = userOtp,
                                onValueChange = { 
                                    userOtp = it
                                    errorMessage = null
                                },
                                label = { Text("OTP Sent to Mobile") },
                                placeholder = { Text("123456") },
                                leadingIcon = { Icon(Icons.Default.LockOpen, contentDescription = "Verification OTP") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("user_signup_otp_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = {
                                keyboardController?.hide()
                                focusManager.clearFocus()
                                val rawPhone = userPhone.trim()
                                val nameInput = userName.trim()
                                
                                if (nameInput.isEmpty()) {
                                    errorMessage = "कृपया swimmer का नाम दर्ज करें।"
                                    return@Button
                                }
                                if (rawPhone.isEmpty() || rawPhone.length < 10) {
                                    errorMessage = "कृपया एक सही 10-अंकों का मोबाइल नंबर दर्ज करें।"
                                    return@Button
                                }
                                
                                if (!otpSent) {
                                    coroutineScope.launch {
                                        isVerifying = true
                                        delay(800)
                                        otpSent = true
                                        isVerifying = false
                                        viewModel.uiMessage.value = "Registration OTP generated successfully"
                                    }
                                } else {
                                    if (userOtp.trim() != "123456") {
                                        errorMessage = "अवैध OTP! कृपया परीक्षण के लिए 123456 दर्ज करें।"
                                        return@Button
                                    }
                                    
                                    viewModel.registerWithPhone(
                                        phone = rawPhone,
                                        name = nameInput,
                                        selectedRole = selectedRole,
                                        onSuccess = onLoginSuccess,
                                        onFailure = { errorMessage = it }
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("user_signup_submit_button"),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isVerifying
                        ) {
                            if (isVerifying) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                            } else {
                                Text(
                                    text = if (!otpSent) "Send Registration Verification OTP" else "Create Profile & Secure Login",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isSignUpMode = false
                                    errorMessage = null
                                    otpSent = false
                                    userOtp = ""
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("पहले से अकाउंट है? ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("लॉगिन करें / Open Login Portal", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            
            errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = AccentRed.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_error_card")
                ) {
                    Text(
                        text = err,
                        color = AccentRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(16.dp))
            
            // ⚡ QUICK DEVELOPER ROLE BYPASS
            Text(
                text = "⚡ SANDBOX RECRUIT (QUICK DEV LOGINS)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 10.dp)
            )
            
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Owner Bypass
                    OutlinedButton(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            userPhone = "9999911111"
                            userName = "Pool Owner Supreme"
                            viewModel.loginOrRegisterUser(
                                phone = userPhone,
                                name = userName,
                                targetRole = "owner",
                                onSuccess = onLoginSuccess
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("quick_owner_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
                        contentPadding = PaddingValues(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Stars, contentDescription = "Owner", modifier = Modifier.size(16.dp))
                            Text("Pool Owner", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text("(Seeded Supreme)", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    
                    // Admin Bypass
                    OutlinedButton(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            userPhone = "9999922222"
                            userName = "Admin Operator"
                            viewModel.loginOrRegisterUser(
                                phone = userPhone,
                                name = userName,
                                targetRole = "admin",
                                onSuccess = onLoginSuccess
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("quick_admin_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.1f)),
                        contentPadding = PaddingValues(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin", modifier = Modifier.size(16.dp))
                            Text("Admin Staff", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text("(Manage bookings)", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Pool Manager Bypass
                    OutlinedButton(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            userPhone = "9999933333"
                            userName = "Supervisor Manager"
                            viewModel.loginOrRegisterUser(
                                phone = userPhone,
                                name = userName,
                                targetRole = "manager",
                                onSuccess = onLoginSuccess
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("quick_manager_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.1f)),
                        contentPadding = PaddingValues(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Security, contentDescription = "Manager", modifier = Modifier.size(16.dp))
                            Text("Supervisor", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text("(Check schedule/QR)", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    
                    // Swimmer User Bypass
                    OutlinedButton(
                        onClick = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            userPhone = "9999988888"
                            userName = "Rahul Raj"
                            viewModel.loginOrRegisterUser(
                                phone = userPhone,
                                name = userName,
                                targetRole = "swimmer",
                                onSuccess = onLoginSuccess
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("quick_user_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        contentPadding = PaddingValues(6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Pool, contentDescription = "Swimmer", modifier = Modifier.size(16.dp))
                            Text("Rahul Raj", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            Text("(Active Swimmer)", fontSize = 8.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleChoiceSelector(
    roleTitle: String,
    roleDesc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                             else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) 
                 else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary 
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = roleTitle,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary 
                           else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = roleTitle, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 13.sp, 
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = roleDesc, 
                    fontSize = 10.sp, 
                    lineHeight = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
            
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
