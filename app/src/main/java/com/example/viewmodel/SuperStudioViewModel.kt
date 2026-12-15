package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgentVideoDraftAction
import com.example.data.FirebaseStudioAiService
import com.example.data.FirestoreStudioRepository
import com.example.data.MediaHelper
import com.example.model.AgentChatMessage
import com.example.model.GeneratedHookDraft
import com.example.model.HookStatus
import com.example.model.ProductFypAnalysis
import com.example.model.PromoSlideDraft
import com.example.model.PromoVideoProject
import com.example.model.PromoVideoTheme
import com.example.model.SavedHook
import com.example.model.SlideTransition
import com.example.model.TikTokContentAnalysis
import com.example.model.TikTokSourceType
import com.example.model.VideoAspectRatio
import com.example.video.PromoVideoRenderer
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private const val STOP_MS = 5000L

sealed interface AsyncUiState<out T> {
  data object Idle : AsyncUiState<Nothing>
  data object Loading : AsyncUiState<Nothing>
  data class Success<T>(val data: T) : AsyncUiState<T>
  data class Error(val message: String) : AsyncUiState<Nothing>
}

sealed interface VideoExportState {
  data object Idle : VideoExportState
  data class Rendering(val progress: Float) : VideoExportState
  data class Success(val mp4File: File, val galleryUri: Uri?) : VideoExportState
  data class Error(val message: String) : VideoExportState
}

