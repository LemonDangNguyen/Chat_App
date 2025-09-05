package com.example.chatapp.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.chatapp.data.repo.FirebaseRepository
import kotlinx.coroutines.launch

class ChatViewModel(private val repo: FirebaseRepository, private val otherUid: String) : ViewModel() {
    val messages = repo.observeMessages(otherUid).asLiveData()

    fun send(text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch
        repo.sendMessage(otherUid, text)
    }
}
