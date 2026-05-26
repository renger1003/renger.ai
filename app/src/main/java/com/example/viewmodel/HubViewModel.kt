package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Repository
import com.example.data.Tool
import com.example.data.local.CustomToolEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class HubViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = Repository(application)

    // === DIRECTORY SEARCH & FILTER STATE ===
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val selectedPricing = MutableStateFlow("All") // "All", "Free", "Freemium", "Paid"
    val selectedSorting = MutableStateFlow("Popularity") // "Popularity", "Rating", "Name"

    // Bookmarks and Custom Tools from Room
    val savedToolIds: StateFlow<Set<String>> = repository.getSavedToolsFlow()
        .map { entities -> entities.map { it.toolId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val customTools: StateFlow<List<CustomToolEntity>> = repository.getCustomToolsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined filtered tools (static + custom database additions)
    val filteredTools: StateFlow<List<Tool>> = combine(
        searchQuery,
        selectedCategory,
        selectedPricing,
        selectedSorting,
        customTools
    ) { query, category, pricing, sorting, customList ->
        // Map custom entities into standard Tool objects for seamless directory rendering
        val mappedCustoms = customList.map { entity ->
            Tool(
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
        }

        val allAvailableTools = repository.getStaticTools() + mappedCustoms

        var result = allAvailableTools

        // Apply Search Query Filter (name, tag, description)
        if (query.isNotEmpty()) {
            val q = query.lowercase().trim()
            result = result.filter { tool ->
                tool.name.lowercase().contains(q) ||
                        tool.description.lowercase().contains(q) ||
                        tool.tags.any { it.lowercase().contains(q) } ||
                        tool.category.lowercase().contains(q)
            }
        }

        // Apply Category Selection Filter
        if (category != "All") {
            result = result.filter { it.category.equals(category, ignoreCase = true) }
        }

        // Apply Pricing Tier Filter
        if (pricing != "All") {
            result = result.filter { it.pricingModel.equals(pricing, ignoreCase = true) }
        }

        // Apply Sorting Strategy
        result = when (sorting) {
            "Rating" -> result.sortedByDescending { it.rating }
            "Name" -> result.sortedBy { it.name }
            else -> result.sortedByDescending { it.rating } // "Popularity" default maps to rating density
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getStaticTools())

    // Bookmarks Action
    fun toggleBookmark(toolId: String) {
        viewModelScope.launch {
            repository.toggleBookmark(toolId)
        }
    }

    // Custom Tool Action
    fun addCustomTool(
        name: String,
        description: String,
        category: String,
        url: String,
        pricing: String
    ) {
        viewModelScope.launch {
            val entity = CustomToolEntity(
                id = "custom_" + UUID.randomUUID().toString().take(6),
                name = name,
                description = description,
                category = category,
                websiteUrl = url.ifEmpty { "https://google.com" },
                pricingModel = pricing,
                rating = 4.5f,
                iconType = "brain",
                tagsCsv = "Community, Custom"
            )
            repository.addCustomTool(entity)
        }
    }

    fun deleteCustomTool(id: String) {
        viewModelScope.launch {
            repository.deleteCustomTool(id)
        }
    }

    // === LIVE CHATBOT STATE ===
    val chatbotModel = MutableStateFlow("gemini-3.5-flash") // Default task model
    val chatHistory = repository.getChatHistoryFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatInput = MutableStateFlow("")
    val isChatLoading = MutableStateFlow(false)
    val chatError = MutableStateFlow<String?>(null)

    fun sendChatMessage() {
        val prompt = chatInput.value.trim()
        if (prompt.isEmpty() || isChatLoading.value) return

        chatInput.value = ""
        isChatLoading.value = true
        chatError.value = null

        viewModelScope.launch {
            // First log the query locally so the user instantly sees what they wrote
            repository.addChatRecord(chatbotModel.value, prompt, "Generating live response...")

            // Feed model context
            val model = chatbotModel.value
            val response = repository.generateTextResponse(
                model = model,
                prompt = prompt,
                systemInstruction = "You are 'Renger AI Code & Tools Hub Assistant'. Answer in precise and elegant styling. Write code chunks cleanly in markdown."
            )

            // Overwrite placeholder or update list with true AI generated summary
            repository.addChatRecord(model, prompt, response)
            isChatLoading.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // === IMAGE GENERATOR STATE ===
    val imagePrompt = MutableStateFlow("")
    val imgAspectRatio = MutableStateFlow("1:1")
    val imgSize = MutableStateFlow("512px") // Desktop preview friendly
    val isImgGenerating = MutableStateFlow(false)
    val generatedImageBase64 = MutableStateFlow<String?>(null)
    val imageGenHistory = MutableStateFlow<List<Pair<String, String>>>(emptyList()) // Pair of Prompt to Base64 String
    val imageError = MutableStateFlow<String?>(null)

    fun generateImage() {
        val prompt = imagePrompt.value.trim()
        if (prompt.isEmpty() || isImgGenerating.value) return

        isImgGenerating.value = true
        generatedImageBase64.value = null
        imageError.value = null

        viewModelScope.launch {
            val base64Result = repository.generateImageBase64(
                prompt = prompt,
                aspectRatio = imgAspectRatio.value,
                imageSize = imgSize.value
            )

            isImgGenerating.value = false
            if (base64Result.startsWith("ERROR_")) {
                imageError.value = when (base64Result) {
                    "ERROR_KEY_MISSING" -> "API Configuration Error: Gemini API key has not been configured in your Secrets panel."
                    "ERROR_NO_IMAGE" -> "No image content was returned by the AI model. Try refining your prompt details."
                    else -> "Generation Failure: ${base64Result.removePrefix("ERROR_NET_CALL: ")}"
                }
            } else {
                generatedImageBase64.value = base64Result
                // Add to history
                imageGenHistory.value = listOf(Pair(prompt, base64Result)) + imageGenHistory.value
            }
        }
    }

    // === AI BUILT-IN TEXT TOOLS STATE ===
    val textInput = MutableStateFlow("")
    val textOutput = MutableStateFlow("")
    val textAction = MutableStateFlow("Summarize") // "Summarize", "Paraphrase", "Grammar Check", "Translate"
    val translateToLang = MutableStateFlow("Hindi")
    val isTextToolLoading = MutableStateFlow(false)

    fun executeTextTool() {
        val input = textInput.value.trim()
        if (input.isEmpty() || isTextToolLoading.value) return

        isTextToolLoading.value = true
        textOutput.value = "Processing text under Gemini models..."

        viewModelScope.launch {
            val systemContext = "You are a specialized text transformer. Output ONLY the resulting transformed text. Do not explain your changes or add meta narrative."
            val instructionPrompt = when (textAction.value) {
                "Summarize" -> "Summarize the following text accurately into elegant high-level bullet points: \n\n$input"
                "Paraphrase" -> "Paraphrase and rewrite the following text beautifully to improve vocabulary density and punchiness while preserving exact core meaning: \n\n$input"
                "Grammar Check" -> "Review the following text for grammar, layout flow, and punctuation. Return the corrected text with edits applied directly, highlighting corrections ONLY if they fix critical grammatical bugs: \n\n$input"
                "Translate" -> "Translate the following text accurately and idiomatically into ${translateToLang.value}: \n\n$input"
                else -> "Summarize: \n\n$input"
            }

            val response = repository.generateTextResponse(
                model = "gemini-3.5-flash",
                prompt = instructionPrompt,
                systemInstruction = systemContext
            )

            textOutput.value = response
            isTextToolLoading.value = false
        }
    }

    // === CODE ASSISTANT STATE ===
    val codeInput = MutableStateFlow("def calculate_factorial(n):\n    if n == 0: return 1\n    return n * calculate_factorial(n-1)")
    val codeOutput = MutableStateFlow("")
    val codeLang = MutableStateFlow("Python")
    val isCodeLoading = MutableStateFlow(false)

    fun executeCodeAction(actionType: String) { // "Explain", "Debug", "Generate"
        val code = codeInput.value.trim()
        if (code.isEmpty() || isCodeLoading.value) return

        isCodeLoading.value = true
        codeOutput.value = "Analyzing syntax schemas with Gemini, please hover..."

        viewModelScope.launch {
            val instruction = when (actionType) {
                "Explain" -> "Analyze the following $codeLang code. Explain its logical steps, run complexity (Big O), and suggest performance micro-optimizations. Code:\n\n$code"
                "Debug" -> "Identify any hidden bugs, memory leaks, performance bottlenecks, or syntactical issues in the following $codeLang code. Output the debugged, fixed code in markdown first, followed by a summary of fixes. Code:\n\n$code"
                "Generate" -> "You are an expert compiler. Write high-quality, fully commented $codeLang code that fulfills this prompt: \n\n$code"
                else -> "Explain code:\n\n$code"
            }

            val response = repository.generateTextResponse(
                model = "gemini-3.1-pro-preview", // Use Pro preview for complex coding tasks!
                prompt = instruction,
                systemInstruction = "You are an expert software architect. Format all code snippets cleanly in markdown code blocks."
            )

            codeOutput.value = response
            isCodeLoading.value = false
        }
    }
}
