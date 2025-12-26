package com.example.todoapp.ui.register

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
import com.example.todoapp.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: RegisterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_register)
        binding.lifecycleOwner = this

        val database = TaskDatabase.getDatabase(this)
        val userRepository = UserRepository(database.userDao())
        val factory = RegisterViewModelFactory(userRepository)
        viewModel = ViewModelProvider(this, factory)[RegisterViewModel::class.java]

        binding.viewModel = viewModel

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUI(state)
            }
        }

        binding.btnRegister.setOnClickListener {
            viewModel.register()
        }
    }

    private fun updateUI(state: RegisterUiState) {
        binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !state.isLoading

        if (state.errorMessage != null) {
            binding.tvError.text = state.errorMessage
            binding.tvError.visibility = View.VISIBLE
        } else {
            binding.tvError.visibility = View.GONE
        }

        if (state.registerSuccess) {
            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}