// --- 1. Product FYP Detector & Analyzer ViewModel ---
class ProductAnalyzerViewModel(
  private val aiService: FirebaseStudioAiService,
  private val repository: FirestoreStudioRepository,
  currentUserId: String,
) : ViewModel() {

  private val _productName = MutableStateFlow("")
  val productName = _productName.asStateFlow()

  private val _category = MutableStateFlow("Fashion & Aksesoris")
  val category = _category.asStateFlow()

  private val _priceInfo = MutableStateFlow("")
  val priceInfo = _priceInfo.asStateFlow()

  private val _notes = MutableStateFlow("")
  val notes = _notes.asStateFlow()

  private val _selectedImageUri = MutableStateFlow<Uri?>(null)
  val selectedImageUri = _selectedImageUri.asStateFlow()

  private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
  val selectedBitmap = _selectedBitmap.asStateFlow()

  private val _analysisState =
    MutableStateFlow<AsyncUiState<ProductFypAnalysis>>(AsyncUiState.Idle)
  val analysisState = _analysisState.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving = _isSaving.asStateFlow()

  private val _savedIds = MutableStateFlow<Set<String>>(emptySet())
  val savedIds = _savedIds.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  val historyState: StateFlow<CollectionUiState<List<ProductFypAnalysis>>> =
    repository
      .observeProductAnalyses(currentUserId)
      .map<List<ProductFypAnalysis>, CollectionUiState<List<ProductFypAnalysis>>> {
        CollectionUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(
          CollectionUiState.Error(
            (firestoreError ?: error).localizedMessage ?: "Gagal memuat riwayat produk."
          )
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CollectionUiState.Loading)

  fun updateProductName(value: String) {
    _productName.value = value.take(160)
  }

  fun updateCategory(value: String) {
    _category.value = value.take(80)
  }

  fun updatePriceInfo(value: String) {
    _priceInfo.value = value.take(80)
  }

  fun updateNotes(value: String) {
    _notes.value = value.take(500)
  }

  fun setPickedImage(context: Context, uri: Uri?) {
    _selectedImageUri.value = uri
    if (uri == null) {
      _selectedBitmap.value = null
      return
    }
    viewModelScope.launch {
      val bmp = MediaHelper.decodeScaledBitmapFromUri(context, uri, maxDimension = 960)
      _selectedBitmap.value = bmp
      if (bmp == null) {
        _events.emit("Gagal membaca foto produk. Coba pilih gambar lain.")
      }
    }
  }

  fun analyzeProduct() {
    if (_analysisState.value is AsyncUiState.Loading) return
    val name = _productName.value
    val cat = _category.value
    val price = _priceInfo.value
    val note = _notes.value
    val bmp = _selectedBitmap.value
    if (name.isBlank() && bmp == null) {
      viewModelScope.launch {
        _events.emit("Isi nama produk atau pilih foto/screenshot produk terlebih dahulu.")
      }
      return
    }

    viewModelScope.launch {
      _analysisState.value = AsyncUiState.Loading
      try {
        val result = aiService.analyzeProductFyp(name, cat, price, note, bmp)
        _analysisState.value = AsyncUiState.Success(result)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("ProductAnalyzerVM", "Product analysis failed", e)
        _analysisState.value =
          AsyncUiState.Error(e.localizedMessage ?: "Gagal menganalisa produk.")
      }
    }
  }

  fun saveAnalysis(analysis: ProductFypAnalysis) {
    if (_isSaving.value || _savedIds.value.contains(analysis.id)) return
    viewModelScope.launch {
      _isSaving.value = true
      repository
        .saveProductAnalysis(analysis)
        .onSuccess {
          _savedIds.update { it + analysis.id }
          _events.emit("Analisa produk disimpan ke Cloud.")
        }
        .onFailure { e ->
          _events.emit(e.localizedMessage ?: "Gagal menyimpan analisa.")
        }
      _isSaving.value = false
    }
  }

  fun deleteAnalysis(id: String) {
    viewModelScope.launch {
      repository
        .deleteProductAnalysis(id)
        .onSuccess { _events.emit("Analisa produk dihapus.") }
        .onFailure { e -> _events.emit(e.localizedMessage ?: "Gagal menghapus.") }
    }
  }
}

// --- 2. TikTok Content & Stats Analyzer ViewModel ---
class TikTokAnalyzerViewModel(
  private val aiService: FirebaseStudioAiService,
  private val repository: FirestoreStudioRepository,
  currentUserId: String,
) : ViewModel() {

  private val _sourceType = MutableStateFlow(TikTokSourceType.VIDEO_DRAFT)
  val sourceType = _sourceType.asStateFlow()

  private val _titleHint = MutableStateFlow("")
  val titleHint = _titleHint.asStateFlow()

  private val _notesOrScript = MutableStateFlow("")
  val notesOrScript = _notesOrScript.asStateFlow()

  private val _extractedFrames = MutableStateFlow<List<Bitmap>>(emptyList())
  val extractedFrames = _extractedFrames.asStateFlow()

  private val _isExtractingMedia = MutableStateFlow(false)
  val isExtractingMedia = _isExtractingMedia.asStateFlow()

  private val _pickedLabel = MutableStateFlow<String?>(null)
  val pickedLabel = _pickedLabel.asStateFlow()

  private val _auditState =
    MutableStateFlow<AsyncUiState<TikTokContentAnalysis>>(AsyncUiState.Idle)
  val auditState = _auditState.asStateFlow()

  private val _savedIds = MutableStateFlow<Set<String>>(emptySet())
  val savedIds = _savedIds.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  val historyState: StateFlow<CollectionUiState<List<TikTokContentAnalysis>>> =
    repository
      .observeTikTokAnalyses(currentUserId)
      .map<List<TikTokContentAnalysis>, CollectionUiState<List<TikTokContentAnalysis>>> {
        CollectionUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(
          CollectionUiState.Error(
            (firestoreError ?: error).localizedMessage ?: "Gagal memuat riwayat audit TikTok."
          )
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CollectionUiState.Loading)

  fun setSourceType(type: TikTokSourceType) {
    _sourceType.value = type
    _extractedFrames.value = emptyList()
    _pickedLabel.value = null
  }

  fun updateTitleHint(value: String) {
    _titleHint.value = value.take(160)
  }

  fun updateNotesOrScript(value: String) {
    _notesOrScript.value = value.take(2000)
  }

  fun onVideoPicked(context: Context, uri: Uri?) {
    if (uri == null) return
    viewModelScope.launch {
      _isExtractingMedia.value = true
      val frames = MediaHelper.extractVideoFramesFromUri(context, uri, frameCount = 5)
      _extractedFrames.value = frames
      _pickedLabel.value =
        if (frames.isNotEmpty()) "${frames.size} frame kunci siap diaudit"
        else null
      if (frames.isEmpty()) {
        _events.emit("Gagal membaca frame video. Pastikan format video didukung.")
      }
      _isExtractingMedia.value = false
    }
  }

  fun onScreenshotPicked(context: Context, uri: Uri?) {
    if (uri == null) return
    viewModelScope.launch {
      _isExtractingMedia.value = true
      val bmp = MediaHelper.decodeScaledBitmapFromUri(context, uri, maxDimension = 1080)
      if (bmp != null) {
        _extractedFrames.value = listOf(bmp)
        _pickedLabel.value = "Screenshot TikTok Studio siap dianalisa"
      } else {
        _events.emit("Gagal memuat gambar screenshot.")
      }
      _isExtractingMedia.value = false
    }
  }

  fun clearPickedMedia() {
    _extractedFrames.value = emptyList()
    _pickedLabel.value = null
  }

  fun analyze() {
    if (_auditState.value is AsyncUiState.Loading) return
    val text = _notesOrScript.value
    val frames = _extractedFrames.value
    if (text.isBlank() && frames.isEmpty()) {
      viewModelScope.launch {
        _events.emit("Pilih media atau isi naskah/caption yang ingin dianalisa.")
      }
      return
    }

    viewModelScope.launch {
      _auditState.value = AsyncUiState.Loading
      try {
        val result =
          aiService.analyzeTikTokContent(
            titleHint = _titleHint.value,
            sourceType = _sourceType.value,
            notesOrScript = text,
            bitmaps = frames,
          )
        _auditState.value = AsyncUiState.Success(result)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("TikTokAnalyzerVM", "Audit failed", e)
        _auditState.value = AsyncUiState.Error(e.localizedMessage ?: "Audit konten TikTok gagal.")
      }
    }
  }

  fun saveAudit(audit: TikTokContentAnalysis) {
    if (_savedIds.value.contains(audit.id)) return
    viewModelScope.launch {
      repository
        .saveTikTokAnalysis(audit)
        .onSuccess {
          _savedIds.update { it + audit.id }
          _events.emit("Hasil audit TikTok disimpan ke Cloud.")
        }
        .onFailure { e -> _events.emit(e.localizedMessage ?: "Gagal menyimpan audit.") }
    }
  }

  fun deleteAudit(id: String) {
    viewModelScope.launch {
      repository
        .deleteTikTokAnalysis(id)
        .onSuccess { _events.emit("Audit dihapus.") }
        .onFailure { e -> _events.emit(e.localizedMessage ?: "Gagal menghapus audit.") }
    }
  }
}

// --- 3. AI Marketing Agent ViewModel ---
class AgentViewModel(
  private val aiService: FirebaseStudioAiService,
  private val repository: FirestoreStudioRepository,
) : ViewModel() {

  private val _messages =
    MutableStateFlow(
      listOf(
        AgentChatMessage(
          id = "welcome",
          isUser = false,
          text =
            "Halo! Saya Agen AI Promosi HookFYP. Saya bisa membaca koleksi produk & hook tersimpanmu, menyusun rencana konten 7 hari, langsung menyimpan hook ke Koleksi, atau membuatkan draf storyboard siap render di Video Studio. Mau mulai dari misi apa?",
        )
      )
    )
  val messages = _messages.asStateFlow()

  private val _inputText = MutableStateFlow("")
  val inputText = _inputText.asStateFlow()

  private val _isBusy = MutableStateFlow(false)
  val isBusy = _isBusy.asStateFlow()

  private val _errorBanner = MutableStateFlow<String?>(null)
  val errorBanner = _errorBanner.asStateFlow()

  fun updateInput(text: String) {
    _inputText.value = text.take(1000)
  }

  fun sendMessage(
    promptOverride: String? = null,
    onApplyVideoDraft: (AgentVideoDraftAction) -> Unit,
  ) {
    val text = (promptOverride ?: _inputText.value).trim()
    if (text.isBlank() || _isBusy.value) return

    if (promptOverride == null) {
      _inputText.value = ""
    }
    _errorBanner.value = null

    val userMsg =
      AgentChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = text)
    val historySnapshot = _messages.value
    _messages.update { it + userMsg }

    viewModelScope.launch {
      _isBusy.value = true
      try {
        val workspaceSummary = repository.fetchWorkspaceSummarySnapshot()
        val turn = aiService.runAgentTurn(text, historySnapshot, workspaceSummary)

        val actionsExecuted = mutableListOf<String>()
        var hasVideoDraft = false

        when (turn.actionType) {
          "SAVE_HOOK" -> {
            turn.hookAction?.let { h ->
              val saved =
                SavedHook(
                  id = UUID.randomUUID().toString(),
                  topic = h.topic,
                  targetAudience = h.targetAudience,
                  category = h.category.wireValue,
                  platform = h.platform.wireValue,
                  tone = "Santai & Relatable",
                  durationSeconds = 15L,
                  hookLine = h.hookLine,
                  visualCue = h.visualCue,
                  textOverlay = h.textOverlay,
                  bodyAndCta = h.bodyAndCta,
                  viralReason = h.viralReason,
                  viralScore = h.viralScore.toLong(),
                  status = HookStatus.READY.wireValue,
                  hashtags = h.hashtags,
                )
              repository
                .saveHook(saved)
                .onSuccess { actionsExecuted.add("Hook disimpan ke Koleksi") }
                .onFailure { actionsExecuted.add("Gagal simpan hook: ${it.localizedMessage}") }
            }
          }
          "CREATE_VIDEO_DRAFT" -> {
            turn.videoDraftAction?.let { draft ->
              onApplyVideoDraft(draft)
              hasVideoDraft = true
              actionsExecuted.add("Storyboard Video Studio disiapkan (${draft.slides.size} slide)")
            }
          }
          "SAVE_PRODUCT_ANALYSIS" -> {
            turn.productAction?.let { p ->
              repository
                .saveProductAnalysis(p)
                .onSuccess { actionsExecuted.add("Analisa produk disimpan (${p.fypScore}%)") }
                .onFailure { actionsExecuted.add("Gagal simpan analisa: ${it.localizedMessage}") }
            }
          }
        }

        val botMsg =
          AgentChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = false,
            text = turn.reply,
            toolActions = actionsExecuted,
            hasVideoDraftReady = hasVideoDraft,
          )
        _messages.update { it + botMsg }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("AgentVM", "Agent turn failed", e)
        _errorBanner.value = e.localizedMessage ?: "Agen AI mengalami kendala. Coba ulangi."
      } finally {
        _isBusy.value = false
      }
    }
  }
}

