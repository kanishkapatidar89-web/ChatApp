package com.example.chatappk

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class NewChatFragment : Fragment() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_new_chat, container, false)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        val etEmail = view.findViewById<EditText>(R.id.etUserEmail)
        val btnSendRequest = view.findViewById<Button>(R.id.btnSendRequest)

        btnSendRequest.setOnClickListener {
            val emailToChat = etEmail.text.toString().trim()
            val currentUser = auth.currentUser

            if (emailToChat.isEmpty()) {
                Toast.makeText(context, "Enter email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (currentUser == null) {
                Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Find UID of receiver
            db.collection("users")
                .whereEqualTo("email", emailToChat)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (!snapshot.isEmpty) {
                        val receiverDoc = snapshot.documents[0]
                        val receiverUid = receiverDoc.getString("uid") ?: ""
                        val receiverEmail = receiverDoc.getString("email") ?: ""

                        // Use timestamp as document ID
                        val timestamp = System.currentTimeMillis().toString()

                        val request = hashMapOf(
                            "requestId" to timestamp,
                            "fromUid" to currentUser.uid,
                            "fromEmail" to currentUser.email,
                            "toUid" to receiverUid,
                            "toEmail" to receiverEmail,
                            "status" to "pending",
                            "timestamp" to timestamp.toLong()
                        )

                        db.collection("requests")
                            .document(timestamp)
                            .set(request)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Request sent!", Toast.LENGTH_SHORT).show()
                                etEmail.text.clear()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }

                    } else {
                        Toast.makeText(context, "User not found", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        return view
    }
}
