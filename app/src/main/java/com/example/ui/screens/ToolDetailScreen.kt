package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Tool
import com.example.data.ToolDatabase
import com.example.viewmodel.HubViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolDetailScreen(
    tool: Tool,
    viewModel: HubViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedToolIds by viewModel.savedToolIds.collectAsState()
    val isBookmarked = savedToolIds.contains(tool.id)
    val context = LocalContext.current

    // Rating and user dynamic mock reviews inside LocalState
    var userRating by remember { mutableIntStateOf(0) }
    var reviewText by remember { mutableStateOf("") }
    val loggedReviews = remember {
        mutableStateListOf(
            Pair("Amit Sharma (Developer)", "Absolutely incredible context depth. Solves 90% of translation issues!"),
            Pair("Rohan Verma", "Free tiers are helpful, but speed slows down under rush-hours.")
        )
    }

    // Similar tools algorithm
    val similarTools = remember(tool) {
        ToolDatabase.tools.filter { it.category == tool.category && it.id != tool.id }.take(3)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(LuxuryBg)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // --- BACKBAR HEADER ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Text(
                    text = "Tool Specifications",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )

                IconButton(
                    onClick = { viewModel.toggleBookmark(tool.id) },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) Color(0xFF8B5CF6) else Color.White
                    )
                }
            }
        }

        // --- SPEC CARD OVERVIEW ---
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                    .padding(vertical = 12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    // Accent Symbol sphere
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(getCategoryColor(tool.category).copy(alpha = 0.08f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = getCategoryIconVector(tool.iconType),
                            contentDescription = null,
                            tint = getCategoryColor(tool.category),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = tool.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tool.category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = getCategoryColor(tool.category),
                            modifier = Modifier
                                .background(getCategoryColor(tool.category).copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )

                        Text(
                            text = tool.pricingModel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (tool.pricingModel == "Free") Color(0xFF10B981) else if (tool.pricingModel == "Freemium") Color(0xFF6366F1) else Color(0xFFEF4444),
                            modifier = Modifier
                                .background(
                                    (if (tool.pricingModel == "Free") Color(0xFF10B981) else if (tool.pricingModel == "Freemium") Color(0xFF6366F1) else Color(0xFFEF4444)).copy(alpha = 0.08f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = tool.description,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // "Open Tool" primary action button
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tool.websiteUrl))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("launch_tool_ext")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Text("Open Official Tool Website", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // --- PRICING MATRIX SECTION ---
        item {
            Text(
                text = "Free vs Paid Plan Comparison",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Free Row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Free Tier Features", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Aapko base model support, limited requests/day, aur moderate speeds milenge. Dynamic content creations require standard cooldown tokens.", color = Color.Gray, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.05f), thickness = 1.dp)

                    // Paid Row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Stars, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Premium Tier Upgrades (${tool.pricingModel})", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Unlocks high-priority response speeds, longer token text windows, full API connections, absolute model customizations, and HD generations.", color = Color.Gray, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }
            }
        }

        // --- USER REVIEWS LAB VIEW ---
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Community Star Review",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Dejiye apna rating:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { index ->
                            Icon(
                                imageVector = if (userRating >= index) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = null,
                                tint = if (userRating >= index) Color(0xFF8B5CF6) else Color.Gray,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { userRating = index }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        placeholder = { Text("Write your review in Hindi/English...", color = Color.Gray, fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF8B5CF6),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (reviewText.isNotEmpty() && userRating > 0) {
                                loggedReviews.add(0, Pair("You (Feedback)", reviewText))
                                reviewText = ""
                                userRating = 0
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6).copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Post Review", color = Color(0xFF8B5CF6), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // List existing reviews
                    loggedReviews.forEach { (reviewer, text) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(reviewer, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                            }
                            Text(text, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, modifier = Modifier.padding(start = 22.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }

        // --- ALTERNATIVES COMPILATION ---
        if (similarTools.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Alternative AI Tools",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            items(similarTools) { sim ->
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151515)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
                        .clickable { onBack(); viewModel.searchQuery.value = sim.name } // Swap tools
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {}) {
                            Icon(
                                getCategoryIconVector(sim.iconType),
                                contentDescription = null,
                                tint = getCategoryColor(sim.category)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sim.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            Text(sim.description, color = Color.Gray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}
