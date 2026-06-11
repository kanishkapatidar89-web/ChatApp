package com.example.chatappk

import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var messageBox: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var backButton: ImageButton
    private lateinit var chatUserName: TextView
    private lateinit var chatUserStatus: TextView

    private lateinit var adapter: MessageAdapter
    private var messageList = ArrayList< MessageModel>()

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var notificationManager: ChatNotificationManager

    private var receiverId: String? = null
    private var senderId: String? = null
    private var chatId: String? = null
    private var receiverName: String = "Unknown User"
    private var lastMessageCount: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        recyclerView = findViewById(R.id.recyclerViewMessages)
        messageBox = findViewById(R.id.etMessage)
        sendButton = findViewById(R.id.btnSend)
        backButton = findViewById(R.id.btnBack)
        chatUserName = findViewById(R.id.tvChatUserName)
        chatUserStatus = findViewById(R.id.tvChatUserStatus)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        notificationManager = ChatNotificationManager(this)

        senderId = auth.currentUser?.uid
        receiverId = intent.getStringExtra("receiverId")

        // Request notification permission
        PermissionHelper.requestNotificationPermission(this)

        chatId = if (senderId!! < receiverId!!) {     
            "${senderId}_${receiverId}"
        } else {
            "${receiverId}_${senderId}"
        }

        adapter = MessageAdapter(this, messageList, senderId!!)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Load user info
        loadUserInfo()

        // Back button
        backButton.setOnClickListener {
            finish()
        }

        // Real-time listener
        db.collection("chats").document(chatId!!)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Error loading messages", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val previousCount = messageList.size
                messageList.clear()
                for (doc in snapshots!!) {
                    val msg: MessageModel = doc.toObject(MessageModel::class.java)
                    messageList.add(msg)
                }
                
                // Check for new messages and show notifications
                if (messageList.size > previousCount && previousCount > 0) {
                    // New messages arrived
                    val newMessages = messageList.subList(previousCount, messageList.size)
                    for (message in newMessages) {
                        // Only show notification if the message is from the other user
                        if (message.senderId != senderId) {
                            showNotificationForMessage(message)
                        }
                    }
                }
                
                adapter.notifyDataSetChanged()
                recyclerView.scrollToPosition(messageList.size - 1)
            }

        // Send button click
        sendButton.setOnClickListener {
            sendMessage()
        }

        // Enter key to send message
        messageBox.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                sendMessage()
                true
            } else {
                false
            }
        }

        // IME action send
        messageBox.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else {
                false
            }
        }
    }

    private fun sendMessage() {
        val text = messageBox.text.toString().trim()
        val currentUser = FirebaseAuth.getInstance().currentUser

        if (text.isNotEmpty() && currentUser != null && chatId != null) {
            // Create a MessageModel object
            val message = MessageModel(
                senderId = currentUser.uid,
                message = text,
                timestamp = System.currentTimeMillis()
            )

            // Add message to Firestore under the correct chat
            db.collection("chats")
                .document(chatId!!)
                .collection("messages")
                .add(message)
                .addOnSuccessListener {
                    messageBox.text.clear()  // Clear input after sending
                    
                    // Update the chat document with last message info
                    val chatRef = db.collection("chats").document(chatId!!)
                    chatRef.update(
                        "lastMessage", text,
                        "lastMessageTime", message.timestamp,
                        "lastMessageSenderId", currentUser.uid
                    )
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed to send message: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun loadUserInfo() {
        receiverId?.let { uid ->
            db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("name") ?: document.getString("email") ?: "Unknown User"
                        receiverName = name
                        chatUserName.text = name
                        chatUserStatus.text = "online"
                    } else {
                        receiverName = "Unknown User"
                        chatUserName.text = "Unknown User"
                        chatUserStatus.text = "offline"
                    }
                }
                .addOnFailureListener {
                    receiverName = "Unknown User"
                    chatUserName.text = "Unknown User"
                    chatUserStatus.text = "offline"
                }
        }
    }

    private fun showNotificationForMessage(message: MessageModel) {
        if (PermissionHelper.hasNotificationPermission(this)) {
            notificationManager.showMessageNotification(
                senderName = receiverName,
                message = message.message,
                chatId = chatId!!,
                receiverId = receiverId!!
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel notifications for this chat when leaving
        chatId?.let { notificationManager.cancelNotification(it) }
    }
}
