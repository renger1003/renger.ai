package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.Tool
import com.example.data.ToolDatabase
import com.example.viewmodel.HubViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookmarksScreen(
    viewModel: HubViewModel,
    onToolClick: (Tool) -> Unit,
    modifier: Modifier = Modifier
) {
    val savedIds by viewModel.savedToolIds.collectAsState()
    val customList by viewModel.customTools.collectAsState()

    // Filter bookmarked tools from master static list
    val bookmarkedTools = remember(savedIds) {
        ToolDatabase.tools.filter { savedIds.contains(it.id) }
    }

    var showAddCustomDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .padding(horizontal = 16.dp)
    ) {
        // --- HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "My Personal Hub",
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Text(
                    text = "Saved bookmarks & custom tool directory additions",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }

            IconButton(
                onClick = { showAddCustomDialog = true },
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF8B5CF6).copy(alpha = 0.15f)),
                modifier = Modifier.testTag("add_custom_tool_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add custom tool", tint = Color(0xFF8B5CF6))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- CUSTOM COMMUNITY CONSTRUCTORS DIALOG ---
        if (showAddCustomDialog) {
            var inputName by remember { mutableStateOf("") }
            var inputDesc by remember { mutableStateOf("") }
            var inputUrl by remember { mutableStateOf("") }
            var selectedCategory by remember { mutableStateOf("Chatbots") }
            var selectedPricing by remember { mutableStateOf("Free") }
            var catMenuExpanded by remember { mutableStateOf(false) }
            var priceMenuExpanded by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showAddCustomDialog = false },
                containerColor = Color(0xFF151515),
                title = { Text("Add Custom AI Tool", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = inputName,
                            onValueChange = { inputName = it },
                            label = { Text("Tool Name", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFF8B5CF6), unfocusedBorderColor = Color.White.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = inputDesc,
                            onValueChange = { inputDesc = it },
                            label = { Text("Short Description", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFF8B5CF6), unfocusedBorderColor = Color.White.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = inputUrl,
                            onValueChange = { inputUrl = it },
                            label = { Text("Website URL", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFF8B5CF6), unfocusedBorderColor = Color.White.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Category Dropdown Selection
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { catMenuExpanded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Category: $selectedCategory", color = Color.White, fontSize = 12.sp)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }
                            DropdownMenu(
                                expanded = catMenuExpanded,
                                onDismissRequest = { catMenuExpanded = false },
                                modifier = Modifier.background(Color(0xFF151515))
                            ) {
                                ToolDatabase.categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat, color = Color.White, fontSize = 12.sp) },
                                        onClick = {
                                            selectedCategory = cat
                                            catMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Pricing Dropdown Selection
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { priceMenuExpanded = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Pricing Plan: $selectedPricing", color = Color.White, fontSize = 12.sp)
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray)
                                }
                            }
                            DropdownMenu(
                                expanded = priceMenuExpanded,
                                onDismissRequest = { priceMenuExpanded = false },
                                modifier = Modifier.background(Color(0xFF151515))
                            ) {
                                listOf("Free", "Freemium", "Paid").forEach { plan ->
                                    DropdownMenuItem(
                                        text = { Text(plan, color = Color.White, fontSize = 12.sp) },
                                        onClick = {
                                            selectedPricing = plan
                                            priceMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (inputName.isNotEmpty() && inputDesc.isNotEmpty()) {
                                viewModel.addCustomTool(
                                    name = inputName,
                                    description = inputDesc,
                                    category = selectedCategory,
                                    url = inputUrl,
                                    pricing = selectedPricing
                                )
                                showAddCustomDialog = false
                                Toast.makeText(context, "Community tool added!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                    ) {
                        Text("Save Tool", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddCustomDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // --- CUSTOM TOOLS LIST SECTION ---
            if (customList.isNotEmpty()) {
                item {
                    Text(
                        text = "Your Added Tools (${customList.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(customList) { entity ->
                    // Map Custom Entity to Tool domain model
                    val mappedTool = Tool(
                        id = entity.id,
                        name = entity.name,
                        description = entity.description,
                        category = entity.category,
                        websiteUrl = entity.websiteUrl,
                        pricingModel = entity.pricingModel,
                        rating = entity.rating,
                        iconType = entity.iconType,
                        tags = entity.tagsCsv.split(",").map { it.trim() }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            ToolItemCard(
                                tool = mappedTool,
                                isBookmarked = savedIds.contains(entity.id),
                                onBookmarkToggle = { viewModel.toggleBookmark(entity.id) },
                                onCardClick = { onToolClick(mappedTool) },
                                onOpenUrl = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(mappedTool.websiteUrl))
                                    context.startActivity(intent)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Delete button
                        IconButton(
                            onClick = { viewModel.deleteCustomTool(entity.id) },
                            modifier = Modifier.background(Color.White.copy(alpha = 0.03f), CircleShape)
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Delete custom", tint = Color.Red.copy(alpha = 0.6f))
                        }
                    }
                }
            }

            // --- BOOKMARKS MASTER SECTION ---
            item {
                Text(
                    text = "Bookmarked Portals (${bookmarkedTools.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (bookmarkedTools.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .background(Color(0xFF151515), RoundedCornerShape(24.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Abhi tak koi portal bookmark nahi hua.", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                items(bookmarkedTools) { tool ->
                    ToolItemCard(
                        tool = tool,
                        isBookmarked = true,
                        onBookmarkToggle = { viewModel.toggleBookmark(tool.id) },
                        onCardClick = { onToolClick(tool) },
                        onOpenUrl = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tool.websiteUrl))
                            context.startActivity(intent)
                        }
                    )
                }
            }
        }
    }
}
