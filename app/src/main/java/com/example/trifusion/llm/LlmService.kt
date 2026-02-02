package com.example.trifusion.llm
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.runBlocking
class LlmService {

    private val api = Retrofit.Builder()
        .baseUrl("https://api.openai.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenAiApi::class.java)

    fun getOutfit(): String = runBlocking {
        val response = api.chat(
            ChatRequest(
                model = "gpt-3.5-turbo",
                messages = listOf(
                    Message("user", "Suggest a casual outfit for today")
                )
            )
        )
        response.choices.first().message.content
    }
}