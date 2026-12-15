package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.FirebaseStudioAiService
import com.example.data.FirestoreStudioRepository
import com.example.data.MediaHelper
import com.example.ui.screens.AiAgentScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HookFormScreen
import com.example.ui.screens.ProductFypScreen
import com.example.ui.screens.SavedHooksScreen
import com.example.ui.screens.TemplateBankScreen
import com.example.ui.screens.TikTokAuditScreen
import com.example.ui.screens.VideoStudioScreen
import com.example.ui.screens.attemptAutoSignIn
import com.example.ui.screens.signOut
import com.example.viewmodel.AgentViewModel
import com.example.viewmodel.CollectionUiState
import com.example.viewmodel.HookGeneratorViewModel
import com.example.viewmodel.ProductAnalyzerViewModel
import com.example.viewmodel.SavedCollectionViewModel
import com.example.viewmodel.TikTokAnalyzerViewModel
import com.example.viewmodel.VideoStudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.merge

const val ROUTE_PRODUCT_FYP = "product_fyp"
const val ROUTE_TIKTOK_AUDIT = "tiktok_audit"
const val ROUTE_AGENT = "ai_agent"
const val ROUTE_VIDEO_MAKER = "video_studio"
const val ROUTE_HOOK_STUDIO = "hook_studio"

private data class StudioTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val STUDIO_TABS =
  listOf(
    StudioTab(
      route = ROUTE_PRODUCT_FYP,
      label = "Produk FYP",
      selectedIcon = Icons.Rounded.ShoppingBag,
      unselectedIcon = Icons.Outlined.ShoppingBag,
      testTag = "nav_tab_product_fyp",
    ),
    StudioTab(
      route = ROUTE_TIKTOK_AUDIT,
      label = "TikTok",
      selectedIcon = Icons.Rounded.Analytics,
      unselectedIcon = Icons.Outlined.Analytics,
      testTag = "nav_tab_tiktok_audit",
    ),
    StudioTab(
      route = ROUTE_AGENT,
      label = "Agen AI",
      selectedIcon = Icons.Rounded.SmartToy,
      unselectedIcon = Icons.Outlined.SmartToy,
      testTag = "nav_tab_agent",
    ),
    StudioTab(
      route = ROUTE_VIDEO_MAKER,
      label = "Video",
      selectedIcon = Icons.Rounded.MovieCreation,
      unselectedIcon = Icons.Outlined.MovieCreation,
      testTag = "nav_tab_video_studio",
    ),
    StudioTab(
      route = ROUTE_HOOK_STUDIO,
      label = "Hook",
      selectedIcon = Icons.Rounded.AutoAwesome,
      unselectedIcon = Icons.Outlined.AutoAwesome,
      testTag = "nav_tab_hook_studio",
    ),
  )

@Composable
fun AppRoot() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
  var isCheckingAutoAuth by remember { mutableStateOf(currentUser == null) }

  DisposableEffect(Unit) {
    val auth = Firebase.auth
    val listener =
      FirebaseAuth.AuthStateListener { firebaseAuth ->
        currentUser = firebaseAuth.currentUser
        if (firebaseAuth.currentUser != null) {
          isCheckingAutoAuth = false
        }
      }
    auth.addAuthStateListener(listener)
    onDispose { auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { isCheckingAutoAuth = false },
        onUnauthenticated = { isCheckingAutoAuth = false },
        scope = scope,
      )
    } else {
      isCheckingAutoAuth = false
    }
  }

  val signedInUser = currentUser
  if (isCheckingAutoAuth && signedInUser == null) {
    Box(
      modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
          text = "Menyiapkan HookFYP Studio...",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  } else if (signedInUser == null) {
    AuthScreen(
      onAuthSuccess = {
        currentUser = Firebase.auth.currentUser
      }
    )
  } else {
    androidx.compose.runtime.key(signedInUser.uid) {
      AuthenticatedStudioRoot(
        user = signedInUser,
        onSignOutClick = {
          signOut(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = { currentUser = null },
          )
        },
      )
    }
  }
}

