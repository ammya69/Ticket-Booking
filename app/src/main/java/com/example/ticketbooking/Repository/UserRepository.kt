package com.example.ticketbooking.Repository

import com.example.ticketbooking.Data.Database.UserDao
import com.example.ticketbooking.Domain.Models.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao
) {
    
    // Get all users
    fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers()
    }
    
    // Get user by ID
    suspend fun getUserById(userId: String): User? {
        return userDao.getUserById(userId)
    }
    
    // Get user by email
    suspend fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }
    
    // Get user by phone
    suspend fun getUserByPhone(phone: String): User? {
        return userDao.getUserByPhone(phone)
    }
    
    // Insert user
    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }
    
    // Update user
    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }
    
    // Delete user
    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }
    
    // Get active users
    fun getActiveUsers(): Flow<List<User>> {
        return userDao.getActiveUsers()
    }
    
    // Update last login
    suspend fun updateLastLogin(userId: String, timestamp: Long) {
        userDao.updateLastLogin(userId, timestamp)
    }
    
    // Create sample user for testing
    suspend fun createSampleUser() {
        val sampleUser = User(
            id = "user_${System.currentTimeMillis()}",
            name = "John Doe",
            email = "john.doe@example.com",
            phone = "+1234567890",
            profileImage = null,
            dateOfBirth = "1990-01-01",
            gender = "Male",
            address = null,
            preferences = null,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            isActive = true,
            lastLoginAt = System.currentTimeMillis()
        )
        insertUser(sampleUser)
    }
} 