package com.example.ai_gateway.util;

import java.util.List;

public class Constants {
    public static final List<String> SUPPORTED_GEMINI_MODELS = List.of("gemini-4-carbon", "gemini-4-argon", "gemini-4-neon", "gemini-4-hydrogen", "gemini-3.8-flash", "gemini-3.6-flash", "gemini-3.1-pro-preview", "gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-3-flash-preview", "gemini-2.5-pro", "gemini-2.5-flash", "gemini-2.5-flash-lite", "gemini-3-pro-image", "gemini-3.1-flash-image", "gemini-3.1-flash-tts-preview", "gemma-4-31b-it", "gemma-4-26b-a4b-it", "lyria-3.5", "lyria-3-clip-preview", "lyria-3-pro-preview");
    public static final List<String> SUPPORTED_GROQ_MODELS = List.of("openai/gpt-oss-20b");
    public static final String DEFAULT_GEMINI_MODEL = "gemini-3.5-flash-lite";
    public static final String DEFAULT_GROQ_MODEL = "openai/gpt-oss-20b";
}
