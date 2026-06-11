package com.example.chatappk

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chatappk.ChatsAdapter
import com.example.chatappk.ChatActivity
import com.example.chatappk.R
import com.example.chatappk.ChatModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ChatsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ChatsAdapter
    private lateinit var refreshButton: ImageButton
    private var chatList = ArrayList<ChatModel>()

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_chats, container, false)

        recyclerView = view.findViewById(R.id.recyclerViewChats)
        refreshButton = view.findViewById(R.id.btnRefresh)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = ChatsAdapter(chatList) { chat ->
            val otherUserId = chat.users.keys.first { it != auth.currentUser!!.uid }
            val intent = Intent(requireContext(), ChatActivity::class.java)
            intent.putExtra("receiverId", otherUserId)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        // Refresh button
        refreshButton.setOnClickListener {
            loadChats()
        }

        loadChats()

        return view
    }

    private fun loadChats() {
        val currentUserId = auth.currentUser?.uid ?: return

        db.collection("chats")
            .whereEqualTo("users.$currentUserId", true)
            .addSnapshotListener { documents, e ->
                if (e != null) {
                    when (e.code) {
                        com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION -> {
                            Toast.makeText(requireContext(), "Please create Firestore index for chats collection", Toast.LENGTH_LONG).show()
                            // Try fallback method
                            loadChatsFallback()
                        }
                        com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
                            Toast.makeText(requireContext(), "Permission denied. Please check your authentication.", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            Toast.makeText(requireContext(), "Failed to load chats: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                    return@addSnapshotListener
                }

                chatList.clear()
                documents?.forEach { doc ->
                    val chat = doc.toObject(ChatModel::class.java)
                    chatList.add(chat)
                }

                // Sort by lastMessageTime in descending order (most recent first)
                // Use timestamp as fallback if lastMessageTime is 0
                chatList.sortByDescending { chat ->
                    if (chat.lastMessageTime > 0) chat.lastMessageTime else chat.timestamp
                }

                if (chatList.isEmpty()) {
                    Toast.makeText(requireContext(), "No chats found", Toast.LENGTH_SHORT).show()
                }

                adapter.notifyDataSetChanged()
            }
    }

    private fun loadChatsFallback() {
        val currentUserId = auth.currentUser?.uid ?: return

        // Fallback: Get all chats and filter client-side
        db.collection("chats")
            .get()
            .addOnSuccessListener { documents ->
                chatList.clear()
                documents.forEach { doc ->
                    val chat = doc.toObject(ChatModel::class.java)
                    // Check if current user is in the chat
                    if (chat.users.containsKey(currentUserId)) {
                        chatList.add(chat)
                    }
                }

                // Sort by lastMessageTime in descending order (most recent first)
                chatList.sortByDescending { chat ->
                    if (chat.lastMessageTime > 0) chat.lastMessageTime else chat.timestamp
                }

                if (chatList.isEmpty()) {
                    Toast.makeText(requireContext(), "No chats found", Toast.LENGTH_SHORT).show()
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Failed to load chats: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
