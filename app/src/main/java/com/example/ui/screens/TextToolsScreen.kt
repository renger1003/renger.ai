package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.HubViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TextToolsScreen(
    viewModel: HubViewModel,
    modifier: Modifier = Modifier
) {
    val textInput by viewModel.textInput.collectAsState()
    val textOutput by viewModel.textOutput.collectAsState()
    val activeAction by viewModel.textAction.collectAsState()
    val selectedLang by viewModel.translateToLang.collectAsState()
    val isLoading by viewModel.isTextToolLoading.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val wordCount = remember(textInput) {
        if (textInput.isBlank()) 0 else textInput.trim().split("\\s+".toRegex()).size
    }

    val actions = listOf("Summarize", "Paraphrase", "Grammar Check", "Translate")
    val languages = listOf("Hindi", "Spanish", "French", "German", "Japanese", "Arabic", "Russian", "Portuguese")
    var langMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- TITLE ---
        Text(
            text = "AI Text Workspace",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = Color.White
        )
        Text(
            text = "Transformers for summary, rewords and translator models",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- ACTION PILOT SELECTOR ---
        Text("Select AI Text Operation", fontSize = 11.sp, color = Color(0xFF64748B))
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            actions.forEach { action ->
                val active = activeAction == action
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ImmersiveViolet.copy(alpha = 0.15f) else SurfaceCard)
                        .border(
                            1.dp,
                            if (active) ImmersiveViolet else Color.White.copy(alpha = 0.05f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { viewModel.textAction.value = action }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("text_action_$action")
                ) {
                    Text(action, color = if (active) ImmersiveViolet else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- CONDITIONAL TRANSLATION DROPDOWN ---
        if (activeAction == "Translate") {
            Text("Target Translation Language", fontSize = 11.sp, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { langMenuExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Destination: $selectedLang", color = Color.White, fontSize = 13.sp)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                    }
                }

                DropdownMenu(
                    expanded = langMenuExpanded,
                    onDismissRequest = { langMenuExpanded = false },
                    modifier = Modifier.background(SurfaceCard)
                ) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang, color = Color.White, fontSize = 12.sp) },
                            onClick = {
                                viewModel.translateToLang.value = lang
                                langMenuExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // --- INPUT GRID BOX ---
        OutlinedTextField(
            value = textInput,
            onValueChange = { viewModel.textInput.value = it },
            placeholder = { Text("Paste your raw English words here...", color = Color.Gray, fontSize = 13.sp) },
            minLines = 4,
            maxLines = 10,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = ImmersiveViolet,
                unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("text_tool_input")
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("$wordCount words", fontSize = 11.sp, color = Color(0xFF64748B))
            if (textInput.isNotEmpty()) {
                Text(
                    "Clear",
                    fontSize = 11.sp,
                    color = Color(0xFFEF4444),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { viewModel.textInput.value = "" }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- TRIGGER BUTTON ---
        Button(
            onClick = { viewModel.executeTextTool() },
            enabled = textInput.isNotEmpty() && !isLoading,
            colors = ButtonDefaults.buttonColors(containerColor = ImmersiveViolet, disabledContainerColor = ImmersiveViolet.copy(alpha = 0.3f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("execute_text_tool_button")
        ) {
            if (isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Transforming copy...", color = Color.White)
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FlipCameraAndroid, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply AI Model", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- RES RESULT CONTAINER ---
        Text("AI Generation Result", fontSize = 11.sp, color = Color(0xFF64748B))
        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header of result (Copy tool)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (textOutput.isNotEmpty() && !textOutput.startsWith("Processing")) Color(0xFF10B981) else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Active Output", fontSize = 11.sp, color = Color(0xFF64748B))
                    }

                    if (textOutput.isNotEmpty() && !textOutput.startsWith("Processing")) {
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(textOutput))
                                Toast.makeText(context, "Text copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = ImmersiveViolet, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (textOutput.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aapka result yaha load hoga.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Text(
                        text = textOutput,
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
