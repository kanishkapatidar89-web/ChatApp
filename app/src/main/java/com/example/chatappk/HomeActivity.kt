package com.example.chatappk

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.chatappk.ChatsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var notificationManager: ChatNotificationManager
    private var globalMessageListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Initialize Firebase and notification manager
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        notificationManager = ChatNotificationManager(this)

        // Request notification permission
        PermissionHelper.requestNotificationPermission(this)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // default fragment
        loadFragment(ChatsFragment())

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_chats -> loadFragment(ChatsFragment())
                R.id.nav_new_chat -> loadFragment(NewChatFragment())
                R.id.nav_profile -> loadFragment(ProfileFragment())
                R.id.nav_requests -> loadFragment(RequestsFragment())
            }
            true
        }

        // Start listening for new messages globally
        startGlobalMessageListener()
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun startGlobalMessageListener() {
        val currentUser = auth.currentUser
        if (currentUser == null) return

        // Listen to all chats where the current user is a participant
        globalMessageListener = db.collection("chats")
            .whereArrayContains("users", currentUser.uid)
            .addSnapshotListener { snapshots, e ->
                if (e != null) return@addSnapshotListener

                snapshots?.let { docs ->
                    for (doc in docs) {
                        val chatId = doc.id
                        val lastMessage = doc.getString("lastMessage") ?: ""
                        val lastMessageTime = doc.getLong("lastMessageTime") ?: 0L
                        val lastMessageSenderId = doc.getString("lastMessageSenderId") ?: ""

                        // Only show notification if the last message is not from current user
                        if (lastMessageSenderId != currentUser.uid && lastMessage.isNotEmpty()) {
                            // Get sender name and show notification
                            getSenderNameAndShowNotification(chatId, lastMessageSenderId, lastMessage, currentUser.uid)
                        }
                    }
                }
            }
    }

    private fun getSenderNameAndShowNotification(chatId: String, senderId: String, message: String, currentUserId: String) {
        db.collection("users").document(senderId)
            .get()
            .addOnSuccessListener { document ->
                val senderName = document.getString("name") ?: document.getString("email") ?: "Unknown User"
                
                if (PermissionHelper.hasNotificationPermission(this)) {
                    notificationManager.showMessageNotification(
                        senderName = senderName,
                        message = message,
                        chatId = chatId,
                        receiverId = senderId
                    )
                }
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        globalMessageListener?.remove()
    }

    override fun onPause() {
        super.onPause()
        // Keep notifications active when app is in background
    }

    override fun onResume() {
        super.onResume()
        // Cancel all notifications when app comes to foreground
        notificationManager.cancelAllNotifications()
    }
}
