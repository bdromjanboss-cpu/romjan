package com.example.data.ai

data class TranslationResult(
    val detectedLanguage: String,
    val translatedText: String,
    val isPlaceholder: Boolean
)

/**
 * Abstraction for cloud AI language detection, Bengali translation, and stream comment summaries.
 * Firebase AI Logic is required for live Gemini responses in this environment.
 */
interface AiRepository {
    val isLiveAiAvailable: Boolean
    val statusNoticeBn: String

    suspend fun detectAndTranslate(
        text: String,
        targetLangCode: String
    ): TranslationResult

    suspend fun summarizeRecentComments(
        comments: List<String>
    ): String
}

/**
 * Placeholder implementation used when Firebase setup has been declined.
 * Never makes direct Gemini REST calls or embeds an API key.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveAiAvailable: Boolean = false
    override val statusNoticeBn: String =
        "AI অনুবাদ ও সারসংক্ষেপের জন্য Firebase প্রয়োজন — বর্তমানে নমুনা ফলাফল দেখানো হচ্ছে"

    override suspend fun detectAndTranslate(
        text: String,
        targetLangCode: String
    ): TranslationResult {
        val trimmed = text.trim()
        val hasBengaliScript = trimmed.any { it in '\u0980'..'\u09FF' }
        val hasHindiScript = trimmed.any { it in '\u0900'..'\u097F' }
        val detected = when {
            hasBengaliScript -> "bn"
            hasHindiScript -> "hi"
            else -> "en"
        }

        // Preserve Bengali text untouched when targeting Bengali; otherwise label as placeholder.
        if (targetLangCode == "original" || (targetLangCode.startsWith("bn") && detected == "bn")) {
            return TranslationResult(
                detectedLanguage = detected,
                translatedText = trimmed,
                isPlaceholder = false
            )
        }

        val samplePrefix = "[নমুনা অনুবাদ · Firebase প্রয়োজন]"
        return TranslationResult(
            detectedLanguage = detected,
            translatedText = "$samplePrefix $trimmed",
            isPlaceholder = true
        )
    }

    override suspend fun summarizeRecentComments(comments: List<String>): String {
        val count = comments.size
        if (count == 0) {
            return "সারসংক্ষেপ তৈরির জন্য এখনো কোনো কমেন্ট নেই।"
        }
        return "[নমুনা সারসংক্ষেপ · Firebase প্রয়োজন]\n" +
            "মোট $count টি সাম্প্রতিক কমেন্ট বিশ্লেষণের জন্য প্রস্তুত। " +
            "রিয়েল-টাইম বাংলা সারসংক্ষেপ, মূল প্রশ্ন শনাক্তকরণ এবং সেন্টিমেন্ট বিশ্লেষণ পেতে Firebase AI Logic চালু করুন।"
    }
}
