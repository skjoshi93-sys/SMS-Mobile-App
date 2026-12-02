package com.example.domain

object CategoryStandardizer {
    const val HINDI_ST = "अनुसूचित जनजाति"
    const val HINDI_SC = "अनुसूचित जाति"
    const val HINDI_OBC = "अन्य पिछड़ा वर्ग"
    const val HINDI_GENERAL = "सामान्य"

    val ALL_CATEGORIES: List<String> = listOf(
        HINDI_ST,
        HINDI_SC,
        HINDI_OBC,
        HINDI_GENERAL
    )

    val CLASS_OPTIONS: List<String> = listOf("9th", "10th", "11th", "12th")
    val SECTION_OPTIONS: List<String> = listOf("A", "B", "C", "D")
    val RELIGION_OPTIONS: List<String> = listOf("हिन्दू", "इस्लाम", "जैन", "सिख", "ईसाई", "बौद्ध", "अन्य")
    val RESULT_OPTIONS: List<String> = listOf("उत्तीर्ण (Passed)", "अनुत्तीर्ण (Failed)", "पूरक (Supplementary)")

    fun normalizeCategoryToHindi(raw: String?): String {
        val trimmed = raw?.trim() ?: return ""
        if (trimmed.isEmpty()) return ""
        val lower = trimmed.lowercase()

        return when {
            Regex("\\bst\\b").containsMatchIn(lower) ||
                trimmed.contains("अ.ज.जा") || trimmed.contains("अजजा") ||
                trimmed.contains("जनजाति") || trimmed.contains("एसटी") ||
                trimmed.contains("एस.टी") || lower.contains("scheduled tribe") -> HINDI_ST

            Regex("\\bsc\\b").containsMatchIn(lower) ||
                trimmed.contains("अ.जा") || trimmed.contains("अजा") ||
                trimmed.contains("अनुसूचित जाति") || trimmed.contains("एससी") ||
                trimmed.contains("एस.सी") || lower.contains("scheduled caste") -> HINDI_SC

            Regex("\\bobc\\b").containsMatchIn(lower) ||
                trimmed.contains("ओबीसी") || trimmed.contains("पिछड़ा") ||
                trimmed.contains("पिछड़ा") || trimmed.contains("पिछडा") ||
                trimmed.contains("अ.पि.व") || trimmed.contains("पि.व") ||
                lower.contains("other backward") -> HINDI_OBC

            lower.contains("general") || trimmed.contains("सामान्य") ||
                trimmed.contains("अनारक्षित") || Regex("\\bgen\\b|\\bur\\b").containsMatchIn(lower) -> HINDI_GENERAL

            else -> ""
        }
    }

    fun formatCategoryHindi(raw: String?): String {
        val trimmed = raw?.trim() ?: return ""
        if (trimmed.isEmpty()) return ""
        val normalized = normalizeCategoryToHindi(trimmed)
        if (normalized.isNotEmpty()) return normalized
        return trimmed
    }
}
