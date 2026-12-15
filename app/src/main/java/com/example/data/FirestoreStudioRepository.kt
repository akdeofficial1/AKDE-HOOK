package com.example.data

import com.example.model.CustomTemplate
import com.example.model.FirestoreCustomTemplateDoc
import com.example.model.FirestoreHookDoc
import com.example.model.HookCategory
import com.example.model.HookPlatform
import com.example.model.HookStatus
import com.example.model.ProductFypAnalysis
import com.example.model.PromoVideoProject
import com.example.model.PromoVideoTheme
import com.example.model.SavedHook
import com.example.model.TikTokContentAnalysis
import com.example.model.TikTokSourceType
import com.example.model.VideoAspectRatio
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreStudioRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")

  private fun sanitizeDocId(raw: String): String {
    val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "")
    return cleaned.take(128).ifBlank { UUID.randomUUID().toString() }
  }

  private fun <T> observeUserSubcollection(
    userId: String,
    subcollection: String,
    mapper: (List<DocumentSnapshot>) -> List<T>,
  ): Flow<List<T>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Sesi akun berubah; menolak pembacaan lintas akun." }
    val path = "users/$uid/$subcollection"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection(subcollection)
        .snapshots()
        .map { snapshot -> mapper(snapshot.documents) }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw (firestoreError ?: error)
        }
    )
  }

  // --- Hooks ---
  fun observeSavedHooks(userId: String): Flow<List<SavedHook>> =
    observeUserSubcollection(userId, "hooks") { docs ->
      docs
        .mapNotNull { doc ->
          doc.toObject(FirestoreHookDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toSavedHook()
        }
        .sortedByDescending { it.updatedAtMillis }
    }

  suspend fun saveHook(hook: SavedHook): Result<String> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hooks"
    return try {
      val uid = requireUserId()
      val docId = sanitizeDocId(hook.id.ifBlank { UUID.randomUUID().toString() })
      val docRef = db.collection("users").document(uid).collection("hooks").document(docId)
      path = docRef.path

      val category = HookCategory.fromWire(hook.category).wireValue
      val platform = HookPlatform.fromWire(hook.platform).wireValue
      val status = HookStatus.fromWire(hook.status).wireValue
      val topic = hook.topic.trim().ifBlank { "Konten FYP" }.take(200)
      val targetAudience = hook.targetAudience.trim().ifBlank { "Penonton TikTok" }.take(120)
      val tone = hook.tone.trim().ifBlank { "Santai & Relatable" }.take(60)
      val hookLine = hook.hookLine.trim().take(400)
      val visualCue = hook.visualCue.trim().ifBlank { "Close-up produk di detik ke-0" }.take(400)
      val textOverlay = hook.textOverlay.trim().ifBlank { topic.take(80) }.take(250)
      val bodyAndCta = hook.bodyAndCta.trim().take(1200)
      val viralReason = hook.viralReason.trim().ifBlank { "Memicu rasa penasaran 3 detik awal." }.take(500)

      require(hookLine.isNotEmpty() && bodyAndCta.isNotEmpty()) {
        "Kalimat hook dan isi narasi tidak boleh kosong."
      }

      val cleanHashtags =
        hook.hashtags.map { it.trim().take(60) }.filter { it.isNotEmpty() }.take(10)

      val payload =
        mapOf(
          "userId" to uid,
          "topic" to topic,
          "targetAudience" to targetAudience,
          "category" to category,
          "platform" to platform,
          "tone" to tone,
          "durationSeconds" to hook.durationSeconds.coerceIn(5L, 180L),
          "hookLine" to hookLine,
          "visualCue" to visualCue,
          "textOverlay" to textOverlay,
          "bodyAndCta" to bodyAndCta,
          "viralReason" to viralReason,
          "viralScore" to hook.viralScore.coerceIn(1L, 100L),
          "status" to status,
          "notes" to hook.notes?.trim()?.take(600)?.ifBlank { null },
          "hashtags" to cleanHashtags,
          "videoBrief" to hook.videoBrief?.trim()?.take(800)?.ifBlank { null },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }

      docRef.set(payload).await()
      Result.success(docId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun updateHookScript(
    hookId: String,
    hookLine: String,
    visualCue: String,
    textOverlay: String,
    bodyAndCta: String,
    notes: String,
    status: HookStatus,
  ): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hooks/$hookId"
    return try {
      val uid = requireUserId()
      val cleanId = sanitizeDocId(hookId)
      val docRef = db.collection("users").document(uid).collection("hooks").document(cleanId)
      path = docRef.path

      val cleanHook = hookLine.trim().take(400)
      val cleanVisual = visualCue.trim().take(400)
      val cleanOverlay = textOverlay.trim().take(250)
      val cleanBody = bodyAndCta.trim().take(1200)
      require(
        cleanHook.isNotEmpty() &&
          cleanVisual.isNotEmpty() &&
          cleanOverlay.isNotEmpty() &&
          cleanBody.isNotEmpty()
      ) { "Script hook tidak boleh kosong." }

      val cleanNotes = notes.trim().take(600)
      val updates = buildMap<String, Any> {
        put("hookLine", cleanHook)
        put("visualCue", cleanVisual)
        put("textOverlay", cleanOverlay)
        put("bodyAndCta", cleanBody)
        put("status", status.wireValue)
        put("updatedAt", FieldValue.serverTimestamp())
        if (cleanNotes.isNotEmpty()) {
          put("notes", cleanNotes)
        }
      }
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteHook(hookId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/hooks/$hookId"
    return try {
      val uid = requireUserId()
      val docRef =
        db.collection("users").document(uid).collection("hooks").document(sanitizeDocId(hookId))
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Custom Templates ---
  fun observeCustomTemplates(userId: String): Flow<List<CustomTemplate>> =
    observeUserSubcollection(userId, "custom_templates") { docs ->
      docs
        .mapNotNull { doc ->
          doc.toObject(
            FirestoreCustomTemplateDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )?.toCustomTemplate()
        }
        .sortedByDescending { it.createdAtMillis }
    }

  suspend fun addCustomTemplate(
    title: String,
    category: HookCategory,
    formulaPattern: String,
    exampleLine: String,
    visualTip: String,
  ): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/custom_templates"
    return try {
      val uid = requireUserId()
      val docId = sanitizeDocId(UUID.randomUUID().toString())
      val docRef =
        db.collection("users").document(uid).collection("custom_templates").document(docId)
      path = docRef.path

      val cleanTitle = title.trim().take(120)
      val cleanFormula = formulaPattern.trim().take(400)
      val cleanExample = exampleLine.trim().take(400)
      val cleanVisual =
        visualTip.trim().ifBlank { "Tatap kamera & pakai teks kontras di atas." }.take(300)
      require(cleanTitle.isNotEmpty() && cleanFormula.isNotEmpty() && cleanExample.isNotEmpty()) {
        "Judul, pola formula, dan contoh wajib diisi."
      }

      val payload =
        mapOf(
          "userId" to uid,
          "title" to cleanTitle,
          "category" to category.wireValue,
          "formulaPattern" to cleanFormula,
          "exampleLine" to cleanExample,
          "visualTip" to cleanVisual,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteCustomTemplate(templateId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/custom_templates/$templateId"
    return try {
      val uid = requireUserId()
      val docRef =
        db.collection("users")
          .document(uid)
          .collection("custom_templates")
          .document(sanitizeDocId(templateId))
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Product FYP Analyses ---
  fun observeProductAnalyses(userId: String): Flow<List<ProductFypAnalysis>> =
    observeUserSubcollection(userId, "product_analyses") { docs ->
      docs
        .mapNotNull { doc ->
          doc.toObject(
            ProductFypAnalysis::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun saveProductAnalysis(analysis: ProductFypAnalysis): Result<String> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/product_analyses"
    return try {
      val uid = requireUserId()
      val docId = sanitizeDocId(analysis.id.ifBlank { UUID.randomUUID().toString() })
      val docRef =
        db.collection("users").document(uid).collection("product_analyses").document(docId)
      path = docRef.path

      val productName = analysis.productName.trim().ifBlank { "Produk Promo" }.take(160)
      val category = analysis.category.trim().ifBlank { "Umum" }.take(80)
      val priceInfo = analysis.priceInfo.trim().take(80)
      val verdictLabel = analysis.verdictLabel.trim().ifBlank { "Berpotensi FYP" }.take(80)
      val whyFyp = analysis.whyFyp.trim().ifBlank { "Menarik secara visual untuk video singkat." }.take(1200)
      val targetAudience = analysis.targetAudience.trim().ifBlank { "Pengguna TikTok" }.take(200)
      val contentAngle = analysis.contentAngle.trim().ifBlank { "Demo 3 detik pertama." }.take(600)
      val promoScript = analysis.promoScript.trim().ifBlank { "Tampilkan produk & ajak klik keranjang." }.take(1600)

      val payload =
        mapOf(
          "userId" to uid,
          "productName" to productName,
          "category" to category,
          "priceInfo" to priceInfo,
          "fypScore" to analysis.fypScore.coerceIn(1L, 100L),
          "verdictLabel" to verdictLabel,
          "whyFyp" to whyFyp,
          "targetAudience" to targetAudience,
          "contentAngle" to contentAngle,
          "hookIdeas" to analysis.hookIdeas.map { it.trim().take(240) }.filter { it.isNotEmpty() }.take(5),
          "promoScript" to promoScript,
          "hashtags" to analysis.hashtags.map { it.trim().take(60) }.filter { it.isNotEmpty() }.take(10),
          "notes" to analysis.notes?.trim()?.take(600)?.ifBlank { null },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }

      docRef.set(payload).await()
      Result.success(docId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteProductAnalysis(analysisId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/product_analyses/$analysisId"
    return try {
      val uid = requireUserId()
      val docRef =
        db.collection("users")
          .document(uid)
          .collection("product_analyses")
          .document(sanitizeDocId(analysisId))
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- TikTok Content Analyses ---
  fun observeTikTokAnalyses(userId: String): Flow<List<TikTokContentAnalysis>> =
    observeUserSubcollection(userId, "tiktok_analyses") { docs ->
      docs
        .mapNotNull { doc ->
          doc.toObject(
            TikTokContentAnalysis::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun saveTikTokAnalysis(analysis: TikTokContentAnalysis): Result<String> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tiktok_analyses"
    return try {
      val uid = requireUserId()
      val docId = sanitizeDocId(analysis.id.ifBlank { UUID.randomUUID().toString() })
      val docRef =
        db.collection("users").document(uid).collection("tiktok_analyses").document(docId)
      path = docRef.path

      val sourceType = TikTokSourceType.fromWire(analysis.sourceType).wireValue
      val payload =
        mapOf(
          "userId" to uid,
          "title" to analysis.title.trim().ifBlank { "Audit Konten TikTok" }.take(160),
          "sourceType" to sourceType,
          "hookScore" to analysis.hookScore.coerceIn(1L, 100L),
          "retentionScore" to analysis.retentionScore.coerceIn(1L, 100L),
          "summary" to analysis.summary.trim().ifBlank { "Ringkasan analisa tersedia." }.take(1200),
          "strengths" to analysis.strengths.map { it.trim().take(240) }.filter { it.isNotEmpty() }.take(8),
          "improvements" to analysis.improvements.map { it.trim().take(240) }.filter { it.isNotEmpty() }.take(8),
          "rewrittenHook" to analysis.rewrittenHook.trim().ifBlank { "Buka dengan masalah utama di detik 0!" }.take(400),
          "recommendedCta" to analysis.recommendedCta.trim().ifBlank { "Cek keranjang kuning sekarang." }.take(300),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()
      Result.success(docId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteTikTokAnalysis(auditId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/tiktok_analyses/$auditId"
    return try {
      val uid = requireUserId()
      val docRef =
        db.collection("users")
          .document(uid)
          .collection("tiktok_analyses")
          .document(sanitizeDocId(auditId))
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // --- Promo Video Projects ---
  fun observeVideoProjects(userId: String): Flow<List<PromoVideoProject>> =
    observeUserSubcollection(userId, "video_projects") { docs ->
      docs
        .mapNotNull { doc ->
          doc.toObject(
            PromoVideoProject::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
    }

  suspend fun saveVideoProject(project: PromoVideoProject): Result<String> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/video_projects"
    return try {
      val uid = requireUserId()
      val docId = sanitizeDocId(project.id.ifBlank { UUID.randomUUID().toString() })
      val docRef =
        db.collection("users").document(uid).collection("video_projects").document(docId)
      path = docRef.path

      val aspectRatio = VideoAspectRatio.fromWire(project.aspectRatio).wireValue
      val themeStyle = PromoVideoTheme.fromWire(project.themeStyle).wireValue
      val payload =
        mapOf(
          "userId" to uid,
          "title" to project.title.trim().ifBlank { "Video Promo FYP" }.take(160),
          "aspectRatio" to aspectRatio,
          "themeStyle" to themeStyle,
          "badgeText" to project.badgeText.trim().take(40),
          "ctaText" to project.ctaText.trim().take(80),
          "slideCount" to project.slideCount.coerceIn(1L, 8L),
          "totalDurationSeconds" to project.totalDurationSeconds.coerceIn(2L, 60L),
          "slidesPreview" to project.slidesPreview.map { it.trim().take(200) }.filter { it.isNotEmpty() }.take(8),
          "lastExportName" to project.lastExportName?.trim()?.take(160)?.ifBlank { null },
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }

      docRef.set(payload).await()
      Result.success(docId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteVideoProject(projectId: String): Result<Unit> {
    var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/video_projects/$projectId"
    return try {
      val uid = requireUserId()
      val docRef =
        db.collection("users")
          .document(uid)
          .collection("video_projects")
          .document(sanitizeDocId(projectId))
      path = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  // Snapshot summary used by the AI Agent tool execution
  suspend fun fetchWorkspaceSummarySnapshot(): Map<String, Any> {
    val uid = requireUserId()
    val hooks =
      db.collection("users").document(uid).collection("hooks").limit(5).get().await().documents.map { doc ->
        mapOf(
          "topic" to doc.getString("topic").orEmpty(),
          "hookLine" to doc.getString("hookLine").orEmpty(),
          "viralScore" to (doc.getLong("viralScore") ?: 0L),
          "status" to doc.getString("status").orEmpty(),
        )
      }
    val products =
      db.collection("users").document(uid).collection("product_analyses").limit(5).get().await().documents.map { doc ->
        mapOf(
          "productName" to doc.getString("productName").orEmpty(),
          "category" to doc.getString("category").orEmpty(),
          "fypScore" to (doc.getLong("fypScore") ?: 0L),
          "verdictLabel" to doc.getString("verdictLabel").orEmpty(),
          "contentAngle" to doc.getString("contentAngle").orEmpty(),
        )
      }
    val videos =
      db.collection("users").document(uid).collection("video_projects").limit(5).get().await().documents.map { doc ->
        mapOf(
          "title" to doc.getString("title").orEmpty(),
          "aspectRatio" to doc.getString("aspectRatio").orEmpty(),
          "durationSeconds" to (doc.getLong("totalDurationSeconds") ?: 10L),
        )
      }
    return mapOf(
      "savedHooksCount" to hooks.size,
      "savedHooks" to hooks,
      "savedProductsCount" to products.size,
      "savedProducts" to products,
      "savedVideoProjectsCount" to videos.size,
      "savedVideoProjects" to videos,
    )
  }
}
