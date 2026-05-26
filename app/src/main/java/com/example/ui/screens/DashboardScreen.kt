package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Tool
import com.example.viewmodel.HubViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: HubViewModel,
    onToolClick: (Tool) -> Unit,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedPricing by viewModel.selectedPricing.collectAsState()
    val selectedSorting by viewModel.selectedSorting.collectAsState()
    val filteredTools by viewModel.filteredTools.collectAsState()
    val savedToolIds by viewModel.savedToolIds.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg) // Immersive Deep Black base
            .padding(horizontal = 16.dp)
    ) {
        // --- PROMINENT IMMERSIVE HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI TOOLS HUB",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                    color = Color(0xFFA78BFA) // Violet-400
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "rengerai.com",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                        .testTag("filter_toggle_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter",
                        tint = if (showFilters || selectedPricing != "All" || selectedSorting != "Popularity") Color(0xFF8B5CF6) else Color.White
                    )
                }

                // JD User Avatar Badge from the design HTML espec
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF7C3AED), Color(0xFF4F46E5)) // from-violet-600 to-indigo-600
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "JD",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // --- HERO SEARCH BAR ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("Search 50+ AI tools...", color = Color(0xFF64748B), fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B)) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF64748B))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp), // Pill layout
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF151515),
                unfocusedContainerColor = Color(0xFF151515),
                focusedBorderColor = Color(0xFF8B5CF6),
                unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .testTag("hero_search_input")
        )

        // --- EXPANDABLE FILTERS DRAWER ---
        AnimatedVisibility(
            visible = showFilters,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161920)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Filter & Sort options", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Pricing filter selector
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pricing Plan", fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            val pricingOptions = listOf("All", "Free", "Freemium", "Paid")
                            var priceExpanded by remember { mutableStateOf(false) }
                            Box {
                                Button(
                                    onClick = { priceExpanded = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Text(selectedPricing, color = Color.White, fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                                DropdownMenu(
                                    expanded = priceExpanded,
                                    onDismissRequest = { priceExpanded = false },
                                    modifier = Modifier.background(Color(0xFF161920))
                                ) {
                                    pricingOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, color = Color.White) },
                                            onClick = {
                                                viewModel.selectedPricing.value = option
                                                priceExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Sorting selector
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sort By", fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            val sortOptions = listOf("Popularity", "Rating", "Name")
                            var sortExpanded by remember { mutableStateOf(false) }
                            Box {
                                Button(
                                    onClick = { sortExpanded = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                        Text(selectedSorting, color = Color.White, fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                                DropdownMenu(
                                    expanded = sortExpanded,
                                    onDismissRequest = { sortExpanded = false },
                                    modifier = Modifier.background(Color(0xFF161920))
                                ) {
                                    sortOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, color = Color.White) },
                                            onClick = {
                                                viewModel.selectedSorting.value = option
                                                sortExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- DYNAMIC HORIZONTAL CATEGORY BAR ---
        val categories = remember { listOf("All") + com.example.data.ToolDatabase.categories }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { cat ->
                val isSelected = (selectedCategory == cat)
                val bgBrush = if (isSelected) {
                    Brush.horizontalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF1A1A1A)))
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp)) // Pill Button
                        .background(bgBrush)
                        .clickable { viewModel.selectedCategory.value = cat }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("category_pill_$cat")
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.White else Color(0xFF94A3B8),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // --- SUBTITLE TRENDS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (searchQuery.isNotEmpty() || selectedCategory != "All") "Filtered Tools (${filteredTools.size})" else "Featured AI Tools",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (filteredTools.isNotEmpty()) {
                Text(
                    text = "${filteredTools.size} items",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- MASTER TOOLS LIST/GRID ---
        if (filteredTools.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SentimentDissatisfied,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aapke filter matching koi tools nahi mile.",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Try clearing queries or bookmark custom tools!",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("tools_lazy_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredTools) { tool ->
                    ToolItemCard(
                        tool = tool,
                        isBookmarked = savedToolIds.contains(tool.id),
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolItemCard(
    tool: Tool,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onCardClick: () -> Unit,
    onOpenUrl: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF151515)),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.05f), shape = RoundedCornerShape(24.dp))
            .testTag("tool_card_${tool.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Icon, Name + ratings, and bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Circular icon representer
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIconVector(tool.iconType),
                        contentDescription = null,
                        tint = getCategoryColor(tool.category),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tool.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        // Rating star indicator
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${tool.rating}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Category Badge
                        Text(
                            text = tool.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = getCategoryColor(tool.category),
                            modifier = Modifier
                                .background(getCategoryColor(tool.category).copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        // Pricing badge
                        Text(
                            text = tool.pricingModel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tool.pricingModel == "Free") Color(0xFF10B981) else if (tool.pricingModel == "Freemium") Color(0xFF6366F1) else Color(0xFFEF4444),
                            modifier = Modifier
                                .background(
                                    (if (tool.pricingModel == "Free") Color(0xFF10B981) else if (tool.pricingModel == "Freemium") Color(0xFF6366F1) else Color(0xFFEF4444)).copy(alpha = 0.08f),
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Bookmark Icon Toggle
                IconButton(onClick = onBookmarkToggle) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) Color(0xFF8B5CF6) else Color.Gray,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Body: description
            Text(
                text = tool.description,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Footer: tags chips & run triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Horizontal chips tags (Max 2)
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    maxItemsInEachRow = 3
                ) {
                    tool.tags.take(2).forEach { tag ->
                        Text(
                            text = "#$tag",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.4f),
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.02f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Launch external web icon button
                Button(
                    onClick = onOpenUrl,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6).copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Open", color = Color(0xFF8B5CF6), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color(0xFF8B5CF6), modifier = Modifier.size(10.dp))
                    }
                }
            }
        }
    }
}

// Helpers for thematic UI colors & vectors
fun getCategoryIconVector(iconType: String): ImageVector {
    return when (iconType) {
        "chat" -> Icons.Default.ChatBubble
        "image" -> Icons.Default.Brush
        "code" -> Icons.Default.Code
        "text" -> Icons.Default.Edit
        "audio" -> Icons.Default.VolumeUp
        "video" -> Icons.Default.Videocam
        "search" -> Icons.Default.Search
        "translate" -> Icons.Default.Translate
        "doc" -> Icons.Default.Description
        else -> Icons.Default.Memory
    }
}

fun getCategoryColor(category: String): Color {
    return when (category) {
        "Chatbots" -> Color(0xFF8B5CF6) // Immersive Violet
        "Image Gen" -> Color(0xFFEC4899) // Hot Pink
        "Code Assistant" -> Color(0xFF6366F1) // Immersive Indigo
        "Writing & Text" -> Color(0xFFF59E0B) // Neon Amber
        "Voice & Audio" -> Color(0xFFD946EF) // Orchid Purple
        "Video Tools" -> Color(0xFFF43F5E) // Bright Coral/rose
        "Productivity" -> Color(0xFF10B981) // Lime / Emerald Green
        "Research & SEO" -> Color(0xFF14B8A6) // Spring Green / Teal
        "PDF & Docs" -> Color(0xFF8B5CF6) // Deep Purple indigo
        else -> Color(0xFF64748B) // Blue Grey / Slate
    }
}
