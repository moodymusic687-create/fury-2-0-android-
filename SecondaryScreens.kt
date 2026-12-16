package com.fury.assistant.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fury.assistant.data.local.ChatEntity
import com.fury.assistant.data.local.MemoryEntity
import com.fury.assistant.data.local.NeetLogEntity
import com.fury.assistant.data.remote.DeviceActionPayload
import com.fury.assistant.model.AiState
import com.fury.assistant.model.FuryMode
import com.fury.assistant.ui.components.FuryLogo
import com.fury.assistant.ui.theme.FuryColors
import com.fury.assistant.ui.theme.FuryGlass

@Composable
fun ChatScreen(
    messages: List<ChatEntity>,
    aiState: AiState,
    selectedMode: FuryMode,
    onSelectMode: (FuryMode) -> Unit,
    onSend: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FuryColors.MidnightBlack)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("FURY Chat", color = FuryColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = onClearHistory) {
                Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear History", tint = FuryColors.TextSecondary)
            }
        }

        // Mode Selector Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FuryMode.entries.forEach { mode ->
                val selected = mode == selectedMode
                Text(
                    text = mode.displayName,
                    color = if (selected) FuryColors.MidnightBlack else FuryColors.TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(FuryGlass.PillShape)
                        .background(if (selected) FuryColors.Lavender else FuryColors.GlassSurface)
                        .border(FuryGlass.Border, FuryGlass.PillShape)
                        .clickable { onSelectMode(mode) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Column(
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        color = if (isUser) FuryColors.SoftViolet.copy(alpha = 0.25f) else FuryColors.GlassSurface,
                        shape = FuryGlass.Shape,
                        border = FuryGlass.Border,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!isUser) {
                                Text(msg.modeUsed, color = FuryColors.ElectricBlue, fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                            Text(msg.content, color = FuryColors.TextPrimary, fontSize = 14.sp)
                            if (msg.citations.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(msg.citations, color = FuryColors.Lavender, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        if (aiState == AiState.PROCESSING) {
            Text("Thinking...", color = FuryColors.ElectricBlue, fontSize = 12.sp, modifier = Modifier.padding(vertical = 4.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(FuryGlass.PillShape)
                .background(FuryColors.GlassSurface)
                .border(FuryGlass.Border, FuryGlass.PillShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Message FURY...", color = FuryColors.TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FuryColors.MidnightBlack.copy(alpha = 0f),
                    unfocusedBorderColor = FuryColors.MidnightBlack.copy(alpha = 0f),
                    focusedTextColor = FuryColors.TextPrimary,
                    unfocusedTextColor = FuryColors.TextPrimary
                ),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(onClick = {
                if (draft.isNotBlank()) {
                    onSend(draft)
                    draft = ""
                }
            }) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = FuryColors.Lavender)
            }
        }
    }
}

@Composable
fun ResearchScreen(
    onRunResearch: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FuryColors.MidnightBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Research Engine", color = FuryColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Verified web & academic synthesis with source links via Gemini backend.",
            color = FuryColors.TextSecondary,
            fontSize = 13.sp
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Research topic or claim to verify") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = FuryColors.TextPrimary,
                unfocusedTextColor = FuryColors.TextPrimary,
                focusedBorderColor = FuryColors.ElectricBlue,
                unfocusedBorderColor = FuryColors.GlassBorder
            )
        )
        Button(
            onClick = {
                if (query.isNotBlank()) {
                    onRunResearch(query)
                    query = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = FuryColors.SoftViolet),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.TravelExplore, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Run Verified Research")
        }
    }
}

@Composable
fun NeetMentorScreen(
    logs: List<NeetLogEntity>,
    wednesdayIsTest: Boolean,
    onToggleWednesday: (Boolean) -> Unit,
    onAddLog: (String, String, String, Boolean) -> Unit,
    onDeleteLog: (NeetLogEntity) -> Unit,
    onAskMentor: (String) -> Unit
) {
    var subject by remember { mutableStateOf("Biology") }
    var topic by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FuryColors.MidnightBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("NEET 2028 Mentor", color = FuryColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

        Surface(color = FuryColors.GlassSurface, shape = FuryGlass.Shape, border = FuryGlass.Border) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Daily Anchor Schedule", color = FuryColors.Lavender, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text("Coaching: 3:30 PM – 8:30 PM | Revision: Post-9:00 PM", color = FuryColors.TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (wednesdayIsTest) "Wednesday: Test Analysis & Error Review" else "Wednesday: Light Revision & Catch-Up",
                        color = FuryColors.ElectricBlue,
                        fontSize = 12.sp
                    )
                    Switch(checked = wednesdayIsTest, onCheckedChange = onToggleWednesday)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Physics", "Chemistry", "Biology").forEach { sub ->
                FilterChip(
                    selected = subject == sub,
                    onClick = { subject = sub },
                    label = { Text(sub) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("Weak topic / chapter") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = FuryColors.TextPrimary, unfocusedTextColor = FuryColors.TextPrimary)
            )
            Button(
                onClick = {
                    if (topic.isNotBlank()) {
                        onAddLog(subject, topic, note.ifBlank { "Needs NCERT revision" }, true)
                        topic = ""
                        note = ""
                    }
                }
            ) { Text("Log") }
        }

        Button(
            onClick = { onAskMentor("Create a realistic post-9 PM NCERT revision plan for $subject focusing on weak topics.") },
            colors = ButtonDefaults.buttonColors(containerColor = FuryColors.SoftViolet),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Post-9 PM Study Plan")
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs, key = { it.id }) { item ->
                Surface(color = FuryColors.GlassSurface, shape = FuryGlass.Shape, border = FuryGlass.Border) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.subject} • ${item.topic}", color = FuryColors.Lavender, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(item.note, color = FuryColors.TextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { onDeleteLog(item) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FuryColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ControlsScreen(onExecute: (DeviceActionPayload) -> Unit) {
    var appQuery by remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FuryColors.MidnightBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Android Action Engine", color = FuryColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("Allowlisted official Android intents & hardware controls.", color = FuryColors.TextSecondary, fontSize = 12.sp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = appQuery,
                onValueChange = { appQuery = it },
                label = { Text("App name (e.g. YouTube)") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = FuryColors.TextPrimary, unfocusedTextColor = FuryColors.TextPrimary)
            )
            Button(onClick = { if (appQuery.isNotBlank()) onExecute(DeviceActionPayload("OPEN_APP", appQuery)) }) {
                Text("Open")
            }
        }

        val actions = listOf(
            "Flashlight ON" to DeviceActionPayload("FLASHLIGHT_ON"),
            "Flashlight OFF" to DeviceActionPayload("FLASHLIGHT_OFF"),
            "Wi-Fi Settings" to DeviceActionPayload("OPEN_WIFI"),
            "Bluetooth Settings" to DeviceActionPayload("OPEN_BLUETOOTH"),
            "Alarm (6:00 AM)" to DeviceActionPayload("SET_ALARM", "Wake Up", 6, 0),
            "Timer (25 min)" to DeviceActionPayload("SET_TIMER", "Study Focus", null, 25),
            "Media Play/Pause" to DeviceActionPayload("MEDIA_TOGGLE"),
            "Device Info" to DeviceActionPayload("OPEN_DEVICE_INFO")
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(actions) { (label, payload) ->
                Surface(
                    color = FuryColors.GlassSurface,
                    shape = FuryGlass.Shape,
                    border = FuryGlass.Border,
                    modifier = Modifier.fillMaxWidth().clickable { onExecute(payload) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = FuryColors.TextPrimary, fontSize = 14.sp)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = FuryColors.Lavender)
                    }
                }
            }
        }
    }
}

