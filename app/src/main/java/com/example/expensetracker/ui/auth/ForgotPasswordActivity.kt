package com.example.expensetracker.ui.auth

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.data.model.Resource
import com.example.expensetracker.databinding.ActivityForgotPasswordBinding
import com.example.expensetracker.utils.Validators
import com.example.expensetracker.utils.hide
import com.example.expensetracker.utils.show
import com.example.expensetracker.utils.toast
import com.example.expensetracker.viewmodel.AuthViewModel

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnReset.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (Validators.isValidEmail(email)) {
                viewModel.sendPasswordReset(email)
            } else {
                binding.tilEmail.error = "Enter a valid email"
            }
        }

        viewModel.resetState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnReset.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    toast("Reset email sent! Check your inbox.")
                    finish()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnReset.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }
}