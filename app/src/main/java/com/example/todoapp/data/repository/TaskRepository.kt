package com.example.todoapp. data.repository

import com.example.todoapp.data.local. TaskDao
import com.example. todoapp.data.model.Task
import kotlinx.coroutines.flow. Flow

class TaskRepository(private val taskDao: TaskDao) {

    fun getTasksByUser(userId: Int): Flow<List<Task>> {
        return taskDao.getTasksByUser(userId)
    }

    suspend fun insertTask(task: Task): Result<Long> {
        return try {
            val taskId = taskDao.insertTask(task)
            Result.success(taskId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateTask(task: Task): Result<Unit> {
        return try {
            taskDao.updateTask(task)
            Result. success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteTask(task: Task): Result<Unit> {
        return try {
            taskDao. deleteTask(task)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTaskById(taskId: Int): Task? {
        return taskDao.getTaskById(taskId)
    }

    suspend fun deleteAllTasksByUser(userId: Int): Result<Unit> {
        return try {
            taskDao.deleteAllTasksByUser(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result. failure(e)
        }
    }
}