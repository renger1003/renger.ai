package com.example.data

data class Tool(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val websiteUrl: String,
    val pricingModel: String, // "Free", "Freemium", "Paid"
    val rating: Float,
    val iconType: String, // "chat", "image", "code", "text", "audio", "video", "search", "translate", "doc", "brain"
    val tags: List<String>
)

object ToolDatabase {
    val categories = listOf(
        "Chatbots",
        "Image Gen",
        "Code Assistant",
        "Productivity",
        "Writing & Text",
        "Voice & Audio",
        "Video Tools",
        "Research & SEO",
        "PDF & Docs",
        "Translators"
    )

    val tools = listOf(
        // === CHATBOTS ===
        Tool(
            id = "gemini",
            name = "Google Gemini",
            description = "Google's conversational AI model family, featuring ultra-long text context windows and exceptional native multimodal processing.",
            category = "Chatbots",
            websiteUrl = "https://gemini.google.com",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "chat",
            tags = listOf("Google", "Multimodal", "Free Tier", "Long Context")
        ),
        Tool(
            id = "chatgpt",
            name = "OpenAI ChatGPT",
            description = "The pioneer conversational AI. Excellent for coding, storytelling, structuring raw thoughts, and broad multi-turn chats.",
            category = "Chatbots",
            websiteUrl = "https://chatgpt.com",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "chat",
            tags = listOf("OpenAI", "Popular", "GPT-4o", "Voice Mode")
        ),
        Tool(
            id = "claude",
            name = "Anthropic Claude",
            description = "Highly sophisticated chat model known for precision, nuanced coding, logical reasoning, and a professional, humane tone.",
            category = "Chatbots",
            websiteUrl = "https://claude.ai",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "chat",
            tags = listOf("Anthropic", "Coding", "Writing", "High Quality")
        ),
        Tool(
            id = "grok",
            name = "xAI Grok",
            description = "Conversational chat agent with real-time news access on X, witty responses, and playful, unrestricted outputs.",
            category = "Chatbots",
            websiteUrl = "https://x.ai",
            pricingModel = "Paid",
            rating = 4.3f,
            iconType = "chat",
            tags = listOf("xAI", "Real-time", "Uncensored", "Social")
        ),
        Tool(
            id = "pi",
            name = "Inflection Pi",
            description = "An exceptionally supportive and highly empathetic conversational partner designed to act as a personal sounding board.",
            category = "Chatbots",
            websiteUrl = "https://pi.ai",
            pricingModel = "Free",
            rating = 4.6f,
            iconType = "chat",
            tags = listOf("Empathetic", "Coaching", "Friendly")
        ),

        // === IMAGE GENERATION ===
        Tool(
            id = "midjourney",
            name = "Midjourney",
            description = "Acclaimed artistic image engine that translates detailed textual prompts into cinematic, photographic, and paint-like visuals.",
            category = "Image Gen",
            websiteUrl = "https://midjourney.com",
            pricingModel = "Paid",
            rating = 4.9f,
            iconType = "image",
            tags = listOf("Artistic", "Photorealistic", "Discord", "Premium")
        ),
        Tool(
            id = "stable_diffusion",
            name = "Stable Diffusion XL",
            description = "An open-source text-to-image foundation model by Stability AI, highly customizable with LoRAs, ControlNets, and local hosting.",
            category = "Image Gen",
            websiteUrl = "https://stability.ai",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "image",
            tags = listOf("Open Source", "Customizable", "Hugging Face", "SDXL")
        ),
        Tool(
            id = "dalle3",
            name = "DALL-E 3",
            description = "OpenAI's image generation model, natively integrated with ChatGPT. Exceptional at understanding complex prompts and text rendering.",
            category = "Image Gen",
            websiteUrl = "https://chatgpt.com",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "image",
            tags = listOf("OpenAI", "Prompt-True", "Text-in-Image", "Integrated")
        ),
        Tool(
            id = "ideogram",
            name = "Ideogram AI",
            description = "Superb image creator famous for rendering perfectly crisp, legible typography and logos inside generated images.",
            category = "Image Gen",
            websiteUrl = "https://ideogram.ai",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "image",
            tags = listOf("Typography", "Logos", "Poster Design", "Free Tier")
        ),
        Tool(
            id = "flux1",
            name = "FLUX.1 (Black Forest)",
            description = "Next-generation open-weights image model with state-of-the-art prompt compliance, anatomical precision, and textual logic.",
            category = "Image Gen",
            websiteUrl = "https://blackforestlabs.ai",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "image",
            tags = listOf("FLUX", "Open Weights", "Next Gen", "Text Rendering")
        ),
        Tool(
            id = "canva_ai",
            name = "Canva Magic Studio",
            description = "Design-focused AI generators representing background removal, object replacements, automated copy writing, and template generation.",
            category = "Image Gen",
            websiteUrl = "https://canva.com",
            pricingModel = "Freemium",
            rating = 4.5f,
            iconType = "image",
            tags = listOf("Design", "Templates", "Easy UI", "Social Media")
        ),

        // === CODE ASSISTANT ===
        Tool(
            id = "copilot",
            name = "GitHub Copilot",
            description = "The industry-standard coding co-pilot. Auto-completes multiple lines of code, writes tests, and runs in your favorite IDEs.",
            category = "Code Assistant",
            websiteUrl = "https://github.com/features/copilot",
            pricingModel = "Paid",
            rating = 4.8f,
            iconType = "code",
            tags = listOf("Autofill", "VS Code", "GitHub", "Multi-language")
        ),
        Tool(
            id = "cursor",
            name = "Cursor Extension",
            description = "An fork of VS Code customized from the ground up to support rapid AI-driven coding, terminal fixing, and massive codebase indexes.",
            category = "Code Assistant",
            websiteUrl = "https://cursor.com",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "code",
            tags = listOf("IDE", "Code Agent", "Composing", "Indexing")
        ),
        Tool(
            id = "codeium",
            name = "Codeium",
            description = "A powerful, lightning-fast, and completely free alternative to GitHub Copilot for personal, commercial, and enterprise coding.",
            category = "Code Assistant",
            websiteUrl = "https://codeium.com",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "code",
            tags = listOf("Free", "Autocomplete", "Fast", "No Telemetry")
        ),
        Tool(
            id = "tabnine",
            name = "Tabnine",
            description = "Context-aware AI assistant utilizing private models that keep code strictly isolated on-device or on local secure clouds.",
            category = "Code Assistant",
            websiteUrl = "https://tabnine.com",
            pricingModel = "Freemium",
            rating = 4.4f,
            iconType = "code",
            tags = listOf("Privacy", "On-Premise", "IDE Extension")
        ),
        Tool(
            id = "replit_ghost",
            name = "Replit Agent",
            description = "Turn a natural language description into fully running, self-deploying full-stack web applications straight in your browser.",
            category = "Code Assistant",
            websiteUrl = "https://replit.com",
            pricingModel = "Freemium",
            rating = 4.6f,
            iconType = "code",
            tags = listOf("Browser IDE", "Agentic", "Auto-Deploy", "Full Stack")
        ),

        // === PRODUCTIVITY ===
        Tool(
            id = "notion_ai",
            name = "Notion AI",
            description = "Note taking and wiki management supercharged. Summarize huge docs, rewrite custom tones, and draft project specifications instantly.",
            category = "Productivity",
            websiteUrl = "https://notion.so",
            pricingModel = "Freemium",
            rating = 4.6f,
            iconType = "brain",
            tags = listOf("Notes", "Organization", "Writing Assistant", "Wikis")
        ),
        Tool(
            id = "v0",
            name = "v0 by Vercel",
            description = "Generate pristine, production-grade React component code with Tailwind CSS and Shadcn UI directly from simple layout descriptions.",
            category = "Productivity",
            websiteUrl = "https://v0.dev",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "code",
            tags = listOf("Vercel", "Frontend", "React", "UI Generation")
        ),
        Tool(
            id = "mem",
            name = "Mem.ai",
            description = "A self-organizing workspace powered by AI that organizes complex notes, timelines, meeting action items, and knowledge maps.",
            category = "Productivity",
            websiteUrl = "https://mem.ai",
            pricingModel = "Freemium",
            rating = 4.2f,
            iconType = "brain",
            tags = listOf("Notes", "Auto-tagging", "Calendar Sync")
        ),
        Tool(
            id = "gamma",
            name = "Gamma App",
            description = "Draft stylish slide decks, beautiful corporate documents, and quick landing page websites from a single simple bullet list.",
            category = "Productivity",
            websiteUrl = "https://gamma.app",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "brain",
            tags = listOf("Presentations", "Websites", "PDFs", "Beautiful Design")
        ),

        // === WRITING & TEXT ===
        Tool(
            id = "grammarly",
            name = "Grammarly",
            description = "The world's leading grammar, style, tone, and conciseness tool. Fix typos, adjust styles, and rephrase paragraphs with ease.",
            category = "Writing & Text",
            websiteUrl = "https://grammarly.com",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "text",
            tags = listOf("Grammar", "Tones", "Professional", "Extensions")
        ),
        Tool(
            id = "quillbot",
            name = "Quillbot Paraphraser",
            description = "An excellent sentence paraphraser and rewriter tool that cleans up text, changes vocab density, and cuts down word counts.",
            category = "Writing & Text",
            websiteUrl = "https://quillbot.com",
            pricingModel = "Freemium",
            rating = 4.6f,
            iconType = "text",
            tags = listOf("Rewriter", "Academic", "Vocabulary", "Free Version")
        ),
        Tool(
            id = "hemingway",
            name = "Hemingway Editor",
            description = "Highlights complex passive phrasing, overly wordy adverbs, and run-on sentences to make writing sharp and legible.",
            category = "Writing & Text",
            websiteUrl = "https://hemingwayapp.com",
            pricingModel = "Freemium",
            rating = 4.5f,
            iconType = "text",
            tags = listOf("Readability", "Grammar", "Style Checker")
        ),
        Tool(
            id = "rewordly",
            name = "Jasper AI",
            description = "Enterprise-grade copywriting platform built to generate on-brand blog articles, marketing emails, and social media text.",
            category = "Writing & Text",
            websiteUrl = "https://jasper.ai",
            pricingModel = "Paid",
            rating = 4.4f,
            iconType = "text",
            tags = listOf("Marketing", "SEO Blogs", "Copywriting", "Team")
        ),

        // === VOICE & AUDIO ===
        Tool(
            id = "elevenlabs",
            name = "ElevenLabs Voice AI",
            description = "Highly expressive text-to-speech platform mimicking human cadences, emotional inflection, whisper accents, and exact voice cloning.",
            category = "Voice & Audio",
            websiteUrl = "https://elevenlabs.io",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "audio",
            tags = listOf("TTS", "Voice Cloning", "Podcast Sound", "Multi-lingual")
        ),
        Tool(
            id = "suno",
            name = "Suno AI Music",
            description = "Generate full orchestral, acoustic, pop, or electronic songs complete with beautiful generated singing vocals from simple lyrics.",
            category = "Voice & Audio",
            websiteUrl = "https://suno.com",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "audio",
            tags = listOf("Music Generation", "Lyrics", "Singing AI", "Popular")
        ),
        Tool(
            id = "udio",
            name = "Udio Music",
            description = "Professional music generator designed for studio-quality audio, track structures, vocal extensions, and advanced lyric edits.",
            category = "Voice & Audio",
            websiteUrl = "https://udio.com",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "audio",
            tags = listOf("Studio Quality", "Music", "Vocal Duets")
        ),
        Tool(
            id = "whisper",
            name = "OpenAI Whisper",
            description = "High-accuracy open-source audio transcriber that translates speech in multiple dialects directly into text documents.",
            category = "Voice & Audio",
            websiteUrl = "https://github.com/openai/whisper",
            pricingModel = "Free",
            rating = 4.8f,
            iconType = "audio",
            tags = listOf("Transcription", "Open Source", "Translation", "Accurate")
        ),

        // === VIDEO TOOLS ===
        Tool(
            id = "runway",
            name = "Runway Gen-3 Alpha",
            description = "State-of-the-art text-to-video and image-to-video physics simulator producing cinema grade custom animations and camera movements.",
            category = "Video Tools",
            websiteUrl = "https://runwayml.com",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "video",
            tags = listOf("Cinema Video", "Physics", "Inpainting", "Gen-3")
        ),
        Tool(
            id = "pika",
            name = "Pika Labs",
            description = "Creative camera animator specializing in high-speed rendering, voice synced speech generation, and comedic asset manipulation.",
            category = "Video Tools",
            websiteUrl = "https://pika.art",
            pricingModel = "Freemium",
            rating = 4.6f,
            iconType = "video",
            tags = listOf("Animation", "Camera Motion", "Video Editing")
        ),
        Tool(
            id = "synthesia",
            name = "Synthesia",
            description = "Avatars mimicking human presenters. Input scripts to generate professional talking head corporate and coaching videos.",
            category = "Video Tools",
            websiteUrl = "https://synthesia.io",
            pricingModel = "Paid",
            rating = 4.5f,
            iconType = "video",
            tags = listOf("Avatars", "Presentations", "Training Videos")
        ),
        Tool(
            id = "luma_dream",
            name = "Luma Dream Machine",
            description = "Next-gen camera video generator providing high visual fidelity, seamless camera tracking, and explosive light simulations.",
            category = "Video Tools",
            websiteUrl = "https://lumalabs.ai",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "video",
            tags = listOf("Luma", "Dream Video", "High Fidelity")
        ),

        // === RESEARCH & SEO ===
        Tool(
            id = "perplexity",
            name = "Perplexity AI",
            description = "Google Search companion. Input queries and get formatted synthesis answers linked with inline academic citations.",
            category = "Research & SEO",
            websiteUrl = "https://perplexity.ai",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "search",
            tags = listOf("Search Engine", "Citations", "Pro Search", "Research")
        ),
        Tool(
            id = "you_com",
            name = "You.com",
            description = "A suite of conversational search bars tailored for writing, complex multi-agent programming, and advanced math answers.",
            category = "Research & SEO",
            websiteUrl = "https://you.com",
            pricingModel = "Freemium",
            rating = 4.5f,
            iconType = "search",
            tags = listOf("Custom Agents", "Search AI", "Code Mode")
        ),
        Tool(
            id = "phind",
            name = "Phind",
            description = "Search engine custom-built for programmers. Instantly scans documents, stack overflow, github, and returns annotated logic.",
            category = "Research & SEO",
            websiteUrl = "https://phind.com",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "search",
            tags = listOf("Developer Search", "Code Explains", "Live Docs")
        ),
        Tool(
            id = "consensus",
            name = "Consensus App",
            description = "Scientific search engine that scans over 200 million peer-reviewed research papers and synthesizes consensus data trends.",
            category = "Research & SEO",
            websiteUrl = "https://consensus.app",
            pricingModel = "Freemium",
            rating = 4.8f,
            iconType = "search",
            tags = listOf("Academic", "Science", "PubMed", "Bias-Free")
        ),

        // === PDF & DOCS ===
        Tool(
            id = "chatpdf",
            name = "ChatPDF",
            description = "Upload heavy PDF papers, text files, or books. Instantly ask questions and let the AI find quotes and generate chapters.",
            category = "PDF & Docs",
            websiteUrl = "https://chatpdf.com",
            pricingModel = "Freemium",
            rating = 4.7f,
            iconType = "doc",
            tags = listOf("PDFs", "E-Books", "Study Helper", "Annotations")
        ),
        Tool(
            id = "humata",
            name = "Humata AI",
            description = "Enterprise-ready document explorer offering lightning fast workspace-wide vector searches, summarization, and legal checks.",
            category = "PDF & Docs",
            websiteUrl = "https://humata.ai",
            pricingModel = "Freemium",
            rating = 4.5f,
            iconType = "doc",
            tags = listOf("Legal Tech", "Enterprise Search", "Fast Indexing")
        ),
        Tool(
            id = "pdf_gear",
            name = "PDFgear Copilot",
            description = "A completely free robust offline desktop PDF editor equipped with a local AI assistant to summarize, rephrase, and merge files.",
            category = "PDF & Docs",
            websiteUrl = "https://pdfgear.com",
            pricingModel = "Free",
            rating = 4.6f,
            iconType = "doc",
            tags = listOf("Free Editor", "Offline Support", "Merge PDF")
        ),

        // === TRANSLATORS ===
        Tool(
            id = "deepl",
            name = "DeepL Translator",
            description = "Highest rating neural translation service that captures subtle sentence phrasing, idioms, and industry vocabularies across 30+ languages.",
            category = "Translators",
            websiteUrl = "https://deepl.com",
            pricingModel = "Freemium",
            rating = 4.9f,
            iconType = "translate",
            tags = listOf("Highest Quality", "Documents", "Multi-lingual", "Idiomatic")
        ),
        Tool(
            id = "libre_translate",
            name = "LibreTranslate",
            description = "Completely open-source, self-hostable, offline translator that runs local engine models without tracking API limits or queries.",
            category = "Translators",
            websiteUrl = "https://libretranslate.com",
            pricingModel = "Free",
            rating = 4.3f,
            iconType = "translate",
            tags = listOf("Self Host", "Open Source", "Offline Capable", "No Tracking")
        ),
        Tool(
            id = "google_translate_ai",
            name = "Google Translate (Neural)",
            description = "Google's dynamic translation grid powered by localized neural networks, offline device configurations, and live voice interpretation.",
            category = "Translators",
            websiteUrl = "https://translate.google.com",
            pricingModel = "Free",
            rating = 4.5f,
            iconType = "translate",
            tags = listOf("Google", "Voice Mode", "Quick Chat", "Offline Package")
        )
    )
}
