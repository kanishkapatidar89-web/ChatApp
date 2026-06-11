package com.example.chatappk

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class ProfileFragment : Fragment() {

    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        // Initialize Views
        val tvEmail = view.findViewById<TextView>(R.id.tvEmail)
        val tvProvider = view.findViewById<TextView>(R.id.tvProvider)
        val tvUid = view.findViewById<TextView>(R.id.tvUid)
        val tvCreated = view.findViewById<TextView>(R.id.tvCreated)
        val tvLastSignIn = view.findViewById<TextView>(R.id.tvLastSignIn)
        val btnLogout = view.findViewById<Button>(R.id.btnLogout)

        // 🔹 Display user info
        if (user != null) {
            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

            tvEmail.text = user.email ?: "N/A"
            tvProvider.text = user.providerData.firstOrNull()?.providerId ?: "N/A"
            tvUid.text = user.uid
            tvCreated.text = user.metadata?.creationTimestamp?.let {
                dateFormat.format(Date(it))
            } ?: "N/A"
            tvLastSignIn.text = user.metadata?.lastSignInTimestamp?.let {
                dateFormat.format(Date(it))
            } ?: "N/A"
        }

        // 🔹 Logout button logic
        btnLogout.setOnClickListener {
            auth.signOut() // Sign out user
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish() // Close current activity
        }

        return view
    }
}
