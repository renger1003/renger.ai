package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.example.ui.theme.*

@Composable
fun VoiceToolsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var textToSpeak by remember { mutableStateOf("Welcome to Renger AI Tools Hub. Translate and synthesize models instantly!") }
    var selectedLanguage by remember { mutableStateOf("US English") }

    // TTS Local Instance
    var isTtsInitialized by remember { mutableStateOf(false) }
    var textToSpeechInstance by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(Unit) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsInitialized = true
            }
        }
        textToSpeechInstance = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    // Voice Recorder States
    var isListening by remember { mutableStateOf(false) }
    var transcriptResult by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- TITLE ---
        Text(
            text = "AI Voice Studio",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = Color.White
        )
        Text(
            text = "Text-to-Speech synthesizer & voice recognition logs",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- TTS COMPONENT CARD ---
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = PurpleOrchid)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Text-To-Speech Synthesizer", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = textToSpeak,
                    onValueChange = { textToSpeak = it },
                    label = { Text("Words to Synthesize", color = Color(0xFF64748B)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = PurpleOrchid,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                        focusedContainerColor = LuxuryBg,
                        unfocusedContainerColor = LuxuryBg
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Accents selector
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("US English", "UK English", "Hindi Accent").forEach { lang ->
                            val active = selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) PurpleOrchid.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f))
                                    .border(1.dp, if (active) PurpleOrchid else Color.Transparent, RoundedCornerShape(8.dp))
                                    .clickable { selectedLanguage = lang }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(lang, color = if (active) PurpleOrchid else Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // READ BUTTON
                    IconButton(
                        onClick = {
                            if (isTtsInitialized) {
                                val instance = textToSpeechInstance
                                if (instance != null) {
                                    instance.language = when (selectedLanguage) {
                                        "UK English" -> Locale.UK
                                        "Hindi Accent" -> Locale("hi", "IN")
                                        else -> Locale.US
                                    }
                                    instance.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, null)
                                }
                            } else {
                                Toast.makeText(context, "Initializing on-device speech engine...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = PurpleOrchid),
                        modifier = Modifier.testTag("tts_speak_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play Audio", tint = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- STT RECORDING GRAPHICS ---
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFFEF4444))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Speech Recognition Logs", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Microphone button
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(if (isListening) Color(0xFFEF4444).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f))
                        .border(1.dp, if (isListening) Color(0xFFEF4444) else Color.White.copy(alpha = 0.05f), CircleShape)
                        .clickable {
                            isListening = !isListening
                            if (isListening) {
                                transcriptResult = "Listening to your accent..."
                            } else {
                                transcriptResult = "Welcome to Renger AI Hub, thank you for designing."
                            }
                        }
                        .testTag("mic_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Pause else Icons.Default.Mic,
                        contentDescription = "Hold mic",
                        tint = if (isListening) Color(0xFFEF4444) else Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isListening) "Tap to pause speech recorder" else "Click microphone to start transcribing",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(18.dp))

                // STT Result
                Surface(
                    color = LuxuryBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = transcriptResult.ifEmpty { "Transcript log text will output here dynamically..." },
                            color = if (transcriptResult.isNotEmpty()) Color.White else Color(0xFF64748B),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