@Composable
fun MemoryScreen(
    memories: List<MemoryEntity>,
    onAdd: (String, String) -> Unit,
    onDelete: (MemoryEntity) -> Unit
) {
    var category by remember { mutableStateOf("Preference") }
    var content by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FuryColors.MidnightBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Memory Core", color = FuryColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Save a preference or project note") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = FuryColors.TextPrimary, unfocusedTextColor = FuryColors.TextPrimary)
            )
            Button(onClick = {
                if (content.isNotBlank()) {
                    onAdd(category, content)
                    content = ""
                }
            }) { Text("Save") }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(memories, key = { it.id }) { mem ->
                Surface(color = FuryColors.GlassSurface, shape = FuryGlass.Shape, border = FuryGlass.Border) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mem.category, color = FuryColors.ElectricBlue, fontSize = 11.sp)
                            Text(mem.content, color = FuryColors.TextPrimary, fontSize = 13.sp)
                        }
                        IconButton(onClick = { onDelete(mem) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = FuryColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    backendUrl: String,
    ttsEnabled: Boolean,
    wakeWordEnabled: Boolean,
    onUpdateBackendUrl: (String) -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onToggleWakeWord: (Boolean) -> Unit
) {
    var urlDraft by remember(backendUrl) { mutableStateOf(backendUrl) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FuryColors.MidnightBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FuryLogo(size = 28.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text("FURY 2.0 Settings", color = FuryColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("THINK BEYOND. ACT SMARTER.", color = FuryColors.Lavender, fontSize = 11.sp)
            }
        }

        OutlinedTextField(
            value = urlDraft,
            onValueChange = { urlDraft = it },
            label = { Text("Gemini Backend URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = FuryColors.TextPrimary, unfocusedTextColor = FuryColors.TextPrimary)
        )
        Button(onClick = { onUpdateBackendUrl(urlDraft) }) { Text("Save & Test Backend") }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Voice Output (TTS)", color = FuryColors.TextPrimary)
            Switch(checked = ttsEnabled, onCheckedChange = onToggleTts)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Foreground Mic Standby", color = FuryColors.TextPrimary)
                Text("Shows persistent notification while active", color = FuryColors.TextSecondary, fontSize = 11.sp)
            }
            Switch(checked = wakeWordEnabled, onCheckedChange = onToggleWakeWord)
        }

        OutlinedButton(
            onClick = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("App Permissions & Funtouch Battery Settings")
        }
    }
}
