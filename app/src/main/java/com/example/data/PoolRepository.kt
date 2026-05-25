package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class PoolRepository(private val db: AppDatabase) {
    private val poolDao = db.poolDao()
    private val bookingDao = db.bookingDao()
    private val reviewDao = db.reviewDao()
    private val userProfileDao = db.userProfileDao()
    private val notificationDao = db.notificationDao()

    // Flow getters for UI
    val allPools: Flow<List<Pool>> = poolDao.getAllPools()
    val allBookings: Flow<List<Booking>> = bookingDao.getAllBookings()
    val allNotifications: Flow<List<NotificationLog>> = notificationDao.getAllNotifications()

    fun getPoolById(id: Int): Flow<Pool?> = poolDao.getPoolById(id)
    fun getBookingsByEmail(email: String): Flow<List<Booking>> = bookingDao.getBookingsByEmail(email)
    fun getReviewsForPool(poolId: Int): Flow<List<Review>> = reviewDao.getReviewsForPool(poolId)
    fun getUserProfile(email: String): Flow<UserProfile?> = userProfileDao.getUserProfile(email)
    fun getAllUserProfiles(): Flow<List<UserProfile>> = userProfileDao.getAllUserProfiles()

    // Seeding mock data on start if database is empty
    suspend fun seedMockDataIfEmpty(currentUserEmail: String = "user@example.com") = withContext(Dispatchers.IO) {
        // Clean up old default pools if they exist, without disturbing user-added pools
        val oldPoolNames = listOf("Olympic Splash Arena", "Palm Paradise Resort Pool", "Sunset Rooftop Infinity Oasis", "Family Wave Aqua Splash")
        poolDao.deletePoolsByNames(oldPoolNames)

        if (poolDao.getPoolCount() == 0) {
            // Seed Pools
            val mockPools = listOf(
                Pool(
                    id = 1,
                    name = "BAU Swimming Pool",
                    location = "BAU Campus Grounds, Sector 4",
                    description = "Premium university-tier swimming facility featuring pristine regulated temperature lanes, specialized children's wading segments, advanced diving board systems, and fully certified lifeguard safety units. Best experienced with monthly premium membership.",
                    pricePerHour = 200.0,
                    rating = 4.9f,
                    features = "Olympic Length, Lockers, Certified Lifeguards, Cafe, Kids Play Shallow Area",
                    availableSlots = "08:00 AM, 11:00 AM, 02:00 PM, 05:00 PM, 08:00 PM",
                    imageUrl = "https://images.unsplash.com/photo-1576013551627-0cc20b96c2a7?w=500&auto=format&fit=crop"
                )
            )
            poolDao.insertPools(mockPools)

            // Seed User Profiles with distinct roles (Owner, Admin, Manager, Swimmer)
            val seedProfiles = listOf(
                UserProfile(
                    email = "owner@poolbooker.com",
                    name = "Pool Owner Supreme",
                    phone = "9999911111",
                    membershipTier = "Elite Owner",
                    walletBalance = 10000.0,
                    role = "owner",
                    permissions = "all_powers,manage_system,revenue_reports",
                    assigned_pool = "All Pools"
                ),
                UserProfile(
                    email = "admin@poolbooker.com",
                    name = "Admin Operator",
                    phone = "9999922222",
                    membershipTier = "Admin Staff",
                    walletBalance = 500.0,
                    role = "admin",
                    permissions = "booking_management,user_support,slot_handling,attendance_monitoring",
                    assigned_pool = "All Pools"
                ),
                UserProfile(
                    email = "manager@poolbooker.com",
                    name = "Supervisor Manager",
                    phone = "9999933333",
                    membershipTier = "Pool Manager",
                    walletBalance = 250.0,
                    role = "manager",
                    permissions = "view_schedule,mark_attendance,approve_entry,walkin_entries",
                    assigned_pool = "BAU Swimming Pool"
                ),
                UserProfile(
                    email = "rahulraj.kumar65@gmail.com",
                    name = "Rahul Raj",
                    phone = "9999988888",
                    membershipTier = "Standard Monthly",
                    membershipExpiryDays = 30,
                    walletBalance = 350.0,
                    membershipSlot = "08:00 AM",
                    role = "swimmer",
                    permissions = "view_pools,book_pool,view_history"
                ),
                UserProfile(
                    email = "user@example.com",
                    name = "Active Swimmer",
                    phone = "+1 (555) 349-2041",
                    membershipTier = "Standard Monthly",
                    membershipExpiryDays = 30,
                    walletBalance = 350.0,
                    membershipSlot = "08:00 AM",
                    role = "swimmer",
                    permissions = "view_pools,book_pool,view_history"
                )
            )

            seedProfiles.forEach { profile ->
                userProfileDao.insertUserProfile(profile)
            }

            if (currentUserEmail.isNotEmpty() && currentUserEmail != "user@example.com" && currentUserEmail != "rahulraj.kumar65@gmail.com" && currentUserEmail != "owner@poolbooker.com" && currentUserEmail != "admin@poolbooker.com" && currentUserEmail != "manager@poolbooker.com") {
                userProfileDao.insertUserProfile(
                    UserProfile(
                        email = currentUserEmail,
                        name = "Active Swimmer",
                        phone = "+1 (555) 349-2041",
                        membershipTier = "Standard Monthly",
                        membershipExpiryDays = 30,
                        walletBalance = 350.0,
                        membershipSlot = "08:00 AM",
                        role = "swimmer",
                        permissions = "view_pools,book_pool,view_history"
                    )
                )
            }

            // Seed some Reviews
            val mockReviews = listOf(
                Review(poolId = 1, userName = "Sarah Jenkins", rating = 5.0f, comment = "Incredibly clean lanes! The temperature is absolutely perfect. Highly recommended for daily practice.", dateString = "2026-05-18"),
                Review(poolId = 1, userName = "Michael Chang", rating = 4.8f, comment = "Great locker rooms, and extremely safe for both kids and adults.", dateString = "2026-05-19")
            )
            for (rev in mockReviews) {
                reviewDao.insertReview(rev)
            }

            // Seed some completed bookings to represent a realistic booking history
            val mockBookings = listOf(
                Booking(
                    poolId = 1,
                    poolName = "BAU Swimming Pool",
                    bookingDate = "2026-05-20",
                    timeSlot = "08:00 AM",
                    userEmail = currentUserEmail,
                    userName = "Active Swimmer",
                    userPhone = "+1 (555) 349-2041",
                    isGroupBooking = false,
                    groupSize = 1,
                    totalPrice = 0.0, // Free for standard monthly member
                    status = "Completed",
                    paymentStatus = "Paid",
                    paymentMethod = "Wallet",
                    bookingType = "Member Single"
                )
            )
            for (bk in mockBookings) {
                bookingDao.insertBooking(bk)
            }

            // Seed Notifications
            val welcomeNotification = NotificationLog(
                title = "Welcome to Pool Booking!",
                message = "Explore top rated swimming pools, manage your membership, enjoy instant group discounts, and experience secure simulated wallet checkout.",
                isRead = false
            )
            notificationDao.insertNotification(welcomeNotification)
        }
    }

    // Checking available slots dynamically
    suspend fun checkSlotAvailability(poolId: Int, dateString: String): List<String> = withContext(Dispatchers.IO) {
        // Retrieve pool slots
        val pool = db.poolDao().getAllPools().first().find { it.id == poolId } ?: return@withContext emptyList()
        val allSlots = pool.availableSlots.split(",").map { it.trim() }

        // Retrieve booked slots for date
        val bookedBookings = bookingDao.getBookingsForPoolAndDate(poolId, dateString)
        val bookedSlots = bookedBookings.map { it.timeSlot.trim() }.toSet()

        // Available are total minus booked slots
        allSlots.filter { it !in bookedSlots }
    }

    // Book pool transaction with safety checks
    suspend fun executeBooking(
        pool: Pool,
        date: String,
        slot: String,
        email: String,
        name: String,
        phone: String,
        isGroup: Boolean,
        groupSize: Int,
        totalPrice: Double,
        payMethod: String,
        membershipType: String
    ): BookingResult = withContext(Dispatchers.IO) {
        // Re-verify availability
        val available = checkSlotAvailability(pool.id, date)
        if (slot !in available) {
            return@withContext BookingResult.Failure("Sorry, the selected timeslot ($slot) is no longer available on $date.")
        }

        // Deduct from wallet if Selected Payment Method is Wallet
        if (payMethod == "Wallet") {
            val profile = userProfileDao.getUserProfile(email).first() ?: return@withContext BookingResult.Failure("User profile not found. Please log in first.")
            if (profile.walletBalance < totalPrice) {
                return@withContext BookingResult.Failure("Insufficient wallet balance. You need ₹${String.format("%.2f", totalPrice)}, but only have ₹${String.format("%.2f", profile.walletBalance)}. Please recharge your wallet or choose external card payment.")
            }
            // Deduct from wallet
            userProfileDao.updateUserProfile(profile.copy(walletBalance = profile.walletBalance - totalPrice))
        }

        // Save Booking
        val booking = Booking(
            poolId = pool.id,
            poolName = pool.name,
            bookingDate = date,
            timeSlot = slot,
            userEmail = email,
            userName = name,
            userPhone = phone,
            isGroupBooking = isGroup,
            groupSize = groupSize,
            totalPrice = totalPrice,
            status = "Confirmed",
            paymentStatus = "Paid",
            paymentMethod = payMethod,
            bookingType = if (membershipType != "Guest") {
                if (isGroup) "Member Group" else "Member Single"
            } else {
                if (isGroup) "Guest Group" else "Guest Single"
            }
        )
        val bookingId = bookingDao.insertBooking(booking)

        // Trigger Log Notification
        val confirmationNotif = NotificationLog(
            title = "Booking Confirmed: ${pool.name}",
            message = "Your booking for $date at $slot (${if (isGroup) "Group of $groupSize" else "Single Person"}) was confirmed. Amount ₹${String.format("%.2f", totalPrice)} paid via $payMethod.",
            isRead = false
        )
        notificationDao.insertNotification(confirmationNotif)

        BookingResult.Success(booking.copy(id = bookingId.toInt()))
    }

    // Cancel booking and refund
    suspend fun cancelBooking(booking: Booking): Boolean = withContext(Dispatchers.IO) {
        if (booking.status == "Cancelled") return@withContext false

        // Cancel
        val updatedBooking = booking.copy(status = "Cancelled")
        bookingDao.updateBooking(updatedBooking)

        // Refund wallet if payment method was wallet
        if (booking.paymentMethod == "Wallet" && booking.paymentStatus == "Paid") {
            val profile = userProfileDao.getUserProfile(booking.userEmail).first()
            if (profile != null) {
                userProfileDao.updateUserProfile(profile.copy(walletBalance = profile.walletBalance + booking.totalPrice))
            }
        }

        // Alert
        val cancellationNotif = NotificationLog(
            title = "Booking Cancelled: ${booking.poolName}",
            message = "We canceled your booking for ${booking.bookingDate} at ${booking.timeSlot}. A full refund of ₹${String.format("%.2f", booking.totalPrice)} was credited back to your payment method.",
            isRead = false
        )
        notificationDao.insertNotification(cancellationNotif)
        true
    }

    // Add pool (Admin capability)
    suspend fun addPool(pool: Pool) = withContext(Dispatchers.IO) {
        poolDao.insertPool(pool)
    }

    // Update pool
    suspend fun updatePool(pool: Pool) = withContext(Dispatchers.IO) {
        poolDao.updatePool(pool)
    }

    // Delete pool
    suspend fun deletePool(pool: Pool) = withContext(Dispatchers.IO) {
        poolDao.deletePool(pool)
    }

    // Add Review
    suspend fun addReview(review: Review) = withContext(Dispatchers.IO) {
        reviewDao.insertReview(review)

        // Update Pool Rating based on reviews average
        val reviews = reviewDao.getReviewsForPool(review.poolId).first()
        val avgRating = if (reviews.isEmpty()) review.rating else reviews.map { it.rating }.average().toFloat()

        val pools = poolDao.getAllPools().first()
        val targetPool = pools.find { it.id == review.poolId }
        if (targetPool != null) {
            poolDao.updatePool(targetPool.copy(rating = avgRating))
        }
    }

    // Update user membership or wallet balance
    suspend fun updateMembership(email: String, tier: String, expiryDays: Int, preferredSlot: String? = null) = withContext(Dispatchers.IO) {
        val profile = userProfileDao.getUserProfile(email).first()
        if (profile != null) {
            userProfileDao.updateUserProfile(profile.copy(
                membershipTier = tier, 
                membershipExpiryDays = expiryDays,
                membershipSlot = preferredSlot
            ))
            notificationDao.insertNotification(
                NotificationLog(
                    title = "Membership Subscribed: $tier",
                    message = "Congratulations! You are now a $tier member. Your daily preferred slot ($preferredSlot) is automatically pre-booked/reserved for you.",
                    isRead = false
                )
            )
        }
    }

    suspend fun rechargeWallet(email: String, amount: Double) = withContext(Dispatchers.IO) {
        val profile = userProfileDao.getUserProfile(email).first()
        if (profile != null) {
            userProfileDao.updateUserProfile(profile.copy(walletBalance = profile.walletBalance + amount))
            notificationDao.insertNotification(
                NotificationLog(
                    title = "Wallet Recharged",
                    message = "Successfully loaded ₹${String.format("%.2f", amount)}. Your new available wallet balance is ₹${String.format("%.2f", profile.walletBalance + amount)}.",
                    isRead = false
                )
            )
        }
    }

    // Mark as read
    suspend fun markAllAsRead() = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead()
    }

    // Clear notifications
    suspend fun clearNotifications() = withContext(Dispatchers.IO) {
        notificationDao.clearAllNotifications()
    }

    // Trigger standard booking reminder (simulation)
    suspend fun triggerReminderSimulation(booking: Booking) = withContext(Dispatchers.IO) {
        val reminder = NotificationLog(
            title = "Reminder: Booking Coming Up!",
            message = "Friendly nudge: Your reserved swim at ${booking.poolName} is scheduled for ${booking.bookingDate} at ${booking.timeSlot}. Enjoy your relaxing swim!",
            isRead = false
        )
        notificationDao.insertNotification(reminder)
    }
}

sealed class BookingResult {
    data class Success(val booking: Booking) : BookingResult()
    data class Failure(val error: String) : BookingResult()
}
