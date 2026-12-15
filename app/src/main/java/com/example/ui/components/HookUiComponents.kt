package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.VideoSettings
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.GeneratedHookDraft
import com.example.model.HookCategory
import com.example.model.HookStatus
import com.example.model.SavedHook
import com.example.model.ViralTemplateItem
import com.example.ui.theme.StudioSuccess

@Composable
fun categoryAccentColor(category: HookCategory): Color =
  when (category) {
    HookCategory.CURIOSITY -> MaterialTheme.colorScheme.secondary
    HookCategory.CONTROVERSIAL -> MaterialTheme.colorScheme.primary
    HookCategory.EDUCATIONAL -> MaterialTheme.colorScheme.tertiary
    HookCategory.STORYTELLING -> Color(0xFFB388FF)
    HookCategory.PROBLEM_SOLUTION -> StudioSuccess
    HookCategory.SOFT_SELLING -> Color(0xFFFF8A65)
  }

@Composable
fun CategoryBadge(
  category: HookCategory,
  modifier: Modifier = Modifier,
) {
  val accent = categoryAccentColor(category)
  Surface(
    color = accent.copy(alpha = 0.16f),
    shape = RoundedCornerShape(50),
    modifier =
      modifier.border(
        width = 1.dp,
        color = accent.copy(alpha = 0.42f),
        shape = RoundedCornerShape(50),
      ),
  ) {
    Text(
      text = category.labelId,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = accent,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun ViralScorePill(
  score: Int,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.tertiaryContainer,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.LocalFireDepartment,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = "FYP $score%",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onTertiaryContainer,
      )
    }
  }
}

