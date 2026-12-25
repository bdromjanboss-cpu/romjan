package com.example.service

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.ai.AiRepository
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.LocalReaderRepository
import com.example.data.local.SettingsDataStore
import com.example.data.model.BlockedRuleType
import com.example.data.model.ChatComment
import com.example.data.model.CommentStatus
import com.example.data.model.OutputLanguage
import com.example.data.model.ReaderSettings
import com.example.data.model.StreamInfo
import com.example.data.remote.YouTubeApiService
import com.example.data.remote.YouTubeUrlParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue

private const val TAG = "LiveReaderController"

data class LiveSessionState(
    val streamInfo: StreamInfo? = null,
    val isConnecting: Boolean = false,
    val isReading: Boolean = false,
    val isPaused: Boolean = false,
    val isSpeaking: Boolean = false,
    val currentSpeaking: ChatComment? = null,
    val lastSpoken: ChatComment? = null,
    val queueSize: Int = 0,
    val receivedCount: Int = 0,
    val readCount: Int = 0,
    val skippedCount: Int = 0,
    val statusMessageBn: String = "কোনো লাইভ স্ট্রিম সংযুক্ত নয়",
    val errorMessageBn: String? = null,
    val aiSummaryText: String? = null,
    val isGeneratingSummary: Boolean = false,
    val isServiceRunning: Boolean = false
)

