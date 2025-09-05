package com.example.chatapp.ui.chat

import android.os.Bundle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chatapp.base.BaseActivity
import com.example.chatapp.data.repo.FirebaseRepository
import com.example.chatapp.databinding.ActivityChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ChatActivity :
    BaseActivity<ActivityChatBinding>(ActivityChatBinding::inflate) {
    override val immersiveMode = true
    override val insetTarget get() = binding.root
    companion object {
        const val EXTRA_OTHER_UID = "other_uid"
        const val EXTRA_OTHER_NAME = "other_name"
    }

    private lateinit var adapter: MessagesAdapter

    private val viewModel by lazy {
        val repo = FirebaseRepository(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
        val otherUid = intent.getStringExtra(EXTRA_OTHER_UID) ?: ""
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return com.example.chatapp.vm.ChatViewModel(repo, otherUid) as T
            }
        }.create(com.example.chatapp.vm.ChatViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        title = intent.getStringExtra(EXTRA_OTHER_NAME) ?: "Chat"

        adapter = MessagesAdapter()
        binding.recyclerMessages.layoutManager =
            LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.recyclerMessages.adapter = adapter

        adapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                binding.recyclerMessages.scrollToPosition(adapter.itemCount - 1)
            }
        })

        binding.btnSend.setOnClickListener {
            val text = binding.inputMessage.text.toString()
            viewModel.send(text)
            binding.inputMessage.setText("")
        }

        viewModel.messages.observe(this) { list ->
            adapter.submitList(list)
            if (list.isNotEmpty()) binding.recyclerMessages.scrollToPosition(list.lastIndex)
        }
    }
}
