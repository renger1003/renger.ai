package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Tool
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.LuxuryBg
import com.example.viewmodel.HubViewModel

enum class HubTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val tag: String) {
    EXPLORE("Explore", Icons.Default.Explore, "tab_explore"),
    CHAT("AI Chat", Icons.Default.SmartToy, "tab_chat"),
    IMAGE("AI Image", Icons.Default.Brush, "tab_image"),
    TEXT("Text Tools", Icons.Default.TextFields, "tab_text"),
    CODE("Code AI", Icons.Default.Code, "tab_code"),
    VOICE("Voice", Icons.Default.Mic, "tab_voice"),
    SAVED("My Hub", Icons.Default.Bookmark, "tab_saved")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize modern MVVM Architecture
                val viewModel: HubViewModel = viewModel()
                var currentTab by remember { mutableStateOf(HubTab.EXPLORE) }
                var activeDetailTool by remember { mutableStateOf<Tool?>(null) }

                // Handle system back press
                BackHandler(enabled = activeDetailTool != null) {
                    activeDetailTool = null
                }

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(LuxuryBg),
                    bottomBar = {
                        // Display navigation only if not zoomed into detail screen
                        if (activeDetailTool == null) {
                            RengerNavigationBar(
                                currentTab = currentTab,
                                onTabSelected = {
                                    currentTab = it
                                }
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets.safeDrawing // Safe Areas under notches
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LuxuryBg)
                            .padding(innerPadding)
                    ) {
                        // Routing Switcher Matrix
                        if (activeDetailTool != null) {
                            ToolDetailScreen(
                                tool = activeDetailTool!!,
                                viewModel = viewModel,
                                onBack = { activeDetailTool = null }
                            )
                        } else {
                            when (currentTab) {
                                HubTab.EXPLORE -> {
                                    DashboardScreen(
                                        viewModel = viewModel,
                                        onToolClick = { activeDetailTool = it }
                                    )
                                }
                                HubTab.CHAT -> {
                                    ChatbotScreen(viewModel = viewModel)
                                }
                                HubTab.IMAGE -> {
                                    ImageGeneratorScreen(viewModel = viewModel)
                                }
                                HubTab.TEXT -> {
                                    TextToolsScreen(viewModel = viewModel)
                                }
                                HubTab.CODE -> {
                                    CodeAssistantScreen(viewModel = viewModel)
                                }
                                HubTab.VOICE -> {
                                    VoiceToolsScreen()
                                }
                                HubTab.SAVED -> {
                                    BookmarksScreen(
                                        viewModel = viewModel,
                                        onToolClick = { activeDetailTool = it }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RengerNavigationBar(
    currentTab: HubTab,
    onTabSelected: (HubTab) -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFF0A0A0A),
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(Color(0xFF0A0A0A))
            .testTag("renger_bottom_navigation")
    ) {
        HubTab.values().forEach { tab ->
            val isSelected = currentTab == tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = tab.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color(0xFF8B5CF6),
                    indicatorColor = Color(0xFF8B5CF6).copy(alpha = 0.2f),
                    unselectedIconColor = Color(0xFF64748B),
                    unselectedTextColor = Color(0xFF64748B)
                ),
                modifier = Modifier.testTag(tab.tag)
            )
        }
    }
}
