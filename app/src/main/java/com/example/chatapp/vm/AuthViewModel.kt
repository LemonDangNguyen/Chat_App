package com.example.chatapp.vm

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.model.User
import com.example.chatapp.data.repo.FirebaseRepository
import com.example.chatapp.util.Resource
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: FirebaseRepository) : ViewModel() {
    private val _state = MutableLiveData<Resource<User>>()
    val state: LiveData<Resource<User>> = _state

    fun login(email: String, password: String) = viewModelScope.launch {
        _state.postValue(Resource.Loading)
        try {
            val user = repo.login(email, password)
            _state.postValue(Resource.Success(user))
        } catch (e: Exception) {
            _state.postValue(Resource.Error(e.message ?: "Login failed"))
        }
    }

    fun register(email: String, password: String, displayName: String) = viewModelScope.launch {
        _state.postValue(Resource.Loading)
        try {
            val user = repo.register(email, password, displayName)
            _state.postValue(Resource.Success(user))
        } catch (e: Exception) {
            _state.postValue(Resource.Error(e.message ?: "Register failed"))
        }
    }
}