@Composable
private fun AuthenticatedStudioRoot(
  user: FirebaseUser,
  onSignOutClick: () -> Unit,
) {
  val uid = user.uid
  val aiService = remember(uid) { FirebaseStudioAiService() }

  val generatorViewModel: HookGeneratorViewModel =
    viewModel(
      key = "gen_$uid",
      factory = viewModelFactory { initializer { HookGeneratorViewModel(aiRepository = aiService) } },
    )

  val collectionViewModel: SavedCollectionViewModel =
    viewModel(
      key = "col_$uid",
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing from CreationExtras" }
            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
            SavedCollectionViewModel(
              repository = FirestoreStudioRepository(db = db),
              currentUserId = uid,
            )
          }
        },
    )

  val productViewModel: ProductAnalyzerViewModel =
    viewModel(
      key = "prod_$uid",
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing from CreationExtras" }
            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
            ProductAnalyzerViewModel(
              aiService = aiService,
              repository = FirestoreStudioRepository(db = db),
              currentUserId = uid,
            )
          }
        },
    )

  val tikTokViewModel: TikTokAnalyzerViewModel =
    viewModel(
      key = "tt_$uid",
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing from CreationExtras" }
            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
            TikTokAnalyzerViewModel(
              aiService = aiService,
              repository = FirestoreStudioRepository(db = db),
              currentUserId = uid,
            )
          }
        },
    )

  val agentViewModel: AgentViewModel =
    viewModel(
      key = "agent_$uid",
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing from CreationExtras" }
            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
            AgentViewModel(
              aiService = aiService,
              repository = FirestoreStudioRepository(db = db),
            )
          }
        },
    )

  val videoViewModel: VideoStudioViewModel =
    viewModel(
      key = "vid_$uid",
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing from CreationExtras" }
            val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
            VideoStudioViewModel(
              aiService = aiService,
              repository = FirestoreStudioRepository(db = db),
              currentUserId = uid,
            )
          }
        },
    )

  // Keep sharedFactory unused warning away by removing it if unneeded
  val context = LocalContext.current
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uid) {
    merge(
      generatorViewModel.snackbarEvents,
      collectionViewModel.snackbarEvents,
      productViewModel.events,
      tikTokViewModel.events,
      videoViewModel.events,
    ).collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  val navigateToTab: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 840.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        StudioTopAccountBar(
          displayName = user.displayName ?: user.email ?: "Kreator HookFYP",
          onSignOutClick = onSignOutClick,
        )
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            STUDIO_TABS.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = {
                  Text(
                    text = tab.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            STUDIO_TABS.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        NavHost(
          navController = navController,
          startDestination = ROUTE_PRODUCT_FYP,
          modifier = Modifier.weight(1f).fillMaxSize(),
        ) {
          // Tab 1: Product FYP Detector & Analyzer
          composable(ROUTE_PRODUCT_FYP) {
            val productName by productViewModel.productName.collectAsStateWithLifecycle()
            val category by productViewModel.category.collectAsStateWithLifecycle()
            val priceInfo by productViewModel.priceInfo.collectAsStateWithLifecycle()
            val notes by productViewModel.notes.collectAsStateWithLifecycle()
            val selectedUri by productViewModel.selectedImageUri.collectAsStateWithLifecycle()
            val selectedBitmap by productViewModel.selectedBitmap.collectAsStateWithLifecycle()
            val analysisState by productViewModel.analysisState.collectAsStateWithLifecycle()
            val historyState by productViewModel.historyState.collectAsStateWithLifecycle()
            val savedIds by productViewModel.savedIds.collectAsStateWithLifecycle()
            val isSaving by productViewModel.isSaving.collectAsStateWithLifecycle()

            ProductFypScreen(
              productName = productName,
              category = category,
              priceInfo = priceInfo,
              notes = notes,
              selectedBitmap = selectedBitmap,
              analysisState = analysisState,
              historyState = historyState,
              savedIds = savedIds,
              isSaving = isSaving,
              onProductNameChange = productViewModel::updateProductName,
              onCategoryChange = productViewModel::updateCategory,
              onPriceInfoChange = productViewModel::updatePriceInfo,
              onNotesChange = productViewModel::updateNotes,
              onPickedImage = { uri -> productViewModel.setPickedImage(context, uri) },
              onAnalyzeClick = productViewModel::analyzeProduct,
              onSaveAnalysis = productViewModel::saveAnalysis,
              onDeleteAnalysis = productViewModel::deleteAnalysis,
              onCreateVideoFromProduct = { analysis ->
                videoViewModel.loadFromProductAnalysis(analysis, selectedUri)
                navigateToTab(ROUTE_VIDEO_MAKER)
              },
              onAskAgentAboutProduct = { analysis ->
                navigateToTab(ROUTE_AGENT)
                agentViewModel.sendMessage(
                  promptOverride =
                    "Buatkan strategi konten TikTok dan draf storyboard video promo untuk produk ${analysis.productName} (Skor FYP ${analysis.fypScore}%). Angle terbaik: ${analysis.contentAngle}",
                  onApplyVideoDraft = videoViewModel::loadFromAgentDraft,
                )
              },
              onCopiedText = { msg -> generatorViewModel.emitMessage(msg) },
            )
          }

          // Tab 2: TikTok Content & Stats Analyzer
          composable(ROUTE_TIKTOK_AUDIT) {
            val sourceType by tikTokViewModel.sourceType.collectAsStateWithLifecycle()
            val titleHint by tikTokViewModel.titleHint.collectAsStateWithLifecycle()
            val notesOrScript by tikTokViewModel.notesOrScript.collectAsStateWithLifecycle()
            val extractedFrames by tikTokViewModel.extractedFrames.collectAsStateWithLifecycle()
            val isExtractingMedia by tikTokViewModel.isExtractingMedia.collectAsStateWithLifecycle()
            val pickedLabel by tikTokViewModel.pickedLabel.collectAsStateWithLifecycle()
            val auditState by tikTokViewModel.auditState.collectAsStateWithLifecycle()
            val historyState by tikTokViewModel.historyState.collectAsStateWithLifecycle()
            val savedIds by tikTokViewModel.savedIds.collectAsStateWithLifecycle()

            TikTokAuditScreen(
              sourceType = sourceType,
              titleHint = titleHint,
              notesOrScript = notesOrScript,
              extractedFrames = extractedFrames,
              isExtractingMedia = isExtractingMedia,
              pickedLabel = pickedLabel,
              auditState = auditState,
              historyState = historyState,
              savedIds = savedIds,
              onSourceTypeChange = tikTokViewModel::setSourceType,
              onTitleHintChange = tikTokViewModel::updateTitleHint,
              onNotesOrScriptChange = tikTokViewModel::updateNotesOrScript,
              onVideoPicked = { uri -> tikTokViewModel.onVideoPicked(context, uri) },
              onScreenshotPicked = { uri -> tikTokViewModel.onScreenshotPicked(context, uri) },
              onClearMedia = tikTokViewModel::clearPickedMedia,
              onAnalyzeClick = tikTokViewModel::analyze,
              onSaveAudit = tikTokViewModel::saveAudit,
              onDeleteAudit = tikTokViewModel::deleteAudit,
              onSendToVideoStudio = { audit ->
                videoViewModel.loadFromTikTokAudit(audit)
                navigateToTab(ROUTE_VIDEO_MAKER)
              },
              onCopiedText = { msg -> generatorViewModel.emitMessage(msg) },
            )
          }

          // Tab 3: AI Marketing Agent
          composable(ROUTE_AGENT) {
            val messages by agentViewModel.messages.collectAsStateWithLifecycle()
            val inputText by agentViewModel.inputText.collectAsStateWithLifecycle()
            val isBusy by agentViewModel.isBusy.collectAsStateWithLifecycle()
            val errorBanner by agentViewModel.errorBanner.collectAsStateWithLifecycle()

            AiAgentScreen(
              messages = messages,
              inputText = inputText,
              isBusy = isBusy,
              errorBanner = errorBanner,
              onInputChange = agentViewModel::updateInput,
              onSendMessage = { promptOverride ->
                agentViewModel.sendMessage(
                  promptOverride = promptOverride,
                  onApplyVideoDraft = videoViewModel::loadFromAgentDraft,
                )
              },
              onOpenVideoStudio = { navigateToTab(ROUTE_VIDEO_MAKER) },
            )
          }

          // Tab 4: Promo Video Maker Studio (MP4)
          composable(ROUTE_VIDEO_MAKER) {
            val title by videoViewModel.title.collectAsStateWithLifecycle()
            val aspectRatio by videoViewModel.aspectRatio.collectAsStateWithLifecycle()
            val themeStyle by videoViewModel.themeStyle.collectAsStateWithLifecycle()
            val badgeText by videoViewModel.badgeText.collectAsStateWithLifecycle()
            val ctaText by videoViewModel.ctaText.collectAsStateWithLifecycle()
            val slides by videoViewModel.slides.collectAsStateWithLifecycle()
            val isPlayingPreview by videoViewModel.isPlayingPreview.collectAsStateWithLifecycle()
            val previewSlideIndex by videoViewModel.previewSlideIndex.collectAsStateWithLifecycle()
            val previewProgress by videoViewModel.previewProgress.collectAsStateWithLifecycle()
            val generatingVisualSlideId by
              videoViewModel.generatingVisualSlideId.collectAsStateWithLifecycle()
            val exportState by videoViewModel.exportState.collectAsStateWithLifecycle()
            val savedProjectsState by videoViewModel.savedProjectsState.collectAsStateWithLifecycle()

            VideoStudioScreen(
              title = title,
              aspectRatio = aspectRatio,
              themeStyle = themeStyle,
              badgeText = badgeText,
              ctaText = ctaText,
              slides = slides,
              isPlayingPreview = isPlayingPreview,
              previewSlideIndex = previewSlideIndex,
              previewProgress = previewProgress,
              generatingVisualSlideId = generatingVisualSlideId,
              exportState = exportState,
              savedProjectsState = savedProjectsState,
              onTitleChange = videoViewModel::updateTitle,
              onAspectRatioChange = videoViewModel::updateAspectRatio,
              onThemeStyleChange = videoViewModel::updateThemeStyle,
              onBadgeTextChange = videoViewModel::updateBadgeText,
              onCtaTextChange = videoViewModel::updateCtaText,
              onSelectPreviewSlide = videoViewModel::selectPreviewSlide,
              onTogglePlayPreview = videoViewModel::togglePlayPreview,
              onAddSlide = videoViewModel::addSlide,
              onRemoveSlide = videoViewModel::removeSlide,
              onUpdateSlideText = videoViewModel::updateSlideText,
              onUpdateSlideDuration = videoViewModel::updateSlideDuration,
              onUpdateSlideTransition = videoViewModel::updateSlideTransition,
              onAttachSlidePhoto = videoViewModel::attachSlidePhoto,
              onGenerateAiVisualForSlide = { slideId, prompt ->
                videoViewModel.generateAiVisualForSlide(context, slideId, prompt)
              },
              onSaveProject = { videoViewModel.saveBlueprintToCloud() },
              onDeleteProject = videoViewModel::deleteProject,
              onExportMp4Click = { videoViewModel.exportMp4Video(context) },
              onShareResult = { file ->
                val ok =
                  MediaHelper.shareVideoFile(
                    context = context,
                    mp4File = file,
                    caption = "$title — $ctaText #HookFYP #TikTokPromo",
                  )
                if (!ok) {
                  generatorViewModel.emitMessage("Tidak ditemukan aplikasi untuk membagikan video.")
                }
              },
            )
          }

          // Tab 5: Hook Studio Hub (Form Hook + Template FYP + Koleksi Cloud)
          composable(ROUTE_HOOK_STUDIO) {
            var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
            BackHandler(enabled = selectedSubTab != 0) { selectedSubTab = 0 }
            val formInput by generatorViewModel.formInput.collectAsStateWithLifecycle()
            val generationState by generatorViewModel.generationState.collectAsStateWithLifecycle()
            val savedDraftIds by collectionViewModel.savedDraftIds.collectAsStateWithLifecycle()
            val savingDraftId by collectionViewModel.savingDraftId.collectAsStateWithLifecycle()
            val savedHooksState by collectionViewModel.savedHooksState.collectAsStateWithLifecycle()
            val customTemplatesState by
              collectionViewModel.customTemplatesState.collectAsStateWithLifecycle()
            val savedCount = (savedHooksState as? CollectionUiState.Success)?.data?.size ?: 0

            Column(modifier = Modifier.fillMaxSize()) {
              HookSubTabRow(
                selectedSubTab = selectedSubTab,
                savedCount = savedCount,
                onSelect = { selectedSubTab = it },
              )
              Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedSubTab) {
                  0 ->
                    HookFormScreen(
                      formInput = formInput,
                      generationState = generationState,
                      isUsingPlaceholderAi = generatorViewModel.isUsingPlaceholderAi,
                      savedDraftIds = savedDraftIds,
                      savingDraftId = savingDraftId,
                      savedHooksCount = savedCount,
                      onTopicChange = generatorViewModel::updateTopic,
                      onAudienceChange = generatorViewModel::updateAudience,
                      onCategoryChange = generatorViewModel::updateCategory,
                      onPlatformChange = generatorViewModel::updatePlatform,
                      onToneChange = generatorViewModel::updateTone,
                      onDurationChange = generatorViewModel::updateDuration,
                      onNarrationStructureChange = generatorViewModel::updateNarrationStructure,
                      onToggleVideoConstraint = generatorViewModel::toggleVideoConstraint,
                      onVideoCustomPromptChange = generatorViewModel::updateVideoCustomPrompt,
                      onApplyPromoTasPreset = generatorViewModel::applyPromoTasPreset,
                      onClearTemplateHint = generatorViewModel::clearTemplateHint,
                      onGenerateClick = generatorViewModel::generateHooks,
                      onSaveDraft = collectionViewModel::saveGeneratedHook,
                      onCopied = generatorViewModel::notifyCopied,
                      onOpenTemplatesTab = { selectedSubTab = 1 },
                      onCreateVideoFromDraft = { draft ->
                        videoViewModel.loadFromHookDraft(draft)
                        navigateToTab(ROUTE_VIDEO_MAKER)
                      },
                    )

                  1 ->
                    TemplateBankScreen(
                      customTemplatesState = customTemplatesState,
                      onUseTemplate = { tpl ->
                        generatorViewModel.applyTemplateToForm(tpl)
                        selectedSubTab = 0
                      },
                      onCreateCustomTemplate = collectionViewModel::createCustomTemplate,
                      onDeleteCustomTemplate = collectionViewModel::deleteCustomTemplate,
                      onCopied = generatorViewModel::notifyCopied,
                    )

                  else ->
                    SavedHooksScreen(
                      savedHooksState = savedHooksState,
                      onUpdateScript = collectionViewModel::updateHookScript,
                      onDeleteHook = collectionViewModel::deleteHook,
                      onCopied = generatorViewModel::notifyCopied,
                      onGoToForm = { selectedSubTab = 0 },
                      onCreateVideoFromHook = { hook ->
                        videoViewModel.loadFromSavedHook(hook)
                        navigateToTab(ROUTE_VIDEO_MAKER)
                      },
                    )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StudioTopAccountBar(
  displayName: String,
  onSignOutClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "HookFYP",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
        Text(
          text = displayName,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = onSignOutClick,
        modifier = Modifier.size(48.dp).testTag("sign_out_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Logout,
          contentDescription = "Keluar akun",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun HookSubTabRow(
  selectedSubTab: Int,
  savedCount: Int,
  onSelect: (Int) -> Unit,
) {
  val labels = listOf("Form Hook", "Template FYP", "Koleksi ($savedCount)")
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surface)
        .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    labels.forEachIndexed { idx, label ->
      val selected = selectedSubTab == idx
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier
            .weight(1f)
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceContainerLow
            )
            .border(
              width = 1.dp,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
              shape = RoundedCornerShape(12.dp),
            )
            .clickable { onSelect(idx) }
            .testTag("hook_subtab_$idx"),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color =
            if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
