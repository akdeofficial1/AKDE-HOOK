package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.TikTokContentAnalysis
import com.example.model.TikTokSourceType
import com.example.ui.theme.StudioSuccess
import com.example.viewmodel.AsyncUiState
import com.example.viewmodel.CollectionUiState

@Composable
fun TikTokAuditScreen(
  sourceType: TikTokSourceType,
  titleHint: String,
  notesOrScript: String,
  extractedFrames: List<Bitmap>,
  isExtractingMedia: Boolean,
  pickedLabel: String?,
  auditState: AsyncUiState<TikTokContentAnalysis>,
  historyState: CollectionUiState<List<TikTokContentAnalysis>>,
  savedIds: Set<String>,
  onSourceTypeChange: (TikTokSourceType) -> Unit,
  onTitleHintChange: (String) -> Unit,
  onNotesOrScriptChange: (String) -> Unit,
  onVideoPicked: (Uri?) -> Unit,
  onScreenshotPicked: (Uri?) -> Unit,
  onClearMedia: () -> Unit,
  onAnalyzeClick: () -> Unit,
  onSaveAudit: (TikTokContentAnalysis) -> Unit,
  onDeleteAudit: (String) -> Unit,
  onSendToVideoStudio: (TikTokContentAnalysis) -> Unit,
  onCopiedText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current

  val videoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      onVideoPicked(uri)
    }

  val screenshotPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      onScreenshotPicked(uri)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(22.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = "AUDIT KONTEN TIKTOK",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
            Text(
              text = "Analisa Video Draf, Statistik Studio, atau Naskah",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                "AI mengecek kekuatan hook 3 detik pertama, estimasi retensi penonton, serta memberikan perbaikan kalimat pembuka dan CTA.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(22.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp)),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = "Pilih Mode Analisa",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              TikTokSourceType.entries.forEach { mode ->
                FilterChip(
                  selected = sourceType == mode,
                  onClick = { onSourceTypeChange(mode) },
                  label = { Text(mode.label) },
                  modifier = Modifier.testTag("tiktok_mode_${mode.wireValue}"),
                )
              }
            }

            if (sourceType == TikTokSourceType.VIDEO_DRAFT) {
              OutlinedButton(
                onClick = {
                  videoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                  )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_tiktok_video_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.VideoLibrary,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pilih Video Draf dari Galeri")
              }
            } else if (sourceType == TikTokSourceType.SCREENSHOT_STATS) {
              OutlinedButton(
                onClick = {
                  screenshotPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_tiktok_stats_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddPhotoAlternate,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pilih Screenshot TikTok Studio / Insights")
              }
            }

            if (isExtractingMedia) {
              LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (extractedFrames.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = pickedLabel ?: "Media siap diaudit",
                    style = MaterialTheme.typography.labelMedium,
                    color = StudioSuccess,
                    fontWeight = FontWeight.Bold,
                  )
                  TextButton(onClick = onClearMedia) { Text("Hapus Media") }
                }

                Row(
                  modifier = Modifier.horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  extractedFrames.forEachIndexed { idx, bmp ->
                    Image(
                      bitmap = bmp.asImageBitmap(),
                      contentDescription = "Preview frame ${idx + 1}",
                      contentScale = ContentScale.Crop,
                      modifier =
                        Modifier
                          .size(width = 92.dp, height = 136.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(12.dp),
                          ),
                    )
                  }
                }
              }
            }

            OutlinedTextField(
              value = titleHint,
              onValueChange = onTitleHintChange,
              label = { Text("Judul / Topik Video") },
              placeholder = { Text("Contoh: Review skincare malam anti kusam") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("tiktok_title_input"),
            )

            OutlinedTextField(
              value = notesOrScript,
              onValueChange = onNotesOrScriptChange,
              label = {
                Text(
                  when (sourceType) {
                    TikTokSourceType.VIDEO_DRAFT -> "Catatan Konteks / Spoken Hook Video"
                    TikTokSourceType.SCREENSHOT_STATS -> "Catat Angka / Masalah Drop-Off (Opsional)"
                    TikTokSourceType.SCRIPT_CAPTION -> "Naskah Video & Caption TikTok"
                  }
                )
              },
              placeholder = {
                Text("Tempel skrip, spoken hook 3 detik, atau keterangan statistik di sini...")
              },
              minLines = 3,
              maxLines = 6,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("tiktok_notes_input"),
            )

            val isAnalyzing = auditState is AsyncUiState.Loading
            Button(
              onClick = onAnalyzeClick,
              enabled = !isAnalyzing && !isExtractingMedia,
              shape = RoundedCornerShape(16.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = Color.White,
                ),
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("analyze_tiktok_button"),
            ) {
              if (isAnalyzing) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Mengaudit Konten TikTok...")
              } else {
                Icon(
                  imageVector = Icons.Rounded.Analytics,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Analisa Konten TikTok",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      when (auditState) {
        is AsyncUiState.Idle -> Unit
        is AsyncUiState.Loading -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                  text = "Mengevaluasi hook 3 detik, pacing retensi, dan optimasi CTA...",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        is AsyncUiState.Error -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                )
                Text(
                  text = auditState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onAnalyzeClick) { Text("Coba Lagi") }
              }
            }
          }
        }

        is AsyncUiState.Success -> {
          val audit = auditState.data
          val isSaved = savedIds.contains(audit.id)
          item {
            TikTokAuditResultCard(
              audit = audit,
              isSaved = isSaved,
              onSave = { onSaveAudit(audit) },
              onSendToVideo = { onSendToVideoStudio(audit) },
              onCopyHook = {
                clipboardManager.setText(AnnotatedString(audit.rewrittenHook))
                onCopiedText("Hook revisi disalin.")
              },
            )
          }
        }
      }

      item {
        Text(
          text = "Riwayat Audit TikTok (Cloud)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 6.dp),
        )
      }

      when (historyState) {
        is CollectionUiState.Loading -> {
          item {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
          }
        }
        is CollectionUiState.Error -> {
          item {
            Text(
              text = historyState.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
        is CollectionUiState.Success -> {
          val list = historyState.data
          if (list.isEmpty()) {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Belum ada riwayat audit tersimpan.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          } else {
            items(list, key = { it.id }) { item ->
              TikTokHistoryCard(
                item = item,
                onSendToVideo = { onSendToVideoStudio(item) },
                onDelete = { onDeleteAudit(item.id) },
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun TikTokAuditResultCard(
  audit: TikTokContentAnalysis,
  isSaved: Boolean,
  onSave: () -> Unit,
  onSendToVideo: () -> Unit,
  onCopyHook: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = audit.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ScoreMetricPill(
          label = "Skor Hook 3d",
          score = audit.hookScore.toInt(),
          accent = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
        )
        ScoreMetricPill(
          label = "Skor Retensi",
          score = audit.retentionScore.toInt(),
          accent = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.weight(1f),
        )
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Diagnosis Konten",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = audit.summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (audit.strengths.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Kelebihan Saat Ini",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = StudioSuccess,
          )
          audit.strengths.forEach { s ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = StudioSuccess,
                modifier = Modifier.size(16.dp).padding(top = 2.dp),
              )
              Text(
                text = s,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      if (audit.improvements.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Saran Perbaikan Konkret",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.tertiary,
          )
          audit.improvements.forEach { imp ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.TipsAndUpdates,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(16.dp).padding(top = 2.dp),
              )
              Text(
                text = imp,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Rekomendasi Hook Versi Perbaikan",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            IconButton(onClick = onCopyHook, modifier = Modifier.size(34.dp)) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Salin hook perbaikan",
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Text(
            text = "\"${audit.rewrittenHook}\"",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "CTA: ${audit.recommendedCta}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onSave,
          enabled = !isSaved,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_tiktok_audit_button"),
        ) {
          Icon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isSaved) "Tersimpan" else "Simpan Audit")
        }

        Button(
          onClick = onSendToVideo,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1.3f).height(48.dp).testTag("tiktok_to_video_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MovieCreation,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Jadikan Video")
        }
      }
    }
  }
}

@Composable
private fun ScoreMetricPill(
  label: String,
  score: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = accent.copy(alpha = 0.14f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier.border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "$score / 100",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun TikTokHistoryCard(
  item: TikTokContentAnalysis,
  onSendToVideo: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "${TikTokSourceType.fromWire(item.sourceType).label} • Hook ${item.hookScore}% • Retensi ${item.retentionScore}%",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Hapus audit",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Text(
        text = item.rewrittenHook,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onSendToVideo) { Text("Jadikan Video Promo →") }
      }
    }
  }
}
