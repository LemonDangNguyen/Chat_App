package com.example.chatapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.chatapp.base.BaseActivity
import com.example.chatapp.data.repo.FirebaseRepository
import com.example.chatapp.databinding.ActivityLoginBinding
import com.example.chatapp.ui.users.UsersActivity
import com.example.chatapp.util.Resource
import com.example.chatapp.util.toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity :
    BaseActivity<ActivityLoginBinding>(ActivityLoginBinding::inflate) {

    private val viewModel by lazy {
        val repo = FirebaseRepository(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return com.example.chatapp.vm.AuthViewModel(repo) as T
            }
        }.create(com.example.chatapp.vm.AuthViewModel::class.java)
    }

    override fun onStart() {
        super.onStart()
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            startActivity(Intent(this, UsersActivity::class.java))
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding.btnLogin.setOnClickListener {
            val email = binding.inputEmail.text.toString().trim()
            val pass = binding.inputPassword.text.toString().trim()
            viewModel.login(email, pass)
        }

        binding.btnRegister.setOnClickListener {
            val email = binding.inputEmail.text.toString().trim()
            val pass = binding.inputPassword.text.toString().trim()
            val name = binding.inputDisplayName.text.toString()
                .ifBlank { email.substringBefore('@') }
            viewModel.register(email, pass, name)
        }

        viewModel.state.observe(this) { state ->
            when (state) {
                is Resource.Loading -> binding.progress.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progress.visibility = View.GONE
                    toast("Xin chào ${state.data.displayName}")
                    startActivity(Intent(this, UsersActivity::class.java))
                    finish()
                }
                is Resource.Error -> {
                    binding.progress.visibility = View.GONE
                    toast(state.message)
                }
            }
        }
    }
}
