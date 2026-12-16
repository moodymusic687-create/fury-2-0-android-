package com.fury.assistant.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fury.assistant.FuryApplication
import com.fury.assistant.actions.ActionResult
import com.fury.assistant.actions.AndroidActionEngine
import com.fury.assistant.data.local.ChatEntity
import com.fury.assistant.data.local.MemoryEntity
import com.fury.assistant.data.local.NeetLogEntity
import com.fury.assistant.data.remote.*
import com.fury.assistant.model.AiState
import com.fury.assistant.model.ConnectionStatus
import com.fury.assistant.model.FuryMode
import com.fury.assistant.model.PendingActionConfirmation
import com.fury.assistant.voice.VoiceEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FuryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as FuryApplication
    private val chatDao = app.database.chatDao()
    private val memoryDao = app.database.memoryDao()
    private val neetDao = app.database.neetDao()
    private val prefs = app.preferences

    val actionEngine = AndroidActionEngine(application)
    val voiceEngine = VoiceEngine(application)

    val chatMessages = chatDao.observeAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val memories = memoryDao.observeAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val neetLogs = neetDao.observeAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val backendUrl = prefs.backendUrl.stateIn(viewModelScope, SharingStarted.Eagerly, "https://fury-backend.onrender.com")
    val ttsEnabled = prefs.ttsEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val wakeWordEnabled = prefs.wakeWordEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val wednesdayIsTest = prefs.wednesdayIsTest.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _aiState = MutableStateFlow(AiState.IDLE)
    val aiState: StateFlow<AiState> = _aiState

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.CHECKING)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus

    private val _selectedMode = MutableStateFlow(FuryMode.AUTO)
    val selectedMode: StateFlow<FuryMode> = _selectedMode

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner

    private val _pendingConfirmation = MutableStateFlow<PendingActionConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingActionConfirmation?> = _pendingConfirmation

    init {
        refreshBackendHealth()
    }

    fun selectMode(mode: FuryMode) {
        _selectedMode.value = mode
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    fun dismissConfirmation() {
        _pendingConfirmation.value = null
    }

    fun refreshBackendHealth() {
        viewModelScope.launch {
            if (!isNetworkAvailable()) {
                _connectionStatus.value = ConnectionStatus.OFFLINE
                _aiState.value = AiState.OFFLINE
                return@launch
            }
            _connectionStatus.value = ConnectionStatus.CHECKING
            try {
                val api = FuryRetrofitFactory.create(backendUrl.value)
                val res = api.checkHealth()
                if (res.status.equals("ok", ignoreCase = true) || res.status.equals("healthy", ignoreCase = true)) {
                    _connectionStatus.value = ConnectionStatus.ONLINE
                    if (_aiState.value == AiState.OFFLINE || _aiState.value == AiState.ERROR) {
                        _aiState.value = AiState.IDLE
                    }
                } else {
                    _connectionStatus.value = ConnectionStatus.ERROR
                }
            } catch (e: Exception) {
                _connectionStatus.value = ConnectionStatus.ERROR
            }
        }
    }

    fun sendQuery(input: String, forceResearch: Boolean = false) {
        val text = input.trim()
        if (text.isBlank()) return

        if (!isNetworkAvailable()) {
            _aiState.value = AiState.OFFLINE
            _connectionStatus.value = ConnectionStatus.OFFLINE
            _statusBanner.value = "No internet connection. Connect to reach Gemini backend."
            return
        }

        viewModelScope.launch {
            val modeToUse = if (forceResearch) FuryMode.RESEARCH else _selectedMode.value
            chatDao.insert(ChatEntity(role = "user", content = text, modeUsed = modeToUse.name))
            _aiState.value = AiState.PROCESSING
            _statusBanner.value = null

            try {
                val api = FuryRetrofitFactory.create(backendUrl.value)
                val topMemories = memoryDao.getTopMemories().map { "[${it.category}] ${it.content}" }
                val recentHistory = chatDao.getRecent().reversed().map {
                    ChatHistoryTurn(role = it.role, content = it.content)
                }

                val req = ChatRequest(
                    message = text,
                    mode = modeToUse.name,
                    memories = topMemories,
                    history = recentHistory
                )
                val response = if (forceResearch) api.runResearch(req) else api.sendChat(req)

                _connectionStatus.value = ConnectionStatus.ONLINE
                val citationText = response.citations.joinToString("\n") { "${it.title}: ${it.url}" }

                chatDao.insert(
                    ChatEntity(
                        role = "assistant",
                        content = response.reply,
                        modeUsed = response.modeUsed,
                        citations = citationText
                    )
                )

                response.memoryCandidate?.takeIf { it.isNotBlank() }?.let { mem ->
                    memoryDao.insert(MemoryEntity(category = "Auto", content = mem))
                }

                response.action?.let { payload ->
                    _aiState.value = AiState.EXECUTING
                    when (val res = actionEngine.execute(payload)) {
                        is ActionResult.Executed -> _statusBanner.value = res.message
                        is ActionResult.NeedsConfirmation -> _pendingConfirmation.value = res.confirmation
                        is ActionResult.Failed -> _statusBanner.value = res.reason
                    }
                }

                if (ttsEnabled.value) {
                    voiceEngine.speak(
                        text = response.reply,
                        onStart = { _aiState.value = AiState.SPEAKING },
                        onDone = { _aiState.value = AiState.IDLE }
                    )
                } else {
                    _aiState.value = AiState.IDLE
                }
            } catch (e: Exception) {
                _aiState.value = AiState.ERROR
                _connectionStatus.value = ConnectionStatus.ERROR
                _statusBanner.value = "Backend error: ${e.localizedMessage ?: "Request failed or timed out"}"
            }
        }
    }

    fun startVoiceCapture() {
        _aiState.value = AiState.LISTENING
        voiceEngine.startListening(
            onResult = { spoken -> sendQuery(spoken) },
            onError = { err ->
                _aiState.value = AiState.ERROR
                _statusBanner.value = err
            }
        )
    }

    fun stopVoiceOrSpeech() {
        voiceEngine.stopListening()
        voiceEngine.stopSpeaking()
        _aiState.value = AiState.IDLE
    }

    fun runDirectAction(payload: DeviceActionPayload) {
        _aiState.value = AiState.EXECUTING
        when (val res = actionEngine.execute(payload)) {
            is ActionResult.Executed -> _statusBanner.value = res.message
            is ActionResult.NeedsConfirmation -> _pendingConfirmation.value = res.confirmation
            is ActionResult.Failed -> _statusBanner.value = res.reason
        }
        _aiState.value = AiState.IDLE
    }

    fun addMemory(category: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            memoryDao.insert(MemoryEntity(category = category.ifBlank { "General" }, content = content.trim()))
        }
    }

    fun updateMemory(memory: MemoryEntity, newContent: String) {
        if (newContent.isBlank()) return
        viewModelScope.launch {
            memoryDao.update(memory.copy(content = newContent.trim(), updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteMemory(memory: MemoryEntity) {
        viewModelScope.launch { memoryDao.delete(memory) }
    }

    fun clearChatHistory() {
        viewModelScope.launch { chatDao.clearAll() }
    }

    fun addNeetLog(subject: String, topic: String, note: String, isWeak: Boolean) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            neetDao.insert(NeetLogEntity(subject = subject, topic = topic.trim(), note = note.trim(), isWeakTopic = isWeak))
        }
    }

    fun deleteNeetLog(log: NeetLogEntity) {
        viewModelScope.launch { neetDao.delete(log) }
    }

    fun updateBackendUrl(url: String) = viewModelScope.launch {
        prefs.setBackendUrl(url)
        refreshBackendHealth()
    }

    fun setTtsEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setTtsEnabled(enabled) }
    fun setWakeWordEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setWakeWordEnabled(enabled) }
    fun setWednesdayIsTest(isTest: Boolean) = viewModelScope.launch { prefs.setWednesdayIsTest(isTest) }

    private fun isNetworkAvailable(): Boolean {
        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }
}
