package com.example.todoapp.data.repository

import com. example.todoapp.data.local.UserDao
import com.example.todoapp.data.model. User

class UserRepository(private val userDao: UserDao) {

    suspend fun registerUser(user: User): Result<Long> {
        return try {
            val existingUser = userDao.getUserByUsername(user.username)
            if (existingUser != null) {
                Result.failure(Exception("Username already exists"))
            } else {
                val userId = userDao.insertUser(user)
                if (userId > 0) {
                    Result.success(userId)
                } else {
                    Result.failure(Exception("Failed to register user"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(username: String, password: String): Result<User> {
        return try {
            val user = userDao.login(username, password)
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid username or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserById(userId: Int): User? {
        return userDao. getUserById(userId)
    }
}