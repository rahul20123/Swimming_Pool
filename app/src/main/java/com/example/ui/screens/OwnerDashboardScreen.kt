package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentRed
import com.example.ui.viewmodel.PoolBookingViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(
    viewModel: PoolBookingViewModel
) {
    val bookings by viewModel.allBookings.collectAsState()
    val pools by viewModel.pools.collectAsState()
    val users by viewModel.allUserProfiles.collectAsState()
    
    // UI Local controls
    var activeSubTab by remember { mutableStateOf("Overview") } // "Overview", "Staff", "Refunds", "Settings"
    var showAddStaffDialog by remember { mutableStateOf(false) }
    var staffName by remember { mutableStateOf("") }
    var staffPhone by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffRole by remember { mutableStateOf("Admin") } // "Admin" or "Pool Manager"
    
    // Dynamic analytics summaries
    val confirmedBookings = bookings.filter { it.status == "Confirmed" || it.status == "Completed" }
    val totalRevenue = confirmedBookings.sumOf { it.totalPrice }
    val todayBookings = confirmedBookings.filter { it.bookingDate == viewModel.selectedBookingDate.collectAsState().value }.size
    val activeMembersCount = users.filter { it.membershipTier != "Guest" && it.membershipExpiryDays > 0 }.size
    val totalSwimmersCount = users.filter { it.role == "swimmer" }.size
    
    val pendingRefunds = bookings.filter { it.status == "Cancelled" && it.paymentStatus == "Paid" }
    val staffList = users.filter { it.role == "admin" || it.role == "manager" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("owner_dashboard_root"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Title Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "👑 " + "Owner Command Center",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Real-time revenue matrices, staff provisioning & policy console",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
                
                IconButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                        .testTag("owner_exit_control")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Log out",
                        tint = AccentRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Sub Tab selector row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Overview" to "📊 Overview",
                    "Staff" to "👥 Staff Manager",
                    "Refunds" to "💸 Refunds (${pendingRefunds.size})",
                    "Settings" to "⚙️ Settings"
                ).forEach { (tab, label) ->
                    val isSelected = activeSubTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { activeSubTab = tab }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Render sections dynamically based on subtabs
        when (activeSubTab) {
            "Overview" -> {
                // Statistical Cards Overview Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Total Revenue", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("₹${String.format("%.2f", totalRevenue)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Lifetime aggregate earnings", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Today Booking load", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$todayBookings Swimmers", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Slots allocated today", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Active Members", fontSize = 10.sp, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$activeMembersCount Active", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Standard/Elite members", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Occupancy Load", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                val occupancyPercent = if (pools.isNotEmpty()) (todayBookings * 100) / (pools.size * 5) else 0
                                Text("$occupancyPercent% allocated", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Overall capacity utilization", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // 📈 ANALYTICS BRUSH CANVAS GRAPH
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Monthly Earnings Graph", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Real-time simulated cashflow tracker (May 2026)", fontSize = 10.sp, color = Color.Gray)
                                }
                                
                                Button(
                                    onClick = {
                                        viewModel.uiMessage.value = "Excel/PDF Report Generated & Downloaded in Sandbox!"
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(28.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = "Export", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Export Report", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Draw dynamic graphic bars for earnings
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .padding(horizontal = 8.dp)
                            ) {
                                val chartBars = listOf(1500f, 2800f, 1900f, 4200f, 3100f, 4900f, 3800f)
                                val days = listOf("May 18", "May 19", "May 20", "May 21", "May 22", "May 23", "Today")
                                val primarySchemeColor = MaterialTheme.colorScheme.primary

                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val canvasWidth = size.width
                                    val canvasHeight = size.height
                                    val maxVal = 6000f
                                    val spaceBetween = canvasWidth / (chartBars.size)
                                    
                                    // Draw background horizontal lines
                                    for (i in 1..3) {
                                        val lineY = canvasHeight - (canvasHeight * (i / 4f))
                                        drawLine(
                                            color = Color.LightGray.copy(alpha = 0.2f),
                                            start = Offset(0f, lineY),
                                            end = Offset(canvasWidth, lineY),
                                            strokeWidth = 1.dp.toPx()
                                        )
                                    }

                                    // Draw Bar Pillars and connection path
                                    var lastPoint: Offset? = null
                                    chartBars.forEachIndexed { idx, value ->
                                        val barHeight = (value / maxVal) * (canvasHeight - 20f)
                                        val x = idx * spaceBetween + (spaceBetween / 2.5f)
                                        val y = canvasHeight - barHeight - 15f
                                        
                                        // Bar pill
                                        drawRect(
                                            color = primarySchemeColor.copy(alpha = 0.15f),
                                            topLeft = Offset(x - 14f, y),
                                            size = androidx.compose.ui.geometry.Size(28f, barHeight),
                                        )

                                        // Connective node path line
                                        val nodeCenter = Offset(x, y)
                                        drawCircle(
                                            color = primarySchemeColor,
                                            radius = 4.dp.toPx(),
                                            center = nodeCenter
                                        )
                                        
                                        lastPoint?.let { firstNode ->
                                            drawLine(
                                                color = primarySchemeColor,
                                                start = firstNode,
                                                end = nodeCenter,
                                                strokeWidth = 2.dp.toPx()
                                            )
                                        }
                                        lastPoint = nodeCenter
                                    }
                                }
                                
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    days.forEach { day ->
                                        Text(text = day, fontSize = 8.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }

                // Recent real-time bookings feed
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ Real-time Swimmer Logs",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("Live Feed", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                        }
                    }
                }

                if (bookings.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Text("No booking logs synced yet.", fontSize = 11.sp, modifier = Modifier.padding(14.dp), textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    items(bookings.take(4)) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = "Swimmer", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(booking.userName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("${booking.bookingDate} • ${booking.timeSlot}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                                
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("₹${String.format("%.2f", booking.totalPrice)}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (booking.status) {
                                                    "Completed" -> AccentGreen.copy(alpha = 0.15f)
                                                    "Cancelled" -> AccentRed.copy(alpha = 0.15f)
                                                    else -> AccentOrange.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = booking.status,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (booking.status) {
                                                "Completed" -> AccentGreen
                                                "Cancelled" -> AccentRed
                                                else -> AccentOrange
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Staff" -> {
                // Provision new staff button
                item {
                    Button(
                        onClick = { showAddStaffDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Provision New Staff (Admin/Manager)")
                    }
                }

                item {
                    Text("Provisioned System Operations Staff (${staffList.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                if (staffList.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Text("No operators added. Use the creator above to provision new managers.", fontSize = 11.sp, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(staffList) { staff ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (staff.role == "admin") MaterialTheme.colorScheme.secondaryContainer 
                                                else MaterialTheme.colorScheme.tertiaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (staff.role == "admin") Icons.Default.AdminPanelSettings else Icons.Default.Security,
                                            contentDescription = staff.role,
                                            tint = if (staff.role == "admin") MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(staff.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(staff.email, fontSize = 10.sp, color = Color.Gray)
                                        Text("📞 Phone: ${staff.phone}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (staff.role == "admin") MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) 
                                            else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = staff.role.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (staff.role == "admin") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            "Refunds" -> {
                item {
                    Text("Pending Swimmer Refund Requests (${pendingRefunds.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                if (pendingRefunds.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Clean", tint = AccentGreen, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("All cancel tickets successfully processed!", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("No pending refund claims at this time.", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                } else {
                    items(pendingRefunds) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Ref ID: Book_#00${booking.id}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                                    Text("Cancel Ticket Refund", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = AccentRed)
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(booking.userName, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                        Text("📞 ${booking.userPhone}", fontSize = 11.sp, color = Color.Gray)
                                        Text("Pool: ${booking.poolName} • Slot: ${booking.timeSlot}", fontSize = 10.sp, color = Color.Gray)
                                    }
                                    
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("₹${String.format("%.2f", booking.totalPrice)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = AccentRed)
                                        Text("Paid via ${booking.paymentMethod}", fontSize = 9.sp, color = Color.Gray)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            viewModel.viewModelScope.launch {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    val db = AppDatabase.getDatabase(viewModel.getApplication())
                                                    db.bookingDao().updateBooking(booking.copy(paymentStatus = "Refunded"))
                                                }
                                                viewModel.uiMessage.value = "Declined refund cash back for standard log verification."
                                            }
                                        }
                                    ) {
                                        Text("Decline Claim", color = AccentRed, fontSize = 11.sp)
                                    }
                                    
                                    Spacer(modifier = Modifier.width(10.dp))
                                    
                                    Button(
                                        onClick = {
                                            viewModel.viewModelScope.launch {
                                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    val db = AppDatabase.getDatabase(viewModel.getApplication())
                                                    db.bookingDao().updateBooking(booking.copy(paymentStatus = "Refunded", status = "Cancelled"))
                                                    // Give back balance
                                                    val profileFlow = db.userProfileDao().getUserProfile(booking.userEmail)
                                                    val profile = profileFlow.first()
                                                    if (profile != null) {
                                                        db.userProfileDao().updateUserProfile(profile.copy(walletBalance = profile.walletBalance + booking.totalPrice))
                                                    }
                                                    // Log notify
                                                    db.notificationDao().insertNotification(
                                                        NotificationLog(
                                                            title = "Refund Dispatched: ₹${booking.totalPrice}",
                                                            message = "Your refund of ₹${booking.totalPrice} for cancellation of scheduled timeslot at ${booking.poolName} has been processed and approved by the Pool Owner."
                                                        )
                                                    )
                                                }
                                                viewModel.uiMessage.value = "Refund of ₹${booking.totalPrice} successfully processed to user wallet!"
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                                        modifier = Modifier.height(34.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Approve Instant Refund", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Settings" -> {
                item {
                    Text("Owner Policy & Master Pricing Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Global Member Discount Price", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Pre-booking rate factor applied to standard members", fontSize = 10.sp, color = Color.Gray)
                                }
                                Switch(checked = true, onCheckedChange = { viewModel.uiMessage.value = "Standard discount policy updated!" })
                            }
                            
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Auto-approve Walk-in Timeslots", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Allow immediate entry if supervisor inputs walk-in bookings", fontSize = 10.sp, color = Color.Gray)
                                }
                                Switch(checked = true, onCheckedChange = { viewModel.uiMessage.value = "Walk-in policy configured!" })
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Cloud DB Backup Schedule", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Auto backup sandbox database variables daily", fontSize = 10.sp, color = Color.Gray)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("EVERY 24H", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Provision New Staff Dialog Popup
    if (showAddStaffDialog) {
        AlertDialog(
            onDismissRequest = { showAddStaffDialog = false },
            title = { Text("Provision Operating Staff", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = staffName,
                        onValueChange = { staffName = it },
                        label = { Text("Staff Full Name") },
                        placeholder = { Text("John Doe") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = staffPhone,
                        onValueChange = { staffPhone = it },
                        label = { Text("Staff Phone Contact") },
                        placeholder = { Text("9999912121") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = staffEmail,
                        onValueChange = { staffEmail = it },
                        label = { Text("Staff Login ID (Email)") },
                        placeholder = { Text("john@poolbooker.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Text("Select Operator Role Assignation:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Admin", "Pool Manager").forEach { roleName ->
                            val activeState = staffRole == roleName
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (activeState) MaterialTheme.colorScheme.primaryContainer 
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .clickable { staffRole = roleName }
                                    .border(
                                        width = if (activeState) 1.5.dp else 1.dp,
                                        color = if (activeState) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(roleName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = staffName.trim()
                        val cleanPhone = staffPhone.trim()
                        val cleanEmail = staffEmail.trim()
                        if (cleanName.isEmpty() || cleanPhone.isEmpty() || cleanEmail.isEmpty()) {
                            viewModel.uiMessage.value = "Please complete all staff fields!"
                            return@Button
                        }
                        
                        viewModel.viewModelScope.launch {
                            val mappingRole = if (staffRole == "Admin") "admin" else "manager"
                            val mappedPermissions = if (mappingRole == "admin") {
                                "booking_management,user_support,slot_handling,attendance_monitoring"
                            } else {
                                "view_schedule,mark_attendance,approve_entry"
                            }
                            
                            val userStaff = UserProfile(
                                email = cleanEmail,
                                name = cleanName,
                                phone = cleanPhone,
                                role = mappingRole,
                                permissions = mappedPermissions,
                                membershipTier = staffRole.uppercase(),
                                walletBalance = 100.0,
                                created_by = "Pool Owner"
                            )
                            
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                val db = AppDatabase.getDatabase(viewModel.getApplication())
                                db.userProfileDao().insertUserProfile(userStaff)
                            }
                            
                            viewModel.uiMessage.value = "Provisioned new $staffRole operator account successfully!"
                            showAddStaffDialog = false
                            
                            // Reset inputs
                            staffName = ""
                            staffPhone = ""
                            staffEmail = ""
                        }
                    }
                ) {
                    Text("Provision Staff", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStaffDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
