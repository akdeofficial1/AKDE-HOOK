package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import com.example.data.MediaHelper
import com.example.model.PromoSlideDraft
import com.example.model.PromoVideoProject
import com.example.model.PromoVideoTheme
import com.example.model.SlideTransition
import com.example.model.VideoAspectRatio
import com.example.ui.theme.StudioSuccess
import com.example.video.PromoSlideCanvasPainter
import com.example.viewmodel.CollectionUiState
import com.example.viewmodel.VideoExportState
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoStudioScreen(
  title: String,
  aspectRatio: VideoAspectRatio,
  themeStyle: PromoVideoTheme,
  badgeText: String,
  ctaText: String,
  slides: List<PromoSlideDraft>,
  isPlayingPreview: Boolean,
  previewSlideIndex: Int,
  previewProgress: Float,
  generatingVisualSlideId: String?,
  exportState: VideoExportState,
  savedProjectsState: CollectionUiState<List<PromoVideoProject>>,
  onTitleChange: (String) -> Unit,
  onAspectRatioChange: (VideoAspectRatio) -> Unit,
  onThemeStyleChange: (PromoVideoTheme) -> Unit,
  onBadgeTextChange: (String) -> Unit,
  onCtaTextChange: (String) -> Unit,
  onSelectPreviewSlide: (Int) -> Unit,
  onTogglePlayPreview: () -> Unit,
  onAddSlide: () -> Unit,
  onRemoveSlide: (String) -> Unit,
  onUpdateSlideText: (String, String, String) -> Unit,
  onUpdateSlideDuration: (String, Int) -> Unit,
  onUpdateSlideTransition: (String, SlideTransition) -> Unit,
  onAttachSlidePhoto: (String, Uri?) -> Unit,
  onGenerateAiVisualForSlide: (String, String) -> Unit,
  onSaveProject: () -> Unit,
  onDeleteProject: (String) -> Unit,
  onExportMp4Click: () -> Unit,
  onShareResult: (File) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val loadedBitmaps = remember { mutableStateMapOf<String, Bitmap?>() }
  var pendingPhotoSlideId by remember { mutableStateOf<String?>(null) }
  var playbackFile by remember { mutableStateOf<File?>(null) }

  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      val targetId = pendingPhotoSlideId
      if (targetId != null && uri != null) {
        onAttachSlidePhoto(targetId, uri)
      }
      pendingPhotoSlideId = null
    }

  // Decode attached slide images whenever slides update
  LaunchedEffect(slides) {
    slides.forEach { slide ->
      val key = slide.generatedImagePath ?: slide.imageUriString
      if (key != null && !loadedBitmaps.containsKey(key)) {
        val bmp =
          when {
            slide.generatedImagePath != null ->
              MediaHelper.decodeScaledBitmapFromPath(slide.generatedImagePath, 960)
            slide.imageUriString != null ->
              MediaHelper.decodeScaledBitmapFromUri(context, Uri.parse(slide.imageUriString), 960)
            else -> null
          }
        loadedBitmaps[key] = bmp
      }
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Live WYSIWYG Canvas Preview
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
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "LIVE PREVIEW VIDEO PROMO",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text =
                    "${aspectRatio.label} • ${slides.sumOf { it.durationSeconds }} detik total",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(
                onClick = onTogglePlayPreview,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(40.dp).testTag("toggle_video_preview_button"),
              ) {
                Icon(
                  imageVector = if (isPlayingPreview) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = if (isPlayingPreview) "Jeda preview" else "Putar preview",
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isPlayingPreview) "Jeda" else "Putar Preview")
              }
            }

            val safeIdx = previewSlideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
            val activeSlide = slides.getOrNull(safeIdx)
            val activeBitmap =
              activeSlide?.let { s -> loadedBitmaps[s.generatedImagePath ?: s.imageUriString] }

            val ratioFloat = aspectRatio.widthPx.toFloat() / aspectRatio.heightPx.toFloat()
            val previewWidthModifier =
              when (aspectRatio) {
                VideoAspectRatio.PORTRAIT_9_16 -> Modifier.widthIn(max = 240.dp).fillMaxWidth(0.68f)
                VideoAspectRatio.SQUARE_1_1 -> Modifier.widthIn(max = 280.dp).fillMaxWidth(0.82f)
                VideoAspectRatio.LANDSCAPE_16_9 -> Modifier.fillMaxWidth()
              }

            Box(
              modifier =
                previewWidthModifier
                  .aspectRatio(ratioFloat)
                  .clip(RoundedCornerShape(18.dp))
                  .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
              if (activeSlide != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  drawIntoCanvas { canvas ->
                    PromoSlideCanvasPainter.drawSlideFrame(
                      canvas = canvas.nativeCanvas,
                      width = size.width.toInt().coerceAtLeast(100),
                      height = size.height.toInt().coerceAtLeast(100),
                      slide = activeSlide,
                      slideBitmap = activeBitmap,
                      theme = themeStyle,
                      badgeText = badgeText,
                      ctaText = ctaText,
                      slideIndex = safeIdx,
                      totalSlides = slides.size,
                      slideProgress = previewProgress,
                    )
                  }
                }
              }
            }

            // Slide Selector Pills
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              slides.forEachIndexed { idx, _ ->
                FilterChip(
                  selected = idx == safeIdx,
                  onClick = { onSelectPreviewSlide(idx) },
                  label = { Text("Slide ${idx + 1}", style = MaterialTheme.typography.labelSmall) },
                )
              }
            }
          }
        }
      }

      // Project Settings Card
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Pengaturan Video & Tema",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
              value = title,
              onValueChange = onTitleChange,
              label = { Text("Judul Proyek Video") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("video_title_input"),
            )

            Text("Rasio Video", style = MaterialTheme.typography.labelMedium)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              VideoAspectRatio.entries.forEach { ratio ->
                FilterChip(
                  selected = aspectRatio == ratio,
                  onClick = { onAspectRatioChange(ratio) },
                  label = { Text(ratio.label) },
                  modifier = Modifier.testTag("ratio_chip_${ratio.wireValue}"),
                )
              }
            }

            Text("Tema Visual", style = MaterialTheme.typography.labelMedium)
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              PromoVideoTheme.entries.forEach { theme ->
                val selected = themeStyle == theme
                Surface(
                  color = Color(theme.bgEndArgb),
                  shape = RoundedCornerShape(14.dp),
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(14.dp))
                      .border(
                        width = if (selected) 2.dp else 1.dp,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(14.dp),
                      )
                      .clickable { onThemeStyleChange(theme) }
                      .testTag("theme_chip_${theme.wireValue}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier
                          .size(14.dp)
                          .clip(CircleShape)
                          .background(Color(theme.accentArgb))
                    )
                    Text(
                      text = theme.label,
                      style = MaterialTheme.typography.labelMedium,
                      color = Color(theme.textArgb),
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedTextField(
                value = badgeText,
                onValueChange = onBadgeTextChange,
                label = { Text("Badge Atas") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).testTag("video_badge_input"),
              )
              OutlinedTextField(
                value = ctaText,
                onValueChange = onCtaTextChange,
                label = { Text("Tombol CTA Bawah") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1.3f).testTag("video_cta_input"),
              )
            }
          }
        }
      }

      // Slides Editor Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Susunan Slide (${slides.size}/6)",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          OutlinedButton(
            onClick = onAddSlide,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("add_slide_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Tambah Slide")
          }
        }
      }

      itemsIndexed(slides, key = { _, s -> s.id }) { index, slide ->
        val bmp = loadedBitmaps[slide.generatedImagePath ?: slide.imageUriString]
        val isGeneratingThis = generatingVisualSlideId == slide.id

        SlideEditorCard(
          index = index,
          canDelete = slides.size > 1,
          slide = slide,
          attachedBitmap = bmp,
          isGeneratingAiVisual = isGeneratingThis,
          onUpdateText = { h, sub -> onUpdateSlideText(slide.id, h, sub) },
          onUpdateDuration = { sec -> onUpdateSlideDuration(slide.id, sec) },
          onUpdateTransition = { tr -> onUpdateSlideTransition(slide.id, tr) },
          onPickPhoto = {
            pendingPhotoSlideId = slide.id
            photoPicker.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          onGenerateAiVisual = {
            val prompt =
              "${slide.headline} ${slide.subtitle}".trim().ifBlank { title }
            onGenerateAiVisualForSlide(slide.id, prompt)
          },
          onRemove = { onRemoveSlide(slide.id) },
        )
      }

      // Render & Save Controls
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onSaveProject,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f).height(52.dp).testTag("save_video_project_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Bookmark,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan Proyek")
              }

              val isRendering = exportState is VideoExportState.Rendering
              Button(
                onClick = onExportMp4Click,
                enabled = !isRendering,
                shape = RoundedCornerShape(14.dp),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                  ),
                modifier =
                  Modifier.weight(1.3f).height(52.dp).testTag("render_video_mp4_button"),
              ) {
                if (isRendering) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Merender MP4...")
                } else {
                  Icon(
                    imageVector = Icons.Rounded.MovieCreation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Render Video MP4", fontWeight = FontWeight.Bold)
                }
              }
            }

            when (exportState) {
              is VideoExportState.Idle -> Unit
              is VideoExportState.Rendering -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  LinearProgressIndicator(
                    progress = { exportState.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                  )
                  Text(
                    text = "Encoding MP4 (${(exportState.progress * 100).toInt()}%)...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              is VideoExportState.Error -> {
                Surface(
                  color = MaterialTheme.colorScheme.errorContainer,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = exportState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }

              is VideoExportState.Success -> {
                Surface(
                  color = StudioSuccess.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(16.dp),
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .border(1.dp, StudioSuccess.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = StudioSuccess,
                      )
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "Video MP4 Siap Dibagikan!",
                          style = MaterialTheme.typography.titleSmall,
                          color = StudioSuccess,
                          fontWeight = FontWeight.Bold,
                        )
                        Text(
                          text =
                            if (exportState.galleryUri != null)
                              "Tersimpan di Galeri (Movies/HookFYP) & Cloud."
                            else "File siap diputar & dibagikan.",
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurface,
                        )
                      }
                    }

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      OutlinedButton(
                        onClick = { playbackFile = exportState.mp4File },
                        shape = RoundedCornerShape(12.dp),
                        modifier =
                          Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("play_exported_video_button"),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Videocam,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Putar MP4")
                      }

                      Button(
                        onClick = { onShareResult(exportState.mp4File) },
                        shape = RoundedCornerShape(12.dp),
                        modifier =
                          Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("share_video_whatsapp_button"),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Share,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share ke WhatsApp / Sosmed")
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Saved Projects List
      item {
        Text(
          text = "Proyek Video Tersimpan (Cloud)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(top = 6.dp),
        )
      }

      when (savedProjectsState) {
        is CollectionUiState.Loading -> {
          item {
            Box(modifier = Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
          }
        }
        is CollectionUiState.Error -> {
          item {
            Text(
              text = savedProjectsState.message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
            )
          }
        }
        is CollectionUiState.Success -> {
          val projects = savedProjectsState.data
          if (projects.isEmpty()) {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Belum ada proyek video tersimpan.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          } else {
            items(projects, key = { it.id }) { proj ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .border(
                      1.dp,
                      MaterialTheme.colorScheme.outlineVariant,
                      RoundedCornerShape(16.dp),
                    ),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = proj.title,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text =
                        "${VideoAspectRatio.fromWire(proj.aspectRatio).label} • ${proj.slideCount} slide • ${proj.totalDurationSeconds} detik",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                  }
                  IconButton(
                    onClick = { onDeleteProject(proj.id) },
                    modifier = Modifier.size(40.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Hapus proyek video",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }

  val fileToPlay = playbackFile
  if (fileToPlay != null) {
    Mp4PlaybackDialog(
      mp4File = fileToPlay,
      onDismiss = { playbackFile = null },
      onShare = { onShareResult(fileToPlay) },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SlideEditorCard(
  index: Int,
  canDelete: Boolean,
  slide: PromoSlideDraft,
  attachedBitmap: Bitmap?,
  isGeneratingAiVisual: Boolean,
  onUpdateText: (String, String) -> Unit,
  onUpdateDuration: (Int) -> Unit,
  onUpdateTransition: (SlideTransition) -> Unit,
  onPickPhoto: () -> Unit,
  onGenerateAiVisual: () -> Unit,
  onRemove: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(18.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Slide #${index + 1}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        if (canDelete) {
          IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Hapus slide",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (attachedBitmap != null) {
        Image(
          bitmap = attachedBitmap.asImageBitmap(),
          contentDescription = "Foto slide ${index + 1}",
          contentScale = ContentScale.Crop,
          modifier =
            Modifier
              .fillMaxWidth()
              .height(130.dp)
              .clip(RoundedCornerShape(12.dp)),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onPickPhoto,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(46.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AddPhotoAlternate,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (attachedBitmap != null) "Ganti Foto" else "Foto Produk")
        }

        OutlinedButton(
          onClick = onGenerateAiVisual,
          enabled = !isGeneratingAiVisual,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(46.dp),
        ) {
          if (isGeneratingAiVisual) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Membuat...")
          } else {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Visual AI")
          }
        }
      }

      OutlinedTextField(
        value = slide.headline,
        onValueChange = { onUpdateText(it, slide.subtitle) },
        label = { Text("Teks Judul Besar") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = slide.subtitle,
        onValueChange = { onUpdateText(slide.headline, it) },
        label = { Text("Subjudul / Penjelasan Singkat") },
        minLines = 2,
        maxLines = 3,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf(2, 3, 4, 5).forEach { sec ->
          FilterChip(
            selected = slide.durationSeconds == sec,
            onClick = { onUpdateDuration(sec) },
            label = { Text("${sec}d", style = MaterialTheme.typography.labelSmall) },
          )
        }
        SlideTransition.entries.forEach { tr ->
          FilterChip(
            selected = slide.transition == tr,
            onClick = { onUpdateTransition(tr) },
            label = { Text(tr.label, style = MaterialTheme.typography.labelSmall) },
          )
        }
      }
    }
  }
}

@Composable
private fun Mp4PlaybackDialog(
  mp4File: File,
  onDismiss: () -> Unit,
  onShare: () -> Unit,
) {
  BackHandler(onBack = onDismiss)
  val context = LocalContext.current
  val uri =
    remember(mp4File.absolutePath) {
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", mp4File)
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Pratinjau Video MP4") },
    text = {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center,
      ) {
        AndroidView(
          factory = { ctx ->
            VideoView(ctx).apply {
              setVideoURI(uri)
              val controller = MediaController(ctx)
              controller.setAnchorView(this)
              setMediaController(controller)
              setOnPreparedListener { mp ->
                mp.isLooping = true
                start()
              }
            }
          },
          modifier = Modifier.fillMaxSize(),
        )
      }
    },
    confirmButton = {
      Button(onClick = onShare) {
        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Bagikan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Tutup") }
    },
  )
}
