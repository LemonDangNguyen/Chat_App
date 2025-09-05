package com.example.chatapp.ui.users

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.chatapp.base.BaseActivity
import com.example.chatapp.data.model.User
import com.example.chatapp.data.repo.FirebaseRepository
import com.example.chatapp.databinding.ActivityUsersBinding
import com.example.chatapp.ui.auth.LoginActivity
import com.example.chatapp.ui.chat.ChatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class UsersActivity :
    BaseActivity<ActivityUsersBinding>(ActivityUsersBinding::inflate) {

    override val immersiveMode = false
    override val insetTarget get() = binding.recyclerUsers

    private lateinit var adapter: UsersAdapter

    private val viewModel by lazy {
        val repo = FirebaseRepository(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return com.example.chatapp.vm.UsersViewModel(repo) as T
            }
        }.create(com.example.chatapp.vm.UsersViewModel::class.java)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val pm = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            if (pm != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
        // Recycler
        adapter = UsersAdapter { user -> openChat(user) }
        binding.recyclerUsers.layoutManager = LinearLayoutManager(this)
        binding.recyclerUsers.adapter = adapter

        viewModel.users.observe(this) { list ->
            val myUid = FirebaseAuth.getInstance().currentUser?.uid
            adapter.submitList(list.filter { it.uid != myUid })
        }

        binding.fabLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val i = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(i)
        }

        val baseBottom = resources.getDimensionPixelSize(com.example.chatapp.R.dimen.fab_margin)
        ViewCompat.setOnApplyWindowInsetsListener(binding.fabLogout) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            val lp = v.layoutParams as ViewGroup.MarginLayoutParams
            if (lp.bottomMargin != baseBottom + bars.bottom) {
                lp.bottomMargin = baseBottom + bars.bottom
                v.layoutParams = lp
            }
            insets
        }
        binding.fabLogout.requestApplyInsets()
    }

    private fun openChat(user: User) {
        val i = Intent(this, ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_OTHER_UID, user.uid)
            putExtra(ChatActivity.EXTRA_OTHER_NAME, user.displayName)
        }
        startActivity(i)
    }
}
