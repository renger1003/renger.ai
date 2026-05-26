package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.HubViewModel
import com.example.ui.theme.*

@Composable
fun CodeAssistantScreen(
    viewModel: HubViewModel,
    modifier: Modifier = Modifier
) {
    val codeInput by viewModel.codeInput.collectAsState()
    val codeOutput by viewModel.codeOutput.collectAsState()
    val selectedLang by viewModel.codeLang.collectAsState()
    val isLoading by viewModel.isCodeLoading.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val languages = listOf("Python", "JavaScript", "Kotlin", "Java", "C++", "HTML/CSS", "Rust")
    var langMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- HEADER ---
        Text(
            text = "AI Developer Engine",
            fontWeight = FontWeight.Black,
            fontSize = 24.sp,
            color = Color.White
        )
        Text(
            text = "Powered by gemini-3.1-pro-preview (Code Spec)",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- PLATFORM PARAM BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Code Editor Deck", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)

            // Language picker dropdown selection
            Box {
                Button(
                    onClick = { langMenuExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF151515)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(32.dp).testTag("code_lang_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedLang, color = Color(0xFF8B5CF6), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }

                DropdownMenu(
                    expanded = langMenuExpanded,
                    onDismissRequest = { langMenuExpanded = false },
                    modifier = Modifier.background(Color(0xFF151515))
                ) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang, color = Color.White, fontSize = 12.sp) },
                            onClick = {
                                viewModel.codeLang.value = lang
                                langMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // --- EDITOR CANVAS MOCK (MONACO STYLE) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0F0F11)) // Deep code layout back
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Editor panel tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF151515))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFFF5252)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFFFB300)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFF00E676)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("renger_editor.${selectedLang.take(3).lowercase()}", color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }

                    if (codeInput.isNotEmpty()) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Clear",
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { viewModel.codeInput.value = "" }
                        )
                    }
                }

                // Code Input core
                Box(modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp)) {
                    BasicTextField(
                        value = codeInput,
                        onValueChange = { viewModel.codeInput.value = it },
                        textStyle = LocalTextStyle.current.copy(
                            color = Color(0xFFA6E22E), // Monokai bright green codes
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .testTag("code_editor_input")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- DEV OPERATION DECKS (TRIGGERS) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // EXPLAIN
            Button(
                onClick = { viewModel.executeCodeAction("Explain") },
                enabled = codeInput.isNotEmpty() && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF151515)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .testTag("code_action_explain")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.HelpOutline, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Explain", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
				}
            }

            // REPAIR DEBUG
            Button(
                onClick = { viewModel.executeCodeAction("Debug") },
                enabled = codeInput.isNotEmpty() && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF151515)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .testTag("code_action_debug")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.BugReport, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Fix Bugs", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // GENERATE NEW
            Button(
                onClick = { viewModel.executeCodeAction("Generate") },
                enabled = codeInput.isNotEmpty() && !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF151515)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .testTag("code_action_generate")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Write Code", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- EXPLAIN / ANALYZER COMPILATION ---
        Text("AI Generation Output", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            color = Color(0xFF151515),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header tool controls
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            color = if (isLoading) Color(0xFF8B5CF6) else Color.Gray,
                            strokeWidth = 1.5.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isLoading) "Synthesizing algorithm..." else "Standby analysis state", fontSize = 11.sp, color = Color.Gray)
                    }

                    if (codeOutput.isNotEmpty() && !codeOutput.startsWith("Analyzing")) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                clipboardManager.setText(AnnotatedString(codeOutput))
                                Toast.makeText(context, "Explanation copied!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Output", color = Color(0xFF8B5CF6), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (codeOutput.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AI output and comments will render here.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    // Reuse the premium multi-paragraph code parser!
                    RenderChatMessage(
                        text = codeOutput,
                        onCopyCode = { chunk ->
                            clipboardManager.setText(AnnotatedString(chunk))
                            Toast.makeText(context, "Code snippet copied!", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}
