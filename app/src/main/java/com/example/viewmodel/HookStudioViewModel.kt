package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseStudioAiService
import com.example.data.FirestoreStudioRepository
import com.example.data.HookAiRepository
import com.example.data.ViralTemplateCatalog
import com.example.model.CustomTemplate
import com.example.model.GeneratedHookDraft
import com.example.model.HookCategory
import com.example.model.HookFormInput
import com.example.model.HookPlatform
import com.example.model.HookStatus
import com.example.model.SavedHook
import com.example.model.ViralTemplateItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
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
import kotlinx.coroutines.launch

private const val TAG_GEN = "HookGeneratorVM"
private const val TAG_COL = "SavedCollectionVM"
private const val STOP_TIMEOUT_MILLIS = 5000L

sealed interface GenerationUiState {
  data object Idle : GenerationUiState
  data object Loading : GenerationUiState
  data class Success(
    val hooks: List<GeneratedHookDraft>,
    val isPlaceholder: Boolean,
  ) : GenerationUiState
  data class Error(val message: String) : GenerationUiState
}

sealed interface CollectionUiState<out T> {
  data object Loading : CollectionUiState<Nothing>
  data class Success<T>(val data: T) : CollectionUiState<T>
  data class Error(val message: String) : CollectionUiState<Nothing>
}

class HookGeneratorViewModel(
  private val aiRepository: HookAiRepository = FirebaseStudioAiService(),
) : ViewModel() {

  private val _formInput = MutableStateFlow(HookFormInput())
  val formInput: StateFlow<HookFormInput> = _formInput.asStateFlow()

  private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
  val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>()
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  val isUsingPlaceholderAi: Boolean
    get() = aiRepository.isUsingPlaceholder

  fun updateTopic(topic: String) {
    _formInput.update { it.copy(topic = topic.take(200)) }
  }

  fun updateAudience(audience: String) {
    _formInput.update { it.copy(targetAudience = audience.take(120)) }
  }

  fun updateCategory(category: HookCategory) {
    _formInput.update { it.copy(category = category) }
  }

  fun updatePlatform(platform: HookPlatform) {
    _formInput.update { it.copy(platform = platform) }
  }

  fun updateTone(tone: String) {
    _formInput.update { it.copy(tone = tone.take(60)) }
  }

  fun updateDuration(seconds: Int) {
    _formInput.update { it.copy(durationSeconds = seconds) }
  }

  fun updateNarrationStructure(structure: String) {
    _formInput.update { it.copy(narrationStructure = structure) }
  }

  fun toggleVideoConstraint(constraint: String) {
    _formInput.update { current ->
      val next =
        if (current.videoConstraints.contains(constraint)) {
          current.videoConstraints - constraint
        } else {
          current.videoConstraints + constraint
        }
      current.copy(videoConstraints = next)
    }
  }

  fun updateVideoCustomPrompt(prompt: String) {
    _formInput.update { it.copy(videoCustomPrompt = prompt.take(600)) }
  }

  fun applyPromoTasPreset() {
    _formInput.update { current ->
      current.copy(
        topic =
          if (current.topic.isBlank()) "Tas wanita elegan sesuai referensi produk"
          else current.topic,
        category = HookCategory.SOFT_SELLING,
        platform = HookPlatform.TIKTOK,
        durationSeconds = 10,
        narrationStructure = "HOOK - KEUNGGULAN PRODUK - CTA",
        videoConstraints =
          setOf(
            "Posisi produk tetap sama",
            "Produk sesuai referensi",
            "Tas/produk jangan dibuka",
            "Jangan sebut harga",
            "Narasi nyambung tanpa terpotong",
            "Teks di layar kece",
          ),
        videoCustomPrompt = ViralTemplateCatalog.PROMO_TAS_10S_PROMPT,
      )
    }
    emitMessage("Preset Promo Tas 10 Detik (Hook-Keunggulan-CTA) diterapkan.")
  }

  fun clearTemplateHint() {
    _formInput.update { it.copy(templateFormulaHint = "") }
  }

  fun applyTemplateToForm(template: ViralTemplateItem) {
    _formInput.update { current ->
      current.copy(
        category = template.category,
        templateFormulaHint = template.formulaPattern,
      )
    }
  }

  fun generateHooks() {
    val snapshot = _formInput.value
    if (snapshot.topic.isBlank()) {
      viewModelScope.launch {
        _snackbarEvents.emit("Isi topik atau produk konten terlebih dahulu.")
      }
      return
    }
    if (_generationState.value is GenerationUiState.Loading) return

    viewModelScope.launch {
      _generationState.value = GenerationUiState.Loading
      try {
        val generated = aiRepository.generateHooks(snapshot)
        _generationState.value =
          GenerationUiState.Success(
            hooks = generated,
            isPlaceholder = aiRepository.isUsingPlaceholder,
          )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG_GEN, "Hook generation failed", e)
        _generationState.value =
          GenerationUiState.Error(
            e.localizedMessage ?: "Gagal menghasilkan hook AI. Silakan coba lagi."
          )
      }
    }
  }

  fun emitMessage(message: String) {
    viewModelScope.launch { _snackbarEvents.emit(message) }
  }

  fun notifyCopied() {
    emitMessage("Script hook disalin ke clipboard.")
  }
}

