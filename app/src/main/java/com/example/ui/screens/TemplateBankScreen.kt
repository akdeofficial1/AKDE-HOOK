package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.ViralTemplateCatalog
import com.example.model.CustomTemplate
import com.example.model.HookCategory
import com.example.model.ViralTemplateItem
import com.example.ui.components.CreateTemplateDialog
import com.example.ui.components.ViralTemplateCard
import com.example.viewmodel.CollectionUiState

@Composable
fun TemplateBankScreen(
  customTemplatesState: CollectionUiState<List<CustomTemplate>>,
  onUseTemplate: (ViralTemplateItem) -> Unit,
  onCreateCustomTemplate: (String, HookCategory, String, String, String) -> Unit,
  onDeleteCustomTemplate: (String) -> Unit,
  onCopied: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val clipboardManager = LocalClipboardManager.current
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf<HookCategory?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }

  val customItems =
    remember(customTemplatesState) {
      val list = (customTemplatesState as? CollectionUiState.Success)?.data.orEmpty()
      list.map { item ->
        ViralTemplateItem(
          id = item.id,
          title = item.title,
          category = HookCategory.fromWire(item.category),
          formulaPattern = item.formulaPattern,
          exampleLine = item.exampleLine,
          visualTip = item.visualTip,
          viralTrigger = "Template kustom buatanmu yang tersimpan aman di Cloud.",
          customSaved = true,
        )
      }
    }

  val combinedTemplates =
    remember(customItems, searchQuery, selectedCategory) {
      (customItems + ViralTemplateCatalog.trendingTemplates).filter { tpl ->
        val matchesCategory = selectedCategory == null || tpl.category == selectedCategory
        val q = searchQuery.trim()
        val matchesQuery =
          q.isEmpty() ||
            tpl.title.contains(q, ignoreCase = true) ||
            tpl.formulaPattern.contains(q, ignoreCase = true) ||
            tpl.exampleLine.contains(q, ignoreCase = true)
        matchesCategory && matchesQuery
      }
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("add_template_fab"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = "Buat template hook kustom",
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Bank Template Hook FYP",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text =
                "Pola pembuka video yang terbukti ramai di TikTok. Pilih kategori Curiosity, Controversial, Educational, atau buat formula versimu sendiri.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        item {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari formula hook viral...") },
            leadingIcon = {
              Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("template_search_input"),
          )
        }

        item {
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = selectedCategory == null,
              onClick = { selectedCategory = null },
              label = { Text("Semua") },
              colors =
                FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
            HookCategory.entries.forEach { category ->
              FilterChip(
                selected = selectedCategory == category,
                onClick = {
                  selectedCategory = if (selectedCategory == category) null else category
                },
                label = { Text(category.labelId) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                  ),
                modifier = Modifier.testTag("template_filter_${category.wireValue}"),
              )
            }
          }
        }

        if (combinedTemplates.isEmpty()) {
          item {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Template tidak ditemukan",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Coba kata kunci lain atau buat template kustom dengan tombol +.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        } else {
          items(
            items = combinedTemplates,
            key = { "${it.customSaved}_${it.id}" },
          ) { tpl ->
            ViralTemplateCard(
              template = tpl,
              onUseInForm = { onUseTemplate(tpl) },
              onCopyExample = {
                clipboardManager.setText(
                  AnnotatedString("${tpl.formulaPattern}\n\nContoh: ${tpl.exampleLine}")
                )
                onCopied()
              },
              onDeleteCustom =
                if (tpl.customSaved) {
                  { onDeleteCustomTemplate(tpl.id) }
                } else null,
            )
          }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
      }
    }
  }

  if (showCreateDialog) {
    CreateTemplateDialog(
      onDismiss = { showCreateDialog = false },
      onSave = onCreateCustomTemplate,
    )
  }
}
