package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PoolDao {
    @Query("SELECT * FROM pools")
    fun getAllPools(): Flow<List<Pool>>

    @Query("SELECT * FROM pools WHERE id = :id")
    fun getPoolById(id: Int): Flow<Pool?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPool(pool: Pool)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPools(pools: List<Pool>)

    @Update
    suspend fun updatePool(pool: Pool)

    @Delete
    suspend fun deletePool(pool: Pool)

    @Query("SELECT COUNT(*) FROM pools")
    suspend fun getPoolCount(): Int

    @Query("DELETE FROM pools WHERE name IN (:names)")
    suspend fun deletePoolsByNames(names: List<String>)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE userEmail = :email ORDER BY timestamp DESC")
    fun getBookingsByEmail(email: String): Flow<List<Booking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking): Long

    @Update
    suspend fun updateBooking(booking: Booking)

    @Query("SELECT * FROM bookings WHERE poolId = :poolId AND bookingDate = :date AND status != 'Cancelled'")
    suspend fun getBookingsForPoolAndDate(poolId: Int, date: String): List<Booking>
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE poolId = :poolId ORDER BY id DESC")
    fun getReviewsForPool(poolId: Int): Flow<List<Review>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE email = :email")
    fun getUserProfile(email: String): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles")
    fun getAllUserProfiles(): Flow<List<UserProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Update
    suspend fun updateUserProfile(profile: UserProfile)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationLog)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()

    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()
}
