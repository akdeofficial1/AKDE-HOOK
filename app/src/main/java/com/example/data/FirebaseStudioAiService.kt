package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AgentChatMessage
import com.example.model.GeneratedHookDraft
import com.example.model.HookCategory
import com.example.model.HookFormInput
import com.example.model.HookPlatform
import com.example.model.ProductFypAnalysis
import com.example.model.PromoSlideDraft
import com.example.model.PromoVideoTheme
import com.example.model.SlideTransition
import com.example.model.TikTokContentAnalysis
import com.example.model.TikTokSourceType
import com.example.model.VideoAspectRatio
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private const val TAG = "FirebaseStudioAi"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val IMAGE_MODEL = "gemini-nano-banana-2.1"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class AgentVideoDraftAction(
  val title: String,
  val aspectRatio: VideoAspectRatio,
  val themeStyle: PromoVideoTheme,
  val badgeText: String,
  val ctaText: String,
  val slides: List<PromoSlideDraft>,
)

data class AgentHookAction(
  val topic: String,
  val targetAudience: String,
  val category: HookCategory,
  val platform: HookPlatform,
  val hookLine: String,
  val visualCue: String,
  val textOverlay: String,
  val bodyAndCta: String,
  val viralReason: String,
  val viralScore: Int,
  val hashtags: List<String>,
)

data class AgentTurnResult(
  val reply: String,
  val actionType: String,
  val hookAction: AgentHookAction? = null,
  val videoDraftAction: AgentVideoDraftAction? = null,
  val productAction: ProductFypAnalysis? = null,
)

