package com.example.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.HubViewModel
import com.example.ui.theme.*

@Composable
fun ImageGeneratorScreen(
    viewModel: HubViewModel,
    modifier: Modifier = Modifier
) {
    val prompt by viewModel.imagePrompt.collectAsState()
    val isGenerating by viewModel.isImgGenerating.collectAsState()
    val base64Img by viewModel.generatedImageBase64.collectAsState()
    val history by viewModel.imageGenHistory.collectAsState()
    val errorMsg by viewModel.imageError.collectAsState()
    val selectedRatio by viewModel.imgAspectRatio.collectAsState()
    val selectedSize by viewModel.imgSize.collectAsState()

    val scrollState = rememberScrollState()

    // Creative Style Modifiers
    val styleOptions = remember {
        listOf(
            Pair("Default", ""),
            Pair("Cinematic Photorealism", ", highly detailed, photorealistic, 8k resolution, cinematic lighting, realistic textures"),
            Pair("Cyberpunk Anime", ", vibrant cyberpunk anime style, neon lighting, highly stylized, intricate lines"),
            Pair("Mystical Watercolor", ", fantasy watercolor painting style, soft washes, atmospheric, ethereal, paper texture"),
            Pair("3D Claymation", ", cute 3D clay rendering, soft claymation, miniature model, vibrant toy aesthetic"),
            Pair("Neon Retro Wave", ", retro futuristic synthwave style, neon purple and grid background, 80s illustration")
        )
    }
    var activeStyleIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- TITLE ---
        Text(
            text = "AI Pixel Studio",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = Color.White
        )
        Text(
            text = "Powered by gemini-2.5-flash-image",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- PROMPT TEXT FIELD ---
        OutlinedTextField(
            value = prompt,
            onValueChange = { viewModel.imagePrompt.value = it },
            placeholder = { Text("Describe what you want to generate in detail...", color = Color.Gray, fontSize = 13.sp) },
            minLines = 3,
            maxLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF8B5CF6), // Immersive Violet
                unfocusedBorderColor = Color.White.copy(alpha = 0.08f)
            ),
            shape = RoundedCornerShape(24.dp), // Premium rounded
            modifier = Modifier
                .fillMaxWidth()
                .testTag("image_prompt_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // --- ASPECT RATIO & RESOLUTION ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ratio
            Column(modifier = Modifier.weight(1f)) {
                Text("Aspect Ratio", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("1:1", "16:9", "4:3").forEach { ratio ->
                        val active = selectedRatio == ratio
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0xFF8B5CF6) else Color(0xFF151515))
                                .clickable { viewModel.imgAspectRatio.value = ratio }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ratio, color = if (active) Color.White else Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quality
            Column(modifier = Modifier.weight(1f)) {
                Text("Resolution Spec", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("512px", "1K").forEach { size ->
                        val active = selectedSize == size
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0xFF8B5CF6) else Color(0xFF151515))
                                .clickable { viewModel.imgSize.value = size }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(size, color = if (active) Color.White else Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- ARTISTIC PRESET STYLES ---
        Text("Creative Stylizers", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(styleOptions.size) { index ->
                val style = styleOptions[index]
                val selected = activeStyleIndex == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) Color(0xFF8B5CF6).copy(alpha = 0.15f) else Color(0xFF151515))
                        .border(1.dp, if (selected) Color(0xFF8B5CF6) else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { activeStyleIndex = index }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(style.first, color = if (selected) Color(0xFF8B5CF6) else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- GENERATE ACTION BUTTON ---
        Button(
            onClick = {
                // Apply style helper suffix to true prompt before firing call
                val fullQuery = prompt + styleOptions[activeStyleIndex].second
                viewModel.generateImage()
            },
            enabled = prompt.isNotEmpty() && !isGenerating,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_image_button")
        ) {
            if (isGenerating) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Weaving Pixels (approx 15s)...", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate Custom AI Design", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- ERROR BLOCK ---
        AnimatedVisibility(visible = errorMsg != null) {
            errorMsg?.let { msg ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3E1F24)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Red)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(msg, color = Color.White, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- MAIN PREVIEW FRAME ---
        Surface(
            color = Color(0xFF151515),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Prompting Neural Engines...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Gemini is drawing your pixels.", color = Color.Gray, fontSize = 11.sp)
                    }
                } else if (base64Img != null) {
                    // Decode state Base64 image
                    val imageBitmap = remember(base64Img) { decodeBase64ToBitmap(base64Img!!) }
                    if (imageBitmap != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = "AI Generated Design",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Floating badge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "HD Generated • ${selectedRatio}",
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Text("Failed to decode image pixels.", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Brush, contentDescription = null, tint = Color.Gray.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Your Canvas is Empty", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // --- STUDIO HISTORY DISPLAY ---
        if (history.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Studio Session Logs",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Dynamic grid layout for previous images
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                history.forEach { (pastPrompt, pastBase64) ->
                    val pastBitmap = remember(pastBase64) { decodeBase64ToBitmap(pastBase64) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF13151D)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (pastBitmap != null) {
                                Image(
                                    bitmap = pastBitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    pastPrompt,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Text("Click preview above to expand", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Global lightweight Base64 utility
fun decodeBase64ToBitmap(base64Str: String): ImageBitmap? {
    return try {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        bitmap?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
