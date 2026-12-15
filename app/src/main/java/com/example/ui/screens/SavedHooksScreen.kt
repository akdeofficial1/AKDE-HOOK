package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HookCategory
import com.example.model.HookStatus
import com.example.model.SavedHook
import com.example.ui.components.HookDetailBottomSheet
import com.example.ui.components.SavedHookSummaryCard
import com.example.viewmodel.CollectionUiState

@Composable
fun SavedHooksScreen(
  savedHooksState: CollectionUiState<List<SavedHook>>,
  onUpdateScript: (String, String, String, String, String, String, HookStatus) -> Unit,
  onDeleteHook: (String) -> Unit,
  onCopied: () -> Unit,
  onGoToForm: () -> Unit,
  onCreateVideoFromHook: (SavedHook) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current
  var selectedStatus by remember { mutableStateOf<HookStatus?>(null) }
  var selectedCategory by remember { mutableStateOf<HookCategory?>(null) }
  var activeHook by remember { mutableStateOf<SavedHook?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    when (savedHooksState) {
      is CollectionUiState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      }

      is CollectionUiState.Error -> {
        Box(
          modifier = Modifier.fillMaxSize().padding(24.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(18.dp),
          ) {
            Text(
              text = savedHooksState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      }

      is CollectionUiState.Success -> {
        val allHooks = savedHooksState.data
        val filteredHooks =
          remember(allHooks, selectedStatus, selectedCategory) {
            allHooks.filter { hook ->
              val matchStatus =
                selectedStatus == null || HookStatus.fromWire(hook.status) == selectedStatus
              val matchCat =
                selectedCategory == null || HookCategory.fromWire(hook.category) == selectedCategory
              matchStatus && matchCat
            }
          }

        LazyColumn(
          modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "Koleksi Hook Tersimpan",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = "Kelola script 3 detik pertama, catat sound TikTok, dan pantau progres syuting di Cloud.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (allHooks.isNotEmpty()) {
            item {
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FilterChip(
                  selected = selectedStatus == null,
                  onClick = { selectedStatus = null },
                  label = { Text("Semua (${allHooks.size})") },
                )
                HookStatus.entries.forEach { status ->
                  val count = allHooks.count { HookStatus.fromWire(it.status) == status }
                  FilterChip(
                    selected = selectedStatus == status,
                    onClick = { selectedStatus = if (selectedStatus == status) null else status },
                    label = { Text("${status.label} ($count)") },
                  )
                }
              }
            }

            item {
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                HookCategory.entries.forEach { cat ->
                  FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat.labelId, style = MaterialTheme.typography.labelSmall) },
                  )
                }
              }
            }
          }

          if (allHooks.isEmpty()) {
            item {
              Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_creator_spark_1797339671675),
                  contentDescription = "Belum ada hook tersimpan",
                  contentScale = ContentScale.Crop,
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .height(190.dp)
                      .clip(RoundedCornerShape(22.dp)),
                )
                Text(
                  text = "Belum Ada Hook Tersimpan",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text =
                    "Buat hook pertamamu lewat Form Hook FYP, lalu klik Simpan agar muncul di sini.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                  onClick = onGoToForm,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.testTag("empty_go_to_form_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Buat Hook Sekarang")
                }
              }
            }
          } else if (filteredHooks.isEmpty()) {
            item {
              Text(
                text = "Tidak ada hook yang cocok dengan filter ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp),
              )
            }
          } else {
            items(
              items = filteredHooks,
              key = { it.id },
            ) { hook ->
              SavedHookSummaryCard(
                hook = hook,
                onClick = { activeHook = hook },
                onCopy = {
                  clipboardManager.setText(AnnotatedString(hook.formattedScript()))
                  onCopied()
                },
                onCreateVideo = { onCreateVideoFromHook(hook) },
              )
            }
          }

          item { Spacer(modifier = Modifier.height(16.dp)) }
        }
      }
    }
  }

  val hookForSheet = activeHook
  if (hookForSheet != null) {
    HookDetailBottomSheet(
      hook = hookForSheet,
      onDismiss = { activeHook = null },
      onCopy = {
        clipboardManager.setText(AnnotatedString(hookForSheet.formattedScript()))
        onCopied()
      },
      onSaveEdits = { line, visual, overlay, body, notes, status ->
        onUpdateScript(hookForSheet.id, line, visual, overlay, body, notes, status)
      },
      onDelete = { onDeleteHook(hookForSheet.id) },
    )
  }
}
