package com.example.chatappk

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chatappk.ChatModel
import com.google.firebase.auth.FirebaseAuth
import com.example.chatappk.UserModel
import com.google.firebase.firestore.FirebaseFirestore


class ChatsAdapter(
    private val chatList: MutableList<ChatModel>,
    private val onChatClick: (ChatModel) -> Unit
) : RecyclerView.Adapter<ChatsAdapter.ChatViewHolder>() {

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvChatTitle: TextView = itemView.findViewById(R.id.tvChatTitle)
        val tvLastMessage: TextView = itemView.findViewById(R.id.tvLastMessage)
        val tvTimestamp: TextView = itemView.findViewById(R.id.tvTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chat = chatList[position]
        val currentUserUid = FirebaseAuth.getInstance().uid
        val otherUserId = chat.users.keys.firstOrNull { it != currentUserUid }

        if (otherUserId != null) {
            // Fetch user details from Firestore
            FirebaseFirestore.getInstance().collection("users")
                .document(otherUserId)
                .get()
                .addOnSuccessListener { doc ->
                    val name = doc.getString("name") ?: doc.getString("email") ?: "Unknown User"
                    holder.tvChatTitle.text = name
                }
        } else {
            holder.tvChatTitle.text = "Unknown User"
        }

        holder.tvLastMessage.text = chat.lastMessage
        
        // Format timestamp
        val timestamp = if (chat.lastMessageTime > 0) chat.lastMessageTime else chat.timestamp
        holder.tvTimestamp.text = formatTimestamp(timestamp)

        holder.itemView.setOnClickListener {
            onChatClick(chat)
        }
    }


    override fun getItemCount(): Int = chatList.size
    
    private fun formatTimestamp(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        
        return when {
            diff < 60000 -> "Just now" // Less than 1 minute
            diff < 3600000 -> "${diff / 60000}m ago" // Less than 1 hour
            diff < 86400000 -> "${diff / 3600000}h ago" // Less than 1 day
            diff < 604800000 -> "${diff / 86400000}d ago" // Less than 1 week
            else -> {
                val sdf = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
                sdf.format(java.util.Date(timestamp))
            }
        }
    }
}
