package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AiChatMessage
import com.example.ui.components.GlassCard
import com.example.ui.theme.HunterThemeTokens
import java.util.Locale

@Composable
fun AiAssistantScreen(
    messages: List<AiChatMessage>,
    streamingReply: String,
    isStreaming: Boolean,
    errorText: String?,
    ttsEnabled: Boolean,
    onToggleTts: (Boolean) -> Unit,
    onSendText: (String, (String) -> Unit) -> Unit,
    onClearHistory: () -> Unit,
    onDismissError: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = HunterThemeTokens.colors
    val reducedMotion = HunterThemeTokens.reducedMotion
    val listState = rememberLazyListState()

    var draft by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val ttsEngine = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
            }
        }
        instance
    }

    DisposableEffect(ttsEngine) {
        onDispose {
            ttsEngine.stop()
            ttsEngine.shutdown()
        }
    }

    val speakReply: (String) -> Unit = { reply ->
        if (ttsEnabled && reply.isNotBlank()) {
            ttsEngine.speak(reply.take(800), TextToSpeech.QUEUE_FLUSH, null, "hunter_reply")
        }
    }

    val voiceResultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull().orEmpty().trim()
        if (spoken.isNotEmpty()) {
            draft = spoken
        }
    }

    val launchVoiceCapture: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to your assistant")
        }
        try {
            voiceResultLauncher.launch(intent)
        } catch (_: Exception) {
            onNotify("Speech recognition is not available on this device.")
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchVoiceCapture()
        else onNotify("Microphone denied. You can continue typing.")
    }

    LaunchedEffect(messages.size, streamingReply) {
        val total = messages.size + (if (isStreaming) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    val avatarScale = if (!isStreaming || reducedMotion) 1f else {
        rememberInfiniteTransition(label = "orbPulse").animateFloat(
            initialValue = 0.96f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(750, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orbScale"
        ).value
    }

    val suggestions = listOf(
        "Plan a 20-min mobility reset",
        "How much sleep helps recovery?",
        "Explain protein in simple terms",
        "Summarize my training pace"
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ai_avatar_1797646623387),
                contentDescription = "Assistant avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .scale(avatarScale)
                    .clip(CircleShape)
                    .border(1.4.dp, colors.primary.copy(alpha = 0.65f), CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HUNTER AI",
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.sp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isStreaming) "THINKING..." else "READY • EDUCATIONAL GUIDANCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isStreaming) colors.primary else colors.success
                )
            }
            IconButton(
                onClick = {
                    val next = !ttsEnabled
                    onToggleTts(next)
                    if (!next) ttsEngine.stop()
                },
                modifier = Modifier.testTag("ai_tts_toggle")
            ) {
                Icon(
                    imageVector = if (ttsEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                    contentDescription = if (ttsEnabled) "Mute voice replies" else "Speak replies",
                    tint = if (ttsEnabled) colors.primary else colors.muted
                )
            }
            IconButton(
                onClick = { showClearConfirm = true },
                modifier = Modifier.testTag("ai_clear_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = "Clear conversation",
                    tint = colors.muted
                )
            }
        }

        if (errorText != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.error.copy(alpha = 0.14f))
                    .border(1.dp, colors.error.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismissError) { Text("Dismiss") }
                }
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && !isStreaming) {
                item {
                    GlassCard(accentBorder = true) {
                        Text(
                            text = "Strategic Fitness Companion",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ask about exercise form, recovery routines, hydration, balanced meals, or how to pace your week. Responses are educational and never replace medical advice.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.silver
                        )
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.role == "USER"
                ChatBubble(text = msg.text, fromUser = isUser)
            }

            if (isStreaming) {
                item {
                    ChatBubble(
                        text = streamingReply.ifBlank { "Analyzing your request..." },
                        fromUser = false,
                        isPending = streamingReply.isBlank()
                    )
                }
            }
        }

        // Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { prompt ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface)
                        .border(1.dp, colors.border, RoundedCornerShape(50))
                        .clickable(enabled = !isStreaming) {
                            onSendText(prompt, speakReply)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.silver,
                        maxLines = 1
                    )
                }
            }
        }

        // Input Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) launchVoiceCapture()
                    else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.testTag("ai_voice_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = "Voice input",
                    tint = colors.primary
                )
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(1500) },
                placeholder = { Text("Ask anything about fitness...") },
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input")
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = {
                    val msg = draft.trim()
                    if (msg.isNotEmpty() && !isStreaming) {
                        draft = ""
                        onSendText(msg, speakReply)
                    }
                },
                enabled = draft.isNotBlank() && !isStreaming,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (draft.isNotBlank() && !isStreaming) colors.primary
                        else colors.border
                    )
                    .testTag("ai_send_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send message",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear Conversation?") },
            text = { Text("This deletes your saved AI chat messages from your account.") },
            confirmButton = {
                Button(onClick = {
                    ttsEngine.stop()
                    onClearHistory()
                    showClearConfirm = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChatBubble(
    text: String,
    fromUser: Boolean,
    isPending: Boolean = false
) {
    val colors = HunterThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (fromUser) 18.dp else 4.dp,
                        bottomEnd = if (fromUser) 4.dp else 18.dp
                    )
                )
                .background(
                    if (fromUser) colors.primary.copy(alpha = 0.2f)
                    else colors.surface
                )
                .border(
                    width = 1.dp,
                    color = if (fromUser) colors.primary.copy(alpha = 0.55f) else colors.border,
                    shape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (fromUser) 18.dp else 4.dp,
                        bottomEnd = if (fromUser) 4.dp else 18.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(
                    text = if (fromUser) "YOU" else "HUNTER AI",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (fromUser) colors.primary else colors.silver
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isPending) colors.muted else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