// --- 4. Promo Video Studio ViewModel ---
class VideoStudioViewModel(
  private val aiService: FirebaseStudioAiService,
  private val repository: FirestoreStudioRepository,
  currentUserId: String,
) : ViewModel() {

  private val _title = MutableStateFlow("Promo Produk Viral 10 Detik")
  val title = _title.asStateFlow()

  private val _aspectRatio = MutableStateFlow(VideoAspectRatio.PORTRAIT_9_16)
  val aspectRatio = _aspectRatio.asStateFlow()

  private val _themeStyle = MutableStateFlow(PromoVideoTheme.NEON_PROMO)
  val themeStyle = _themeStyle.asStateFlow()

  private val _badgeText = MutableStateFlow("BEST SELLER")
  val badgeText = _badgeText.asStateFlow()

  private val _ctaText = MutableStateFlow("Cek Keranjang Kuning Sekarang!")
  val ctaText = _ctaText.asStateFlow()

  private val _slides =
    MutableStateFlow(
      listOf(
        PromoSlideDraft(
          id = "s1",
          headline = "Tampilan Rapi & Bikin Salfok!",
          subtitle = "Jangan lewatkan detail produk andalan yang lagi ramai di FYP.",
          durationSeconds = 3,
          transition = SlideTransition.ZOOM_IN,
        ),
        PromoSlideDraft(
          id = "s2",
          headline = "Praktis & Nyaman Dipakai",
          subtitle = "Cocok buat aktivitas harian, kualitas premium tanpa ribet.",
          durationSeconds = 4,
          transition = SlideTransition.SLIDE_UP,
        ),
        PromoSlideDraft(
          id = "s3",
          headline = "Stok Warna Favorit Terbatas!",
          subtitle = "Langsung amankan sebelum kehabisan batch hari ini.",
          durationSeconds = 3,
          transition = SlideTransition.FADE,
        ),
      )
    )
  val slides = _slides.asStateFlow()

  private val _isPlayingPreview = MutableStateFlow(false)
  val isPlayingPreview = _isPlayingPreview.asStateFlow()

  private val _previewSlideIndex = MutableStateFlow(0)
  val previewSlideIndex = _previewSlideIndex.asStateFlow()

  private val _previewProgress = MutableStateFlow(0.35f)
  val previewProgress = _previewProgress.asStateFlow()

  private val _generatingVisualSlideId = MutableStateFlow<String?>(null)
  val generatingVisualSlideId = _generatingVisualSlideId.asStateFlow()

  private val _exportState = MutableStateFlow<VideoExportState>(VideoExportState.Idle)
  val exportState = _exportState.asStateFlow()

  private val _events = MutableSharedFlow<String>()
  val events: SharedFlow<String> = _events.asSharedFlow()

  private var previewJob: Job? = null

  val savedProjectsState: StateFlow<CollectionUiState<List<PromoVideoProject>>> =
    repository
      .observeVideoProjects(currentUserId)
      .map<List<PromoVideoProject>, CollectionUiState<List<PromoVideoProject>>> {
        CollectionUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(
          CollectionUiState.Error(
            (firestoreError ?: error).localizedMessage ?: "Gagal memuat proyek video."
          )
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CollectionUiState.Loading)

  fun updateTitle(v: String) {
    _title.value = v.take(120)
  }

  fun updateAspectRatio(ratio: VideoAspectRatio) {
    _aspectRatio.value = ratio
  }

  fun updateThemeStyle(theme: PromoVideoTheme) {
    _themeStyle.value = theme
  }

  fun updateBadgeText(v: String) {
    _badgeText.value = v.take(40)
  }

  fun updateCtaText(v: String) {
    _ctaText.value = v.take(80)
  }

  fun selectPreviewSlide(index: Int) {
    stopPreview()
    _previewSlideIndex.value = index.coerceIn(0, (_slides.value.size - 1).coerceAtLeast(0))
    _previewProgress.value = 0.4f
  }

  fun togglePlayPreview() {
    if (_isPlayingPreview.value) {
      stopPreview()
    } else {
      startPreview()
    }
  }

  private fun startPreview() {
    previewJob?.cancel()
    if (_slides.value.isEmpty()) return
    _isPlayingPreview.value = true
    previewJob =
      viewModelScope.launch {
        var idx = _previewSlideIndex.value.coerceIn(0, _slides.value.lastIndex)
        var progress = 0f
        while (isActive && _isPlayingPreview.value) {
          val currentSlides = _slides.value
          if (currentSlides.isEmpty()) break
          if (idx >= currentSlides.size) idx = 0
          val durMs = currentSlides[idx].durationSeconds.coerceIn(2, 6) * 1000f
          val stepMs = 40L
          _previewSlideIndex.value = idx
          _previewProgress.value = progress
          delay(stepMs)
          progress += stepMs / durMs
          if (progress >= 1f) {
            progress = 0f
            idx = (idx + 1) % currentSlides.size
          }
        }
      }
  }

  private fun stopPreview() {
    previewJob?.cancel()
    previewJob = null
    _isPlayingPreview.value = false
  }

  fun addSlide() {
    if (_slides.value.size >= 6) {
      viewModelScope.launch { _events.emit("Maksimal 6 slide per video promo.") }
      return
    }
    val nextNum = _slides.value.size + 1
    _slides.update {
      it +
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = "Slide Promo #$nextNum",
          subtitle = "Tambahkan poin keunggulan singkat di sini.",
          durationSeconds = 3,
        )
    }
  }

  fun removeSlide(slideId: String) {
    if (_slides.value.size <= 1) return
    _slides.update { it.filterNot { s -> s.id == slideId } }
    if (_previewSlideIndex.value >= _slides.value.size) {
      _previewSlideIndex.value = (_slides.value.size - 1).coerceAtLeast(0)
    }
  }

  fun updateSlideText(slideId: String, headline: String, subtitle: String) {
    _slides.update { list ->
      list.map { s ->
        if (s.id == slideId) s.copy(headline = headline.take(80), subtitle = subtitle.take(160))
        else s
      }
    }
  }

  fun updateSlideDuration(slideId: String, seconds: Int) {
    _slides.update { list ->
      list.map { s -> if (s.id == slideId) s.copy(durationSeconds = seconds.coerceIn(2, 6)) else s }
    }
  }

  fun updateSlideTransition(slideId: String, transition: SlideTransition) {
    _slides.update { list ->
      list.map { s -> if (s.id == slideId) s.copy(transition = transition) else s }
    }
  }

  fun attachSlidePhoto(slideId: String, uri: Uri?) {
    _slides.update { list ->
      list.map { s ->
        if (s.id == slideId) {
          s.copy(imageUriString = uri?.toString(), generatedImagePath = null)
        } else s
      }
    }
  }

  fun generateAiVisualForSlide(context: Context, slideId: String, prompt: String) {
    if (_generatingVisualSlideId.value != null) return
    viewModelScope.launch {
      _generatingVisualSlideId.value = slideId
      try {
        val bmp = aiService.generatePromoSlideVisual(prompt, _aspectRatio.value)
        if (bmp != null) {
          val cachedPath = MediaHelper.saveBitmapToCache(context, bmp, "ai_slide")
          if (cachedPath != null) {
            _slides.update { list ->
              list.map { s ->
                if (s.id == slideId) {
                  s.copy(generatedImagePath = cachedPath, imageUriString = null)
                } else s
              }
            }
            _events.emit("Visual AI slide berhasil dibuat.")
          } else {
            _events.emit("Gagal menyimpan gambar AI ke cache.")
          }
        } else {
          _events.emit("Model gambar tidak mengembalikan visual.")
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("VideoStudioVM", "Slide AI visual failed", e)
        _events.emit(e.localizedMessage ?: "Gagal membuat visual AI.")
      } finally {
        _generatingVisualSlideId.value = null
      }
    }
  }

  fun loadFromProductAnalysis(analysis: ProductFypAnalysis, imageUri: Uri?) {
    stopPreview()
    _title.value = "Promo ${analysis.productName}".take(120)
    _aspectRatio.value = VideoAspectRatio.PORTRAIT_9_16
    _themeStyle.value = PromoVideoTheme.NEON_PROMO
    _badgeText.value = analysis.verdictLabel.take(26).uppercase()
    _ctaText.value =
      if (analysis.priceInfo.isNotBlank()) "Promo ${analysis.priceInfo} • Cek Keranjang!"
      else "Cek Keranjang Kuning Sekarang!"

    val hook = analysis.hookIdeas.firstOrNull() ?: "Wajib tahu produk viral ini!"
    val uriStr = imageUri?.toString()
    _slides.value =
      listOf(
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = hook.take(70),
          subtitle = analysis.productName.take(100),
          durationSeconds = 3,
          imageUriString = uriStr,
          transition = SlideTransition.ZOOM_IN,
        ),
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = "Kenapa Ramai di FYP?",
          subtitle = analysis.contentAngle.take(140),
          durationSeconds = 4,
          imageUriString = uriStr,
          transition = SlideTransition.SLIDE_UP,
        ),
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = "Pas Buat ${analysis.targetAudience.take(36)}",
          subtitle = analysis.whyFyp.take(140),
          durationSeconds = 3,
          imageUriString = uriStr,
          transition = SlideTransition.FADE,
        ),
      )
    _previewSlideIndex.value = 0
    _exportState.value = VideoExportState.Idle
  }

  fun loadFromHookDraft(draft: GeneratedHookDraft) {
    stopPreview()
    _title.value = "Video ${draft.topic}".take(120)
    _badgeText.value = draft.category.labelId.uppercase()
    _ctaText.value = "Cek Keranjang Kuning!"
    _slides.value =
      listOf(
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = draft.textOverlay.take(75),
          subtitle = draft.hookLine.take(140),
          durationSeconds = 3,
          transition = SlideTransition.ZOOM_IN,
        ),
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = draft.topic.take(70),
          subtitle = draft.bodyAndCta.take(150),
          durationSeconds = 4,
          transition = SlideTransition.SLIDE_UP,
        ),
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = "Jangan Sampai Kehabisan!",
          subtitle = draft.hashtags.joinToString(" ").take(120),
          durationSeconds = 3,
          transition = SlideTransition.FADE,
        ),
      )
    _previewSlideIndex.value = 0
    _exportState.value = VideoExportState.Idle
  }

  fun loadFromSavedHook(hook: SavedHook) {
    stopPreview()
    _title.value = "Video ${hook.topic}".take(120)
    _badgeText.value = hook.category.uppercase()
    _ctaText.value = "Cek Keranjang Kuning!"
    _slides.value =
      listOf(
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = hook.textOverlay.take(75),
          subtitle = hook.hookLine.take(140),
          durationSeconds = 3,
          transition = SlideTransition.ZOOM_IN,
        ),
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = hook.topic.take(70),
          subtitle = hook.bodyAndCta.take(150),
          durationSeconds = 4,
          transition = SlideTransition.SLIDE_UP,
        ),
      )
    _previewSlideIndex.value = 0
    _exportState.value = VideoExportState.Idle
  }

  fun loadFromTikTokAudit(audit: TikTokContentAnalysis) {
    stopPreview()
    _title.value = "Revisi ${audit.title}".take(120)
    _badgeText.value = "HOOK BARU"
    _ctaText.value = audit.recommendedCta.take(75)
    _slides.value =
      listOf(
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = audit.rewrittenHook.take(75),
          subtitle = audit.summary.take(140),
          durationSeconds = 4,
          transition = SlideTransition.ZOOM_IN,
        ),
        PromoSlideDraft(
          id = UUID.randomUUID().toString(),
          headline = "Poin Utama Konten",
          subtitle = audit.improvements.firstOrNull()?.take(140) ?: audit.recommendedCta,
          durationSeconds = 4,
          transition = SlideTransition.SLIDE_UP,
        ),
      )
    _previewSlideIndex.value = 0
    _exportState.value = VideoExportState.Idle
  }

  fun loadFromAgentDraft(draft: AgentVideoDraftAction) {
    stopPreview()
    _title.value = draft.title
    _aspectRatio.value = draft.aspectRatio
    _themeStyle.value = draft.themeStyle
    _badgeText.value = draft.badgeText
    _ctaText.value = draft.ctaText
    _slides.value = draft.slides
    _previewSlideIndex.value = 0
    _exportState.value = VideoExportState.Idle
  }

  fun saveBlueprintToCloud(lastExportName: String? = null) {
    viewModelScope.launch {
      val currentSlides = _slides.value
      val project =
        PromoVideoProject(
          id = UUID.randomUUID().toString(),
          title = _title.value.ifBlank { "Video Promo FYP" },
          aspectRatio = _aspectRatio.value.wireValue,
          themeStyle = _themeStyle.value.wireValue,
          badgeText = _badgeText.value,
          ctaText = _ctaText.value,
          slideCount = currentSlides.size.toLong(),
          totalDurationSeconds = currentSlides.sumOf { it.durationSeconds }.toLong().coerceIn(2L, 60L),
          slidesPreview = currentSlides.map { "${it.headline} | ${it.subtitle}".take(180) },
          lastExportName = lastExportName,
        )
      repository
        .saveVideoProject(project)
        .onSuccess { _events.emit("Proyek video disimpan ke Cloud.") }
        .onFailure { e -> _events.emit(e.localizedMessage ?: "Gagal menyimpan proyek.") }
    }
  }

  fun deleteProject(projectId: String) {
    viewModelScope.launch {
      repository
        .deleteVideoProject(projectId)
        .onSuccess { _events.emit("Proyek dihapus.") }
        .onFailure { e -> _events.emit(e.localizedMessage ?: "Gagal menghapus proyek.") }
    }
  }

  fun exportMp4Video(context: Context) {
    if (_exportState.value is VideoExportState.Rendering) return
    stopPreview()

    viewModelScope.launch {
      _exportState.value = VideoExportState.Rendering(0.05f)
      try {
        val file =
          PromoVideoRenderer.renderPromoVideo(
            context = context,
            title = _title.value,
            slides = _slides.value,
            aspectRatio = _aspectRatio.value,
            theme = _themeStyle.value,
            badgeText = _badgeText.value,
            ctaText = _ctaText.value,
            onProgress = { p -> _exportState.value = VideoExportState.Rendering(p) },
          )
        val galleryUri = MediaHelper.saveMp4ToGallery(context, file, _title.value)
        _exportState.value = VideoExportState.Success(mp4File = file, galleryUri = galleryUri)
        saveBlueprintToCloud(lastExportName = file.name)
        _events.emit("Video MP4 berhasil dibuat & siap dibagikan!")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e("VideoStudioVM", "MP4 rendering failed", e)
        _exportState.value =
          VideoExportState.Error(e.localizedMessage ?: "Gagal merender video MP4.")
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    previewJob?.cancel()
  }
}
