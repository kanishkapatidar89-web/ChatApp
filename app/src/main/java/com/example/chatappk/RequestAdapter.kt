package com.example.chatappk

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RequestAdapter(
    private val requestList: MutableList<RequestModel>,
    onAction1: Boolean,
    private val onAction: (request: RequestModel, action: String) -> Unit
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFrom: TextView = itemView.findViewById(R.id.tvFrom)
        val tvTo: TextView = itemView.findViewById(R.id.tvTo)
        val btnAccept: Button = itemView.findViewById(R.id.btnAccept)
        val btnDecline: Button = itemView.findViewById(R.id.btnDecline)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requestList[position]
        holder.tvFrom.text = "From: ${request.fromEmail}"
        holder.tvTo.text = "To: ${request.toEmail}"

        holder.btnAccept.setOnClickListener {
            onAction(request, "accept")
        }

        holder.btnDecline.setOnClickListener {
            onAction(request, "decline")
        }

        // Hide buttons if request is already accepted/declined
        if (request.status != "pending") {
            holder.btnAccept.visibility = View.GONE
            holder.btnDecline.visibility = View.GONE
        } else {
            holder.btnAccept.visibility = View.VISIBLE
            holder.btnDecline.visibility = View.VISIBLE
        }
    }

    override fun getItemCount(): Int = requestList.size
}
