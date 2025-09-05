package com.example.chatapp.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.chatapp.data.repo.FirebaseRepository

class UsersViewModel(repo: FirebaseRepository) : ViewModel() {
    val users = repo.observeUsers().asLiveData()
}
