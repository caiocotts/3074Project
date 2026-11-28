package ca.georgebrown.keags.a3074project.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ca.georgebrown.keags.a3074project.chat.ChatService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class ChatMessage(val author: String, val text: String)

private val chatMessagesSaver = listSaver<List<ChatMessage>, String>(
    save = { messages -> messages.flatMap { listOf(it.author, it.text) } },
    restore = { saved -> saved.chunked(2).map { ChatMessage(it[0], it[1]) } },
)

@Composable
fun ChatScreen(
    service: ChatService,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var input by rememberSaveable { mutableStateOf("") }
    var messages by rememberSaveable(stateSaver = chatMessagesSaver) {
        mutableStateOf(emptyList<ChatMessage>())
    }
    var isSending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onBack) { Text("Back") }
            Text(
                text = "Chat",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(messages) { _, message ->
                Column {
                    Text(message.author, style = MaterialTheme.typography.labelLarge)
                    Text(message.text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        if (isSending) {
            Text("Waiting for response...")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Message") },
                modifier = Modifier.weight(1f),
            )
            Button(
                enabled = input.isNotBlank() && !isSending,
                onClick = {
                    val message = input.trim()
                    input = ""
                    messages = messages + ChatMessage("You", message)
                    isSending = true
                    scope.launch {
                        try {
                            val reply = service.sendMessage(message)
                            messages = messages + ChatMessage("Assistant", reply)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            messages = messages + ChatMessage(
                                "Assistant",
                                "Unable to get a response. Please try again.",
                            )
                        } finally {
                            isSending = false
                        }
                    }
                },
            ) {
                Text("Send")
            }
        }
    }
}
