package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import android.content.Context
import com.example.ui.screens.*
import com.example.ui.theme.PoolBookingTheme
import com.example.ui.viewmodel.PoolBookingViewModel
import com.example.data.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sharedPrefs = getSharedPreferences("crash_reports", Context.MODE_PRIVATE)
        val lastCrash = sharedPrefs.getString("last_crash", null)

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val sw = java.io.StringWriter()
            throwable.printStackTrace(java.io.PrintWriter(sw))
            val stackTrace = sw.toString()
            sharedPrefs.edit().putString("last_crash", stackTrace).commit()

            // Pass to default handler
            val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
            defaultHandler?.uncaughtException(thread, throwable)
        }

        val viewModel = ViewModelProvider(this)[PoolBookingViewModel::class.java]

        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            val accentTheme by viewModel.accentTheme.collectAsState()

            PoolBookingTheme(
                accentName = accentTheme,
                isDarkTheme = isDarkMode
            ) {
                AppOrchestrator(
                    viewModel = viewModel,
                    initialCrashMessage = lastCrash,
                    onClearCrash = {
                        sharedPrefs.edit().remove("last_crash").apply()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppOrchestrator(
    viewModel: PoolBookingViewModel,
    initialCrashMessage: String? = null,
    onClearCrash: () -> Unit = {}
) {
    val context = LocalContext.current
    var crashMessage by remember { mutableStateOf(initialCrashMessage) }

    if (crashMessage != null) {
        AlertDialog(
            onDismissRequest = { /* Force action */ },
            title = { Text("App Crash Detected", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("The application encountered an unexpected crash during its previous run. See detail trace below:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        androidx.compose.foundation.lazy.LazyColumn {
                            item {
                                Text(
                                    text = crashMessage ?: "",
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        crashMessage = null
                        onClearCrash()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear & Dismiss")
                }
            }
        )
    }

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    // Gate the entire app layout with our separated LoginScreen if session is not authenticated
    if (!isLoggedIn) {
        LoginScreen(
            viewModel = viewModel,
            onLoginSuccess = {
                // Authentication will automatically trigger state flows
            }
        )
        return
    }

    val activeRole by viewModel.activeRole.collectAsState()
    val selectedPool by viewModel.selectedPool.collectAsState()
    val notificationLogs by viewModel.notifications.collectAsState()
    val unreadNotificationsCount = notificationLogs.filter { !it.isRead }.size

    // User Bottom Navigation Tab tracking
    var currentTab by remember { mutableStateOf("Pools") } // "Pools", "Bookings", "Membership", "Inbox"

    // Listen to ViewModel system status message popups
    val uiMessage by viewModel.uiMessage.collectAsState()
    LaunchedEffect(uiMessage) {
        uiMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            viewModel.uiMessage.value = null // clear message
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_scaffold"),
        topBar = {
            if (activeRole == "USER" && selectedPool == null) {
                Column {
                    // Notch layout spacer
                    Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

                    // Premium Header Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Logo and Title branding
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.tertiary
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Pool,
                                    contentDescription = "Splash App Icon",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = viewModel.translate("dashboard_title"),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Distinct Log out session interface (Switching panels requires manual log out)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Current session role visualization label
                            AssistChip(
                                onClick = { /* Status Indicator only */ },
                                label = { 
                                    Text(
                                        text = if (activeRole == "USER") "Swimmer" else "Manager Mode",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (activeRole == "USER") Icons.Default.Person else Icons.Default.Security,
                                        contentDescription = "Session Icon",
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = if (activeRole == "USER") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    leadingIconContentColor = if (activeRole == "USER") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )

                            // Logout Control
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f))
                                    .testTag("logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "Log Out",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            }
        },
        bottomBar = {
            // Only render Bottom Tab Navigation for regular USER and when not inside an active details sub-screen.
            if (activeRole == "USER" && selectedPool == null) {
                NavigationBar(
                    modifier = Modifier.testTag("user_bottom_nav"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    val tabs = listOf(
                        TabItem("Pools", "Pools", Icons.Default.Pool, Icons.Default.Pool),
                        TabItem("Bookings", "Bookings", Icons.Default.History, Icons.Default.History),
                        TabItem("Membership", "Membership", Icons.Default.Badge, Icons.Default.CardMembership),
                        TabItem("Inbox", "Inbox", Icons.Default.Notifications, Icons.Default.NotificationsNone)
                    )

                    tabs.forEach { tab ->
                        val isSelected = currentTab == tab.id
                        val titleLabel = viewModel.translate(
                            when (tab.id) {
                                "Pools" -> "dashboard_title"
                                "Bookings" -> "booking_history"
                                "Membership" -> "membership_status"
                                else -> "notifications"
                            }
                        ).split(" ").first()

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab.id },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (tab.id == "Inbox" && unreadNotificationsCount > 0) {
                                            Badge { Text(unreadNotificationsCount.toString()) }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                                        contentDescription = tab.label
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = titleLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        // Animated transition flow to keep screens incredibly fluid
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = CombinedState(activeRole, selectedPool, currentTab),
                transitionSpec = {
                    fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                },
                label = "ScreenTransitions"
            ) { state ->
                when {
                    // 1. Detailed Subscreen (Takes priority)
                    state.role == "USER" && state.pool != null -> {
                        PoolDetailScreen(
                            viewModel = viewModel,
                            onBookingSuccess = {
                                viewModel.selectedPool.value = null // reset selection
                                currentTab = "Bookings" // redirect user to bookings timeline
                            },
                            onBackClick = { viewModel.selectedPool.value = null }
                        )
                    }

                    // 2. Admin Operations Screen
                    state.role == "ADMIN" -> {
                        AdminPanelScreen(viewModel = viewModel)
                    }

                    // 3. Pool Owner Dashboard Screen
                    state.role == "OWNER" -> {
                        OwnerDashboardScreen(viewModel = viewModel)
                    }

                    // 4. Pool Manager Dashboard Screen
                    state.role == "MANAGER" -> {
                        ManagerDashboardScreen(viewModel = viewModel)
                    }

                    // 5. User Dashboard & Subtabs
                    else -> {
                        when (state.tab) {
                            "Pools" -> DashboardScreen(
                                viewModel = viewModel,
                                onPoolClick = { pool -> viewModel.selectPool(pool) },
                                onNavigateToMembership = { currentTab = "Membership" }
                            )
                            "Bookings" -> UserBookingsScreen(
                                viewModel = viewModel,
                                onNavigateToDashboard = { currentTab = "Pools" }
                            )
                            "Membership" -> MembershipScreen(viewModel = viewModel)
                            "Inbox" -> NotificationsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

data class TabItem(
    val id: String,
    val label: String,
    val activeIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val inactiveIcon: androidx.compose.ui.graphics.vector.ImageVector
)

data class CombinedState(
    val role: String,
    val pool: Pool?,
    val tab: String
)
