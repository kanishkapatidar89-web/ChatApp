package com.example.chatappk

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class ReceivedRequestsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RequestAdapter
    private val requestList = mutableListOf<RequestModel>()
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_received_requests, container, false)
        recyclerView = view.findViewById(R.id.recyclerReceivedRequests)
        recyclerView.layoutManager = LinearLayoutManager(context)

        adapter = RequestAdapter(requestList, false) { request, action ->
            handleRequestAction(request, action)
        }
        recyclerView.adapter = adapter

        loadReceivedRequests()
        return view
    }

    private fun loadReceivedRequests() {
        val db = FirebaseFirestore.getInstance()
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return

        listenerRegistration = db.collection("requests")
            .whereEqualTo("toUid", currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(context, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                requestList.clear()
                snapshot?.documents?.forEach { doc ->
                    val req = doc.toObject(RequestModel::class.java)
                    if (req != null) requestList.add(req)
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun handleRequestAction(request: RequestModel, action: String) {
        val db = FirebaseFirestore.getInstance()
        val requestRef = db.collection("requests").document(request.requestId)

        when (action) {
            "accept" -> {
                // Update request status
                requestRef.update("status", "accepted")
                    .addOnSuccessListener {
                        Toast.makeText(context, "Request accepted", Toast.LENGTH_SHORT).show()

                        // Create chat document with proper structure
                        val currentTime = System.currentTimeMillis()
                        val chatId = if (request.fromUid < request.toUid) {
                            "${request.fromUid}_${request.toUid}"
                        } else {
                            "${request.toUid}_${request.fromUid}"
                        }
                        
                        val chatData = hashMapOf(
                            "chatId" to chatId,
                            "users" to mapOf(request.fromUid to true, request.toUid to true),
                            "lastMessage" to "Chat started",
                            "lastMessageTime" to currentTime,
                            "timestamp" to currentTime
                        )
                        
                        db.collection("chats").document(chatId).set(chatData)
                            .addOnSuccessListener {
                                // Navigate to the new chat
                                val intent = android.content.Intent(context, ChatActivity::class.java)
                                intent.putExtra("receiverId", request.fromUid)
                                startActivity(intent)
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, "Error creating chat: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            "decline" -> {
                requestRef.update("status", "declined")
                    .addOnSuccessListener {
                        Toast.makeText(context, "Request declined", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
    }
}
