package com.example.todoapp.ui.task

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoapp.MainActivity
import com.example.todoapp.R
import com.example.todoapp.data.local.TaskDatabase
import com.example.todoapp.data.model.Task
import com.example.todoapp.data.repository.TaskRepository
import com.example.todoapp.databinding.ActivityTaskBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class TaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskBinding
    private lateinit var viewModel: TaskViewModel
    private lateinit var taskAdapter: TaskAdapter
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Get user ID
        userId = intent.getIntExtra("USER_ID", 0)
        val username = intent.getStringExtra("USERNAME") ?: ""

        if (userId == 0) {
            Toast.makeText(this, "Lỗi: Không tìm thấy user", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Setup DataBinding
        binding = DataBindingUtil.setContentView(this, R.layout.activity_task)
        binding.lifecycleOwner = this

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Công việc của $username"

        // Setup ViewModel
        val database = TaskDatabase.getDatabase(this)
        val taskRepository = TaskRepository(database.taskDao())
        val factory = TaskViewModelFactory(taskRepository, userId)
        viewModel = ViewModelProvider(this, factory)[TaskViewModel::class.java]

        binding.viewModel = viewModel

        // Setup RecyclerView
        setupRecyclerView()

        // Observe UI State
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUI(state)
            }
        }

        // FAB Click Listener
        binding.btnAddTask.setOnClickListener {
            showAddTaskDialog()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_task, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                logout()
                true
            }

            R.id.action_delete_all -> {
                showDeleteAllConfirmation()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun logout() {
        AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc muốn đăng xuất? ")
            .setPositiveButton("Đăng xuất") { _, _ ->
                val sharedPref = getSharedPreferences("TodoAppPrefs", Context.MODE_PRIVATE)
                sharedPref.edit().clear().apply()

                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteAllConfirmation() {
        if (viewModel.uiState.value.tasks.isEmpty()) {
            Toast.makeText(this, "Không có công việc nào để xóa", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Xóa tất cả")
            .setMessage("Bạn có chắc muốn xóa tất cả công việc?")
            .setPositiveButton("Xóa tất cả") { _, _ ->
                viewModel.deleteAllTasks()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onEditClick = { task -> showEditTaskDialog(task) },
            onDeleteClick = { task -> showDeleteConfirmation(task) },
            onCheckClick = { task -> viewModel.toggleTaskCompletion(task) }
        )

        binding.recyclerViewTasks.apply {
            layoutManager = LinearLayoutManager(this@TaskActivity)
            adapter = taskAdapter
        }
    }

    private fun updateUI(state: TaskUiState) {
        // Update task list
        taskAdapter.submitList(state.tasks)

        // Empty state
        binding.tvEmptyState.visibility = if (state.tasks.isEmpty()) View.VISIBLE else View.GONE

        // Messages
        if (state.errorMessage != null) {
            Toast.makeText(this, state.errorMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }

        if (state.successMessage != null) {
            Toast.makeText(this, state.successMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<EditText>(R.id.etTaskDescription)
        val btnSelectDate = dialogView.findViewById<Button>(R.id.btnSelectDate)
        val tvSelectedDate = dialogView.findViewById<TextView>(R.id.tvSelectedDate)

        var selectedDate = viewModel.getCurrentDate()
        tvSelectedDate.text = "Ngày: $selectedDate"

        btnSelectDate.setOnClickListener {
            showDatePicker { date ->
                selectedDate = date
                tvSelectedDate.text = "Ngày: $selectedDate"
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Thêm công việc mới")
            .setView(dialogView)
            .setPositiveButton("Thêm") { _, _ ->
                val title = etTitle.text.toString()
                val description = etDescription.text.toString()
                viewModel.addTask(title, description, selectedDate)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showEditTaskDialog(task: Task) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTaskTitle)
        val etDescription = dialogView.findViewById<EditText>(R.id.etTaskDescription)
        val btnSelectDate = dialogView.findViewById<Button>(R.id.btnSelectDate)
        val tvSelectedDate = dialogView.findViewById<TextView>(R.id.tvSelectedDate)

        // Set existing values
        etTitle.setText(task.title)
        etDescription.setText(task.description)
        var selectedDate = task.date
        tvSelectedDate.text = "Ngày: $selectedDate"

        btnSelectDate.setOnClickListener {
            showDatePicker { date ->
                selectedDate = date
                tvSelectedDate.text = "Ngày: $selectedDate"
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Sửa công việc")
            .setView(dialogView)
            .setPositiveButton("Cập nhật") { _, _ ->
                val title = etTitle.text.toString()
                val description = etDescription.text.toString()
                val updatedTask = task.copy(
                    title = title,
                    description = description,
                    date = selectedDate
                )
                viewModel.updateTask(updatedTask)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteConfirmation(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Xóa công việc")
            .setMessage("Bạn có chắc muốn xóa công việc \"${task.title}\"?")
            .setPositiveButton("Xóa") { _, _ ->
                viewModel.deleteTask(task)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                onDateSelected(dateFormat.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}