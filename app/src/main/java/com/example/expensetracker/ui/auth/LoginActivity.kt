package com.example.expensetracker.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.ActivityLoginBinding
import com.example.expensetracker.ui.MainActivity
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.utils.hide
import com.example.expensetracker.utils.show
import com.example.expensetracker.utils.toast
import com.example.expensetracker.viewmodel.AuthViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnLogin.setOnClickListener { attemptLogin() }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        var valid = true

        if (!Validators.isValidEmail(email)) {
            binding.tilEmail.error = "Enter a valid email"
            valid = false
        }
        if (!Validators.isValidPassword(password)) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            valid = false
        }

        if (valid) viewModel.login(email, password)
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }
}