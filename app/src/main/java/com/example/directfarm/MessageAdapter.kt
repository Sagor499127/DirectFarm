package com.example.directfarm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.directfarm.databinding.ItemMessageBinding

class MessageAdapter(private val messages: List<Message>) :
    RecyclerView.Adapter<MessageAdapter.MessageViewHolder>() {

    class MessageViewHolder(private val binding: ItemMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: Message) {
            binding.tvMessage.text = message.content
            // Adjust layout based on role (user or assistant)
            if (message.role == "user") {
                binding.tvMessage.setBackgroundResource(R.drawable.message_bg_user)
                binding.tvMessage.textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            } else {
                binding.tvMessage.setBackgroundResource(R.drawable.message_bg_assistant)
                binding.tvMessage.textAlignment = View.TEXT_ALIGNMENT_TEXT_START
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size
}