package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AgentChatMessage
import com.example.ui.theme.StudioSuccess

private val QUICK_MISSIONS =
  listOf(
    "Buatkan rancangan video promo 10 detik siap render",
    "Simpan 1 hook FYP produk viral ke Koleksi saya",
    "Rekomendasi produk apa yang paling mudah FYP minggu ini",
    "Buat rencana konten TikTok 7 hari dari data tersimpan saya",
  )

@Composable
fun AiAgentScreen(
  messages: List<AgentChatMessage>,
  inputText: String,
  isBusy: Boolean,
  errorBanner: String?,
  onInputChange: (String) -> Unit,
  onSendMessage: (String?) -> Unit,
  onOpenVideoStudio: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()) {
      // Top Agent Banner & Quick Missions
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(36.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.SmartToy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Agen AI Promosi & Strategi",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Terhubung ke Firestore Koleksi, Produk FYP & Video Studio",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          QUICK_MISSIONS.forEach { mission ->
            AssistChip(
              onClick = { if (!isBusy) onSendMessage(mission) },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                )
              },
              label = { Text(mission, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }
      }

      // Chat Messages
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(messages, key = { it.id }) { msg ->
          AgentMessageBubble(
            message = msg,
            onOpenVideoStudio = onOpenVideoStudio,
          )
        }

        if (isBusy) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainer,
              shape = RoundedCornerShape(16.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Text(
                  text = "Agen AI sedang memproses strategi & aksi...",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      if (!errorBanner.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = errorBanner,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      // Bottom Input Bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier =
          Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            placeholder = { Text("Tulis misi untuk Agen AI...") },
            maxLines = 4,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).testTag("agent_input"),
          )
          FilledIconButton(
            onClick = { onSendMessage(null) },
            enabled = !isBusy && inputText.isNotBlank(),
            colors =
              IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
              ),
            modifier = Modifier.size(48.dp).testTag("agent_send_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = "Kirim perintah ke Agen AI",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AgentMessageBubble(
  message: AgentChatMessage,
  onOpenVideoStudio: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      color =
        if (message.isUser) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainer,
      shape =
        RoundedCornerShape(
          topStart = 18.dp,
          topEnd = 18.dp,
          bottomStart = if (message.isUser) 18.dp else 4.dp,
          bottomEnd = if (message.isUser) 4.dp else 18.dp,
        ),
      modifier =
        Modifier
          .widthIn(max = 520.dp)
          .border(
            width = 1.dp,
            color =
              if (message.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
              else MaterialTheme.colorScheme.outlineVariant,
            shape =
              RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp,
              ),
          ),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (message.toolActions.isNotEmpty()) {
          message.toolActions.forEach { actionLabel ->
            Surface(
              color = StudioSuccess.copy(alpha = 0.16f),
              shape = RoundedCornerShape(50),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = StudioSuccess,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = actionLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = StudioSuccess,
                )
              }
            }
          }
        }

        Text(
          text = message.text,
          style = MaterialTheme.typography.bodyMedium,
          color =
            if (message.isUser) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
        )

        if (message.hasVideoDraftReady) {
          Button(
            onClick = onOpenVideoStudio,
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("agent_open_video_studio_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.MovieCreation,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Buka di Video Studio →")
          }
        }
      }
    }
  }
}
