package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pools")
data class Pool(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val location: String,
    val description: String,
    val pricePerHour: Double,
    val rating: Float = 4.5f,
    val features: String, // Comma separated: e.g. "Heated, Kids Zone, Dining, Wi-Fi"
    val availableSlots: String, // Comma separated: "08:00 AM, 11:00 AM, 02:00 PM, 05:00 PM, 08:00 PM"
    val imageUrl: String = "" // In case we use dynamic styling
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val poolId: Int,
    val poolName: String,
    val bookingDate: String, // "YYYY-MM-DD"
    val timeSlot: String, // e.g. "11:00 AM"
    val userEmail: String,
    val userName: String,
    val userPhone: String,
    val isGroupBooking: Boolean,
    val groupSize: Int,
    val totalPrice: Double,
    val status: String, // "Confirmed", "Completed", "Cancelled"
    val paymentStatus: String, // "Paid", "Pending"
    val paymentMethod: String, // "Wallet", "Card"
    val bookingType: String, // "Single", "Group", "Member Single", "Member Group"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val poolId: Int,
    val userName: String,
    val rating: Float,
    val comment: String,
    val dateString: String // "2026-05-21"
)

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val email: String,
    val name: String,
    val phone: String,
    val membershipTier: String = "Guest", // "Guest", "Standard Monthly", "Children Monthly"
    val membershipExpiryDays: Int = 0, // days left, 0 if expired/none
    val walletBalance: Double = 100.0, // Default dynamic starter wallet balance
    val membershipSlot: String? = null, // Chosen preferred daily pre-booked slot for members
    
    // Extended fields for advanced role-based auth
    val role: String = "swimmer", // "owner", "admin", "manager", "swimmer"
    val permissions: String = "view_pools,book_pool,view_history", // comma-separated permissions
    val login_device: String = "Mobile Phone",
    val last_login: Long = System.currentTimeMillis(),
    val account_status: String = "Active", // "Active", "Suspended"
    val created_by: String = "System",
    val assigned_pool: String = "All Pools",
    val device_sessions: Int = 1
)

@Entity(tableName = "notifications")
data class NotificationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
