@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.trifusion.ui
import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.flow.MutableStateFlow
import com.example.trifusion.ui.ClothingItem
import com.example.trifusion.ui.ClothingType
import com.example.trifusion.ui.WardrobeRepository
import kotlinx.coroutines.flow.asStateFlow

enum class ClothingType {
    TOP,
    BOTTOM,
    FOOTWEAR,
    ACCESSORY
}

data class ClothingItem(
    val id: String,
    val imageUri: Uri,
    val type: ClothingType
)

object WardrobeRepository {

    private val _wardrobeItems = MutableStateFlow<List<ClothingItem>>(emptyList())
    val wardrobeItems = _wardrobeItems.asStateFlow()

    fun addItem(item: ClothingItem) {
        val currentItems = _wardrobeItems.value.toMutableList()
        currentItems.add(item)
        _wardrobeItems.value = currentItems
    }
}

@Composable
fun HomeScreen() {

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var outfit by remember { mutableStateOf<OutfitSuggestion?>(null) }

    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
            imageUri = it
            outfit = null

            it?.let { uri ->
                WardrobeRepository.addItem(
                    ClothingItem(
                        id = System.currentTimeMillis().toString(),
                        imageUri = uri,
                        type = ClothingType.TOP // for now
                    )
                )
            }

        }

    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) imagePicker.launch("image/*")
        }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("TriFusion – AI Wardrobe Stylist") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            // Upload section
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(onClick = {
                        permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES
                        )
                    }) {
                        Text("Upload Clothing Image")
                    }

                    imageUri?.let {
                        Spacer(modifier = Modifier.height(12.dp))
                        Image(
                            painter = rememberAsyncImagePainter(it),
                            contentDescription = null,
                            modifier = Modifier.size(200.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Generate button
            Button(
                enabled = imageUri != null,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    outfit = generateStructuredOutfit()
                }
            ) {
                Text("Generate Outfit")
            }

            Spacer(modifier = Modifier.height(20.dp))

            // AI Output
            outfit?.let { result ->
                Text(
                    text = "Detected Item",
                    style = MaterialTheme.typography.titleMedium
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Text(
                        text = result.detectedItem,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Recommended Outfit",
                    style = MaterialTheme.typography.titleMedium
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        result.items.forEach {
                            Text("• $it")
                        }
                    }
                }
            }
        }
    }
}

// ---------- DATA + MOCK AI ----------

data class OutfitSuggestion(
    val detectedItem: String,
    val items: List<String>
)

fun generateStructuredOutfit(): OutfitSuggestion {
    return OutfitSuggestion(
        detectedItem = "Casual Top (Light Color)",
        items = listOf(
            "Dark blue jeans",
            "White sneakers",
            "Minimal wristwatch",
            "Light denim jacket"
        )
    )
}
