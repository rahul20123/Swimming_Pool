package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RazorpayCheckoutDialog(
    isOpen: Boolean,
    amount: Double,
    customerEmail: String,
    customerPhone: String,
    merchantName: String,
    onPaymentSuccess: (transactionId: String) -> Unit,
    onPaymentFailure: (errorMessage: String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!isOpen) return

    var activeTab by remember { mutableStateOf("UPI") } // "UPI", "CARD", "NETBANKING"
    
    // UPI dynamic selections
    var upiOption by remember { mutableStateOf("GPAY") } // "GPAY", "PHONEPE", "PAYTM", "QR"
    var vpaInput by remember { mutableStateOf("") }
    
    // Card inputs
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCVV by remember { mutableStateOf("") }
    
    // Netbanking inputs
    var selectedBank by remember { mutableStateOf("SBI") } // "SBI", "HDFC", "ICICI", "AXIS", "KOTAK"

    // Simulation states
    var isProcessing by remember { mutableStateOf(false) }
    var simulationStep by remember { mutableStateOf("") }
    var showResultScreen by remember { mutableStateOf(false) }
    var paymentResultIsSuccess by remember { mutableStateOf(true) }
    var generatedTxnId by remember { mutableStateOf("") }
    var responseErrorMessage by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    // Base Brand Colors
    val razorpayBlue = Color(0xFF0F52BA)      // High grade Razorpay blue
    val razorpayDarkBg = Color(0xFF1E293B)    // Smooth slate background for dialog
    val razorpayNavy = Color(0xFF0F172A)      // Deep dark navy
    val borderAccent = Color(0xFF38BDF8)     // Ambient cyan highlights

    fun triggerPaymentSim(success: Boolean) {
        coroutineScope.launch {
            isProcessing = true
            paymentResultIsSuccess = success
            
            val steps = listOf(
                "Initializing Razorpay Secure Pipeline...",
                "Contacting checkout routing network...",
                if (activeTab == "UPI") "Waiting for authorization on UPI Handlers..." else "Verifying 3D Secure credit endpoints...",
                "Authorizing amount of ₹${String.format("%.2f", amount)}...",
                "Finalizing merchant secure token credit..."
            )
            
            for (step in steps) {
                simulationStep = step
                delay(800)
            }
            
            isProcessing = false
            showResultScreen = true
            if (success) {
                val randSuffix = UUID.randomUUID().toString().take(8).uppercase()
                generatedTxnId = "pay_Rzp${randSuffix}"
            } else {
                responseErrorMessage = if (activeTab == "CARD") {
                    "Transaction declined: Insufficient card limit/limits disabled."
                } else {
                    "Payment cancelled by user or internal sandbox reject."
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (!isProcessing && !showResultScreen) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = !isProcessing && !showResultScreen,
            dismissOnClickOutside = !isProcessing && !showResultScreen
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .testTag("razorpay_checkout_dialog"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                if (showResultScreen) {
                    // --- SUCCESS / FAILURE SCREEN ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        if (paymentResultIsSuccess) {
                            // Success checkmark animation frame
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Success",
                                    tint = Color(0xFF15803D),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Payment Successful!",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Razorpay Transaction ID:",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = generatedTxnId,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = {
                                    onPaymentSuccess(generatedTxnId)
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D))
                            ) {
                                Text("Proceed to Confirmation")
                            }
                        } else {
                            // Failure graphic
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFEE2E2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = "Failure",
                                    tint = Color(0xFFB91C1C),
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Payment Failed",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB91C1C)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = responseErrorMessage,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        showResultScreen = false
                                        isProcessing = false
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Try Again")
                                }
                                Button(
                                    onClick = {
                                        onPaymentFailure(responseErrorMessage)
                                        onDismiss()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Dismiss Checkout")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                } else if (isProcessing) {
                    // --- PROCESSING OVERLAY LOAD SCREEN ---
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        CircularProgressIndicator(
                            color = razorpayBlue,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "Securing Checkout Sandbox",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = razorpayBlue
                        )
                        Text(
                            text = simulationStep,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.height(40.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                .padding(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = razorpayBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "256-bit SSL encryption. Ref: RZP_TEST_SANDBOX",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = razorpayBlue
                                )
                            }
                        }
                    }
                } else {
                    // --- NORMAL CHECKOUT GATEWAY ---
                    // Dark Title Header branded with Razorpay Signature Theme
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(razorpayBlue, Color(0xFF1E1B4B))
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = merchantName.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "Secure Checkout",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                
                                // Razorpay Logo layout
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "razorpay",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(Color(0xFF38BDF8), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FlashOn,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(8.dp)
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // User Info and Price Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text(
                                        text = "Email: $customerEmail",
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "Phone: $customerPhone",
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "₹${String.format("%.2f", amount)}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = razorpayBlue
                                    )
                                }
                            }
                        }
                    }

                    // Sandbox Warning Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RAZORPAY TEST MODE • Sandbox Simulator API Active",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }

                    // Payment Tab Navigation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tabs = listOf(
                            "UPI" to Icons.Default.QrCode,
                            "CARD" to Icons.Default.CreditCard,
                            "NETBANKING" to Icons.Default.Home
                        )
                        tabs.forEach { (tabId, icon) ->
                            val active = activeTab == tabId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) razorpayBlue else Color.Transparent)
                                    .clickable { activeTab = tabId }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (tabId == "NETBANKING") "NetBank" else tabId,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Content View based on Tab Selection
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (activeTab == "UPI") {
                            // --- UPI OR QR CODE LAYOUT ---
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "GPAY" to "Google Pay",
                                    "PHONEPE" to "PhonePe",
                                    "PAYTM" to "Paytm UPI",
                                    "QR" to "Scan QR"
                                ).forEach { (opt, title) ->
                                    val sel = upiOption == opt
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (sel) razorpayBlue.copy(alpha = 0.08f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                1.dp,
                                                if (sel) razorpayBlue else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { upiOption = opt }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (sel) razorpayBlue else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (upiOption == "QR") {
                                // Dynamic QR Drawing
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Scan to Pay securely on Razorpay Network",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Card(
                                        modifier = Modifier.size(136.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(10.dp)
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val colCount = 10
                                                val rowCount = 10
                                                val w = size.width / colCount
                                                val h = size.height / rowCount
                                                
                                                for (i in 0 until colCount) {
                                                    for (j in 0 until rowCount) {
                                                        // Draw simulated QR anchors and blocks
                                                        val isAnchor = (i < 3 && j < 3) || (i > 6 && j < 3) || (i < 3 && j > 6)
                                                        val isRandomBit = (i + j) % (if (Math.abs(i - j) <= 1) 2 else 3) == 0
                                                        if (isAnchor || isRandomBit) {
                                                            drawRect(
                                                                color = Color.Black,
                                                                topLeft = Offset(i * w, j * h),
                                                                size = Size(w - 1.dp.toPx(), h - 1.dp.toPx())
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Valid for 5:00 minutes • Generates secure UPI token automatically",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            } else {
                                // Text VPA Entry field
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Enter UPI VPA ID to request approval",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    
                                    val defaultVpa = if (customerEmail.contains("@")) {
                                        customerEmail.substringBefore("@") + "@razorpay"
                                    } else {
                                        "swimmer@upi"
                                    }
                                    
                                    OutlinedTextField(
                                        value = if (vpaInput.isEmpty()) "" else vpaInput,
                                        onValueChange = { vpaInput = it },
                                        placeholder = { Text(defaultVpa) },
                                        leadingIcon = { Icon(Icons.Default.Smartphone, contentDescription = null, tint = razorpayBlue) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                }
                            }

                        } else if (activeTab == "CARD") {
                            // --- CARD LAYOUT ---
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = cardName,
                                    onValueChange = { cardName = it },
                                    label = { Text("Cardholder Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = razorpayBlue) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = cardNumber,
                                    onValueChange = { if (it.length <= 16 && it.all { c -> c.isDigit() }) cardNumber = it },
                                    label = { Text("16-Digit Card Number") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    placeholder = { Text("4111 2222 3333 4444") },
                                    leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = razorpayBlue) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = cardExpiry,
                                        onValueChange = { cardExpiry = it },
                                        label = { Text("Expiry (MM/YY)") },
                                        placeholder = { Text("12/29") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = cardCVV,
                                        onValueChange = { if (it.length <= 3) cardCVV = it },
                                        label = { Text("CVV") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        placeholder = { Text("123") },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true
                                    )
                                }
                            }

                        } else {
                            // --- NETBANKING BANKS SELECTION ---
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Select Popular Indian Bank Gateway",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                val row1 = listOf(
                                    "SBI" to "State Bank of India",
                                    "HDFC" to "HDFC Bank",
                                    "ICICI" to "ICICI Bank"
                                )
                                val row2 = listOf(
                                    "AXIS" to "Axis Bank",
                                    "KOTAK" to "Kotak Bank"
                                )
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    row1.forEach { (code, name) ->
                                        val isSel = selectedBank == code
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isSel) razorpayBlue.copy(alpha = 0.08f)
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSel) razorpayBlue else Color.Transparent,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedBank = code }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSel) razorpayBlue else Color.Gray.copy(alpha = 0.4f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(code.take(1), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(code, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) razorpayBlue else MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    row2.forEach { (code, name) ->
                                        val isSel = selectedBank == code
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isSel) razorpayBlue.copy(alpha = 0.08f)
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSel) razorpayBlue else Color.Transparent,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedBank = code }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSel) razorpayBlue else Color.Gray.copy(alpha = 0.4f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(code.take(1), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(code, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) razorpayBlue else MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Trigger actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { triggerPaymentSim(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = razorpayBlue)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pay ₹${String.format("%.0f", amount)} (Success)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = { triggerPaymentSim(false) },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(44.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Fail Payment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Secure badge footer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Security",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Secured by Razorpay • PCI-DSS Certified 3.2.1 Gateway",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}
