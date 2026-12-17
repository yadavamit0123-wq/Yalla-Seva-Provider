package com.yallasevapartner.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.yallasevapartner.R
import com.yallasevapartner.models.ChatMessages
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatAdapter(private val messages: MutableList<ChatMessages>) :
    RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMessageMe: TextView = itemView.findViewById(R.id.tvMessageMe)
        val tvTimeOfMessageMe: TextView = itemView.findViewById(R.id.tvTimeOfMessageMe)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.layout_chat_sender_item, parent, false)
        return MessageViewHolder(view)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val message = messages[position]
        holder.tvMessageMe.text = message.message

        val currentTime = Date()
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val messageTime=sdf.format(currentTime)

        holder.tvTimeOfMessageMe.text = messageTime
    }

    override fun getItemCount(): Int = messages.size

    fun addMessage(message: ChatMessages) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}
