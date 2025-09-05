package com.example.chatapp.data.repo

import com.example.chatapp.data.model.Message
import com.example.chatapp.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) {
    companion object {
        private const val USERS = "users"
        private const val CHATS = "chats"
        private const val MESSAGES = "messages"

        fun conversationId(a: String, b: String): String =
            listOf(a, b).sorted().joinToString("_")
    }

    // AUTH
    suspend fun login(email: String, password: String): User {
        val res = auth.signInWithEmailAndPassword(email, password).await()
        val uid = res.user?.uid ?: throw IllegalStateException("No UID")
        val snap = db.collection(USERS).document(uid).get().await()
        if (!snap.exists()) {
            val user = User(uid, email, email.substringBefore('@'))
            db.collection(USERS).document(uid).set(user).await()
            return user
        }
        return snap.toObject(User::class.java) ?: User(uid = uid, email = email)
    }

    suspend fun register(email: String, password: String, displayName: String): User {
        val res = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = res.user?.uid ?: throw IllegalStateException("No UID")
        val user = User(uid = uid, email = email, displayName = displayName)
        db.collection(USERS).document(uid).set(user).await()
        return user
    }

    fun currentUid(): String? = auth.currentUser?.uid

    fun observeUsers(): Flow<List<User>> = callbackFlow {
        val reg = db.collection(USERS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    // ĐỪNG close(err) -> dễ văng lên UI
                    trySend(emptyList())    // báo UI rỗng
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(User::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }


    // CHAT
    fun observeMessages(otherUid: String): Flow<List<Message>> = callbackFlow {
        val me = currentUid()
        if (me == null) {
            trySend(emptyList())
            close() // không lắng nghe khi chưa đăng nhập
            return@callbackFlow
        }
        val cid = conversationId(me, otherUid)
        val reg = db.collection(CHATS).document(cid)
            .collection(MESSAGES)
            .orderBy("timestamp")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject(Message::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }


    suspend fun sendMessage(toUid: String, text: String) {
        val from = currentUid() ?: throw IllegalStateException("Not logged in")
        val cid = conversationId(from, toUid)
        val msgRef = db.collection(CHATS).document(cid)
            .collection(MESSAGES).document()
        val msg = Message(
            id = msgRef.id,
            senderId = from,
            receiverId = toUid,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        msgRef.set(msg).await()
    }
}
