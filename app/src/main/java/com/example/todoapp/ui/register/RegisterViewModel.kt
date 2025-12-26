package com.example.todoapp.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.model.User
import com.example.todoapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registerSuccess: Boolean = false
)

class RegisterViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.value = _uiState.value.copy(
            username = username,
            errorMessage = null
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            errorMessage = null
        )
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(
            confirmPassword = confirmPassword,
            errorMessage = null
        )
    }

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(
            email = email,
            errorMessage = null
        )
    }

    fun register() {
        val username = _uiState.value.username.trim()
        val password = _uiState.value.password.trim()
        val confirmPassword = _uiState.value.confirmPassword.trim()
        val email = _uiState.value.email.trim()

        when {
            username.isEmpty() -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Vui lòng nhập tên đăng nhập"
                )
                return
            }

            username.length < 3 -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Tên đăng nhập phải có ít nhất 3 ký tự"
                )
                return
            }

            password.isEmpty() -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Vui lòng nhập mật khẩu"
                )
                return
            }

            password.length < 6 -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Mật khẩu phải có ít nhất 6 ký tự"
                )
                return
            }

            password != confirmPassword -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Mật khẩu xác nhận không khớp"
                )
                return
            }
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val user = User(
                username = username,
                password = password,
                email = email
            )

            val result = userRepository.registerUser(user)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    registerSuccess = true
                )
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Đăng ký thất bại"
                )
            }
        }
    }
}