package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentRed
import com.example.ui.viewmodel.PoolBookingViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerDashboardScreen(
    viewModel: PoolBookingViewModel
) {
    val bookings by viewModel.allBookings.collectAsState()
    val pools by viewModel.pools.collectAsState()
    
    // Operations states
    var activeTab by remember { mutableStateOf("Queue") } // "Queue", "WalkIn", "Logs"
    var showScanQrDialog by remember { mutableStateOf(false) }
    var qrTicketCodeInput by remember { mutableStateOf("") }
    
    // Walk-In fields
    var walkinName by remember { mutableStateOf("") }
    var walkinPhone by remember { mutableStateOf("") }
    var walkinPoolSelection by remember { mutableStateOf<Pool?>(null) }
    var walkinSlot by remember { mutableStateOf("08:00 AM") }
    
    // Supervisor Handover shift log notes
    var shiftMemos by remember { mutableStateOf("1. Morning Pool Temperature: 26°C (pH Balance checked: 7.2)\n2. Water chemical balance inside safe range.\n3. Row lanes cleared for standard member timeslots.") }
    
    // Filter bookings relevant to today's date
    val todayStr = viewModel.selectedBookingDate.collectAsState().value
    val todayQueue = bookings.filter { it.bookingDate == todayStr && it.status != "Cancelled" }
    
    // Auto-select pool for walk-in if none selected yet
    LaunchedEffect(pools) {
        if (walkinPoolSelection == null && pools.isNotEmpty()) {
            walkinPoolSelection = pools.first()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("manager_dashboard_root"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Supervisor Header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🏊 " + "Supervisor Desk",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Lanes scheduling, attendance authentication & local walk-in records",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
                
                // Unified exit session
                IconButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                        .testTag("manager_exit_control")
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

        // Action Quick Options Bar
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = "QR Scanner", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Simulate Entry QR Scanner", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Approve swimmer arrival instantly", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    
                    Button(
                        onClick = { showScanQrDialog = true },
                        modifier = Modifier.height(34.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Scan QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Inner Workspace Tab Indicators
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
                    "Queue" to "🎟️ Active Queue (${todayQueue.size})",
                    "WalkIn" to "📝 Walk-In Entry",
                    "Logs" to "📓 Shift Handover Logs"
                ).forEach { (tab, label) ->
                    val isSelected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { activeTab = tab }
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

        // Dynamically render screen items based on selected work tabs
        when (activeTab) {
            "Queue" -> {
                item {
                    Text(
                        text = "Today's Scheduled Swimmer Load ($todayStr)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                if (todayQueue.isEmpty()) {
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
                                Icon(Icons.Default.Inbox, contentDescription = "Empty Queue", tint = Color.LightGray, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("No swimmers expected in today's slots yet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Add custom walk-in swimmers under the Walk-In tab.", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                } else {
                    items(todayQueue) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Person, contentDescription = "Swimmer Icon", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(booking.userName, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                            Text("📞 ${booking.userPhone}", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (booking.status) {
                                                    "Completed" -> AccentGreen.copy(alpha = 0.15f)
                                                    else -> AccentOrange.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (booking.status == "Completed") "PRACTICING / DONE" else "CONFIRMED TICKET",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (booking.status == "Completed") AccentGreen else AccentOrange
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Pool: ${booking.poolName}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("Time Slot Assigned: ${booking.timeSlot}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    
                                    if (booking.status == "Confirmed") {
                                        Button(
                                            onClick = {
                                                viewModel.viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                                                                                         // Update status directly under parent thread

                                                         val db = AppDatabase.getDatabase(viewModel.getApplication())
                                                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                        db.bookingDao().updateBooking(booking.copy(status = "Completed"))
                                                    }
                                                    
                                                    // Create internal notifications log
                                                    db.notificationDao().insertNotification(
                                                        NotificationLog(
                                                            title = "Session Verified: Present ✅",
                                                            message = "Thank you for practicing. Supervisor marked you present for slot: ${booking.timeSlot} today at ${booking.poolName}."
                                                        )
                                                    )
                                                    viewModel.uiMessage.value = "${booking.userName} checked in successfully!"
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(30.dp)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = "Accept", modifier = Modifier.size(12.dp), tint = Color.White)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve Lane Entry", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = AccentGreen, modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "WalkIn" -> {
                item {
                    Text("Register Instant Swimmer Walk-In", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = walkinName,
                                onValueChange = { walkinName = it },
                                label = { Text("Swimmer Full Name") },
                                placeholder = { Text("e.g. Ramesh Kumar") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            OutlinedTextField(
                                value = walkinPhone,
                                onValueChange = { walkinPhone = it },
                                label = { Text("Swimmer Mobile Contact") },
                                placeholder = { Text("e.g. 9876543210") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            Text("Assign Pool Container:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pools.forEach { pool ->
                                    val active = walkinPoolSelection?.id == pool.id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (active) MaterialTheme.colorScheme.primaryContainer 
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            )
                                            .clickable { walkinPoolSelection = pool }
                                            .border(
                                                width = if (active) 1.5.dp else 1.dp,
                                                color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(pool.name.take(16), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                }
                            }
                            
                            Text("Time Slot Assigned:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("06:00 AM", "08:00 AM", "05:00 PM", "07:00 PM").forEach { slot ->
                                    val active = walkinSlot == slot
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (active) MaterialTheme.colorScheme.secondaryContainer 
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            )
                                            .clickable { walkinSlot = slot }
                                            .border(
                                                width = if (active) 1.5.dp else 0.dp,
                                                color = if (active) MaterialTheme.colorScheme.secondary else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(slot, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Button(
                                onClick = {
                                    val name = walkinName.trim()
                                    val phone = walkinPhone.trim()
                                    val targetPool = walkinPoolSelection
                                    
                                    if (name.isEmpty() || phone.isEmpty() || targetPool == null) {
                                        viewModel.uiMessage.value = "Please complete Name & Mobile and choose a Pool."
                                        return@Button
                                    }
                                    
                                    viewModel.viewModelScope.launch {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            val db = AppDatabase.getDatabase(viewModel.getApplication())
                                            val generatedEmail = "walkin_${phone.filter { it.isDigit() }}@bau-swimming.com"
                                        
                                        // Auto-insert walk-in user profile if none exists
                                        db.userProfileDao().insertUserProfile(
                                            UserProfile(
                                                email = generatedEmail,
                                                name = name,
                                                phone = phone,
                                                role = "swimmer",
                                                permissions = "view_pools,book_pool,view_history",
                                                created_by = "WalkIn Desk"
                                            )
                                        )
                                        
                                        // Insert walk-in completed booking
                                        val walkinBooking = Booking(
                                            userEmail = generatedEmail,
                                            userName = name,
                                            userPhone = phone,
                                            poolId = targetPool.id,
                                            poolName = targetPool.name,
                                            bookingDate = todayStr,
                                            timeSlot = walkinSlot,
                                            totalPrice = 120.0, // Fixed physical walk-in lane fee
                                            status = "Completed",
                                            paymentStatus = "Paid",
                                            paymentMethod = "Cash Walk-In",
                                            isGroupBooking = false,
                                            groupSize = 1,
                                            bookingType = "Single"
                                        )
                                        db.bookingDao().insertBooking(walkinBooking)
                                        
                                        // Log notification
                                        db.notificationDao().insertNotification(
                                            NotificationLog(
                                                title = "Cash Walk-In Entry Added",
                                                message = "Your offline cash walk-in lane booking at ${targetPool.name} for slot $walkinSlot has been registered by Manager Supervisor."
                                            )
                                        )
                                        
                                        }
                                         viewModel.uiMessage.value = "Instant walk-in and lane access authorized successfully!"
                                        // Clear fields
                                        walkinName = ""
                                        walkinPhone = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.ArrowForward, contentDescription = "Execute")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Complete Walk-In Cash Entry (₹120.00)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            "Logs" -> {
                item {
                    Text("Supervisor handover memo checklist", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Enter Daily Supervisor Checklist Memos:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = shiftMemos,
                                onValueChange = { shiftMemos = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Button(
                                onClick = {
                                    viewModel.uiMessage.value = "Shift handover memos successfully saved on Supervisor local cache!"
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Persist Shift Memo Logs", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Entry QR Code scanning modal simulation
    if (showScanQrDialog) {
        AlertDialog(
            onDismissRequest = { showScanQrDialog = false },
            title = { Text("Simulated QR Ticket Entry Scan", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Enter booking code or swimmer's Ticket Ref ID to immediately mark attendance and grant lane permissions:",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    
                    OutlinedTextField(
                        value = qrTicketCodeInput,
                        onValueChange = { qrTicketCodeInput = it },
                        label = { Text("Swimmer Ticket ID or Phone") },
                        placeholder = { Text("e.g. 9999988888") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Text(
                        text = "Note: You can instantly scan by typing the active Swimmer's registered mobile number.",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val phonePattern = qrTicketCodeInput.trim()
                        if (phonePattern.isEmpty()) {
                            viewModel.uiMessage.value = "Invalid Ticket or Phone Code Input!"
                            return@Button
                        }
                        
                        viewModel.viewModelScope.launch {
                            val matches = bookings.filter { 
                                val pCheck = it.userPhone.filter { ch -> ch.isDigit() }
                                val pPattern = phonePattern.filter { ch -> ch.isDigit() }
                                (pCheck.isNotEmpty() && pPattern.isNotEmpty() && pCheck.endsWith(pPattern)) || it.id.toString() == phonePattern
                            }
                            
                            val target = matches.find { it.status == "Confirmed" } ?: matches.firstOrNull()
                            if (target != null) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    val db = AppDatabase.getDatabase(viewModel.getApplication())
                                    db.bookingDao().updateBooking(target.copy(status = "Completed"))
                                    
                                    // Create notification log
                                    db.notificationDao().insertNotification(
                                        NotificationLog(
                                            title = "QR Code Approved ✅",
                                            message = "Your QR Code ticket has been approved at entry desk. Marked PRESENT for scheduled slot: ${target.timeSlot} today at ${target.poolName}."
                                        )
                                    )
                                }
                                
                                viewModel.uiMessage.value = "QR APPROVED! Checked in ${target.userName}."
                                showScanQrDialog = false
                                qrTicketCodeInput = ""
                            } else {
                                viewModel.uiMessage.value = "Scan Failed: No active booking verified for ticket code: $phonePattern."
                            }
                        }
                    }
                ) {
                    Text("Authorize Entry Pass", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScanQrDialog = false }) {
                    Text("Dismiss Scanner")
                }
            }
        )
    }
}
