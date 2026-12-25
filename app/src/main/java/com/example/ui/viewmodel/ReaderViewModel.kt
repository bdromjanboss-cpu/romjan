package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BlockedRuleEntity
import com.example.data.local.LocalReaderRepository
import com.example.data.local.SavedStreamEntity
import com.example.data.local.SettingsDataStore
import com.example.data.model.BlockedRuleType
import com.example.data.model.ChatComment
import com.example.data.model.OutputLanguage
import com.example.data.model.ReaderSettings
import com.example.service.LiveReaderController
import com.example.service.LiveSessionState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReaderViewModel(
    private val controller: LiveReaderController,
    private val localRepository: LocalReaderRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val session: StateFlow<LiveSessionState> = controller.session
    val isTtsReady: StateFlow<Boolean> = controller.isTtsReady
    val isBengaliVoiceAvailable: StateFlow<Boolean> = controller.isBengaliVoiceAvailable

    val isLiveAiAvailable: Boolean get() = controller.isLiveAiAvailable
    val aiNoticeBn: String get() = controller.aiNoticeBn
    val hasConfiguredBuildKey: Boolean get() = controller.hasConfiguredBuildKey()

    val settings: StateFlow<ReaderSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ReaderSettings()
        )

    val history: StateFlow<List<ChatComment>> = localRepository.comments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val blockedRules: StateFlow<List<BlockedRuleEntity>> = localRepository.blockedRules
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentStreams: StateFlow<List<SavedStreamEntity>> = localRepository.recentStreams
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun markWelcomeSeen() {
        viewModelScope.launch {
            settingsDataStore.update { it.copy(hasSeenWelcome = true) }
        }
    }

    fun connectToStream(urlOrId: String) = controller.connectToStream(urlOrId)
    fun startReading() = controller.startReading()
    fun pauseReading() = controller.pauseReading()
    fun resumeReading() = controller.resumeReading()
    fun stopReading() = controller.stopReading()
    fun repeatLastComment() = controller.repeatLastComment()
    fun replayComment(comment: ChatComment) = controller.replayComment(comment)
    fun testVoice() = controller.testVoice()
    fun enqueueSampleTestComments() = controller.enqueueSampleTestComments()
    fun generateAiSummary() = controller.generateAiSummary()
    fun dismissError() = controller.dismissError()

    fun setOutputLanguage(language: OutputLanguage) {
        viewModelScope.launch {
            settingsDataStore.update { it.copy(outputLanguageCode = language.code) }
        }
    }

    fun updateSettings(transform: (ReaderSettings) -> ReaderSettings) {
        viewModelScope.launch {
            settingsDataStore.update(transform)
        }
    }

    fun addBlockedRule(type: BlockedRuleType, value: String) {
        viewModelScope.launch {
            localRepository.addBlockedRule(type, value)
        }
    }

    fun removeBlockedRule(id: Long) {
        viewModelScope.launch {
            localRepository.deleteBlockedRule(id)
        }
    }

    fun removeSavedStream(videoId: String) {
        viewModelScope.launch {
            localRepository.removeStream(videoId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            localRepository.clearHistory()
        }
    }

    class Factory(
        private val controller: LiveReaderController,
        private val localRepository: LocalReaderRepository,
        private val settingsDataStore: SettingsDataStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReaderViewModel(controller, localRepository, settingsDataStore) as T
        }
    }
}
