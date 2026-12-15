package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SmartToy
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ProductFypAnalysis
import com.example.ui.theme.StudioSuccess
import com.example.viewmodel.AsyncUiState
import com.example.viewmodel.CollectionUiState

private val PRODUCT_CATEGORIES =
  listOf(
    "Fashion & Aksesoris",
    "Skincare & Beauty",
    "Elektronik & Gadget",
    "Rumah Tangga",
    "Makanan & Minuman",
    "Kesehatan & Olahraga",
  )

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductFypScreen(
  productName: String,
  category: String,
  priceInfo: String,
  notes: String,
  selectedBitmap: Bitmap?,
  analysisState: AsyncUiState<ProductFypAnalysis>,
  historyState: CollectionUiState<List<ProductFypAnalysis>>,
  savedIds: Set<String>,
  isSaving: Boolean,
  onProductNameChange: (String) -> Unit,
  onCategoryChange: (String) -> Unit,
  onPriceInfoChange: (String) -> Unit,
  onNotesChange: (String) -> Unit,
  onPickedImage: (Uri?) -> Unit,
  onAnalyzeClick: () -> Unit,
  onSaveAnalysis: (ProductFypAnalysis) -> Unit,
  onDeleteAnalysis: (String) -> Unit,
  onCreateVideoFromProduct: (ProductFypAnalysis) -> Unit,
  onAskAgentAboutProduct: (ProductFypAnalysis) -> Unit,
  onCopiedText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      onPickedImage(uri)
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Header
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
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "DETEKSI PRODUK FYP",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "Multimodal AI",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            Text(
              text = "Cek Produk Mana yang Paling Mudah FYP",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                "Unggah foto produk atau screenshot TikTok Shop/marketplace, lalu dapatkan skor potensi FYP, target audiens, sudut konten viral, dan skrip promosi siap pakai.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Input Card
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
            // Photo Picker Preview
            if (selectedBitmap != null) {
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                      1.dp,
                      MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                      RoundedCornerShape(16.dp),
                    )
              ) {
                Image(
                  bitmap = selectedBitmap.asImageBitmap(),
                  contentDescription = "Foto produk pilihan",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
                IconButton(
                  onClick = { onPickedImage(null) },
                  modifier =
                    Modifier
                      .align(Alignment.TopEnd)
                      .padding(8.dp)
                      .size(40.dp)
                      .clip(RoundedCornerShape(50))
                      .background(MaterialTheme.colorScheme.background.copy(alpha = 0.78f)),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hapus foto produk",
                    tint = MaterialTheme.colorScheme.onBackground,
                  )
                }
              }
            }

            OutlinedButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pick_product_photo_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  if (selectedBitmap != null) "Ganti Foto / Screenshot Produk"
                  else "Pilih Foto Produk / Screenshot TikTok Shop",
                style = MaterialTheme.typography.labelLarge,
              )
            }

            OutlinedTextField(
              value = productName,
              onValueChange = onProductNameChange,
              label = { Text("Nama / Deskripsi Produk") },
              placeholder = { Text("Contoh: Tas bahu wanita minimalis anti air") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.ShoppingBag,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("product_name_input"),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Kategori Produk",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                PRODUCT_CATEGORIES.forEach { cat ->
                  FilterChip(
                    selected = category == cat,
                    onClick = { onCategoryChange(cat) },
                    label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                  )
                }
              }
            }

            OutlinedTextField(
              value = priceInfo,
              onValueChange = onPriceInfoChange,
              label = { Text("Harga / Promo (Opsional)") },
              placeholder = { Text("Contoh: Rp79.000 gratis ongkir / Flash Sale") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("product_price_input"),
            )

            OutlinedTextField(
              value = notes,
              onValueChange = onNotesChange,
              label = { Text("Keunggulan / Catatan Tambahan (Opsional)") },
              placeholder = { Text("Bahan lembut, muat laptop 14 inch, banyak warna netral...") },
              minLines = 2,
              maxLines = 4,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("product_notes_input"),
            )

            val isLoading = analysisState is AsyncUiState.Loading
            Button(
              onClick = onAnalyzeClick,
              enabled = !isLoading,
              shape = RoundedCornerShape(16.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = Color.White,
                ),
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("analyze_product_button"),
            ) {
              if (isLoading) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = Color.White,
                  strokeWidth = 2.5.dp,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Menganalisa Potensi FYP...")
              } else {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Analisa Potensi FYP",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }

      // Analysis Output
      when (analysisState) {
        is AsyncUiState.Idle -> Unit
        is AsyncUiState.Loading -> {
          item {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                  text = "Menilai daya tarik visual, impulse-buy, dan sudut konten FYP...",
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
                  text = analysisState.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onAnalyzeClick) { Text("Ulangi") }
              }
            }
          }
        }

        is AsyncUiState.Success -> {
          val result = analysisState.data
          val isSaved = savedIds.contains(result.id)
          item {
            AnimatedVisibility(visible = true, enter = fadeIn() + expandVertically()) {
              ProductResultCard(
                analysis = result,
                isSaved = isSaved,
                isSaving = isSaving,
                onSave = { onSaveAnalysis(result) },
                onCreateVideo = { onCreateVideoFromProduct(result) },
                onAskAgent = { onAskAgentAboutProduct(result) },
                onCopy = { label, text ->
                  clipboardManager.setText(AnnotatedString(text))
                  onCopiedText(label)
                },
              )
            }
          }
        }
      }

      // Saved Cloud History
      item {
        Text(
          text = "Riwayat Analisa Produk (Cloud)",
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
          val itemsList = historyState.data
          if (itemsList.isEmpty()) {
            item {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = "Belum ada riwayat analisa produk tersimpan. Analisa produk di atas lalu klik Simpan.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          } else {
            items(itemsList, key = { it.id }) { item ->
              ProductHistoryCard(
                item = item,
                onCreateVideo = { onCreateVideoFromProduct(item) },
                onAskAgent = { onAskAgentAboutProduct(item) },
                onDelete = { onDeleteAnalysis(item.id) },
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductResultCard(
  analysis: ProductFypAnalysis,
  isSaved: Boolean,
  isSaving: Boolean,
  onSave: () -> Unit,
  onCreateVideo: () -> Unit,
  onAskAgent: () -> Unit,
  onCopy: (String, String) -> Unit,
) {
  val score = analysis.fypScore.toInt().coerceIn(0, 100)
  val scoreColor =
    when {
      score >= 80 -> StudioSuccess
      score >= 60 -> MaterialTheme.colorScheme.tertiary
      else -> MaterialTheme.colorScheme.error
    }

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainer,
    shape = RoundedCornerShape(22.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .border(1.dp, scoreColor.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = analysis.productName,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text =
              listOfNotNull(
                analysis.category.takeIf { it.isNotBlank() },
                analysis.priceInfo.takeIf { it.isNotBlank() },
              ).joinToString(" • "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = scoreColor.copy(alpha = 0.18f),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.border(1.dp, scoreColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = scoreColor,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "$score",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = scoreColor,
              )
            }
            Text(
              text = "SKOR FYP",
              style = MaterialTheme.typography.labelSmall,
              color = scoreColor,
            )
          }
        }
      }

      Surface(
        color = scoreColor.copy(alpha = 0.12f),
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = analysis.verdictLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = scoreColor,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
      }

      AnalysisSection(title = "Kenapa Produk Ini Mudah / Perlu Angle FYP", body = analysis.whyFyp)
      AnalysisSection(title = "Target Pembeli & Penonton", body = analysis.targetAudience)
      AnalysisSection(title = "Sudut Konten (Content Angle) Terbaik", body = analysis.contentAngle)

      if (analysis.hookIdeas.isNotEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Ide Hook 3 Detik Pertama",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            analysis.hookIdeas.forEachIndexed { idx, hook ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = "${idx + 1}. \"$hook\"",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = { onCopy("Hook disalin.", hook) },
                  modifier = Modifier.size(36.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Salin hook",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.secondary,
                  )
                }
              }
            }
          }
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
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
            Text(
              text = "Skrip Video Promosi",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
            )
            TextButton(onClick = { onCopy("Skrip promo disalin.", analysis.promoScript) }) {
              Text("Salin Skrip", style = MaterialTheme.typography.labelSmall)
            }
          }
          Text(
            text = analysis.promoScript,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      if (analysis.hashtags.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          analysis.hashtags.forEach { tag ->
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

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onSave,
          enabled = !isSaved && !isSaving,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_product_analysis_button"),
        ) {
          Icon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isSaved) "Tersimpan" else "Simpan", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = onCreateVideo,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1.3f).height(48.dp).testTag("product_to_video_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.MovieCreation,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Buat Video Promo", style = MaterialTheme.typography.labelMedium)
        }
      }

      OutlinedButton(
        onClick = onAskAgent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("product_to_agent_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.SmartToy,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Lanjutkan Strategi Bersama Agen AI →")
      }
    }
  }
}

@Composable
private fun AnalysisSection(title: String, body: String) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.secondary,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun ProductHistoryCard(
  item: ProductFypAnalysis,
  onCreateVideo: () -> Unit,
  onAskAgent: () -> Unit,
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
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.productName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${item.category} • Skor FYP ${item.fypScore}% (${item.verdictLabel})",
            style = MaterialTheme.typography.labelSmall,
            color = StudioSuccess,
          )
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Hapus analisa produk",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Text(
        text = item.contentAngle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TextButton(onClick = onAskAgent, modifier = Modifier.weight(1f)) {
          Text("Tanya Agen AI")
        }
        Button(
          onClick = onCreateVideo,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1.2f),
        ) {
          Text("Jadikan Video", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}
