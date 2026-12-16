package com.fury.assistant.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fury.assistant.model.AiState
import com.fury.assistant.model.ConnectionStatus
import com.fury.assistant.model.FuryMode
import com.fury.assistant.ui.components.AiCoreOrb
import com.fury.assistant.ui.components.FuryLogo
import com.fury.assistant.ui.theme.FuryColors
import com.fury.assistant.ui.theme.FuryGlass

@Composable
fun DashboardScreen(
    aiState: AiState,
    amplitude: Float,
    connectionStatus: ConnectionStatus,
    selectedMode: FuryMode,
    statusBanner: String?,
    onCoreClick: () -> Unit,
    onRefreshHealth: () -> Unit,
    onSendText: (String) -> Unit,
    onDismissBanner: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        FuryColors.MidnightBlack,
                        FuryColors.DeepNavy.copy(alpha = 0.7f),
                        FuryColors.MidnightBlack
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Identity & Real Connection Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FuryLogo(size = 30.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "FURY 2.0",
                            color = FuryColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = selectedMode.displayName,
                            color = FuryColors.Lavender,
                            fontSize = 11.sp
                        )
                    }
                }

                // Real Connection Status Pill
                val statusColor = when (connectionStatus) {
                    ConnectionStatus.ONLINE -> FuryColors.SuccessMint
                    ConnectionStatus.CHECKING -> FuryColors.WarningAmber
                    ConnectionStatus.OFFLINE, ConnectionStatus.ERROR -> FuryColors.ErrorCoral
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(FuryGlass.PillShape)
                        .background(FuryColors.GlassSurface)
                        .border(FuryGlass.Border, FuryGlass.PillShape)
                        .clickable(onClick = onRefreshHealth)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = connectionStatus.label,
                        color = FuryColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Optional Status / Action Banner
            if (statusBanner != null) {
                Surface(
                    color = FuryColors.GlassSurface,
                    shape = FuryGlass.Shape,
                    border = FuryGlass.Border,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = statusBanner,
                            color = FuryColors.TextPrimary,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissBanner, modifier = Modifier.size(20.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = FuryColors.TextSecondary)
                        }
                    }
                }
            }

            // Central Animated AI Core
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AiCoreOrb(
                    state = aiState,
                    amplitude = amplitude,
                    onClick = onCoreClick
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (aiState == AiState.LISTENING) "Tap core to stop" else "Tap core to speak",
                    color = FuryColors.TextSecondary,
                    fontSize = 12.sp
                )
            }

            // Minimal Quick-Action Icons: Study, Research, Phone Control, System, History
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionButton(Icons.Rounded.School, "Study") { onNavigate("neet") }
                QuickActionButton(Icons.Rounded.TravelExplore, "Research") { onNavigate("research") }
                QuickActionButton(Icons.Rounded.PhonelinkSetup, "Controls") { onNavigate("controls") }
                QuickActionButton(Icons.Rounded.Memory, "Memory") { onNavigate("memory") }
                QuickActionButton(Icons.Rounded.History, "History") { onNavigate("chat") }
            }

            // Compact Glassmorphic Command Input Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(FuryGlass.PillShape)
                    .background(FuryColors.GlassSurface)
                    .border(FuryGlass.Border, FuryGlass.PillShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = onCoreClick,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (aiState == AiState.LISTENING) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = "Voice",
                        tint = if (aiState == AiState.LISTENING) FuryColors.ElectricBlue else FuryColors.Lavender
                    )
                }

                BasicTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    textStyle = TextStyle(color = FuryColors.TextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(FuryColors.Lavender),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    decorationBox = { inner ->
                        if (inputText.isEmpty()) {
                            Text(
                                text = "Ask FURY anything...",
                                color = FuryColors.TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                        inner()
                    }
                )

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendText(inputText)
                            inputText = ""
                            onNavigate("chat")
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FuryColors.SoftViolet.copy(alpha = 0.28f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        tint = FuryColors.Lavender,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(FuryGlass.Shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(FuryColors.GlassSurface)
                .border(FuryGlass.Border, CircleShape)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = FuryColors.Lavender,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = FuryColors.TextSecondary,
            fontSize = 11.sp
        )
    }
}
