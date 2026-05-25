package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Pool
import com.example.data.Review
import com.example.ui.viewmodel.PoolBookingViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun PoolDetailScreen(
    viewModel: PoolBookingViewModel,
    onBookingSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    val pool = viewModel.selectedPool.collectAsState().value ?: return
    val reviews by viewModel.getReviewsForPool(pool.id).collectAsState(initial = emptyList())
    val userProfile by viewModel.userProfile.collectAsState()
    val selectedDate by viewModel.selectedBookingDate.collectAsState()
    val availableSlots by viewModel.availableSlots.collectAsState()

    // Booking interface states
    var selectedSlot by remember { mutableStateOf("") }
    var isGroupBooking by remember { mutableStateOf(false) }
    var groupSize by remember { mutableStateOf(4) }
    
    // Payment Gateway states
    var paymentMethod by remember { mutableStateOf("Wallet") } // "Wallet" or "Card"
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCVV by remember { mutableStateOf("") }
    
    // Write Review Dialog state
    var showReviewDialog by remember { mutableStateOf(false) }
    
    // Razorpay Integration state
    var showRazorpayDialog by remember { mutableStateOf(false) }
    
    // Live Cost Calculation
    val discountPercent = viewModel.getMembershipDiscountPercentage(userProfile?.membershipTier ?: "Guest")
    val hourlyBasePrice = if ((userProfile?.membershipTier ?: "Guest") == "Guest") 200.0 else pool.pricePerHour
    
    // Calculate values
    val originalTotal = hourlyBasePrice * (if (isGroupBooking) groupSize else 1)
    val membershipDiscountValue = originalTotal * (discountPercent / 100.0)
    
    // Group discount: 15% off if group size >= 3
    val groupDiscountPercentage = if (isGroupBooking && groupSize >= 3) 15 else 0
    val groupDiscountValue = (originalTotal - membershipDiscountValue) * (groupDiscountPercentage / 100.0)
    
    val netTotalPrice = originalTotal - membershipDiscountValue - groupDiscountValue

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pool_detail_root"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Core Banner & Back navigation
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back arrow")
                }
                Text(
                    text = viewModel.translate("view_reviews") + " & Book",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Box(modifier = Modifier.size(48.dp)) // Equalizer placeholder
            }
        }

        // Pool Title and visual overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = "Rating", tint = AccentOrange, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${String.format("%.1f", pool.rating)} (${reviews.size} reviews)",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pool.name,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = "Pins", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pool.location,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = pool.description,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        val isMemberSelection = (userProfile?.membershipTier ?: "Guest") != "Guest"
        val memberSlotSelection = userProfile?.membershipSlot ?: "08:00 AM"

        if (isMemberSelection) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(
                        1.5.dp, 
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(MaterialTheme.colorScheme.primary, AccentGreen)
                        )
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = "Active Member",
                                tint = AccentGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "VIP MEMBER PASS ACTIVE",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentGreen
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Aapne monthly membership select ki hui hai, isliye aapko baar-baar slots book karne ki zarurat nahi hai! Aapka daily slot permanently locked & reserved hai.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "📌 Dedicated Reserved Entry Slot",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = memberSlotSelection,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Daily Guaranteed Lane Access • Unlimited Swims",
                                    fontSize = 11.sp,
                                    color = AccentGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(
                            onClick = onBackClick,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Back to Dashboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
        // Embedded Calendar Date Picker View
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📅 " + viewModel.translate("choose_date"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Simple, gorgeous monthly grid for May 2026 (May 1 in 2026 is Friday!)
                    // We will display days 1 to 31 in standard grid
                    CalendarGridView(
                        selectedDate = selectedDate,
                        onDateSelect = { newDate ->
                            viewModel.setBookingDate(newDate)
                            selectedSlot = "" // Reset selected slot
                        }
                    )
                }
            }
        }

        // Live Real-Time Slots List
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⏱️ " + viewModel.translate("select_timeslot") + " ($selectedDate)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (availableSlots.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.translate("no_slots_available"),
                                color = AccentRed,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        // Display slots as an adaptive row flow
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pool.availableSlots.split(",").map { it.trim() }.forEach { slot ->
                                val isAvailable = slot in availableSlots
                                val isSelected = selectedSlot == slot
                                
                                val containerColor = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isAvailable -> MaterialTheme.colorScheme.surface
                                    else -> Color.Gray.copy(alpha = 0.15f)
                                }
                                
                                val contentColor = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    isAvailable -> MaterialTheme.colorScheme.onSurface
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                }

                                val borderStroke = if (isAvailable && !isSelected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                } else null

                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 8.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(containerColor)
                                        .clickable(enabled = isAvailable) { selectedSlot = slot }
                                        .then(if (borderStroke != null) Modifier.border(borderStroke, RoundedCornerShape(10.dp)) else Modifier)
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = slot,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = contentColor
                                        )
                                        if (!isAvailable) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(AccentRed)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Group Booking Options
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Group, contentDescription = "Group booking", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = viewModel.translate("group_booking_checkbox"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Checkbox(
                            checked = isGroupBooking,
                            onCheckedChange = { isGroupBooking = it }
                        )
                    }

                    AnimatedVisibility(visible = isGroupBooking) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "${viewModel.translate("group_size")}: $groupSize people",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Slider(
                                    value = groupSize.toFloat(),
                                    onValueChange = { groupSize = it.toInt() },
                                    valueRange = 2f..15f,
                                    steps = 12,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            
                            if (groupSize >= 3) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AccentGreen.copy(alpha = 0.1f))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "⚡ " + viewModel.translate("group_discount_applied") + " (15% Extra Off for groups!)",
                                        color = AccentGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Receipt & Calculation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🧾 Booking Receipt Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ReceiptItemRow("Base rate:", "₹${String.format("%.2f", hourlyBasePrice)} /hr")
                    ReceiptItemRow("Occupants qty:", if (isGroupBooking) "$groupSize People" else "1 Person")
                    ReceiptItemRow("Aggregate subtotal:", "₹${String.format("%.2f", originalTotal)}")
                    
                    if (discountPercent > 0) {
                        ReceiptItemRow(
                            label = "Membership disc. (-$discountPercent%):",
                            valStr = "-₹${String.format("%.2f", membershipDiscountValue)}",
                            textColor = AccentGreen
                        )
                    }

                    if (groupDiscountValue > 0) {
                        ReceiptItemRow(
                            label = "Group coupon discount (-15%):",
                            valStr = "-₹${String.format("%.2f", groupDiscountValue)}",
                            textColor = AccentGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Net Amount To Authorize:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "₹${String.format("%.2f", netTotalPrice)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Checkout Gateway (Simulated Payments Option)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💳 " + viewModel.translate("secure_checkout"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Mode toggler
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Wallet" to "💵 Wallet", "Card" to "💳 Card", "Razorpay" to "💳 Razorpay").forEach { (method, title) ->
                            val selected = paymentMethod == method
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                    .clickable { paymentMethod = method }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (paymentMethod == "Wallet") {
                        // Display balance
                        val bal = userProfile?.walletBalance ?: 0.0
                        val isInsuff = bal < netTotalPrice
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isInsuff) AccentRed.copy(alpha = 0.08f)
                                    else AccentGreen.copy(alpha = 0.08f)
                                )
                                .border(
                                    1.dp,
                                    if (isInsuff) AccentRed else AccentGreen,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isInsuff) Icons.Default.Info else Icons.Default.CheckCircle,
                                contentDescription = "Status info",
                                tint = if (isInsuff) AccentRed else AccentGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Wallet Balance: ₹${String.format("%.2f", bal)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isInsuff) AccentRed else AccentGreen
                                )
                                Text(
                                    text = if (isInsuff) "Insufficient funds. Click Quick Recharge top or subscribe membership!" else "Funds secure. Checkout clears instantly.",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    } else if (paymentMethod == "Razorpay") {
                        // Display Razorpay Integration info
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Security",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "🔒 Razorpay Gateway Selected",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Instant credit via Cards, UPI Apps, or Netbanking securely.",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    } else {
                        // Display Card payment form
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = cardName,
                                onValueChange = { cardName = it },
                                label = { Text("Cardholder Name") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { if (it.length <= 16 && it.all { c -> c.isDigit() }) cardNumber = it },
                                label = { Text("16-Digit Card Number") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cardExpiry,
                                    onValueChange = { cardExpiry = it },
                                    label = { Text("MM/YY") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                OutlinedTextField(
                                    value = cardCVV,
                                    onValueChange = { if (it.length <= 3) cardCVV = it },
                                    label = { Text("CVV") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "🛡️ 256-bit SSL simulated token credit clear verified standard.",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Final book trigger button
                    val checkoutReady = selectedSlot.isNotEmpty() && netTotalPrice > 0.0 && (
                        paymentMethod == "Wallet" || paymentMethod == "Razorpay" || (cardNumber.length == 16 && cardName.isNotEmpty())
                    )

                    Button(
                        onClick = {
                            if (paymentMethod == "Razorpay") {
                                showRazorpayDialog = true
                            } else {
                                viewModel.createBooking(
                                    pool = pool,
                                    date = selectedDate,
                                    slot = selectedSlot,
                                    name = userProfile?.name ?: "Swimmer",
                                    phone = userProfile?.phone ?: "+1 (555) 349-2041",
                                    isGroup = isGroupBooking,
                                    groupSize = if (isGroupBooking) groupSize else 1,
                                    totalPrice = netTotalPrice,
                                    payMethod = paymentMethod,
                                    onSuccess = onBookingSuccess
                                )
                            }
                        },
                        enabled = checkoutReady,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("execute_booking_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (selectedSlot.isEmpty()) "Select A Timeslot" else viewModel.translate("pay_and_confirm") + " (₹${String.format("%.2f", netTotalPrice)})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        }

        // Reviews section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⭐ " + viewModel.translate("reviews_for") + " Pool",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .clickable { showReviewDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "✍️ Write Plan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (reviews.isEmpty()) {
                        Text(
                            text = "No reviews available. Be the first to leave one!",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    } else {
                        reviews.forEach { r ->
                            ReviewItemRow(review = r)
                            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }
        }
    }

    // Direct review creation dialog integration
    if (showReviewDialog) {
        var userRating by remember { mutableStateOf(5.0f) }
        var commentText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Leave Your Swim Review") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("How would you rate your swimming experience?", fontSize = 12.sp)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1f, 2f, 3f, 4f, 5f).forEach { score ->
                            IconButton(onClick = { userRating = score }) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star rating",
                                    tint = if (score <= userRating) AccentOrange else Color.Gray.copy(alpha = 0.4f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Write your feedback here...") },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (commentText.isNotEmpty()) {
                            viewModel.adminAddReview(pool.id, userRating, commentText)
                        }
                        showReviewDialog = false
                    }
                ) {
                    Text("Submit Review")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showRazorpayDialog) {
        RazorpayCheckoutDialog(
            isOpen = showRazorpayDialog,
            amount = netTotalPrice,
            customerEmail = userProfile?.email ?: "swimmer@example.com",
            customerPhone = userProfile?.phone ?: "+91 99999 88888",
            merchantName = "BAU Swimming Pool Booking",
            onPaymentSuccess = { txnId ->
                viewModel.createBooking(
                    pool = pool,
                    date = selectedDate,
                    slot = selectedSlot,
                    name = userProfile?.name ?: "Swimmer",
                    phone = userProfile?.phone ?: "+91 99999 88888",
                    isGroup = isGroupBooking,
                    groupSize = if (isGroupBooking) groupSize else 1,
                    totalPrice = netTotalPrice,
                    payMethod = "Razorpay",
                    onSuccess = {
                        viewModel.uiMessage.value = "Payment Success! Transaction ID: $txnId. Booking confirmed."
                        onBookingSuccess()
                    }
                )
                showRazorpayDialog = false
            },
            onPaymentFailure = { errMsg ->
                viewModel.uiMessage.value = "Razorpay Payment cancelled/failed: $errMsg"
                showRazorpayDialog = false
            },
            onDismiss = { showRazorpayDialog = false }
        )
    }
}

@Composable
fun ReviewItemRow(review: Review) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = review.userName,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Row {
                repeat(review.rating.toInt()) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AccentOrange, modifier = Modifier.size(10.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = review.comment,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = review.dateString,
            fontSize = 9.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun ReceiptItemRow(label: String, valStr: String, textColor: Color = Color.Unspecified) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.sp, color = Color.Gray)
        Text(text = valStr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

// Custom Horizontal Scrolling Date Picker for professional & compact mobile layouts
@Composable
fun CalendarGridView(
    selectedDate: String,
    onDateSelect: (String) -> Unit
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dayFormat = SimpleDateFormat("dd", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
    val weekdayFormat = SimpleDateFormat("EEE", Locale.getDefault())

    // Generate list of next 15 days dynamically starting from today
    val datesList = remember {
        List(15) { index ->
            val tempCal = Calendar.getInstance()
            tempCal.add(Calendar.DAY_OF_YEAR, index)
            val formattedDate = dateFormat.format(tempCal.time)
            val dayNum = dayFormat.format(tempCal.time)
            val monthStr = monthFormat.format(tempCal.time)
            val weekdayStr = weekdayFormat.format(tempCal.time)
            val isToday = index == 0
            
            DateItem(
                fullDateString = formattedDate,
                dayNumber = dayNum,
                monthString = monthStr,
                weekdayString = weekdayStr,
                isToday = isToday
            )
        }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(datesList) { item ->
            val isSelected = selectedDate == item.fullDateString
            
            Card(
                modifier = Modifier
                    .width(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onDateSelect(item.fullDateString) }
                    .testTag("date_card_${item.fullDateString}"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else if (item.isToday) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    }
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else if (item.isToday) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = item.weekdayString.uppercase(Locale.getDefault()),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(2.dp))
                    
                    Text(
                        text = item.dayNumber,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else if (item.isToday) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(1.dp))
                    
                    Text(
                        text = if (item.isToday) "Today" else item.monthString,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        } else if (item.isToday) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        }
                    )
                }
            }
        }
    }
}

// Data class for Date Item Helper
data class DateItem(
    val fullDateString: String,
    val dayNumber: String,
    val monthString: String,
    val weekdayString: String,
    val isToday: Boolean
)
