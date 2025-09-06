package com.example.directfarm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.directfarm.databinding.ActivityChatBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var adapter: MessageAdapter
    private val messages = mutableListOf<Message>()
    private lateinit var api: OpenRouterApi

    // Replace with your OpenRouter API key
    private val API_KEY = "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"
    private val MODEL = "openai/gpt-3.5-turbo" // Updated model

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Setup Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("https://openrouter.ai/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        api = retrofit.create(OpenRouterApi::class.java)

        // Setup RecyclerView
        adapter = MessageAdapter(messages)
        binding.rvChat.layoutManager = LinearLayoutManager(this)
        binding.rvChat.adapter = adapter

        binding.btnSend.setOnClickListener {
            val userMessage = binding.etMessage.text.toString().trim()
            if (userMessage.isNotEmpty()) {
                messages.add(Message("user", userMessage))
                adapter.notifyItemInserted(messages.size - 1)
                binding.rvChat.scrollToPosition(messages.size - 1)
                binding.etMessage.text.clear()

                // Call API
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val request = OpenRouterRequest(
                            model = MODEL,
                            messages = listOf(Message("user", userMessage))
                        )
                        val response = api.getChatCompletion("Bearer $API_KEY", request)
                        val aiMessage = response.choices[0].message.content
                        withContext(Dispatchers.Main) {
                            messages.add(Message("assistant", aiMessage))
                            adapter.notifyItemInserted(messages.size - 1)
                            binding.rvChat.scrollToPosition(messages.size - 1)
                        }
                    } catch (e: HttpException) {
                        withContext(Dispatchers.Main) {
                            val errorBody = e.response()?.errorBody()?.string() ?: "No error details"
                            Log.e("ChatActivity", "HTTP Error ${e.code()}: $errorBody")
                            if (e.code() == 402) {
                                Toast.makeText(
                                    this@ChatActivity,
                                    "Payment required: Please add credits to your OpenRouter account",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    this@ChatActivity,
                                    "Error ${e.code()}: $errorBody",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Log.e("ChatActivity", "Error: ${e.message}")
                            Toast.makeText(
                                this@ChatActivity,
                                "Error: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}