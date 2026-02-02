package com.example.trifusion.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trifusion.llm.LlmService

@Composable
fun OutfitScreen() {

    val llmService = LlmService()
    var result by remember { mutableStateOf("Tap to generate outfit") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Button(onClick = {
            result = llmService.getOutfit()
        }) {
            Text("Generate AI Outfit")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(result)
    }
}
