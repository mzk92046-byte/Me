package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.AppLanguage
import com.example.model.SupportChatMessage
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SupportChatDialog(
  messages: List<SupportChatMessage>,
  language: AppLanguage,
  onDismiss: () -> Unit,
  onSendMessage: (String) -> Unit
) {
  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  val quickPrompts = if (language == AppLanguage.ARABIC) {
    listOf(
      "أين طلبي الآن؟",
      "طلب استرجاع أو تعويض",
      "رقم هاتف المندوب",
      "هل الدفع الإلكتروني آمن؟"
    )
  } else {
    listOf(
      "Where is my order now?",
      "Request a refund",
      "Courier direct contact",
      "Payment security info"
    )
  }

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.92f)
        .padding(horizontal = 8.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(24.dp))
        .testTag("support_chat_dialog"),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(KupaGreenPrimary)
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.HeadsetMic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
              Text(
                text = if (language == AppLanguage.ARABIC) "الدعم الفني المباشر (24/7)" else "24/7 Live Support",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .background(Color(0xFF00E676), CircleShape)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (language == AppLanguage.ARABIC) "متاح الآن للرد الفوري" else "Online • Instant reply",
                  color = Color.White.copy(alpha = 0.85f),
                  fontSize = 11.sp
                )
              }
            }
          }

          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close",
              tint = Color.White
            )
          }
        }

        // Quick Prompt Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          quickPrompts.take(2).forEach { prompt ->
            SuggestionChip(
              onClick = {
                onSendMessage(prompt)
              },
              label = { Text(prompt, fontSize = 11.sp) },
              colors = SuggestionChipDefaults.suggestionChipColors(
                containerColor = KupaGreenLight
              )
            )
          }
        }

        // Messages list
        LazyColumn(
          state = listState,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(messages) { msg ->
            val isUser = msg.isUser
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
            ) {
              Box(
                modifier = Modifier
                  .widthIn(max = 280.dp)
                  .background(
                    color = if (isUser) KupaGreenPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(
                      topStart = 16.dp,
                      topEnd = 16.dp,
                      bottomStart = if (isUser) 16.dp else 4.dp,
                      bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                  )
                  .padding(12.dp)
              ) {
                Column {
                  Text(
                    text = msg.message,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = msg.time,
                    color = if (isUser) Color.White.copy(alpha = 0.7f) else TextMuted,
                    fontSize = 9.sp,
                    modifier = Modifier.align(if (isUser) Alignment.End else Alignment.Start)
                  )
                }
              }
            }
          }
        }

        // Input bar
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shadowElevation = 6.dp,
          color = MaterialTheme.colorScheme.surface
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = inputText,
              onValueChange = { inputText = it },
              placeholder = {
                Text(
                  text = if (language == AppLanguage.ARABIC) "اكتب استفسارك هنا..." else "Type your inquiry here...",
                  fontSize = 13.sp
                )
              },
              modifier = Modifier
                .weight(1f)
                .testTag("support_input_field"),
              shape = RoundedCornerShape(24.dp),
              maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
              onClick = {
                if (inputText.isNotBlank()) {
                  val text = inputText
                  inputText = ""
                  onSendMessage(text)
                }
              },
              modifier = Modifier
                .size(44.dp)
                .background(KupaGreenPrimary, CircleShape)
                .testTag("support_send_btn")
            ) {
              Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Send",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }
    }
  }
}
