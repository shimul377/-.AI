package com.shimu.ai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shimu.ai.ai.ChatMessage
import com.shimu.ai.ai.GeminiProvider
import com.shimu.ai.data.SettingsStore
import com.shimu.ai.voice.Speaker\nimport com.shimu.ai.voice.Listener\nimport androidx.activity.compose.rememberLauncherForActivityResult\nimport androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import kotlinx.coroutines.launch

@Composable
fun ChatScreen() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val speaker = remember { Speaker(context) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, loading) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    var listenerRef: Listener? = null
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) listenerRef?.start() else error = "মাইকের অনুমতি দিতে হবে"
    }
    fun send() {
        val text = input.trim()
        if (text.isEmpty() || loading) return
        if (store.apiKey.isBlank()) {
            error = "আগে মেনু থেকে API সেটিংসে গিয়ে key সেভ করুন।"
            return
        }
        error = ""
        messages.add(ChatMessage(true, text))
        input = ""
        loading = true
        val snapshot = messages.toList()
        scope.launch {
            val provider = GeminiProvider(store.apiKey, store.model)
            val result = provider.reply(snapshot)
            result.onSuccess { messages.add(ChatMessage(false, it)); speaker.speak(it) }
            result.onFailure { error = "সমস্যা: " + (it.message ?: "অজানা") }
            loading = false
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { m ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (m.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .background(
                                if (m.fromUser) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp)
                    ) { Text(m.text) }
                }
            }
        }
        if (loading) Text("শিমু ভাবছে...", modifier = Modifier.padding(4.dp))
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(4.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("শিমুকে কিছু বলুন...") },
                modifier = Modifier.weight(1f),
                maxLines = 4
            )
            Button(onClick = {
                if (listenerRef == null) {
                    listenerRef = Listener(context, { t -> input = t; send() }, { e -> error = e })
                }
                micLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            }, enabled = !loading) { Text("🎤") }
            Button(onClick = { send() }, enabled = !loading) { Text("পাঠান") }
        }
    }
}
