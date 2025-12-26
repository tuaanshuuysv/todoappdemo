package com.example.todoapp. ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com. example.todoapp.data.model.User
import com.example. todoapp.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow. asStateFlow
import kotlinx. coroutines.launch

data class LoginUiState(
    val username:  String = "",
    val password:  String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: User? = null
)

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.value = _uiState. value.copy(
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

    fun login() {
        val username = _uiState.value.username. trim()
        val password = _uiState.value.password. trim()

        if (username.isEmpty() || password.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Vui lòng nhập đầy đủ thông tin"
            )
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val result = userRepository.loginUser(username, password)

            result.onSuccess { user ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loginSuccess = user
                )
            }.onFailure { exception ->
                _uiState.value = _uiState. value.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Đăng nhập thất bại"
                )
            }
        }
    }

    fun clearLoginSuccess() {
        _uiState.value = _uiState. value.copy(loginSuccess = null)
    }
}