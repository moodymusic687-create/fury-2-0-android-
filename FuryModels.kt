package com.fury.assistant.model

enum class AiState(val label: String) {
    IDLE("STANDBY"),
    LISTENING("LISTENING"),
    PROCESSING("THINKING"),
    SPEAKING("SPEAKING"),
    EXECUTING("EXECUTING"),
    ERROR("ERROR"),
    OFFLINE("OFFLINE")
}

enum class ConnectionStatus(val label: String) {
    CHECKING("Checking Backend"),
    ONLINE("Gemini Connected"),
    OFFLINE("Offline"),
    ERROR("Backend Unavailable")
}

enum class FuryMode(val displayName: String) {
    AUTO("Auto Adaptive"),
    GENERAL("General Assistant"),
    RESEARCH("Research Mode"),
    TEACHER("Teacher Mode"),
    NEET_MENTOR("NEET Mentor"),
    ENGINEER("Engineer Mode"),
    STRATEGIST("Strategist Mode"),
    PRODUCTIVITY("Productivity Mode"),
    CREATIVE("Creative Mode"),
    EXECUTION("Execution Mode"),
    PERSONAL("Personal Assistant")
}

data class PendingActionConfirmation(
    val title: String,
    val description: String,
    val onConfirm: () -> Unit
)
