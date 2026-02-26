package com.example.expensetracker.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.ActivityRegisterBinding
import com.example.expensetracker.ui.MainActivity
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.utils.hide
import com.example.expensetracker.utils.show
import com.example.expensetracker.utils.toast
import com.example.expensetracker.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnRegister.setOnClickListener { attemptRegister() }
        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun attemptRegister() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        binding.tilName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        var valid = true

        if (!Validators.isNotEmpty(name)) {
            binding.tilName.error = "Name is required"
            valid = false
        }
        if (!Validators.isValidEmail(email)) {
            binding.tilEmail.error = "Enter a valid email"
            valid = false
        }
        if (!Validators.isValidPassword(password)) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            valid = false
        }
        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            valid = false
        }

        if (valid) viewModel.register(email, password, name)
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnRegister.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }
}