class FirebaseStudioAiService : HookAiRepository {
  override val isUsingPlaceholder: Boolean = false

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    primary: GenerativeModel,
    fallback: GenerativeModel,
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient failure; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
  }

  private suspend fun streamJson(
    primary: GenerativeModel,
    fallback: GenerativeModel,
    promptContent: com.google.firebase.ai.type.Content,
  ): JSONObject {
    val rawJson =
      runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(promptContent).collect { chunk ->
          val text = chunk.text
          if (!text.isNullOrEmpty()) {
            buffer.append(text)
          }
        }
        buffer.toString()
      }
    require(rawJson.isNotBlank()) { "Model mengembalikan respons kosong." }
    return JSONObject(rawJson)
  }

  // --- 1. Hook Generator Schema & Models ---
  private val hooksSchema =
    Schema.obj(
      properties =
        mapOf(
          "hooks" to
            Schema.array(
              items =
                Schema.obj(
                  properties =
                    mapOf(
                      "hookLine" to Schema.string("Kalimat pembuka 0-3 detik yang memancing rasa ingin tahu"),
                      "visualCue" to Schema.string("Arahan visual dan gerakan kamera di 3 detik pertama"),
                      "textOverlay" to Schema.string("Teks singkat mencolok di layar video"),
                      "bodyAndCta" to Schema.string("Isi narasi singkat dan ajakan bertindak (CTA)"),
                      "viralReason" to Schema.string("Alasan psikologis kenapa hook ini efektif menahan retensi FYP"),
                      "viralScore" to Schema.integer("Skor estimasi potensi FYP antara 70 dan 99"),
                      "hashtags" to
                        Schema.array(
                          items = Schema.string(),
                          description = "Maksimal 5 hashtag relevan diawali #",
                        ),
                    )
                ),
              description = "Tepat 3 variasi hook viral dalam bahasa Indonesia",
            )
        )
    )

  private fun hookModelConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = hooksSchema
    maxOutputTokens = 8192
    thinkingConfig = thinkingConfig { thinkingLevel = level }
  }

  private val primaryHookModel by lazy {
    Firebase.ai.generativeModel(modelName = PRIMARY_MODEL, generationConfig = hookModelConfig(ThinkingLevel.LOW))
  }
  private val fallbackHookModel by lazy {
    Firebase.ai.generativeModel(modelName = FALLBACK_MODEL, generationConfig = hookModelConfig(ThinkingLevel.MINIMAL))
  }

  override suspend fun generateHooks(input: HookFormInput): List<GeneratedHookDraft> {
    val cleanTopic = input.topic.trim()
    require(cleanTopic.isNotEmpty()) { "Topik atau produk konten wajib diisi." }

    val promptText = buildString {
      appendLine("Kamu adalah kreator dan ahli strategi video pendek TikTok, Reels, dan Shorts di Indonesia.")
      appendLine("Buatkan tepat 3 variasi hook viral 3-detik pertama dalam Bahasa Indonesia yang natural dan siap rekam.")
      appendLine("Topik/Produk: $cleanTopic")
      appendLine("Target Audiens: ${input.targetAudience.ifBlank { "Pengguna TikTok Indonesia" }}")
      appendLine("Kategori Hook: ${input.category.labelId} (${input.category.description})")
      appendLine("Platform: ${input.platform.wireValue}")
      appendLine("Gaya Bahasa: ${input.tone}")
      appendLine("Durasi Target: ${input.durationSeconds} detik")
      appendLine("Struktur Narasi: ${input.narrationStructure}")
      if (input.templateFormulaHint.isNotBlank()) {
        appendLine("Ikuti pola template: ${input.templateFormulaHint}")
      }
      if (input.videoConstraints.isNotEmpty()) {
        appendLine("Aturan wajib video: ${input.videoConstraints.joinToString(", ")}")
      }
      if (input.videoCustomPrompt.isNotBlank()) {
        appendLine("Instruksi tambahan: ${input.videoCustomPrompt}")
      }
    }

    val json = streamJson(primaryHookModel, fallbackHookModel, content { text(promptText) })
    val hooksArray = json.optJSONArray("hooks") ?: JSONArray()
    val results = mutableListOf<GeneratedHookDraft>()
    for (i in 0 until hooksArray.length()) {
      val obj = hooksArray.optJSONObject(i) ?: continue
      val tagsJson = obj.optJSONArray("hashtags") ?: JSONArray()
      val tags =
        (0 until tagsJson.length())
          .mapNotNull { idx -> tagsJson.optString(idx).trim().takeIf { it.isNotEmpty() } }
          .map { if (it.startsWith("#")) it else "#$it" }
          .take(5)

      results.add(
        GeneratedHookDraft(
          localId = UUID.randomUUID().toString(),
          topic = cleanTopic.take(200),
          targetAudience = input.targetAudience.trim().ifBlank { "Penonton FYP" }.take(120),
          category = input.category,
          platform = input.platform,
          tone = input.tone.trim().take(60),
          durationSeconds = input.durationSeconds.coerceIn(5, 180),
          hookLine = obj.optString("hookLine").trim().ifBlank { "Lihat detail $cleanTopic ini!" }.take(400),
          visualCue = obj.optString("visualCue").trim().ifBlank { "Close-up produk di detik 0" }.take(400),
          textOverlay = obj.optString("textOverlay").trim().ifBlank { cleanTopic.take(60) }.take(250),
          bodyAndCta = obj.optString("bodyAndCta").trim().ifBlank { "Jelaskan keunggulan lalu ajak klik keranjang." }.take(1200),
          viralReason = obj.optString("viralReason").trim().ifBlank { "Membuka rasa ingin tahu dalam 3 detik." }.take(500),
          viralScore = obj.optInt("viralScore", 86).coerceIn(1, 100),
          hashtags = tags,
          videoBrief = input.builtVideoBrief(),
          isPlaceholder = false,
        )
      )
    }
    require(results.isNotEmpty()) { "AI tidak menghasilkan variasi hook. Silakan coba lagi." }
    return results
  }

  // --- 2. Product FYP Analyzer ---
  private val productSchema =
    Schema.obj(
      properties =
        mapOf(
          "productName" to Schema.string("Nama produk ringkas yang terdeteksi"),
          "category" to Schema.string("Kategori/niche produk"),
          "fypScore" to Schema.integer("Skor potensi produk mudah masuk FYP dari 1 sampai 100"),
          "verdictLabel" to Schema.string("Label singkat seperti Sangat Mudah FYP, Potensial Tinggi, atau Butuh Angle Khusus"),
          "whyFyp" to Schema.string("Analisis mendalam mengapa produk ini mudah atau sulit FYP di TikTok (faktor visual, demo-able, masalah-solusi, impulse buy)"),
          "targetAudience" to Schema.string("Persona pembeli dan penonton yang paling tepat"),
          "contentAngle" to Schema.string("Sudut konten video pendek terbaik untuk membuat produk ini viral"),
          "hookIdeas" to Schema.array(items = Schema.string(), description = "3 sampai 5 ide hook 3 detik pertama"),
          "promoScript" to Schema.string("Skrip video promosi lengkap (Hook - Keunggulan - CTA)"),
          "hashtags" to Schema.array(items = Schema.string(), description = "5 sampai 8 hashtag relevan diawali #"),
        )
    )

  private fun productModelConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = productSchema
    maxOutputTokens = 4096
    thinkingConfig = thinkingConfig { thinkingLevel = level }
  }

  private val primaryProductModel by lazy {
    Firebase.ai.generativeModel(modelName = PRIMARY_MODEL, generationConfig = productModelConfig(ThinkingLevel.LOW))
  }
  private val fallbackProductModel by lazy {
    Firebase.ai.generativeModel(modelName = FALLBACK_MODEL, generationConfig = productModelConfig(ThinkingLevel.MINIMAL))
  }

  suspend fun analyzeProductFyp(
    productName: String,
    category: String,
    priceInfo: String,
    notes: String,
    bitmap: Bitmap?,
  ): ProductFypAnalysis {
    val cleanName = productName.trim()
    require(cleanName.isNotEmpty() || bitmap != null) {
      "Masukkan nama/deskripsi produk atau pilih foto/screenshot produk terlebih dahulu."
    }

    val prompt = content {
      if (bitmap != null) {
        image(bitmap)
      }
      text(
        buildString {
          appendLine("Kamu adalah analis produk viral TikTok Shop & kreator affiliate Indonesia.")
          appendLine("Analisis potensi FYP produk ini secara realistis, tajam, dan terstruktur dalam Bahasa Indonesia.")
          if (cleanName.isNotEmpty()) appendLine("Nama/Judul Produk: $cleanName")
          if (category.isNotBlank()) appendLine("Kategori: $category")
          if (priceInfo.isNotBlank()) appendLine("Harga/Promo: $priceInfo")
          if (notes.isNotBlank()) appendLine("Keunggulan/Catatan: $notes")
          if (bitmap != null) {
            appendLine("Gunakan juga gambar produk atau screenshot TikTok Shop terlampir untuk membaca tampilan visual, daya tarik kemasan, atau info produk.")
          }
          appendLine("Berikan skor FYP 1-100, alasan konkret, audiens paling cocok, angle konten viral, 3-5 hook 3 detik, skrip promosi siap rekam, dan hashtag.")
        }
      )
    }

    val json = streamJson(primaryProductModel, fallbackProductModel, prompt)
    val hooksJson = json.optJSONArray("hookIdeas") ?: JSONArray()
    val hookIdeas =
      (0 until hooksJson.length())
        .mapNotNull { idx -> hooksJson.optString(idx).trim().takeIf { it.isNotEmpty() } }
        .take(5)
    val tagsJson = json.optJSONArray("hashtags") ?: JSONArray()
    val hashtags =
      (0 until tagsJson.length())
        .mapNotNull { idx -> tagsJson.optString(idx).trim().takeIf { it.isNotEmpty() } }
        .map { if (it.startsWith("#")) it else "#$it" }
        .take(8)

    return ProductFypAnalysis(
      id = UUID.randomUUID().toString(),
      productName = json.optString("productName").trim().ifBlank { cleanName.ifBlank { "Produk Pilihan" } }.take(160),
      category = json.optString("category").trim().ifBlank { category.ifBlank { "Produk Viral" } }.take(80),
      priceInfo = priceInfo.trim().take(80),
      fypScore = json.optInt("fypScore", 82).coerceIn(1, 100).toLong(),
      verdictLabel = json.optString("verdictLabel").trim().ifBlank { "Berpotensi FYP" }.take(80),
      whyFyp = json.optString("whyFyp").trim().ifBlank { "Produk memiliki daya tarik visual yang kuat." }.take(1200),
      targetAudience = json.optString("targetAudience").trim().ifBlank { "Pengguna TikTok Indonesia" }.take(200),
      contentAngle = json.optString("contentAngle").trim().ifBlank { "Demo penggunaan produk 3 detik awal." }.take(600),
      hookIdeas = hookIdeas,
      promoScript = json.optString("promoScript").trim().ifBlank { "Tunjukkan manfaat produk dan akhiri dengan CTA keranjang kuning." }.take(1600),
      hashtags = hashtags,
      notes = notes.trim().take(600).ifBlank { null },
    )
  }

  // --- 3. TikTok Content & Stats Analyzer ---
  private val tiktokSchema =
    Schema.obj(
      properties =
        mapOf(
          "title" to Schema.string("Judul singkat audit konten TikTok ini"),
          "hookScore" to Schema.integer("Skor kekuatan 3 detik pertama (1-100)"),
          "retentionScore" to Schema.integer("Skor estimasi retensi penonton hingga akhir (1-100)"),
          "summary" to Schema.string("Diagnosis menyeluruh performa konten atau statistik TikTok"),
          "strengths" to Schema.array(items = Schema.string(), description = "2 sampai 5 poin kelebihan konten"),
          "improvements" to Schema.array(items = Schema.string(), description = "2 sampai 5 saran perbaikan konkret dan praktis"),
          "rewrittenHook" to Schema.string("Contoh hook pembuka versi perbaikan yang jauh lebih kuat"),
          "recommendedCta" to Schema.string("Ajakan bertindak (CTA) terbaik untuk meningkatkan interaksi atau klik"),
        )
    )

  private fun tiktokModelConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = tiktokSchema
    maxOutputTokens = 4096
    thinkingConfig = thinkingConfig { thinkingLevel = level }
  }

  private val primaryTikTokModel by lazy {
    Firebase.ai.generativeModel(modelName = PRIMARY_MODEL, generationConfig = tiktokModelConfig(ThinkingLevel.LOW))
  }
  private val fallbackTikTokModel by lazy {
    Firebase.ai.generativeModel(modelName = FALLBACK_MODEL, generationConfig = tiktokModelConfig(ThinkingLevel.MINIMAL))
  }

  suspend fun analyzeTikTokContent(
    titleHint: String,
    sourceType: TikTokSourceType,
    notesOrScript: String,
    bitmaps: List<Bitmap>,
  ): TikTokContentAnalysis {
    require(notesOrScript.isNotBlank() || bitmaps.isNotEmpty()) {
      "Pilih video draf, screenshot TikTok Studio, atau masukkan naskah/caption terlebih dahulu."
    }

    val prompt = content {
      bitmaps.take(5).forEach { bmp -> image(bmp) }
      text(
        buildString {
          appendLine("Kamu adalah auditor konten TikTok & spesialis algoritma FYP Indonesia.")
          appendLine("Mode Input: ${sourceType.label}")
          if (titleHint.isNotBlank()) appendLine("Judul/Topik: $titleHint")
          if (notesOrScript.isNotBlank()) appendLine("Naskah / Caption / Konteks:\n$notesOrScript")
          when (sourceType) {
            TikTokSourceType.VIDEO_DRAFT ->
              appendLine("Gambar terlampir adalah frame berurutan dari video draf (awal, tengah, akhir). Audit hook visual 3 detik pertama, pencahayaan, teks layar, dan alurnya.")
            TikTokSourceType.SCREENSHOT_STATS ->
              appendLine("Gambar terlampir adalah screenshot statistik TikTok Studio/Insights. Baca metrik views, retensi, durasi tonton, dan sumber trafik, lalu jelaskan titik drop-off dan cara memperbaikinya.")
            TikTokSourceType.SCRIPT_CAPTION ->
              appendLine("Audit kekuatan hook pembuka, kejelasan alur, daya tarik komentar/save, dan optimasi CTA.")
          }
        }
      )
    }

    val json = streamJson(primaryTikTokModel, fallbackTikTokModel, prompt)
    val strengthsArr = json.optJSONArray("strengths") ?: JSONArray()
    val improvementsArr = json.optJSONArray("improvements") ?: JSONArray()
    val strengths =
      (0 until strengthsArr.length()).mapNotNull { strengthsArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }.take(6)
    val improvements =
      (0 until improvementsArr.length()).mapNotNull { improvementsArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }.take(6)

    return TikTokContentAnalysis(
      id = UUID.randomUUID().toString(),
      title = json.optString("title").trim().ifBlank { titleHint.ifBlank { "Audit ${sourceType.label}" } }.take(160),
      sourceType = sourceType.wireValue,
      hookScore = json.optInt("hookScore", 74).coerceIn(1, 100).toLong(),
      retentionScore = json.optInt("retentionScore", 72).coerceIn(1, 100).toLong(),
      summary = json.optString("summary").trim().ifBlank { "Audit konten selesai." }.take(1200),
      strengths = strengths,
      improvements = improvements,
      rewrittenHook = json.optString("rewrittenHook").trim().ifBlank { "Stop scroll! Lihat bukti nyatanya dalam 3 detik." }.take(400),
      recommendedCta = json.optString("recommendedCta").trim().ifBlank { "Simpan video ini & cek keranjang kuning!" }.take(300),
    )
  }

  // --- 4. AI Marketing Agent (Structured Tool Dispatch + Workspace Awareness) ---
  private val agentSchema =
    Schema.obj(
      properties =
        mapOf(
          "reply" to Schema.string("Jawaban lengkap, ramah, dan terstruktur dalam bahasa Indonesia untuk pengguna"),
          "actionType" to
            Schema.enumeration(
              values = listOf("NONE", "SAVE_HOOK", "CREATE_VIDEO_DRAFT", "SAVE_PRODUCT_ANALYSIS"),
              description = "Tindakan nyata yang dijalankan agen di aplikasi: NONE jika hanya menjawab/berdiskusi, SAVE_HOOK untuk menyimpan hook ke Koleksi, CREATE_VIDEO_DRAFT untuk mengisi Video Studio, SAVE_PRODUCT_ANALYSIS untuk menyimpan analisa produk.",
            ),
          "hookAction" to
            Schema.obj(
              properties =
                mapOf(
                  "topic" to Schema.string(),
                  "targetAudience" to Schema.string(),
                  "category" to Schema.enumeration(HookCategory.entries.map { it.wireValue }),
                  "platform" to Schema.enumeration(HookPlatform.entries.map { it.wireValue }),
                  "hookLine" to Schema.string(),
                  "visualCue" to Schema.string(),
                  "textOverlay" to Schema.string(),
                  "bodyAndCta" to Schema.string(),
                  "viralReason" to Schema.string(),
                  "viralScore" to Schema.integer(),
                  "hashtags" to Schema.array(items = Schema.string()),
                )
            ),
          "videoDraftAction" to
            Schema.obj(
              properties =
                mapOf(
                  "title" to Schema.string(),
                  "aspectRatio" to Schema.enumeration(VideoAspectRatio.entries.map { it.wireValue }),
                  "themeStyle" to Schema.enumeration(PromoVideoTheme.entries.map { it.wireValue }),
                  "badgeText" to Schema.string(),
                  "ctaText" to Schema.string(),
                  "slides" to
                    Schema.array(
                      items =
                        Schema.obj(
                          properties =
                            mapOf(
                              "headline" to Schema.string("Judul besar singkat maksimal 6 kata"),
                              "subtitle" to Schema.string("Kalimat pendukung singkat maksimal 14 kata"),
                              "durationSeconds" to Schema.integer("Durasi slide 2 sampai 5 detik"),
                            )
                        )
                    ),
                )
            ),
          "productAction" to
            Schema.obj(
              properties =
                mapOf(
                  "productName" to Schema.string(),
                  "category" to Schema.string(),
                  "priceInfo" to Schema.string(),
                  "fypScore" to Schema.integer(),
                  "verdictLabel" to Schema.string(),
                  "whyFyp" to Schema.string(),
                  "targetAudience" to Schema.string(),
                  "contentAngle" to Schema.string(),
                  "hookIdeas" to Schema.array(items = Schema.string()),
                  "promoScript" to Schema.string(),
                  "hashtags" to Schema.array(items = Schema.string()),
                )
            ),
        ),
      optionalProperties = listOf("hookAction", "videoDraftAction", "productAction"),
    )

  private fun agentModelConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = agentSchema
    maxOutputTokens = 8192
    thinkingConfig = thinkingConfig { thinkingLevel = level }
  }

  private val primaryAgentModel by lazy {
    Firebase.ai.generativeModel(modelName = PRIMARY_MODEL, generationConfig = agentModelConfig(ThinkingLevel.LOW))
  }
  private val fallbackAgentModel by lazy {
    Firebase.ai.generativeModel(modelName = FALLBACK_MODEL, generationConfig = agentModelConfig(ThinkingLevel.MINIMAL))
  }

  suspend fun runAgentTurn(
    userPrompt: String,
    history: List<AgentChatMessage>,
    workspaceSummary: Map<String, Any>,
  ): AgentTurnResult {
    val cleanPrompt = userPrompt.trim()
    require(cleanPrompt.isNotEmpty()) { "Tulis instruksi untuk Agen AI terlebih dahulu." }

    val historyText =
      history.takeLast(6).joinToString("\n") { msg ->
        val role = if (msg.isUser) "Pengguna" else "Agen AI"
        "$role: ${msg.text}"
      }

    val workspaceJson = JSONObject(workspaceSummary).toString()

    val fullPrompt = buildString {
      appendLine("Kamu adalah Agen AI Promosi & Strategi TikTok di aplikasi HookFYP.")
      appendLine("Kamu bisa menganalisis produk, menyusun strategi kampanye, menyimpan hook langsung ke Koleksi pengguna (actionType=SAVE_HOOK), menyiapkan draf storyboard Video Studio (actionType=CREATE_VIDEO_DRAFT), atau menyimpan analisa produk (actionType=SAVE_PRODUCT_ANALYSIS).")
      appendLine("Jika pengguna meminta dibuatkan video promo, storyboard, atau draft video, pilih actionType=CREATE_VIDEO_DRAFT dengan 3-4 slide ringkas dan siap render.")
      appendLine("Jika pengguna meminta dibuatkan atau disimpan hook, pilih actionType=SAVE_HOOK.")
      appendLine("Jika pengguna hanya bertanya strategi, rencana konten 7 hari, atau konsultasi, pilih actionType=NONE.")
      appendLine()
      appendLine("Ringkasan data workspace pengguna saat ini (dari Firestore):")
      appendLine(workspaceJson)
      if (historyText.isNotBlank()) {
        appendLine()
        appendLine("Riwayat percakapan terakhir:")
        appendLine(historyText)
      }
      appendLine()
      appendLine("Permintaan pengguna saat ini:")
      appendLine(cleanPrompt)
    }

    val json = streamJson(primaryAgentModel, fallbackAgentModel, content { text(fullPrompt) })
    val actionType = json.optString("actionType", "NONE")

    val hookAction =
      if (actionType == "SAVE_HOOK") {
        json.optJSONObject("hookAction")?.let { obj ->
          val tagsArr = obj.optJSONArray("hashtags") ?: JSONArray()
          val tags =
            (0 until tagsArr.length()).mapNotNull { tagsArr.optString(it).trim().takeIf { t -> t.isNotEmpty() } }.take(5)
          AgentHookAction(
            topic = obj.optString("topic").ifBlank { "Konten Promo" },
            targetAudience = obj.optString("targetAudience").ifBlank { "Penonton TikTok" },
            category = HookCategory.fromWire(obj.optString("category")),
            platform = HookPlatform.fromWire(obj.optString("platform")),
            hookLine = obj.optString("hookLine").ifBlank { "Jangan lewatkan promo produk ini!" },
            visualCue = obj.optString("visualCue").ifBlank { "Close-up produk dengan pencahayaan terang" },
            textOverlay = obj.optString("textOverlay").ifBlank { "Wajib Cek!" },
            bodyAndCta = obj.optString("bodyAndCta").ifBlank { "Jelaskan manfaat utama dan akhiri dengan ajakan klik keranjang." },
            viralReason = obj.optString("viralReason").ifBlank { "Hook kuat memicu rasa penasaran." },
            viralScore = obj.optInt("viralScore", 88).coerceIn(1, 100),
            hashtags = tags,
          )
        }
      } else null

    val videoAction =
      if (actionType == "CREATE_VIDEO_DRAFT") {
        json.optJSONObject("videoDraftAction")?.let { obj ->
          val slidesArr = obj.optJSONArray("slides") ?: JSONArray()
          val slides =
            (0 until slidesArr.length()).mapNotNull { idx ->
              val s = slidesArr.optJSONObject(idx) ?: return@mapNotNull null
              PromoSlideDraft(
                id = UUID.randomUUID().toString(),
                headline = s.optString("headline").trim().ifBlank { "Slide ${idx + 1}" }.take(80),
                subtitle = s.optString("subtitle").trim().take(160),
                durationSeconds = s.optInt("durationSeconds", 3).coerceIn(2, 6),
                transition =
                  when (idx % 3) {
                    0 -> SlideTransition.ZOOM_IN
                    1 -> SlideTransition.SLIDE_UP
                    else -> SlideTransition.FADE
                  },
              )
            }
          if (slides.isNotEmpty()) {
            AgentVideoDraftAction(
              title = obj.optString("title").trim().ifBlank { "Video Promo Agen AI" }.take(120),
              aspectRatio = VideoAspectRatio.fromWire(obj.optString("aspectRatio")),
              themeStyle = PromoVideoTheme.fromWire(obj.optString("themeStyle")),
              badgeText = obj.optString("badgeText").trim().ifBlank { "PROMO FYP" }.take(40),
              ctaText = obj.optString("ctaText").trim().ifBlank { "Cek Keranjang Kuning!" }.take(80),
              slides = slides.take(6),
            )
          } else null
        }
      } else null

    val productAction =
      if (actionType == "SAVE_PRODUCT_ANALYSIS") {
        json.optJSONObject("productAction")?.let { obj ->
          val hookArr = obj.optJSONArray("hookIdeas") ?: JSONArray()
          val tagArr = obj.optJSONArray("hashtags") ?: JSONArray()
          ProductFypAnalysis(
            id = UUID.randomUUID().toString(),
            productName = obj.optString("productName").ifBlank { "Produk Pilihan" }.take(160),
            category = obj.optString("category").ifBlank { "Umum" }.take(80),
            priceInfo = obj.optString("priceInfo").take(80),
            fypScore = obj.optInt("fypScore", 84).coerceIn(1, 100).toLong(),
            verdictLabel = obj.optString("verdictLabel").ifBlank { "Potensial FYP" }.take(80),
            whyFyp = obj.optString("whyFyp").ifBlank { "Produk mudah didemokan dalam format video pendek." }.take(1200),
            targetAudience = obj.optString("targetAudience").ifBlank { "Pengguna TikTok" }.take(200),
            contentAngle = obj.optString("contentAngle").ifBlank { "Demo produk 3 detik awal" }.take(600),
            hookIdeas = (0 until hookArr.length()).mapNotNull { hookArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }.take(5),
            promoScript = obj.optString("promoScript").ifBlank { "Tampilkan produk dan tutup dengan CTA." }.take(1600),
            hashtags = (0 until tagArr.length()).mapNotNull { tagArr.optString(it).trim().takeIf { s -> s.isNotEmpty() } }.take(8),
          )
        }
      } else null

    return AgentTurnResult(
      reply = json.optString("reply").trim().ifBlank { "Siap! Berikut rekomendasi strategi untukmu." },
      actionType = actionType,
      hookAction = hookAction,
      videoDraftAction = videoAction,
      productAction = productAction,
    )
  }

  // --- 5. Optional AI Visual Generator for Video Studio Slides (Nano Banana 2.1) ---
  private val promoImageModel by lazy {
    Firebase.ai.generativeModel(
      modelName = IMAGE_MODEL,
      generationConfig = generationConfig {
        responseModalities = listOf(ResponseModality.IMAGE)
      },
    )
  }

  suspend fun generatePromoSlideVisual(
    prompt: String,
    aspectRatio: VideoAspectRatio,
  ): Bitmap? {
    val cleanPrompt = prompt.trim()
    require(cleanPrompt.isNotEmpty()) { "Deskripsi visual slide tidak boleh kosong." }
    val framedPrompt =
      "High-contrast commercial product photography background for short-form social media promo (${aspectRatio.label}): $cleanPrompt. Clean studio lighting, vibrant modern aesthetic, space for overlay text, no gibberish text."

    return withTimeout(IMAGE_TIMEOUT_MS) {
      val response = promoImageModel.generateContent(framedPrompt)
      response.candidates.firstOrNull()
        ?.content?.parts?.filterIsInstance<ImagePart>()
        ?.firstOrNull()
        ?.image
    }
  }
}