class LiveReaderController(
    private val appContext: Context,
    private val youTubeApi: YouTubeApiService,
    private val aiRepository: AiRepository,
    private val localRepository: LocalReaderRepository,
    private val settingsDataStore: SettingsDataStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _session = MutableStateFlow(LiveSessionState())
    val session: StateFlow<LiveSessionState> = _session.asStateFlow()

    val settingsFlow = settingsDataStore.settingsFlow
    val historyFlow = localRepository.comments
    val blockedRulesFlow = localRepository.blockedRules
    val recentStreamsFlow = localRepository.recentStreams

    val isLiveAiAvailable: Boolean get() = aiRepository.isLiveAiAvailable
    val aiNoticeBn: String get() = aiRepository.statusNoticeBn

    private val ttsEngine = TtsVoiceEngine(
        context = appContext,
        onUtteranceFinished = { id -> scope.launch { handleUtteranceFinished(id) } },
        onUtteranceError = { id, err -> scope.launch { handleUtteranceError(id, err) } }
    )

    val isTtsReady: StateFlow<Boolean> = ttsEngine.isReady
    val isBengaliVoiceAvailable: StateFlow<Boolean> = ttsEngine.isBengaliVoiceAvailable

    private val queue = ConcurrentLinkedQueue<ChatComment>()
    private val seenIds = ConcurrentHashMap.newKeySet<String>()
    private var lastMessageNormalized: String? = null
    private var nextPageToken: String? = null
    private var pollingJob: Job? = null

    private var cachedSettings: ReaderSettings = ReaderSettings()
    private var cachedBlockedRules: List<BlockedRuleEntity> = emptyList()

    init {
        scope.launch {
            settingsDataStore.settingsFlow.collect { cachedSettings = it }
        }
        scope.launch {
            localRepository.blockedRules.collect { cachedBlockedRules = it }
        }
    }

    fun effectiveYouTubeApiKey(settings: ReaderSettings = cachedSettings): String {
        val custom = settings.customYouTubeApiKey.trim()
        if (custom.isNotEmpty()) return custom
        return runCatching {
            BuildConfig.YOUTUBE_API_KEY.trim().takeUnless { it == "MY_YOUTUBE_API_KEY" }.orEmpty()
        }.getOrDefault("")
    }

    fun hasConfiguredBuildKey(): Boolean =
        runCatching {
            val k = BuildConfig.YOUTUBE_API_KEY.trim()
            k.isNotEmpty() && k != "MY_YOUTUBE_API_KEY"
        }.getOrDefault(false)

    fun connectToStream(urlOrId: String) {
        val videoId = YouTubeUrlParser.extractVideoId(urlOrId)
        if (videoId == null) {
            _session.update {
                it.copy(
                    isConnecting = false,
                    errorMessageBn = "সঠিক ইউটিউব লাইভ লিংক বা ১১-অক্ষরের Video ID দিন।",
                    statusMessageBn = "লিংক সঠিক নয়"
                )
            }
            return
        }

        val apiKey = effectiveYouTubeApiKey()
        if (apiKey.isEmpty()) {
            _session.update {
                it.copy(
                    isConnecting = false,
                    errorMessageBn = "YouTube Data API v3 Key পাওয়া যায়নি। সেটিংস থেকে আপনার API Key যোগ করুন অথবা AI Studio Secrets প্যানেলে YOUTUBE_API_KEY সেট করুন।",
                    statusMessageBn = "API Key প্রয়োজন"
                )
            }
            return
        }

        scope.launch {
            _session.update {
                it.copy(
                    isConnecting = true,
                    errorMessageBn = null,
                    statusMessageBn = "লাইভ স্ট্রিম খোঁজা হচ্ছে..."
                )
            }
            try {
                val response = youTubeApi.getVideoDetails(videoId = videoId, apiKey = apiKey)
                val item = response.items.firstOrNull()
                if (item == null) {
                    _session.update {
                        it.copy(
                            isConnecting = false,
                            errorMessageBn = "এই লিংকের কোনো ইউটিউব ভিডিও পাওয়া যায়নি।",
                            statusMessageBn = "ভিডিও পাওয়া যায়নি"
                        )
                    }
                    return@launch
                }

                val snippet = item.snippet
                val details = item.liveStreamingDetails
                val chatId = details?.activeLiveChatId
                val isLive = !chatId.isNullOrBlank() || snippet?.liveBroadcastContent == "live"
                val info = StreamInfo(
                    videoId = videoId,
                    title = snippet?.title.orEmpty().ifBlank { "YouTube Live Stream" },
                    channelTitle = snippet?.channelTitle.orEmpty().ifBlank { "YouTube Channel" },
                    thumbnailUrl = snippet?.thumbnails?.medium?.url
                        ?: snippet?.thumbnails?.defaultThumb?.url.orEmpty(),
                    liveChatId = chatId,
                    isLive = isLive,
                    concurrentViewers = details?.concurrentViewers
                )

                localRepository.saveStream(
                    videoId = info.videoId,
                    title = info.title,
                    channelTitle = info.channelTitle,
                    thumbnailUrl = info.thumbnailUrl
                )

                seenIds.clear()
                nextPageToken = null
                _session.update {
                    it.copy(
                        streamInfo = info,
                        isConnecting = false,
                        errorMessageBn = if (chatId == null) {
                            "এই ভিডিওতে সক্রিয় লাইভ চ্যাট নেই (স্ট্রিম শেষ বা চ্যাট বন্ধ)।"
                        } else null,
                        statusMessageBn = if (chatId != null) {
                            "লাইভ চ্যাট সংযুক্ত!"
                        } else {
                            "কোনো সক্রিয় লাইভ চ্যাট নেই"
                        }
                    )
                }

                if (chatId != null && cachedSettings.autoStartOnLive && !_session.value.isReading) {
                    startReading()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                Log.e(TAG, "YouTube API HTTP error", e)
                val friendly = when (e.code()) {
                    400 -> "অনুরোধটি সঠিক নয় বা API Key অকার্যকর (HTTP 400)।"
                    403 -> "API Key অনুমতি বা দৈনিক কোটা শেষ হয়েছে (HTTP 403)।"
                    else -> "ইউটিউব সার্ভার ত্রুটি (HTTP ${e.code()})।"
                }
                _session.update {
                    it.copy(
                        isConnecting = false,
                        errorMessageBn = friendly,
                        statusMessageBn = "সংযোগ ব্যর্থ"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed connecting to YouTube stream", e)
                _session.update {
                    it.copy(
                        isConnecting = false,
                        errorMessageBn = "নেটওয়ার্ক সমস্যা: ${e.localizedMessage ?: "পুনরায় চেষ্টা করুন"}",
                        statusMessageBn = "সংযোগ ব্যর্থ"
                    )
                }
            }
        }
    }

    fun startReading() {
        val current = _session.value
        val chatId = current.streamInfo?.liveChatId
        if (chatId.isNullOrBlank()) {
            _session.update {
                it.copy(
                    errorMessageBn = "প্রথমে একটি সক্রিয় ইউটিউব লাইভ স্ট্রিম সংযুক্ত করুন, অথবা ভয়েস পরীক্ষা করতে 'টেস্ট কমেন্ট' ব্যবহার করুন।",
                    statusMessageBn = "সক্রিয় লাইভ প্রয়োজন"
                )
            }
            return
        }

        _session.update {
            it.copy(
                isReading = true,
                isPaused = false,
                errorMessageBn = null,
                statusMessageBn = "কমেন্ট পড়া চলছে..."
            )
        }
        startForegroundService()
        startPollingLoop(chatId)
        processNextInQueue()
    }

    fun pauseReading() {
        ttsEngine.stop()
        _session.update {
            it.copy(
                isPaused = true,
                isSpeaking = false,
                statusMessageBn = "বিরতি দেওয়া হয়েছে"
            )
        }
        updateServiceNotification()
    }

    fun resumeReading() {
        _session.update {
            it.copy(
                isPaused = false,
                statusMessageBn = if (it.isReading) "কমেন্ট পড়া চলছে..." else "প্রস্তুত"
            )
        }
        updateServiceNotification()
        processNextInQueue()
    }

    fun stopReading() {
        pollingJob?.cancel()
        pollingJob = null
        ttsEngine.stop()
        queue.clear()
        _session.update {
            it.copy(
                isReading = false,
                isPaused = false,
                isSpeaking = false,
                currentSpeaking = null,
                queueSize = 0,
                statusMessageBn = "পড়া বন্ধ করা হয়েছে"
            )
        }
        stopForegroundService()
    }

    fun repeatLastComment() {
        val last = _session.value.lastSpoken ?: return
        if (_session.value.isSpeaking) {
            ttsEngine.stop()
        }
        speakCommentInternal(last, forceDemoMode = true)
    }

    fun replayComment(comment: ChatComment) {
        if (_session.value.isSpeaking) {
            ttsEngine.stop()
        }
        speakCommentInternal(comment, forceDemoMode = true)
    }

    fun testVoice() {
        val settings = cachedSettings
        val sampleText = when (settings.outputLanguage) {
            OutputLanguage.ENGLISH_US -> "Hello! BD Live Voice Reader is ready to read your live stream comments."
            OutputLanguage.HINDI_IN -> "नमस्ते! बीडी लाइव वॉइस रीडर आपके लाइव कमेंट्स पढ़ने के लिए तैयार है।"
            else -> "হ্যালো! বিডি লাইভ ভয়েস রিডার আপনার ইউটিউব লাইভ কমেন্ট পড়ার জন্য প্রস্তুত।"
        }
        ttsEngine.speak(
            utteranceId = "voice_test_${System.currentTimeMillis()}",
            text = sampleText,
            localeTag = settings.outputLanguage.localeTag,
            speechRate = settings.speechRate,
            pitch = settings.pitch,
            volume = settings.volume
        )
    }

    /**
     * Clearly labeled sample comments so users can verify TTS queue, filters,
     * Super Chat/Membership announcements, and UI state without needing an API key.
     */
    fun enqueueSampleTestComments() {
        scope.launch {
            val samples = listOf(
                Triple("তানভীর আহমেদ", "ভাইয়া আপনার লাইভ দারুণ হচ্ছে! অনেক কিছু শিখছি।", false),
                Triple("Alex Rivera", "Greetings from Dhaka fan club! Great stream today.", false),
                Triple("সুমাইয়া ইসলাম", "নতুন আপডেট কবে আসবে ভাইয়া?", true)
            )
            samples.forEachIndexed { idx, (author, text, isSuper) ->
                val translation = if (cachedSettings.translateToBengali) {
                    aiRepository.detectAndTranslate(text, cachedSettings.outputLanguageCode)
                } else {
                    com.example.data.ai.TranslationResult(
                        detectedLanguage = "bn",
                        translatedText = text,
                        isPlaceholder = false
                    )
                }
                val comment = ChatComment(
                    id = "sample_${UUID.randomUUID()}",
                    streamTitle = _session.value.streamInfo?.title ?: "নমুনা টেস্ট সেশন",
                    authorName = author,
                    originalMessage = text,
                    translatedMessage = translation.translatedText,
                    detectedLang = translation.detectedLanguage,
                    isSuperChat = isSuper,
                    superChatAmount = if (isSuper) "৳500" else null,
                    isSampleTranslation = translation.isPlaceholder,
                    isDemoComment = true,
                    status = CommentStatus.PENDING,
                    receivedAtMillis = System.currentTimeMillis() + idx
                )
                handleIncomingComment(comment)
            }
            if (!_session.value.isReading) {
                _session.update {
                    it.copy(
                        isPaused = false,
                        statusMessageBn = "নমুনা টেস্ট কমেন্ট পড়া হচ্ছে..."
                    )
                }
            }
            processNextInQueue(allowWhenNotPolling = true)
        }
    }

    fun generateAiSummary() {
        scope.launch {
            _session.update { it.copy(isGeneratingSummary = true) }
            try {
                val recent = localRepository.comments.first().take(25).map {
                    "${it.authorName}: ${it.originalMessage}"
                }
                val summary = aiRepository.summarizeRecentComments(recent)
                _session.update {
                    it.copy(
                        aiSummaryText = summary,
                        isGeneratingSummary = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Summary generation failed", e)
                _session.update {
                    it.copy(
                        aiSummaryText = "সারসংক্ষেপ তৈরি করা যায়নি: ${e.localizedMessage ?: "ত্রুটি"}",
                        isGeneratingSummary = false
                    )
                }
            }
        }
    }

    fun dismissError() {
        _session.update { it.copy(errorMessageBn = null) }
    }

    private fun startPollingLoop(liveChatId: String) {
        pollingJob?.cancel()
        pollingJob = scope.launch {
            while (isActive && _session.value.isReading) {
                val apiKey = effectiveYouTubeApiKey()
                if (apiKey.isEmpty()) {
                    _session.update {
                        it.copy(
                            isReading = false,
                            errorMessageBn = "YouTube API Key পাওয়া যায়নি।"
                        )
                    }
                    stopForegroundService()
                    break
                }

                var delayMillis = 5000L
                try {
                    val response = youTubeApi.getLiveChatMessages(
                        liveChatId = liveChatId,
                        pageToken = nextPageToken,
                        apiKey = apiKey
                    )
                    nextPageToken = response.nextPageToken
                    delayMillis = response.pollingIntervalMillis.coerceIn(3500L, 15000L)

                    for (item in response.items) {
                        if (item.id.isBlank() || !seenIds.add(item.id)) continue
                        val snippet = item.snippet ?: continue
                        val author = item.authorDetails
                        val isSuperChat = snippet.type == "superChatEvent"
                        val isMembership = snippet.type == "newSponsorEvent"

                        val rawMessage = when (snippet.type) {
                            "textMessageEvent" -> snippet.textMessageDetails?.messageText
                                ?: snippet.displayMessage.orEmpty()
                            "superChatEvent" -> snippet.superChatDetails?.userComment
                                ?: snippet.displayMessage.orEmpty()
                            "newSponsorEvent" -> "নতুন মেম্বারশিপ নিয়েছেন"
                            else -> continue
                        }
                        if (rawMessage.isBlank() && !isSuperChat && !isMembership) continue

                        val translation = if (cachedSettings.translateToBengali && rawMessage.isNotBlank()) {
                            aiRepository.detectAndTranslate(rawMessage, cachedSettings.outputLanguageCode)
                        } else {
                            com.example.data.ai.TranslationResult(
                                detectedLanguage = "bn",
                                translatedText = rawMessage,
                                isPlaceholder = false
                            )
                        }

                        val comment = ChatComment(
                            id = item.id,
                            streamTitle = _session.value.streamInfo?.title.orEmpty(),
                            authorName = author?.displayName.orEmpty().ifBlank { "দর্শক" },
                            authorAvatarUrl = author?.profileImageUrl.orEmpty(),
                            originalMessage = rawMessage,
                            translatedMessage = translation.translatedText,
                            detectedLang = translation.detectedLanguage,
                            isSuperChat = isSuperChat,
                            isMembership = isMembership,
                            superChatAmount = snippet.superChatDetails?.amountDisplayString,
                            isSampleTranslation = translation.isPlaceholder,
                            isDemoComment = false,
                            status = CommentStatus.PENDING,
                            receivedAtMillis = System.currentTimeMillis()
                        )
                        handleIncomingComment(comment)
                    }
                    processNextInQueue()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Chat polling error", e)
                    _session.update {
                        it.copy(
                            statusMessageBn = "নেটওয়ার্ক সমস্যা, পুনরায় চেষ্টা চলছে...",
                            errorMessageBn = "চ্যাট আপডেট পেতে সমস্যা হয়েছে: ${e.localizedMessage ?: "নেটওয়ার্ক ত্রুটি"}"
                        )
                    }
                    delayMillis = 8000L
                }
                delay(delayMillis)
            }
        }
    }

    private suspend fun handleIncomingComment(comment: ChatComment) {
        val allowed = shouldReadComment(comment)
        val initialStatus = if (allowed) CommentStatus.PENDING else CommentStatus.SKIPPED
        val stored = comment.copy(status = initialStatus)
        localRepository.saveComment(stored)

        if (allowed) {
            queue.add(stored)
            lastMessageNormalized = stored.originalMessage.trim().lowercase()
        }

        _session.update {
            it.copy(
                receivedCount = it.receivedCount + 1,
                skippedCount = if (allowed) it.skippedCount else it.skippedCount + 1,
                queueSize = queue.size
            )
        }
    }

    private fun shouldReadComment(c: ChatComment): Boolean {
        val s = cachedSettings
        if (s.readSuperChatsOnly && !c.isSuperChat) return false
        if (!s.readSuperChats && c.isSuperChat) return false
        if (!s.readMemberships && c.isMembership) return false

        val blockedUsers = cachedBlockedRules.filter { it.ruleType == BlockedRuleType.USER }
        if (blockedUsers.any { it.value.equals(c.authorName, ignoreCase = true) }) {
            return false
        }

        val blockedWords = cachedBlockedRules.filter { it.ruleType == BlockedRuleType.WORD }
        val msgLower = c.originalMessage.lowercase()
        if (blockedWords.any { msgLower.contains(it.value.lowercase()) }) {
            return false
        }

        if (s.skipDuplicates && lastMessageNormalized != null &&
            c.originalMessage.trim().lowercase() == lastMessageNormalized
        ) {
            return false
        }
        return true
    }

    private fun processNextInQueue(allowWhenNotPolling: Boolean = false) {
        val state = _session.value
        if (state.isPaused || state.isSpeaking) return
        if (!state.isReading && !allowWhenNotPolling) return
        val next = queue.poll() ?: run {
            _session.update { it.copy(queueSize = 0) }
            return
        }
        speakCommentInternal(next, forceDemoMode = next.isDemoComment)
    }

    private fun speakCommentInternal(comment: ChatComment, forceDemoMode: Boolean) {
        val settings = cachedSettings
        // Avoid reading the placeholder bracket tag aloud literally; read the clean message text.
        val bodyText = if (comment.isSampleTranslation || !settings.translateToBengali) {
            comment.originalMessage
        } else {
            comment.translatedMessage
        }

        val spokenText = buildString {
            when {
                comment.isSuperChat -> {
                    val amount = comment.superChatAmount?.let { " ($it)" }.orEmpty()
                    append("${comment.authorName} সুপার চ্যাট পাঠিয়েছেন$amount। $bodyText")
                }
                comment.isMembership -> {
                    append("${comment.authorName} নতুন মেম্বারশিপ নিয়েছেন।")
                }
                settings.readAuthorPrefix -> {
                    append("${comment.authorName} কমেন্ট করেছেন, $bodyText")
                }
                else -> append(bodyText)
            }
        }

        val localeTag = when (settings.outputLanguage) {
            OutputLanguage.ORIGINAL -> when (comment.detectedLang) {
                "en" -> "en-US"
                "hi" -> "hi-IN"
                else -> "bn-BD"
            }
            else -> settings.outputLanguage.localeTag
        }

        _session.update {
            it.copy(
                isSpeaking = true,
                currentSpeaking = comment.copy(status = CommentStatus.SPEAKING),
                queueSize = queue.size
            )
        }
        scope.launch {
            localRepository.updateCommentStatus(comment.id, CommentStatus.SPEAKING)
        }
        updateServiceNotification()

        val started = ttsEngine.speak(
            utteranceId = comment.id,
            text = spokenText,
            localeTag = localeTag,
            speechRate = settings.speechRate,
            pitch = settings.pitch,
            volume = settings.volume
        )
        if (!started && forceDemoMode) {
            _session.update {
                it.copy(
                    isSpeaking = false,
                    currentSpeaking = null,
                    statusMessageBn = "ভয়েস ইঞ্জিন প্রস্তুত হচ্ছে, একটু পরে আবার চেষ্টা করুন"
                )
            }
        }
    }

    private suspend fun handleUtteranceFinished(utteranceId: String) {
        if (utteranceId.startsWith("voice_test_")) return
        val speaking = _session.value.currentSpeaking
        if (speaking != null && speaking.id == utteranceId) {
            val doneComment = speaking.copy(status = CommentStatus.READ)
            localRepository.updateCommentStatus(utteranceId, CommentStatus.READ)
            _session.update {
                it.copy(
                    isSpeaking = false,
                    currentSpeaking = null,
                    lastSpoken = doneComment,
                    readCount = it.readCount + 1,
                    queueSize = queue.size
                )
            }
        } else {
            _session.update { it.copy(isSpeaking = false) }
        }
        updateServiceNotification()
        processNextInQueue(allowWhenNotPolling = queue.isNotEmpty() && queue.peek()?.isDemoComment == true)
    }

    private suspend fun handleUtteranceError(utteranceId: String, errorMsg: String) {
        Log.e(TAG, "Utterance error ($utteranceId): $errorMsg")
        _session.update {
            it.copy(
                isSpeaking = false,
                currentSpeaking = null,
                statusMessageBn = errorMsg
            )
        }
        processNextInQueue(allowWhenNotPolling = queue.isNotEmpty() && queue.peek()?.isDemoComment == true)
    }

    private fun startForegroundService() {
        val intent = Intent(appContext, LiveVoiceReaderService::class.java).apply {
            action = LiveVoiceReaderService.ACTION_START
        }
        runCatching {
            ContextCompat.startForegroundService(appContext, intent)
            _session.update { it.copy(isServiceRunning = true) }
        }.onFailure {
            Log.e(TAG, "Failed to start foreground service", it)
        }
    }

    private fun updateServiceNotification() {
        if (!_session.value.isServiceRunning) return
        val intent = Intent(appContext, LiveVoiceReaderService::class.java).apply {
            action = LiveVoiceReaderService.ACTION_UPDATE
        }
        runCatching { appContext.startService(intent) }
    }

    private fun stopForegroundService() {
        val intent = Intent(appContext, LiveVoiceReaderService::class.java).apply {
            action = LiveVoiceReaderService.ACTION_STOP
        }
        runCatching { appContext.startService(intent) }
        _session.update { it.copy(isServiceRunning = false) }
    }

    fun release() {
        stopReading()
        ttsEngine.shutdown()
    }
}
