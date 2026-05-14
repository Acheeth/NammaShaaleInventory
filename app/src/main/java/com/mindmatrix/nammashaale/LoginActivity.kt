package com.mindmatrix.nammashaale

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.mindmatrix.nammashaale.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding =
            ActivityLoginBinding.inflate(layoutInflater)

        setContentView(binding.root)

        preferences =
            getSharedPreferences(
                "loginPrefs",
                MODE_PRIVATE
            )

        val isLoggedIn =
            preferences.getBoolean(
                "isLoggedIn",
                false
            )

        if (isLoggedIn) {

            startActivity(
                Intent(
                    this,
                    MainActivity::class.java
                )
            )

            finish()
            return
        }

        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.tvRegister.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }
    }

    private fun loginUser() {

        val username =
            binding.etUsername.text.toString().trim()

        val password =
            binding.etPassword.text.toString().trim()

        if (
            username.isEmpty() ||
            password.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Enter Username & Password",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        preferences.edit()
            .putBoolean(
                "isLoggedIn",
                true
            )
            .apply()

        NotificationUtils.popup(
            this,
            "Login successful"
        )

        startActivity(
            Intent(
                this,
                MainActivity::class.java
            )
        )

        finish()
    }
}