class SavedCollectionViewModel(
  private val repository: FirestoreStudioRepository,
  currentUserId: String,
) : ViewModel() {

  private val _savedDraftIds = MutableStateFlow<Set<String>>(emptySet())
  val savedDraftIds: StateFlow<Set<String>> = _savedDraftIds.asStateFlow()

  private val _savingDraftId = MutableStateFlow<String?>(null)
  val savingDraftId: StateFlow<String?> = _savingDraftId.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>()
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  val savedHooksState: StateFlow<CollectionUiState<List<SavedHook>>> =
    repository
      .observeSavedHooks(currentUserId)
      .map<List<SavedHook>, CollectionUiState<List<SavedHook>>> { CollectionUiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG_COL, "Error observing saved hooks", rootError)
        emit(CollectionUiState.Error(rootError.localizedMessage ?: "Gagal memuat koleksi hook."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CollectionUiState.Loading,
      )

  val customTemplatesState: StateFlow<CollectionUiState<List<CustomTemplate>>> =
    repository
      .observeCustomTemplates(currentUserId)
      .map<List<CustomTemplate>, CollectionUiState<List<CustomTemplate>>> {
        CollectionUiState.Success(it)
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG_COL, "Error observing custom templates", rootError)
        emit(CollectionUiState.Error(rootError.localizedMessage ?: "Gagal memuat template kustom."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CollectionUiState.Loading,
      )

  fun saveGeneratedHook(draft: GeneratedHookDraft) {
    if (_savedDraftIds.value.contains(draft.localId) || _savingDraftId.value == draft.localId) return
    viewModelScope.launch {
      _savingDraftId.value = draft.localId
      val result = repository.saveHook(draft.toSavedHook())
      _savingDraftId.value = null
      result
        .onSuccess {
          _savedDraftIds.update { it + draft.localId }
          _snackbarEvents.emit("Hook disimpan ke Cloud Koleksi.")
        }
        .onFailure { e ->
          _snackbarEvents.emit(e.localizedMessage ?: "Gagal menyimpan hook.")
        }
    }
  }

  fun updateHookScript(
    hookId: String,
    hookLine: String,
    visualCue: String,
    textOverlay: String,
    bodyAndCta: String,
    notes: String,
    status: HookStatus,
  ) {
    viewModelScope.launch {
      repository
        .updateHookScript(hookId, hookLine, visualCue, textOverlay, bodyAndCta, notes, status)
        .onSuccess { _snackbarEvents.emit("Perubahan script disimpan.") }
        .onFailure { e -> _snackbarEvents.emit(e.localizedMessage ?: "Gagal menyimpan perubahan.") }
    }
  }

  fun deleteHook(hookId: String) {
    viewModelScope.launch {
      repository
        .deleteHook(hookId)
        .onSuccess { _snackbarEvents.emit("Hook dihapus dari Koleksi.") }
        .onFailure { e -> _snackbarEvents.emit(e.localizedMessage ?: "Gagal menghapus hook.") }
    }
  }

  fun createCustomTemplate(
    title: String,
    category: HookCategory,
    formulaPattern: String,
    exampleLine: String,
    visualTip: String,
  ) {
    viewModelScope.launch {
      repository
        .addCustomTemplate(title, category, formulaPattern, exampleLine, visualTip)
        .onSuccess { _snackbarEvents.emit("Template kustom berhasil disimpan.") }
        .onFailure { e -> _snackbarEvents.emit(e.localizedMessage ?: "Gagal menyimpan template.") }
    }
  }

  fun deleteCustomTemplate(templateId: String) {
    viewModelScope.launch {
      repository
        .deleteCustomTemplate(templateId)
        .onSuccess { _snackbarEvents.emit("Template kustom dihapus.") }
        .onFailure { e -> _snackbarEvents.emit(e.localizedMessage ?: "Gagal menghapus template.") }
    }
  }
}
