package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import kotlinx.coroutines.launch
import com.example.ui.theme.*

@Composable
fun ChatbotScreen(
    viewModel: HubViewModel,
    modifier: Modifier = Modifier
) {
    val chatHistory by viewModel.chatHistory.collectAsState()
    val chatInput by viewModel.chatInput.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val selectedModel by viewModel.chatbotModel.collectAsState()

    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var isModelMenuExpanded by remember { mutableStateOf(false) }

    // Scroll to bottom when new items enter the chat
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            coroutineScope.launch {
                lazyListState.animateScrollToItem(chatHistory.size - 1)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
    ) {
        // --- CHAT HEAD CONFIGURATION BAR ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0A0A))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Built-In AI Sandbox",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color.White
                )
                Text(
                    text = "Powered by Google Gemini Network",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Dropdown Switcher
                Box {
                    Button(
                        onClick = { isModelMenuExpanded = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("model_selector_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (selectedModel == "gemini-3.5-flash") "Gemini Flash" else "Gemini Pro",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8B5CF6)
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        }
                    }

                    DropdownMenu(
                        expanded = isModelMenuExpanded,
                        onDismissRequest = { isModelMenuExpanded = false },
                        modifier = Modifier.background(Color(0xFF151515))
                    ) {
                        DropdownMenuItem(
                            text = { Text("Gemini Flash (gemini-3.5-flash)", color = Color.White, fontSize = 12.sp) },
                            onClick = {
                                viewModel.chatbotModel.value = "gemini-3.5-flash"
                                isModelMenuExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Gemini Pro (gemini-3.1-pro-preview)", color = Color.White, fontSize = 12.sp) },
                            onClick = {
                                viewModel.chatbotModel.value = "gemini-3.1-pro-preview"
                                isModelMenuExpanded = false
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { viewModel.clearChatHistory() },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.03f), CircleShape)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Chat", tint = Color.Gray)
                }
            }
        }

        // --- CHAT LOG LIST ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (chatHistory.isEmpty()) {
                Surface(
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = null,
                            tint = Color(0xFF8B5CF6),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Renger AI Sandbox Chat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Koi bhi question puchiye! Code explain karwana, debugging, translation ya planning - sabhi sawalon ke jawab milenge yaha.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Hot Prompts suggestions
                        Text("Suggested queries:", fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        listOf(
                            "Flask server setup code likho line-by-line",
                            "React and Tailwind CSS button hover animation samjhao",
                            "Free AI video generators ki details alternative comparison list do"
                        ).forEach { suggested ->
                            Card(
                                onClick = { viewModel.chatInput.value = suggested },
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = suggested,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = lazyListState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(chatHistory) { message ->
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Prompt layout
                            Row(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(start = 48.dp)
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6366F1))),
                                        RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = message.userPrompt,
                                    color = Color.White,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Response layout
                            Row(
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .padding(end = 48.dp)
                                    .background(
                                        Color(0xFF151515),
                                        RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SmartToy,
                                            contentDescription = null,
                                            tint = Color(0xFF8B5CF6),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (message.model.contains("pro")) "Gemini Pro" else "Gemini Flash",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color(0xFF8B5CF6)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Render structured paragraphs or code highlight
                                    RenderChatMessage(
                                        text = message.aiResponse,
                                        onCopyCode = { code ->
                                            clipboardManager.setText(AnnotatedString(code))
                                            Toast.makeText(context, "Code copied to clipboard!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- LOADER ---
        AnimatedVisibility(visible = isChatLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color(0xFF8B5CF6), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI is writing...", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        // --- INPUT BOTTOM DASHBAR ---
        Surface(
            color = Color(0xFF0A0A0A),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { viewModel.chatInput.value = it },
                    placeholder = { Text("Ask anything locally in Hindi/English...", color = Color.Gray, fontSize = 13.sp) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8B5CF6),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text_field")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = { viewModel.sendChatMessage() },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF8B5CF6)),
                    enabled = chatInput.isNotEmpty() && !isChatLoading,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RenderChatMessage(
    text: String,
    onCopyCode: (String) -> Unit
) {
    // Detect code block boundaries ```
    val blocks = remember(text) { text.split("```") }

    if (blocks.size <= 1) {
        // Plain text
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    } else {
        // Text mixed with markdown blocks
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            blocks.forEachIndexed { index, block ->
                if (index % 2 == 1) { // Odd indexes represent fenced code blocks
                    val codeLines = block.trim().lines()
                    val language = codeLines.firstOrNull()?.trim() ?: "code"
                    val codeContent = if (codeLines.size > 1) codeLines.drop(1).joinToString("\n") else block

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0F11)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            // Syntax bar header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.03f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = language.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    fontFamily = FontFamily.Monospace
                                )
                                Row(
                                    modifier = Modifier.clickable { onCopyCode(codeContent) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Copy", color = Color(0xFF8B5CF6), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Code core
                            Text(
                                text = codeContent,
                                color = Color(0xFFE0E6ED),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth()
                            )
                        }
                    }
                } else {
                    // Normal text segment
                    if (block.isNotEmpty()) {
                        Text(
                            text = block,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
