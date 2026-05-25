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
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentRed
import com.example.ui.viewmodel.PoolBookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: PoolBookingViewModel
) {
    val bookings by viewModel.allBookings.collectAsState()
    val pools by viewModel.pools.collectAsState()
    val users by viewModel.allUserProfiles.collectAsState()

    var activeAdminTab by remember { mutableStateOf("Bookings") } // "Bookings", "Pools", "Users"
    var showAddPoolDialog by remember { mutableStateOf(false) }

    // Computations
    val totalEarnings = bookings.filter { it.status == "Confirmed" || it.status == "Completed" }.sumOf { it.totalPrice }
    val activeBookingsCount = bookings.filter { it.status == "Confirmed" }.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_panel_root"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Simple Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "⚙️ " + viewModel.translate("admin_dashboard"),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "System monitoring, pool provisioning, and user database control",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Clear Logout Button for Admin
                Button(
                    onClick = { viewModel.logout() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("admin_panel_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Admin Logout",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exit Desk", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Summary Insights Grid Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Gross Revenue", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("₹${String.format("%.2f", totalEarnings)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)).align(Alignment.CenterVertically))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Confirmed slots", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("$activeBookingsCount Booked", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(modifier = Modifier.width(1.dp).height(40.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)).align(Alignment.CenterVertically))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Pools / Users", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("${pools.size} / ${users.size}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Menu sub-navigation buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Bookings" to "🎟️ Bookings", "Pools" to "🏖️ Pools", "Users" to "👥 Users").forEach { (tab, label) ->
                    val selected = activeAdminTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .clickable { activeAdminTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Display respective tabs contents
        when (activeAdminTab) {
            "Bookings" -> {
                if (bookings.isEmpty()) {
                    item {
                        EmptyAdminState("No reservations have been placed in the database yet.")
                    }
                } else {
                    items(bookings) { booking ->
                        AdminBookingItemRow(booking = booking, viewModel = viewModel)
                    }
                }
            }
            "Pools" -> {
                item {
                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_add_pool_button"),
                        shape = RoundedCornerShape(12.dp),
                        onClick = { showAddPoolDialog = true }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = "Add Icon")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Provision New Swimming Pool")
                        }
                    }
                }

                if (pools.isEmpty()) {
                    item {
                        EmptyAdminState("No pools exist in database.")
                    }
                } else {
                    items(pools) { pool ->
                        AdminPoolItemRow(pool = pool, viewModel = viewModel)
                    }
                }
            }
            "Users" -> {
                if (users.isEmpty()) {
                    item {
                        EmptyAdminState("No registered users detected.")
                    }
                } else {
                    items(users) { usr ->
                        AdminUserItemRow(profile = usr, viewModel = viewModel)
                    }
                }
            }
        }
    }

    // Add Pool Modal dialog
    if (showAddPoolDialog) {
        var pName by remember { mutableStateOf("") }
        var pLocation by remember { mutableStateOf("") }
        var pDescription by remember { mutableStateOf("") }
        var pPrice by remember { mutableStateOf("") }
        var pFeatures by remember { mutableStateOf("Heated, Lockers, Drinks") }
        var pSlots by remember { mutableStateOf("08:00 AM, 11:00 AM, 02:00 PM, 05:00 PM, 08:00 PM") }

        AlertDialog(
            onDismissRequest = { showAddPoolDialog = false },
            title = { Text("Provision New Swimming Pool", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        OutlinedTextField(
                            value = pName,
                            onValueChange = { pName = it },
                            label = { Text("Pool Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = pLocation,
                            onValueChange = { pLocation = it },
                            label = { Text("Location Address") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = pDescription,
                            onValueChange = { pDescription = it },
                            label = { Text("Short Description") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = pPrice,
                            onValueChange = { pPrice = it },
                            label = { Text("Hourly Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = pFeatures,
                            onValueChange = { pFeatures = it },
                            label = { Text("Amenities List (comma separated)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = pSlots,
                            onValueChange = { pSlots = it },
                            label = { Text("Allowed Timeslots (comma separated)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val priceVal = pPrice.toDoubleOrNull() ?: 20.0
                        if (pName.isNotEmpty() && pLocation.isNotEmpty()) {
                            viewModel.adminAddNewPool(pName, pLocation, pDescription, priceVal, pFeatures, pSlots)
                            showAddPoolDialog = false
                        }
                    }
                ) {
                    Text("Insert Pool")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPoolDialog = false }) {
                    Text("Dismiss")
                }
            }
        )
    }
}

@Composable
fun AdminBookingItemRow(booking: Booking, viewModel: PoolBookingViewModel) {
    val statusColor = when (booking.status) {
        "Confirmed" -> AccentGreen
        "Completed" -> MaterialTheme.colorScheme.primary
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.poolName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.1f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = booking.status, fontSize = 8.sp, color = statusColor, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "User: ${booking.userName} (${booking.userEmail})", fontSize = 11.sp, color = Color.Gray)
            Text(text = "Schedule: ${booking.bookingDate} at ${booking.timeSlot} | Qty: ${booking.groupSize}", fontSize = 11.sp, color = Color.Gray)
            Text(text = "Revenue captured: ₹${String.format("%.2f", booking.totalPrice)} via ${booking.paymentMethod}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)

            // Cancel action
            if (booking.status == "Confirmed") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.cancelBooking(booking) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed.copy(alpha = 0.1f), contentColor = AccentRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("Cancel Booking & Issue Automatic Refund", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AdminPoolItemRow(pool: Pool, viewModel: PoolBookingViewModel) {
    var isEditingPrice by remember { mutableStateOf(false) }
    var editPriceStr by remember { mutableStateOf(pool.pricePerHour.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = pool.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = "📍 ${pool.location}", fontSize = 11.sp, color = Color.Gray)
                }

                IconButton(onClick = { viewModel.adminDeletePool(pool) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove pool", tint = AccentRed, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditingPrice) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = editPriceStr,
                            onValueChange = { editPriceStr = it },
                            modifier = Modifier.width(80.dp).height(48.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = {
                            val doubleP = editPriceStr.toDoubleOrNull()
                            if (doubleP != null) {
                                viewModel.adminUpdatePool(pool.copy(pricePerHour = doubleP))
                            }
                            isEditingPrice = false
                        }) {
                            Icon(Icons.Default.Check, contentDescription = "Apply check", tint = AccentGreen)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Rate per hour: ₹${String.format("%.2f", pool.pricePerHour)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit cost",
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { isEditingPrice = true }
                        )
                    }
                }

                Text(text = "${pool.availableSlots.split(",").size} Slots Permitted", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AdminUserItemRow(profile: UserProfile, viewModel: PoolBookingViewModel) {
    var showUpgradeDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = profile.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(text = profile.email, fontSize = 11.sp, color = Color.Gray)
                }

                // Member Tier badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .clickable { showUpgradeDialog = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "⭐ ${profile.membershipTier}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Wallet Balance: ₹${String.format("%.2f", profile.walletBalance)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                
                // Add Quick Credit
                Text(
                    text = "💵 Add ₹50 Credit",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentGreen,
                    modifier = Modifier
                        .clickable {
                            // Quick adjust using dynamic viewModel code
                            viewModel.adminCreditUserWallet(profile.email, profile.name, 50.0)
                        }
                )
            }
        }
    }

    // Role Upgrade Popup Modifier
    if (showUpgradeDialog) {
        AlertDialog(
            onDismissRequest = { showUpgradeDialog = false },
            title = { Text("Update Membership status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select a membership plan for ${profile.name}:", fontSize = 12.sp)
                    listOf("Guest", "Standard Monthly", "Children Monthly").forEach { tier ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (profile.membershipTier == tier) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                                .clickable {
                                    viewModel.adminUpdateUserMembership(profile.email, tier)
                                    showUpgradeDialog = false
                                }
                                .padding(12.dp)
                        ) {
                            Text(text = tier, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
fun EmptyAdminState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = message, fontSize = 11.sp, color = Color.Gray)
        }
    }
}
