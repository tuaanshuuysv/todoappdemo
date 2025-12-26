package com.example.todoapp.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.todoapp.R
import com.example.todoapp.data.local.TaskDatabase
import com.example.todoapp.data.repository.UserRepository
import com.example.todoapp.databinding.ActivityLoginBinding
import com.example.todoapp.ui.register.RegisterActivity
import com.example.todoapp.ui.task.TaskActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        binding.lifecycleOwner = this

        val database = TaskDatabase.getDatabase(this)
        val userRepository = UserRepository(database.userDao())
        val factory = LoginViewModelFactory(userRepository)
        viewModel = ViewModelProvider(this, factory)[LoginViewModel::class.java]

        binding.viewModel = viewModel

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUI(state)
            }
        }

        binding.btnLogin.setOnClickListener {
            viewModel.login()
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun updateUI(state: LoginUiState) {
        binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !state.isLoading

        if (state.errorMessage != null) {
            binding.tvError.text = state.errorMessage
            binding.tvError.visibility = View.VISIBLE
        } else {
            binding.tvError.visibility = View.GONE
        }

        if (state.loginSuccess != null) {
            saveUserSession(state.loginSuccess.id, state.loginSuccess.username)
            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, TaskActivity::class.java)
            intent.putExtra("USER_ID", state.loginSuccess.id)
            intent.putExtra("USERNAME", state.loginSuccess.username)
            startActivity(intent)
            finish()

            viewModel.clearLoginSuccess()
        }
    }

    private fun saveUserSession(userId: Int, username: String) {
        val sharedPref = getSharedPreferences("TodoAppPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().apply {
            putInt("user_id", userId)
            putString("username", username)
            putBoolean("is_logged_in", true)
            apply()
        }
    }
}