package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ViralTemplateCatalog
import com.example.model.GeneratedHookDraft
import com.example.model.HookCategory
import com.example.model.HookFormInput
import com.example.model.HookPlatform
import com.example.ui.components.GeneratedHookCard
import com.example.ui.components.categoryAccentColor
import com.example.viewmodel.GenerationUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HookFormScreen(
  formInput: HookFormInput,
  generationState: GenerationUiState,
  isUsingPlaceholderAi: Boolean,
  savedDraftIds: Set<String>,
  savingDraftId: String?,
  savedHooksCount: Int,
  onTopicChange: (String) -> Unit,
  onAudienceChange: (String) -> Unit,
  onCategoryChange: (HookCategory) -> Unit,
  onPlatformChange: (HookPlatform) -> Unit,
  onToneChange: (String) -> Unit,
  onDurationChange: (Int) -> Unit,
  onNarrationStructureChange: (String) -> Unit,
  onToggleVideoConstraint: (String) -> Unit,
  onVideoCustomPromptChange: (String) -> Unit,
  onApplyPromoTasPreset: () -> Unit,
  onClearTemplateHint: () -> Unit,
  onGenerateClick: () -> Unit,
  onSaveDraft: (GeneratedHookDraft) -> Unit,
  onCopied: () -> Unit,
  onOpenTemplatesTab: () -> Unit,
  onCreateVideoFromDraft: (GeneratedHookDraft) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Studio Hero Header
      item {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(24.dp))
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(24.dp),
              )
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_hook_studio_banner_1797339670963),
            contentDescription = "Banner studio HookFYP",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier =
              Modifier
                .matchParentSize()
                .background(
                  Brush.horizontalGradient(
                    listOf(
                      MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                      MaterialTheme.colorScheme.background.copy(alpha = 0.62f),
                    )
                  )
                )
          )
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "FORM HOOK FYP",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }

              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "$savedHooksCount Tersimpan",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Siap Masuk FYP Hari Ini?",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text =
                  "Lengkapi form di bawah untuk meracik 3 variasi hook 3-detik pertama siap pakai.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Main Hook Form Card
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainer,
          shape = RoundedCornerShape(24.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(24.dp),
              ),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            // Optional active template hint banner
            AnimatedVisibility(visible = formInput.templateFormulaHint.isNotBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Template Viral Aktif",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = formInput.templateFormulaHint,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  IconButton(
                    onClick = onClearTemplateHint,
                    modifier = Modifier.size(32.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = "Hapus template aktif",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }

            // 1. Topic / Content Idea
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "1. Topik / Produk / Ide Konten",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                  onClick = onOpenTemplatesTab,
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                  Text("Pilih Template →", style = MaterialTheme.typography.labelSmall)
                }
              }

              OutlinedTextField(
                value = formInput.topic,
                onValueChange = onTopicChange,
                placeholder = {
                  Text("Contoh: Review serum niacinamide lokal Rp49rb buat jerawat")
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.Tag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("topic_input"),
              )

              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ViralTemplateCatalog.quickTopicSuggestions.forEach { sample ->
                  AssistChip(
                    onClick = { onTopicChange(sample) },
                    label = { Text(sample, style = MaterialTheme.typography.labelSmall) },
                  )
                }
              }
            }

            // 2. Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "2. Kategori Hook Viral",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                HookCategory.entries.forEach { category ->
                  val selected = formInput.category == category
                  val accent = categoryAccentColor(category)
                  Surface(
                    color =
                      if (selected) accent.copy(alpha = 0.2f)
                      else MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                          width = if (selected) 1.5.dp else 1.dp,
                          color =
                            if (selected) accent
                            else MaterialTheme.colorScheme.outlineVariant,
                          shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onCategoryChange(category) }
                        .testTag("category_chip_${category.wireValue}"),
                  ) {
                    Column(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                      verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                      Text(
                        text = category.labelId,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text = category.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }

            // 3. Target Audience
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "3. Target Audiens",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              OutlinedTextField(
                value = formInput.targetAudience,
                onValueChange = onAudienceChange,
                placeholder = { Text("Contoh: Gen Z, Mahasiswa, Pekerja Kantoran") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("audience_input"),
              )
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ViralTemplateCatalog.quickAudienceSuggestions.forEach { aud ->
                  FilterChip(
                    selected = formInput.targetAudience == aud,
                    onClick = { onAudienceChange(aud) },
                    label = { Text(aud, style = MaterialTheme.typography.labelSmall) },
                  )
                }
              }
            }

            // 4. Platform
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "4. Platform",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                HookPlatform.entries.forEach { platform ->
                  FilterChip(
                    selected = formInput.platform == platform,
                    onClick = { onPlatformChange(platform) },
                    label = {
                      Text(platform.shortLabel, style = MaterialTheme.typography.labelSmall)
                    },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                      ),
                    modifier = Modifier.testTag("platform_chip_${platform.shortLabel}"),
                  )
                }
              }
            }

            // 5. Duration & Tone
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.tertiary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "5. Durasi Target & Gaya Bahasa",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                listOf(10, 15, 30, 60).forEach { seconds ->
                  FilterChip(
                    selected = formInput.durationSeconds == seconds,
                    onClick = { onDurationChange(seconds) },
                    label = { Text("${seconds} detik") },
                    modifier = Modifier.testTag("duration_chip_$seconds"),
                  )
                }
              }

              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ViralTemplateCatalog.toneOptions.forEach { tone ->
                  FilterChip(
                    selected = formInput.tone == tone,
                    onClick = { onToneChange(tone) },
                    label = { Text(tone, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("tone_chip_$tone"),
                  )
                }
              }
            }

            // 6. Form Pembuatan Video Promosi
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(18.dp),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(18.dp),
                  ),
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.MovieCreation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Column {
                    Text(
                      text = "6. Form Pembuatan Video Promosi",
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "Atur alur narasi, aturan frame produk & prompt brief video + 5 hashtag.",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }

                // Quick Preset for 10s Tas Promo
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                  shape = RoundedCornerShape(14.dp),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(14.dp))
                      .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(14.dp),
                      )
                      .clickable(onClick = onApplyPromoTasPreset)
                      .testTag("preset_promo_tas_button"),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ShoppingBag,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(20.dp),
                    )
                    Column(
                      modifier = Modifier.weight(1f),
                      verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                      Text(
                        text = "Pakai Preset: Promo Tas 10 Detik",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      Text(
                        text =
                          "HOOK-KEUNGGULAN-CTA • Posisi tetap sama & sesuai referensi • Tas jangan dibuka • Tanpa harga • Teks kece",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = "Struktur Narasi Nyambung",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    ViralTemplateCatalog.narrationStructures.forEach { structure ->
                      val selected = formInput.narrationStructure == structure
                      FilterChip(
                        selected = selected,
                        onClick = { onNarrationStructureChange(structure) },
                        label = { Text(structure, style = MaterialTheme.typography.labelSmall) },
                        colors =
                          FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                          ),
                      )
                    }
                  }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = "Aturan Visual & Pengambilan Video",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    ViralTemplateCatalog.videoConstraintOptions.forEach { constraint ->
                      val selected = formInput.videoConstraints.contains(constraint)
                      FilterChip(
                        selected = selected,
                        onClick = { onToggleVideoConstraint(constraint) },
                        label = { Text(constraint, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon =
                          if (selected) {
                            {
                              Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                              )
                            }
                          } else null,
                      )
                    }
                  }
                }

                OutlinedTextField(
                  value = formInput.videoCustomPrompt,
                  onValueChange = onVideoCustomPromptChange,
                  label = { Text("Instruksi / Brief Pembuatan Video (Opsional)") },
                  placeholder = {
                    Text(
                      "Contoh: Tas tetap di posisi yang sama sesuai referensi, tas jangan dibuka, jangan sebut harga, durasi 10 detik, narasi nyambung tanpa terpotong."
                    )
                  },
                  minLines = 3,
                  maxLines = 6,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth().testTag("video_prompt_input"),
                )
              }
            }

            if (isUsingPlaceholderAi) {
              AiFirebaseNoticeBanner()
            }

            // Generate Button
            val isGenerating = generationState is GenerationUiState.Loading
            Button(
              onClick = onGenerateClick,
              enabled = !isGenerating,
              shape = RoundedCornerShape(16.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = Color.White,
                ),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .height(54.dp)
                  .testTag("generate_hooks_button"),
            ) {
              if (isGenerating) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Menyiapkan 3 Contoh Hook FYP...",
                  style = MaterialTheme.typography.labelLarge,
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text =
                    if (isUsingPlaceholderAi) "Buat 3 Sampel Hook FYP"
                    else "Generate 3 Hook FYP",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      // Generation Result States
      when (generationState) {
        is GenerationUiState.Idle -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(18.dp),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(18.dp),
                  ),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(24.dp),
                )
                Text(
                  text =
                    "Tips FYP: 3 detik pertama menentukan 70% performa video. Isi topik di atas lalu tekan tombol buat untuk mendapatkan variasi hook lengkap.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        is GenerationUiState.Loading -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainer,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Text(
                  text = "Menyiapkan hook kategori ${formInput.category.labelId}...",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Menyusun visual cue, teks layar & spoken hook 3 detik.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        is GenerationUiState.Error -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                  )
                  Text(
                    text = "Gagal Menghasilkan Hook",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
                Text(
                  text = generationState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                TextButton(onClick = onGenerateClick) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Coba Lagi")
                }
              }
            }
          }
        }

        is GenerationUiState.Success -> {
          item {
            AnimatedVisibility(
              visible = true,
              enter = fadeIn() + expandVertically(),
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (generationState.isPlaceholder) {
                  AiFirebaseNoticeBanner(
                    title = "Hasil Sampel (Fitur AI Memerlukan Firebase)",
                    body =
                      "Hasil di bawah adalah contoh sampel lokal karena Firebase belum diaktifkan. Kamu tetap bisa menyalin, menyimpan, dan mengeditnya di Koleksi.",
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text =
                      if (generationState.isPlaceholder) "Contoh Hook FYP Siap Edit"
                      else "Hasil Hook FYP Siap Pakai",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                  TextButton(onClick = onGenerateClick) {
                    Icon(
                      imageVector = Icons.Rounded.Refresh,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Acak Ulang")
                  }
                }
              }
            }
          }

          itemsIndexed(
            items = generationState.hooks,
            key = { _, item -> item.localId },
          ) { index, draft ->
            GeneratedHookCard(
              index = index,
              draft = draft,
              saved = savedDraftIds.contains(draft.localId),
              saving = savingDraftId == draft.localId,
              onCopy = {
                clipboardManager.setText(AnnotatedString(draft.formattedScript()))
                onCopied()
              },
              onCopyHashtags = {
                clipboardManager.setText(AnnotatedString(draft.hashtags.joinToString(" ")))
                onCopied()
              },
              onCopyVideoBrief = {
                clipboardManager.setText(AnnotatedString(draft.videoBrief))
                onCopied()
              },
              onSave = { onSaveDraft(draft) },
              onCreateVideo = { onCreateVideoFromDraft(draft) },
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun AiFirebaseNoticeBanner(
  title: String = "Fitur AI Gemini Memerlukan Firebase",
  body: String =
    "Karena Firebase belum diaktifkan, generator saat ini menampilkan contoh sampel yang disesuaikan dengan form kamu.",
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
    shape = RoundedCornerShape(14.dp),
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
          shape = RoundedCornerShape(14.dp),
        )
        .testTag("ai_firebase_notice"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(18.dp).padding(top = 2.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = body,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}