@Composable
fun HookDetailRow(
  icon: ImageVector,
  label: String,
  content: String,
  tint: Color,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(10.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(18.dp).padding(top = 2.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = tint,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = content,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratedHookCard(
  index: Int,
  draft: GeneratedHookDraft,
  saved: Boolean,
  saving: Boolean,
  onCopy: () -> Unit,
  onSave: () -> Unit,
  onCopyHashtags: () -> Unit = {},
  onCopyVideoBrief: () -> Unit = {},
  onCreateVideo: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(20.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant,
          shape = RoundedCornerShape(20.dp),
        ),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "Variasi #${index + 1}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          CategoryBadge(category = draft.category)
        }
        ViralScorePill(score = draft.viralScore)
      }

      // Spoken Hook Highlight
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier
            .fillMaxWidth()
            .border(
              width = 1.dp,
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
              shape = RoundedCornerShape(14.dp),
            ),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.RecordVoiceOver,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Spoken Hook (0–3 Detik)",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
          }
          Text(
            text = "\"${draft.hookLine}\"",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      HookDetailRow(
        icon = Icons.Rounded.Videocam,
        label = "Visual / Gerakan Kamera",
        content = draft.visualCue,
        tint = MaterialTheme.colorScheme.secondary,
      )
      HookDetailRow(
        icon = Icons.Rounded.Subtitles,
        label = "Teks di Layar (Overlay)",
        content = draft.textOverlay,
        tint = MaterialTheme.colorScheme.tertiary,
      )
      HookDetailRow(
        icon = Icons.Rounded.MovieCreation,
        label = "Alur Isi & CTA (${draft.durationSeconds} dtk • ${draft.platform.shortLabel})",
        content = draft.bodyAndCta,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      HookDetailRow(
        icon = Icons.Rounded.TipsAndUpdates,
        label = "Kenapa Berpotensi FYP",
        content = draft.viralReason,
        tint = StudioSuccess,
      )

      if (draft.videoBrief.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(14.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(14.dp),
              ),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.VideoSettings,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "Brief Pembuatan Video",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.Bold,
                )
              }
              TextButton(
                onClick = onCopyVideoBrief,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.testTag("copy_brief_${index}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = "Salin brief video",
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Salin Brief", style = MaterialTheme.typography.labelSmall)
              }
            }
            Text(
              text = draft.videoBrief,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      if (draft.hashtags.isNotEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Tag,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "${draft.hashtags.size} Rekomendasi Hashtag Produk",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.tertiary,
                  fontWeight = FontWeight.Bold,
                )
              }
              TextButton(
                onClick = onCopyHashtags,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.testTag("copy_hashtags_${index}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = "Salin hashtag",
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Salin Hashtag", style = MaterialTheme.typography.labelSmall)
              }
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              draft.hashtags.forEach { tag ->
                Surface(
                  color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onCopy,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.weight(1f).testTag("copy_draft_${index}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Salin Script", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = onSave,
          enabled = !saved && !saving,
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (saved) StudioSuccess.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.primary,
              contentColor =
                if (saved) StudioSuccess else MaterialTheme.colorScheme.onPrimary,
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.weight(1f).testTag("save_draft_${index}"),
        ) {
          if (saving) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              strokeWidth = 2.dp,
            )
          } else {
            Icon(
              imageVector =
                if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (saved) "Tersimpan" else "Simpan",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }

      if (onCreateVideo != null) {
        OutlinedButton(
          onClick = onCreateVideo,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("draft_to_video_${index}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MovieCreation,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.secondary,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Jadikan Video Promo →", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

@Composable
fun ViralTemplateCard(
  template: ViralTemplateItem,
  onUseInForm: () -> Unit,
  onCopyExample: () -> Unit,
  onDeleteCustom: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(20.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant,
          shape = RoundedCornerShape(20.dp),
        ),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          CategoryBadge(category = template.category)
          if (template.customSaved) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = "Kustom",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }
        if (onDeleteCustom != null) {
          IconButton(
            onClick = onDeleteCustom,
            modifier = Modifier.size(36.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Hapus template",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Text(
        text = template.title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "POLA FORMULA",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = template.formulaPattern,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Text(
        text = "Contoh: \"${template.exampleLine}\"",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Videocam,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.tertiary,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = template.visualTip,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (template.viralTrigger.isNotBlank()) {
        Text(
          text = "💡 ${template.viralTrigger}",
          style = MaterialTheme.typography.bodySmall,
          color = StudioSuccess,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onCopyExample,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Salin Pola", style = MaterialTheme.typography.labelMedium)
        }
        Button(
          onClick = onUseInForm,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1.2f).testTag("use_template_${template.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Pakai di Form", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

@Composable
fun SavedHookSummaryCard(
  hook: SavedHook,
  onClick: () -> Unit,
  onCopy: () -> Unit,
  onCreateVideo: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val category = HookCategory.fromWire(hook.category)
  val status = HookStatus.fromWire(hook.status)
  val statusColor =
    when (status) {
      HookStatus.DRAFT -> MaterialTheme.colorScheme.onSurfaceVariant
      HookStatus.READY -> MaterialTheme.colorScheme.secondary
      HookStatus.POSTED -> StudioSuccess
    }

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(18.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant,
          shape = RoundedCornerShape(18.dp),
        )
        .clickable(onClick = onClick)
        .testTag("saved_hook_card_${hook.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CategoryBadge(category = category)
          Surface(
            color = statusColor.copy(alpha = 0.14f),
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = status.label,
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
        ViralScorePill(score = hook.viralScore.toInt())
      }

      Text(
        text = "\"${hook.hookLine}\"",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text = "Topik: ${hook.topic} • ${hook.platform} (${hook.durationSeconds}d)",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      if (hook.hashtags.isNotEmpty()) {
        Text(
          text = hook.hashtags.joinToString(" "),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.tertiary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Tap untuk lihat & edit script",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (onCreateVideo != null) {
            TextButton(onClick = onCreateVideo) {
              Icon(
                imageVector = Icons.Rounded.MovieCreation,
                contentDescription = "Jadikan video promo",
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Video")
            }
          }
          TextButton(onClick = onCopy) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = "Salin script",
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Salin")
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HookDetailBottomSheet(
  hook: SavedHook,
  onDismiss: () -> Unit,
  onCopy: () -> Unit,
  onSaveEdits: (hookLine: String, visualCue: String, textOverlay: String, bodyAndCta: String, notes: String, status: HookStatus) -> Unit,
  onDelete: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val clipboardManager = LocalClipboardManager.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var hookLine by remember(hook.id) { mutableStateOf(hook.hookLine) }
  var visualCue by remember(hook.id) { mutableStateOf(hook.visualCue) }
  var textOverlay by remember(hook.id) { mutableStateOf(hook.textOverlay) }
  var bodyAndCta by remember(hook.id) { mutableStateOf(hook.bodyAndCta) }
  var notes by remember(hook.id) { mutableStateOf(hook.notes.orEmpty()) }
  var selectedStatus by remember(hook.id) { mutableStateOf(HookStatus.fromWire(hook.status)) }
  var confirmDelete by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Detail & Edit Script",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${hook.topic} • ${hook.platform}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        ViralScorePill(score = hook.viralScore.toInt())
      }

      Text(
        text = "Status Produksi",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        HookStatus.entries.forEach { status ->
          FilterChip(
            selected = selectedStatus == status,
            onClick = { selectedStatus = status },
            label = { Text(status.label) },
            leadingIcon =
              if (selectedStatus == status) {
                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
              } else null,
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      OutlinedTextField(
        value = hookLine,
        onValueChange = { hookLine = it.take(400) },
        label = { Text("Spoken Hook (0–3 Detik)") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
      )

      OutlinedTextField(
        value = textOverlay,
        onValueChange = { textOverlay = it.take(250) },
        label = { Text("Teks di Layar (Overlay)") },
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = visualCue,
        onValueChange = { visualCue = it.take(400) },
        label = { Text("Visual / Gerakan Kamera") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
      )

      OutlinedTextField(
        value = bodyAndCta,
        onValueChange = { bodyAndCta = it.take(1200) },
        label = { Text("Alur Isi & CTA") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it.take(600) },
        label = { Text("Catatan Syuting / Sound TikTok (Opsional)") },
        placeholder = { Text("Contoh: Pakai sound trending beat pelan, lokasi di meja kerja") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2,
      )

      if (!hook.videoBrief.isNullOrBlank()) {
        HookDetailRow(
          icon = Icons.Rounded.VideoSettings,
          label = "Brief Pembuatan Video (${hook.durationSeconds} dtk)",
          content = hook.videoBrief,
          tint = MaterialTheme.colorScheme.secondary,
        )
      }

      if (hook.hashtags.isNotEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Rekomendasi Hashtag (${hook.hashtags.size})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold,
              )
              TextButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(hook.hashtags.joinToString(" ")))
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ContentCopy,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Salin Hashtag", style = MaterialTheme.typography.labelSmall)
              }
            }
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              hook.hashtags.forEach { tag ->
                Surface(
                  color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onCopy,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Salin")
        }

        Button(
          onClick = {
            onSaveEdits(hookLine, visualCue, textOverlay, bodyAndCta, notes, selectedStatus)
            onDismiss()
          },
          enabled =
            hookLine.isNotBlank() &&
              visualCue.isNotBlank() &&
              textOverlay.isNotBlank() &&
              bodyAndCta.isNotBlank(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1.4f),
        ) {
          Text("Simpan Perubahan")
        }
      }

      if (!confirmDelete) {
        TextButton(
          onClick = { confirmDelete = true },
          modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
          Icon(
            Icons.Rounded.DeleteOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Hapus Hook", color = MaterialTheme.colorScheme.error)
        }
      } else {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Yakin hapus?", style = MaterialTheme.typography.bodySmall)
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(onClick = { confirmDelete = false }) { Text("Batal") }
          Button(
            onClick = {
              onDelete()
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
          ) {
            Text("Ya, Hapus")
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateTemplateDialog(
  onDismiss: () -> Unit,
  onSave: (title: String, category: HookCategory, formula: String, example: String, visualTip: String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var category by remember { mutableStateOf(HookCategory.CURIOSITY) }
  var formula by remember { mutableStateOf("") }
  var example by remember { mutableStateOf("") }
  var visualTip by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Buat Template Hook Baru") },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it.take(120) },
          label = { Text("Nama Template") },
          placeholder = { Text("Misal: Rahasia 1 Menit") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_template_title_input"),
        )

        Text("Kategori", style = MaterialTheme.typography.labelMedium)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          HookCategory.entries.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.labelId, style = MaterialTheme.typography.labelSmall) },
            )
          }
        }

        OutlinedTextField(
          value = formula,
          onValueChange = { formula = it.take(400) },
          label = { Text("Pola Formula") },
          placeholder = { Text("Jangan [Aksi] sebelum tahu [Fakta]...") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("custom_template_formula_input"),
        )

        OutlinedTextField(
          value = example,
          onValueChange = { example = it.take(400) },
          label = { Text("Contoh Kalimat") },
          placeholder = { Text("Jangan beli mic murah sebelum cek...") },
          minLines = 2,
          modifier = Modifier.fillMaxWidth().testTag("custom_template_example_input"),
        )

        OutlinedTextField(
          value = visualTip,
          onValueChange = { visualTip = it.take(300) },
          label = { Text("Tips Visual 3 Detik (Opsional)") },
          placeholder = { Text("Close-up produk di detik ke-1") },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(title, category, formula, example, visualTip)
          onDismiss()
        },
        enabled = title.isNotBlank() && formula.isNotBlank() && example.isNotBlank(),
        modifier = Modifier.testTag("save_custom_template_button"),
      ) {
        Text("Simpan Template")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
