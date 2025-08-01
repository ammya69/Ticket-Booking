package com.example.ticketbooking.Utils

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*

data class TicketData(
    val ticketId: String = "",
    val userId: String = "",
    val flightDetails: Map<String, Any> = mapOf(),
    val bookingDate: Date = Date(),
    val downloadDate: Any? = null, // Accept Any? to handle both Long and Timestamp from Firestore
    val status: String = "booked", // booked, downloaded, cancelled
    val price: Double = 0.0,
    val seatNumber: String = "",
    val passengerCount: Int = 1
)

class FirebaseHelper {
    
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = "users"
    private val ticketsCollection = "tickets"
    
    companion object {
        private const val TAG = "FirebaseHelper"
    }
    
    // Save user registration data
    suspend fun saveUserRegistration(userData: UserData): Result<String> {
        return try {
            val userId = userData.userId.ifEmpty { generateUserId() }
            val userWithId = userData.copy(userId = userId)
            
            db.collection(usersCollection)
                .document(userId)
                .set(userWithId)
                .await()
            
            Log.d(TAG, "User registration saved successfully: $userId")
            Result.success(userId)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving user registration: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Update user data
    suspend fun updateUserData(userId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            db.collection(usersCollection)
                .document(userId)
                .update(updates)
                .await()
            
            Log.d(TAG, "User data updated successfully: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating user data: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Get user data by ID
    suspend fun getUserData(userId: String): Result<UserData?> {
        return try {
            val document = db.collection(usersCollection)
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                val userData = document.toObject(UserData::class.java)
                Log.d(TAG, "User data retrieved successfully: $userId")
                Result.success(userData)
            } else {
                Log.d(TAG, "User not found: $userId")
                Result.success(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user data: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Get user data by email
    suspend fun getUserDataByEmail(email: String): Result<UserData?> {
        return try {
            val query = db.collection(usersCollection)
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .await()
            
            if (!query.isEmpty) {
                val userData = query.documents[0].toObject(UserData::class.java)
                Log.d(TAG, "User data retrieved by email successfully: $email")
                Result.success(userData)
            } else {
                Log.d(TAG, "User not found by email: $email")
                Result.success(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user data by email: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Save ticket data
    suspend fun saveTicketData(ticketData: TicketData): Result<String> {
        return try {
            val ticketId = ticketData.ticketId.ifEmpty { generateTicketId() }
            val ticketWithId = ticketData.copy(ticketId = ticketId)
            
            db.collection(ticketsCollection)
                .document(ticketId)
                .set(ticketWithId)
                .await()
            
            Log.d(TAG, "Ticket data saved successfully: $ticketId")
            Result.success(ticketId)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving ticket data: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Update ticket status
    suspend fun updateTicketStatus(ticketId: String, status: String): Result<Unit> {
        return try {
            val updates = mapOf(
                "status" to status,
                "downloadDate" to (if (status == "downloaded") System.currentTimeMillis() else null) // Use Long
            )
            db.collection(ticketsCollection)
                .document(ticketId)
                .update(updates)
                .await()
            Log.d(TAG, "Ticket status updated successfully: $ticketId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating ticket status: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Get user tickets
    suspend fun getUserTickets(userId: String): Result<List<TicketData>> {
        return try {
            val query = db.collection(ticketsCollection)
                .whereEqualTo("userId", userId)
                .orderBy("bookingDate", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            
            val tickets = query.documents.mapNotNull { doc ->
                doc.toObject(TicketData::class.java)
            }
            
            Log.d(TAG, "User tickets retrieved successfully: ${tickets.size} tickets")
            Result.success(tickets)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting user tickets: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Check if user exists
    suspend fun userExists(email: String): Boolean {
        return try {
            val query = db.collection(usersCollection)
                .whereEqualTo("email", email)
                .limit(1)
                .get()
                .await()
            
            !query.isEmpty
        } catch (e: Exception) {
            Log.e(TAG, "Error checking if user exists: ${e.message}")
            false
        }
    }
    
    // Update last login date
    suspend fun updateLastLogin(userId: String): Result<Unit> {
        return try {
            val updates = mapOf(
                "lastLoginDate" to Date(),
                "isActive" to true
            )
            
            db.collection(usersCollection)
                .document(userId)
                .update(updates)
                .await()
            
            Log.d(TAG, "Last login updated successfully: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating last login: ${e.message}")
            Result.failure(e)
        }
    }
    
    // Generate unique user ID
    private fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}_${UUID.randomUUID().toString().substring(0, 8)}"
    }
    
    // Generate unique ticket ID
    private fun generateTicketId(): String {
        return "ticket_${System.currentTimeMillis()}_${UUID.randomUUID().toString().substring(0, 8)}"
    }
    
    // Delete user account (for GDPR compliance)
    suspend fun deleteUserAccount(userId: String): Result<Unit> {
        return try {
            // Delete user data
            db.collection(usersCollection)
                .document(userId)
                .delete()
                .await()
            
            // Delete user tickets
            val userTickets = getUserTickets(userId)
            userTickets.getOrNull()?.forEach { ticket ->
                db.collection(ticketsCollection)
                    .document(ticket.ticketId)
                    .delete()
                    .await()
            }
            
            Log.d(TAG, "User account deleted successfully: $userId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting user account: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getUserDataByPhone(phone: String): Result<UserData?> {
        return try {
            val query = db.collection("users")
                .whereEqualTo("phoneNumber", phone)
                .limit(1)
                .get()
                .await()

            if (!query.isEmpty) {
                val userData = query.documents[0].toObject(UserData::class.java)
                Result.success(userData)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}