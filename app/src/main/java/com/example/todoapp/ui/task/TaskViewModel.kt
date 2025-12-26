package com.example.todoapp.ui.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.repository.TaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class TaskViewModel(
    private val taskRepository: TaskRepository,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    private fun loadTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            taskRepository.getTasksByUser(userId)
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Failed to load tasks"
                    )
                }
                .collect { tasks ->
                    _uiState.value = _uiState.value.copy(
                        tasks = tasks,
                        isLoading = false
                    )
                }
        }
    }

    fun addTask(title: String, description: String, date: String) {
        if (title.trim().isEmpty()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Vui lòng nhập tiêu đề công việc"
            )
            return
        }

        viewModelScope.launch {
            val task = Task(
                userId = userId,
                title = title.trim(),
                description = description.trim(),
                date = date,
                completed = false
            )

            val result = taskRepository.insertTask(task)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    successMessage = "Thêm công việc thành công"
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = exception.message ?: "Thêm công việc thất bại"
                )
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            val result = taskRepository.updateTask(task)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    successMessage = "Cập nhật công việc thành công"
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = exception.message ?: "Cập nhật công việc thất bại"
                )
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            val result = taskRepository.deleteTask(task)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    successMessage = "Xóa công việc thành công"
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = exception.message ?: "Xóa công việc thất bại"
                )
            }
        }
    }

    fun deleteAllTasks() {
        viewModelScope.launch {
            val result = taskRepository.deleteAllTasksByUser(userId)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    successMessage = "Đã xóa tất cả công việc"
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = exception.message ?: "Xóa thất bại"
                )
            }
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updatedTask = task.copy(completed = !task.completed)
            taskRepository.updateTask(updatedTask)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }
}