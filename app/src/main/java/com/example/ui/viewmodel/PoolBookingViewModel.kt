package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class PoolBookingViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = PoolRepository(db)

    // Current session email - parsed from user metadata if provided, otherwise standard placeholder
    val currentUserEmail = MutableStateFlow("rahulraj.kumar65@gmail.com")

    // Dynamic preferences
    val currentLanguage = MutableStateFlow("EN") // "EN", "ES", "FR", "HI"
    val accentTheme = MutableStateFlow("Natural Tones") // "Natural Tones", "Teal Splash", "Deep Ocean", "Coral Lagoon", "Emerald Wave"
    val isDarkMode = MutableStateFlow(true)
    val fontScale = MutableStateFlow(1.0f) // 0.8f, 1.0f, 1.2f

    // Selected administrative / user roles
    val activeRole = MutableStateFlow("USER") // "USER", "ADMIN"

    // Authentication states (Separates access between User and Admin dashboards)
    val isLoggedIn = MutableStateFlow(false)

    // UI streams
    val pools: StateFlow<List<Pool>> = repository.allPools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<Booking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationLog>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Profile of current user
    val userProfile: StateFlow<UserProfile?> = currentUserEmail
        .flatMapLatest { email -> repository.getUserProfile(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Profiles of all users (for admin panel)
    val allUserProfiles: StateFlow<List<UserProfile>> = repository.getAllUserProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selection helper for detail screens
    val selectedPool = MutableStateFlow<Pool?>(null)
    val selectedBookingDate = MutableStateFlow("") // "YYYY-MM-DD"
    val calendarSelectedDate = MutableStateFlow<Calendar>(Calendar.getInstance())

    // Availability state (reactively updated on pool or date change)
    private val _availableSlots = MutableStateFlow<List<String>>(emptyList())
    val availableSlots: StateFlow<List<String>> = _availableSlots.asStateFlow()

    // Status Message Toast simulation
    val uiMessage = MutableStateFlow<String?>(null)

    init {
        // Initialize booking date to today
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        selectedBookingDate.value = formatter.format(Date())

        viewModelScope.launch {
            // Seed database
            repository.seedMockDataIfEmpty(currentUserEmail.value)
            // Initial slots update
            updateSlotsForSelectedPool()
        }

        // Keep slot availability accurate when pool or date modifications happen
        viewModelScope.launch {
            combine(selectedPool, selectedBookingDate, pools, allBookings) { pool, date, _, _ ->
                Pair(pool, date)
            }.collect { (pool, date) ->
                if (pool != null && date.isNotEmpty()) {
                    val avail = repository.checkSlotAvailability(pool.id, date)
                    _availableSlots.value = avail
                } else {
                    _availableSlots.value = emptyList()
                }
            }
        }
    }

    // --- Authentication Actions (Separated Swimmer and Admin Logins) ---

    fun loginWithPhone(phone: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        val trimmedPhone = phone.trim().filter { it.isDigit() || it == '+' }
        if (trimmedPhone.isEmpty() || trimmedPhone.length < 10) {
            onFailure("कृपया एक सही 10-अंकों का मोबाइल नंबर दर्ज करें।")
            return
        }
        viewModelScope.launch {
            val profiles = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                repository.getAllUserProfiles().first()
            }
            val existing = profiles.find { profile ->
                val p1 = profile.phone.filter { it.isDigit() }
                val p2 = trimmedPhone.filter { it.isDigit() }
                p1.isNotEmpty() && p2.isNotEmpty() && (p1.endsWith(p2) || p2.endsWith(p1) || p1 == p2)
            }
            if (existing != null) {
                currentUserEmail.value = existing.email
                activeRole.value = when (existing.role.lowercase()) {
                    "owner" -> "OWNER"
                    "admin" -> "ADMIN"
                    "manager" -> "MANAGER"
                    else -> "USER"
                }
                isLoggedIn.value = true
                uiMessage.value = "Welcome back, ${existing.name}! (${existing.role.uppercase()} Account)"
                onSuccess()
            } else {
                onFailure("यह मोबाइल नंबर रजिस्टर्ड नहीं है। कृपया नया अकाउंट बनाएं (Sign Up करें)।")
            }
        }
    }

    fun registerWithPhone(
        phone: String,
        name: String,
        selectedRole: String, // "Swimmer/User", "Pool Manager", "Admin", "Pool Owner"
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val trimmedPhone = phone.trim().filter { it.isDigit() || it == '+' }
        if (trimmedPhone.isEmpty() || trimmedPhone.length < 10) {
            onFailure("कृपया एक सही 10-अंकों का मोबाइल नंबर दर्ज करें।")
            return
        }
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            onFailure("कृपया swimmer का नाम दर्ज करें।")
            return
        }
        viewModelScope.launch {
            val profiles = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                repository.getAllUserProfiles().first()
            }
            val existing = profiles.find { profile ->
                val p1 = profile.phone.filter { it.isDigit() }
                val p2 = trimmedPhone.filter { it.isDigit() }
                p1.isNotEmpty() && p2.isNotEmpty() && (p1.endsWith(p2) || p2.endsWith(p1) || p1 == p2)
            }
            if (existing != null) {
                onFailure("यह मोबाइल नंबर पहले से रजिस्टर्ड है। कृपया 'लॉगिन' करें।")
            } else {
                val digits = trimmedPhone.filter { it.isDigit() }
                val generatedEmail = "phone_${digits}@bau-swimming.com"
                
                val existingByEmail = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    repository.getUserProfile(generatedEmail).first()
                }
                val targetEmail = if (existingByEmail != null) {
                    existingByEmail.email
                } else {
                    val dbRole = when (selectedRole) {
                        "Pool Owner" -> "owner"
                        "Admin" -> "admin"
                        "Pool Manager" -> "manager"
                        else -> "swimmer"
                    }
                    val permissions = when (dbRole) {
                        "owner" -> "all_powers,manage_system,revenue_reports"
                        "admin" -> "booking_management,user_support,slot_handling,attendance_monitoring"
                        "manager" -> "view_schedule,mark_attendance,approve_entry"
                        else -> "view_pools,book_pool,view_history"
                    }
                    val newUser = UserProfile(
                        email = generatedEmail,
                        name = trimmedName,
                        phone = phone.trim(),
                        membershipTier = if (dbRole == "swimmer") "Guest" else selectedRole,
                        membershipExpiryDays = if (dbRole == "swimmer") 0 else 365,
                        walletBalance = if (dbRole == "owner") 10000.0 else 100.0,
                        role = dbRole,
                        permissions = permissions
                    )
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        db.userProfileDao().insertUserProfile(newUser)
                    }
                    generatedEmail
                }
                currentUserEmail.value = targetEmail
                activeRole.value = when (selectedRole) {
                    "Pool Owner" -> "OWNER"
                    "Admin" -> "ADMIN"
                    "Pool Manager" -> "MANAGER"
                    else -> "USER"
                }
                isLoggedIn.value = true
                uiMessage.value = "Hello! $selectedRole profile created successfully."
                onSuccess()
            }
        }
    }

    fun loginOrRegisterUser(phone: String, name: String, targetRole: String = "swimmer", onSuccess: () -> Unit) {
        val trimmedPhone = phone.trim().filter { it.isDigit() || it == '+' }
        if (trimmedPhone.isEmpty() || trimmedPhone.length < 10) {
            uiMessage.value = "Please enter a valid 10-digit mobile number."
            return
        }
        viewModelScope.launch {
            val profiles = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                repository.getAllUserProfiles().first()
            }
            val existing = profiles.find { profile ->
                val p1 = profile.phone.filter { it.isDigit() }
                val p2 = trimmedPhone.filter { it.isDigit() }
                p1.isNotEmpty() && p2.isNotEmpty() && (p1.endsWith(p2) || p2.endsWith(p1) || p1 == p2)
            }

            val targetEmail = if (existing != null) {
                uiMessage.value = "Welcome back, ${existing.name}!"
                existing.email
            } else {
                val digits = trimmedPhone.filter { it.isDigit() }
                val generatedEmail = "phone_${digits}@bau-swimming.com"
                
                val existingByEmail = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    repository.getUserProfile(generatedEmail).first()
                }
                if (existingByEmail != null) {
                    existingByEmail.email
                } else {
                    val permissions = when (targetRole) {
                        "owner" -> "all_powers,manage_system,revenue_reports"
                        "admin" -> "booking_management,user_support,slot_handling,attendance_monitoring"
                        "manager" -> "view_schedule,mark_attendance,approve_entry"
                        else -> "view_pools,book_pool,view_history"
                    }
                    val newUser = UserProfile(
                        email = generatedEmail,
                        name = if (name.trim().isNotEmpty()) name.trim() else "User $phone",
                        phone = phone.trim(),
                        membershipTier = if (targetRole == "swimmer") "Guest" else targetRole.uppercase(),
                        membershipExpiryDays = if (targetRole == "swimmer") 0 else 365,
                        walletBalance = if (targetRole == "owner") 10000.0 else 100.0,
                        role = targetRole,
                        permissions = permissions
                    )
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        db.userProfileDao().insertUserProfile(newUser)
                    }
                    uiMessage.value = "Profile registered successfully as ${targetRole.uppercase()}."
                    generatedEmail
                }
            }
            currentUserEmail.value = targetEmail
            activeRole.value = when (targetRole.lowercase()) {
                "owner" -> "OWNER"
                "admin" -> "ADMIN"
                "manager" -> "MANAGER"
                else -> "USER"
            }
            isLoggedIn.value = true
            onSuccess()
        }
    }

    fun adminLogin(email: String, passcode: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        val cleanEmail = email.trim().lowercase()
        // Admin credentials must match admin@poolbooker.com & admin123
        if (cleanEmail == "admin@poolbooker.com" && passcode == "admin123") {
            currentUserEmail.value = "admin@poolbooker.com"
            activeRole.value = "ADMIN"
            isLoggedIn.value = true
            uiMessage.value = "Management Session Unlocked."
            onSuccess()
        } else {
            onFailure("Invalid admin credentials! Admin ID: admin@poolbooker.com & Passcode: admin123")
        }
    }

    fun logout() {
        isLoggedIn.value = false
        activeRole.value = "USER" // Reset to USER default
        selectedPool.value = null // Close detail screen if open
        uiMessage.value = "Logged out successfully."
    }

    fun selectPool(pool: Pool) {
        selectedPool.value = pool
        updateSlotsForSelectedPool()
    }

    fun setBookingDate(dateString: String) {
        selectedBookingDate.value = dateString
        updateSlotsForSelectedPool()
    }

    private fun updateSlotsForSelectedPool() {
        val pool = selectedPool.value
        val date = selectedBookingDate.value
        if (pool != null && date.isNotEmpty()) {
            viewModelScope.launch {
                val avail = repository.checkSlotAvailability(pool.id, date)
                _availableSlots.value = avail
            }
        }
    }

    // Triggered bookings
    fun createBooking(
        pool: Pool,
        date: String,
        slot: String,
        name: String,
        phone: String,
        isGroup: Boolean,
        groupSize: Int,
        totalPrice: Double,
        payMethod: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val tier = userProfile.value?.membershipTier ?: "Guest"
            val result = repository.executeBooking(
                pool = pool,
                date = date,
                slot = slot,
                email = currentUserEmail.value,
                name = name,
                phone = phone,
                isGroup = isGroup,
                groupSize = groupSize,
                totalPrice = totalPrice,
                payMethod = payMethod,
                membershipType = tier
            )

            when (result) {
                is BookingResult.Success -> {
                    uiMessage.value = "Hooray! Booking confirmed for ${pool.name}."
                    updateSlotsForSelectedPool()
                    onSuccess()
                }
                is BookingResult.Failure -> {
                    uiMessage.value = result.error
                }
            }
        }
    }

    fun cancelBooking(booking: Booking) {
        viewModelScope.launch {
            val success = repository.cancelBooking(booking)
            if (success) {
                uiMessage.value = "Booking successfully cancelled and credentials updated."
                updateSlotsForSelectedPool()
            } else {
                uiMessage.value = "Unable to cancel booking."
            }
        }
    }

    fun rechargeWallet(amount: Double) {
        viewModelScope.launch {
            repository.rechargeWallet(currentUserEmail.value, amount)
            uiMessage.value = "Loaded ₹${String.format("%.2f", amount)} successfully!"
        }
    }

    fun purchaseMembership(tier: String, preferredSlot: String = "08:00 AM") {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val cost = when (tier) {
                "Standard Monthly" -> 1000.0
                "Children Monthly" -> 500.0
                else -> 0.0
            }

            if (profile.walletBalance < cost) {
                uiMessage.value = "Insufficient wallet balance. Please recharge your wallet with ₹${String.format("%.2f", cost - profile.walletBalance)} first."
                return@launch
            }

            // Deduct cost and upgrade
            repository.rechargeWallet(currentUserEmail.value, -cost)
            repository.updateMembership(currentUserEmail.value, tier, 30, preferredSlot) // 30 days validity monthly plan
            uiMessage.value = "Successfully upgraded to $tier with pre-booked slot $preferredSlot!"
        }
    }

    // Admin commands
    fun adminAddNewPool(name: String, location: String, description: String, price: Double, features: String, slots: String) {
        viewModelScope.launch {
            val newPool = Pool(
                name = name,
                location = location,
                description = description,
                pricePerHour = price,
                features = features,
                availableSlots = slots
            )
            repository.addPool(newPool)
            uiMessage.value = "New Pool created successfully on the database."
        }
    }

    fun adminDeletePool(pool: Pool) {
        viewModelScope.launch {
            repository.deletePool(pool)
            uiMessage.value = "Pool '${pool.name}' removed from active service."
        }
    }

    fun adminUpdatePool(pool: Pool) {
        viewModelScope.launch {
            repository.updatePool(pool)
            uiMessage.value = "Pool record synchronized correctly."
        }
    }

    fun getReviewsForPool(poolId: Int): kotlinx.coroutines.flow.Flow<List<Review>> = repository.getReviewsForPool(poolId)

    fun adminAddReview(poolId: Int, rating: Float, comment: String) {
        viewModelScope.launch {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val todayStr = formatter.format(Date())
            val rName = userProfile.value?.name ?: "Valued Swimmer"
            val newRev = Review(
                poolId = poolId,
                userName = rName,
                rating = rating,
                comment = comment,
                dateString = todayStr
            )
            repository.addReview(newRev)
            uiMessage.value = "Review submitted successfully!"
        }
    }

    fun triggerNotificationReminder(booking: Booking) {
        viewModelScope.launch {
            repository.triggerReminderSimulation(booking)
            uiMessage.value = "Simulated booking reminder push notification triggered!"
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
            uiMessage.value = "Notification Inbox cleared."
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markAllAsRead()
        }
    }

    fun adminCreditUserWallet(email: String, name: String, amount: Double) {
        viewModelScope.launch {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val profile = db.userProfileDao().getUserProfile(email).first()
                if (profile != null) {
                    db.userProfileDao().updateUserProfile(profile.copy(walletBalance = profile.walletBalance + amount))
                }
            }
            uiMessage.value = "Credited ₹${String.format("%.2f", amount)} to $name database wallet!"
        }
    }

    fun adminUpdateUserMembership(email: String, tier: String) {
        viewModelScope.launch {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val profile = db.userProfileDao().getUserProfile(email).first()
                if (profile != null) {
                    db.userProfileDao().updateUserProfile(profile.copy(membershipTier = tier))
                }
            }
            uiMessage.value = "User tier upgraded to $tier"
        }
    }

    fun updateLanguage(langCode: String) {
        currentLanguage.value = langCode
        uiMessage.value = "Language changed successfully to: ${getLanguageName(langCode)}"
    }

    private fun getLanguageName(code: String): String {
        return when (code) {
            "EN" -> "English"
            "ES" -> "Español"
            "FR" -> "Français"
            "HI" -> "हिन्दी"
            else -> "English"
        }
    }

    // Dynamic calculated discount lookup based on active profile tier
    fun getMembershipDiscountPercentage(tier: String): Int {
        return when (tier) {
            "Standard Monthly" -> 100
            "Children Monthly" -> 100
            else -> 0
        }
    }

    // Localization Lookup Matrix
    fun translate(key: String): String {
        val lang = currentLanguage.value
        val map = translationMatrix[key] ?: return key
        return map[lang] ?: map["EN"] ?: key
    }

    private val translationMatrix = mapOf(
        "dashboard_title" to mapOf("EN" to "BAU Swimming Pool Booking", "ES" to "Reserva de Piscina BAU", "FR" to "Réserve Piscine BAU", "HI" to "बीएयू पूल बुकिंग"),
        "role_user" to mapOf("EN" to "User Panel", "ES" to "Panel de Usuario", "FR" to "Panneau Client", "HI" to "यूज़र पैनेल"),
        "role_admin" to mapOf("EN" to "Admin Control", "ES" to "Control d'Admin", "FR" to "Contrôle Admin", "HI" to "एडमिन कंट्रोल"),
        "search_hint" to mapOf("EN" to "Search pools or locations...", "ES" to "Buscar piscinas o ubicaciones...", "FR" to "Rechercher des piscines...", "HI" to "पूल या स्थान खोजें..."),
        "features" to mapOf("EN" to "Features", "ES" to "Características", "FR" to "Équipements", "HI" to "विशेषताएं"),
        "book_now" to mapOf("EN" to "Book Now", "ES" to "Reservar Ahora", "FR" to "Réserver", "HI" to "अभी बुक करें"),
        "view_reviews" to mapOf("EN" to "Reviews", "ES" to "Reseñas", "FR" to "Commentaires", "HI" to "समीक्षाएं"),
        "select_timeslot" to mapOf("EN" to "Select Timeslot", "ES" to "Seleccionar Horario", "FR" to "Choisir un horaire", "HI" to "समय चुनें"),
        "no_slots_available" to mapOf("EN" to "No slots available for this date", "ES" to "No hay horarios para esta fecha", "FR" to "Aucun créneau disponible", "HI" to "इस तिथि पर कोई जगह खाली नहीं है"),
        "choose_date" to mapOf("EN" to "Choose Booking Date", "ES" to "Elegir Fecha de Reserva", "FR" to "Choisir la date", "HI" to "तारीख चुनें"),
        "membership_status" to mapOf("EN" to "Membership", "ES" to "Membresía", "FR" to "Abonnement", "HI" to "सदस्यता की स्थिति"),
        "wallet_balance" to mapOf("EN" to "Wallet Balance", "ES" to "Saldo del Monedero", "FR" to "Solde Portefeuille", "HI" to "वॉलेट बैलेंस"),
        "add_funds" to mapOf("EN" to "Quick Recharge", "ES" to "Recarga Rápida", "FR" to "Recharger", "HI" to "रिचार्ज करें"),
        "membership_benefits" to mapOf("EN" to "Exclusive Benefits", "ES" to "Beneficios Exclusivos", "FR" to "Avantages Exclusifs", "HI" to "विशेष लाभ"),
        "booking_history" to mapOf("EN" to "My Bookings", "ES" to "Mis Reservas", "FR" to "Mes Réservations", "HI" to "मेरी बुकिंग्स"),
        "admin_dashboard" to mapOf("EN" to "Admin Dashboard", "ES" to "Panel de Admin", "FR" to "Panneau d'Administration", "HI" to "एडमिन डैशबोर्ड"),
        "cancel_booking" to mapOf("EN" to "Cancel Event", "ES" to "Cancelar Evento", "FR" to "Annuler", "HI" to "बुकिंग रद्द करें"),
        "send_reminder" to mapOf("EN" to "Alert Me", "ES" to "Alertarme", "FR" to "Créer un rappel", "HI" to "रिमाइंडर भेजें"),
        "group_booking_checkbox" to mapOf("EN" to "This is a Group Booking", "ES" to "Esta es una reserva de grupo", "FR" to "Réservation de groupe", "HI" to "यह एक ग्रुप बुकिंग है"),
        "group_size" to mapOf("EN" to "Group Size", "ES" to "Tamaño del Grupo", "FR" to "Taille du groupe", "HI" to "ग्रुप का आकार"),
        "group_discount_applied" to mapOf("EN" to "Group discount applied!", "ES" to "¡Descuento de grupo aplicado!", "FR" to "Remise de groupe appliquée!", "HI" to "ग्रुप डिस्काउंट लागू!"),
        "secure_checkout" to mapOf("EN" to "Secure Checkout Details", "ES" to "Detalles de Pago Seguro", "FR" to "Paiement Sécurisé", "HI" to "सुरक्षित भुगतान विवरण"),
        "payment_payment_method" to mapOf("EN" to "Payment Method", "ES" to "Método de Pago", "FR" to "Mode de règlement", "HI" to "भुगतान का प्रकार"),
        "pay_and_confirm" to mapOf("EN" to "Authorize Payment", "ES" to "Autorizar Pago", "FR" to "Confirmer l'achat", "HI" to "भुगतान स्वीकारें"),
        "reviews_for" to mapOf("EN" to "Reviews for", "ES" to "Reseñas de", "FR" to "Commentaires pour", "HI" to "के लिए समीक्षाएं"),
        "add_review" to mapOf("EN" to "Add Review", "ES" to "Escribir Reseña", "FR" to "Écrire un avis", "HI" to "समीक्षा जोड़ें"),
        "customizer" to mapOf("EN" to "UI Controls", "ES" to "Controles UI", "FR" to "Réglages de l'interface", "HI" to "यूआई नियंत्रण"),
        "theme" to mapOf("EN" to "Visual Tone", "ES" to "Tono Visual", "FR" to "Thème Visuel", "HI" to "थीम का रंग"),
        "notifications" to mapOf("EN" to "Inbox", "ES" to "Mensajes", "FR" to "Notifications", "HI" to "इनबॉक्स")
    )
}
