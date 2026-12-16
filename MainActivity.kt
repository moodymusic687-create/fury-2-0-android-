package com.fury.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fury.assistant.model.AiState
import com.fury.assistant.ui.screens.*
import com.fury.assistant.ui.theme.FuryColors
import com.fury.assistant.ui.theme.FuryTheme
import com.fury.assistant.viewmodel.FuryViewModel
import com.fury.assistant.voice.FuryVoiceForegroundService

class MainActivity : ComponentActivity() {
    private val viewModel: FuryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FuryTheme {
                FuryRootApp(viewModel)
            }
        }
    }
}

@Composable
fun FuryRootApp(viewModel: FuryViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val aiState by viewModel.aiState.collectAsState()
    val amplitude by viewModel.voiceEngine.amplitude.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()
    val selectedMode by viewModel.selectedMode.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    val memories by viewModel.memories.collectAsState()
    val neetLogs by viewModel.neetLogs.collectAsState()
    val backendUrl by viewModel.backendUrl.collectAsState()
    val ttsEnabled by viewModel.ttsEnabled.collectAsState()
    val wakeWordEnabled by viewModel.wakeWordEnabled.collectAsState()
    val wednesdayIsTest by viewModel.wednesdayIsTest.collectAsState()

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceCapture()
        }
    }

    val triggerVoice: () -> Unit = {
        if (aiState == AiState.LISTENING || aiState == AiState.SPEAKING) {
            viewModel.stopVoiceOrSpeech()
        } else {
            val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (hasMic) viewModel.startVoiceCapture() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Confirmation dialog for sensitive actions (Call / SMS)
    pendingConfirmation?.let { confirm ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissConfirmation() },
            title = { Text(confirm.title) },
            text = { Text(confirm.description) },
            confirmButton = {
                TextButton(onClick = {
                    confirm.onConfirm()
                    viewModel.dismissConfirmation()
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissConfirmation() }) { Text("Cancel") }
            }
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "dashboard"

    Scaffold(
        containerColor = FuryColors.MidnightBlack,
        bottomBar = {
            NavigationBar(containerColor = FuryColors.DeepNavy) {
                val items = listOf(
                    Triple("dashboard", "Core", Icons.Rounded.AutoAwesome),
                    Triple("chat", "Chat", Icons.Rounded.ChatBubbleOutline),
                    Triple("neet", "NEET", Icons.Rounded.School),
                    Triple("controls", "Controls", Icons.Rounded.PhonelinkSetup),
                    Triple("settings", "System", Icons.Rounded.Settings)
                )
                items.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FuryColors.Lavender,
                            selectedTextColor = FuryColors.Lavender,
                            unselectedIconColor = FuryColors.TextSecondary,
                            unselectedTextColor = FuryColors.TextSecondary,
                            indicatorColor = FuryColors.SoftViolet.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                DashboardScreen(
                    aiState = aiState,
                    amplitude = amplitude,
                    connectionStatus = connectionStatus,
                    selectedMode = selectedMode,
                    statusBanner = statusBanner,
                    onCoreClick = triggerVoice,
                    onRefreshHealth = { viewModel.refreshBackendHealth() },
                    onSendText = { viewModel.sendQuery(it) },
                    onDismissBanner = { viewModel.dismissBanner() },
                    onNavigate = { navController.navigate(it) { launchSingleTop = true } }
                )
            }
            composable("chat") {
                ChatScreen(
                    messages = messages,
                    aiState = aiState,
                    selectedMode = selectedMode,
                    onSelectMode = { viewModel.selectMode(it) },
                    onSend = { viewModel.sendQuery(it) },
                    onClearHistory = { viewModel.clearChatHistory() }
                )
            }
            composable("research") {
                ResearchScreen(
                    onRunResearch = { q ->
                        viewModel.sendQuery(q, forceResearch = true)
                        navController.navigate("chat")
                    }
                )
            }
            composable("neet") {
                NeetMentorScreen(
                    logs = neetLogs,
                    wednesdayIsTest = wednesdayIsTest,
                    onToggleWednesday = { viewModel.setWednesdayIsTest(it) },
                    onAddLog = { s, t, n, w -> viewModel.addNeetLog(s, t, n, w) },
                    onDeleteLog = { viewModel.deleteNeetLog(it) },
                    onAskMentor = { prompt ->
                        viewModel.sendQuery(prompt)
                        navController.navigate("chat")
                    }
                )
            }
            composable("controls") {
                ControlsScreen(onExecute = { viewModel.runDirectAction(it) })
            }
            composable("memory") {
                MemoryScreen(
                    memories = memories,
                    onAdd = { c, text -> viewModel.addMemory(c, text) },
                    onDelete = { viewModel.deleteMemory(it) }
                )
            }
            composable("settings") {
                SettingsScreen(
                    backendUrl = backendUrl,
                    ttsEnabled = ttsEnabled,
                    wakeWordEnabled = wakeWordEnabled,
                    onUpdateBackendUrl = { viewModel.updateBackendUrl(it) },
                    onToggleTts = { viewModel.setTtsEnabled(it) },
                    onToggleWakeWord = { enabled ->
                        viewModel.setWakeWordEnabled(enabled)
                        val svcIntent = Intent(context, FuryVoiceForegroundService::class.java)
                        if (enabled) ContextCompat.startForegroundService(context, svcIntent)
                        else context.stopService(svcIntent)
                    }
                )
            }
        }
    }
}
