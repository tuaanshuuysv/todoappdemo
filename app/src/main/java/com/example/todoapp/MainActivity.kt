package com.example. todoapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.todoapp.ui. login.LoginActivity
import com. example.todoapp.ui.register.RegisterActivity
import com.example.todoapp.ui.task. TaskActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("TodoAppPrefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPref.getBoolean("is_logged_in", false)

        if (isLoggedIn) {
            val userId = sharedPref.getInt("user_id", 0)
            val username = sharedPref.getString("username", "")

            if (userId > 0) {
                val intent = Intent(this, TaskActivity:: class.java)
                intent. putExtra("USER_ID", userId)
                intent.putExtra("USERNAME", username)
                startActivity(intent)
                finish()
                return
            }
        }

        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}