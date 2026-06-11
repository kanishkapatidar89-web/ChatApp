package com.example.chatappk

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class SentRequestsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RequestAdapter
    private val requestList = mutableListOf<RequestModel>()
    private var listenerRegistration: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_sent_requests, container, false)
        recyclerView = view.findViewById(R.id.recyclerSentRequests)
        recyclerView.layoutManager = LinearLayoutManager(context)

        adapter = RequestAdapter(requestList, false) { _, _ -> }
        recyclerView.adapter = adapter

        loadSentRequests()
        return view
    }

    private fun loadSentRequests() {
        val db = FirebaseFirestore.getInstance()
        val currentUser = FirebaseAuth.getInstance().currentUser ?: return

        listenerRegistration = db.collection("requests")
            .whereEqualTo("fromUid", currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                requestList.clear()
                snapshot?.documents?.forEach { doc ->
                    val req = doc.toObject(RequestModel::class.java)
                    if (req != null) requestList.add(req)
                }
                adapter.notifyDataSetChanged()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listenerRegistration?.remove()
    }
}
