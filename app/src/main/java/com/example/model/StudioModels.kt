package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreHookDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val topic: String = "",
  val targetAudience: String = "",
  val category: String = HookCategory.CURIOSITY.wireValue,
  val platform: String = HookPlatform.TIKTOK.wireValue,
  val tone: String = "",
  val durationSeconds: Long = 10L,
  val hookLine: String = "",
  val visualCue: String = "",
  val textOverlay: String = "",
  val bodyAndCta: String = "",
  val viralReason: String = "",
  val viralScore: Long = 85L,
  val status: String = HookStatus.DRAFT.wireValue,
  val notes: String? = null,
  val hashtags: List<String> = emptyList(),
  val videoBrief: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toSavedHook(): SavedHook =
    SavedHook(
      id = id,
      topic = topic,
      targetAudience = targetAudience,
      category = category,
      platform = platform,
      tone = tone,
      durationSeconds = durationSeconds,
      hookLine = hookLine,
      visualCue = visualCue,
      textOverlay = textOverlay,
      bodyAndCta = bodyAndCta,
      viralReason = viralReason,
      viralScore = viralScore,
      status = status,
      notes = notes,
      hashtags = hashtags,
      videoBrief = videoBrief,
      createdAtMillis = (createdAt ?: Timestamp.now()).toDate().time,
      updatedAtMillis = (updatedAt ?: createdAt ?: Timestamp.now()).toDate().time,
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreCustomTemplateDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val category: String = HookCategory.CURIOSITY.wireValue,
  val formulaPattern: String = "",
  val exampleLine: String = "",
  val visualTip: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toCustomTemplate(): CustomTemplate =
    CustomTemplate(
      id = id,
      title = title,
      category = category,
      formulaPattern = formulaPattern,
      exampleLine = exampleLine,
      visualTip = visualTip,
      createdAtMillis = (createdAt ?: Timestamp.now()).toDate().time,
      updatedAtMillis = (updatedAt ?: createdAt ?: Timestamp.now()).toDate().time,
    )
}

@Keep
@IgnoreExtraProperties
data class ProductFypAnalysis(
  @DocumentId val id: String = "",
  val userId: String = "",
  val productName: String = "",
  val category: String = "",
  val priceInfo: String = "",
  val fypScore: Long = 80L,
  val verdictLabel: String = "",
  val whyFyp: String = "",
  val targetAudience: String = "",
  val contentAngle: String = "",
  val hookIdeas: List<String> = emptyList(),
  val promoScript: String = "",
  val hashtags: List<String> = emptyList(),
  val notes: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class TikTokSourceType(val wireValue: String, val label: String) {
  VIDEO_DRAFT("VIDEO_DRAFT", "Video Draf"),
  SCREENSHOT_STATS("SCREENSHOT_STATS", "Screenshot Statistik"),
  SCRIPT_CAPTION("SCRIPT_CAPTION", "Naskah / Caption");

  companion object {
    fun fromWire(value: String): TikTokSourceType =
      entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: SCRIPT_CAPTION
  }
}

@Keep
@IgnoreExtraProperties
data class TikTokContentAnalysis(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val sourceType: String = TikTokSourceType.SCRIPT_CAPTION.wireValue,
  val hookScore: Long = 75L,
  val retentionScore: Long = 75L,
  val summary: String = "",
  val strengths: List<String> = emptyList(),
  val improvements: List<String> = emptyList(),
  val rewrittenHook: String = "",
  val recommendedCta: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class VideoAspectRatio(
  val wireValue: String,
  val label: String,
  val subtitle: String,
  val widthPx: Int,
  val heightPx: Int,
) {
  PORTRAIT_9_16("PORTRAIT_9_16", "9:16 Vertikal", "TikTok / Reels / Shorts", 720, 1280),
  SQUARE_1_1("SQUARE_1_1", "1:1 Kotak", "Feed / Katalog", 720, 720),
  LANDSCAPE_16_9("LANDSCAPE_16_9", "16:9 Lebar", "YouTube / Presentasi", 1280, 720);

  companion object {
    fun fromWire(value: String): VideoAspectRatio =
      entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: PORTRAIT_9_16
  }
}

enum class PromoVideoTheme(
  val wireValue: String,
  val label: String,
  val bgStartArgb: Int,
  val bgEndArgb: Int,
  val accentArgb: Int,
  val badgeBgArgb: Int,
  val textArgb: Int,
) {
  NEON_PROMO(
    wireValue = "NEON_PROMO",
    label = "Neon Studio",
    bgStartArgb = 0xFF0E0C1D.toInt(),
    bgEndArgb = 0xFF280E2E.toInt(),
    accentArgb = 0xFFFF3366.toInt(),
    badgeBgArgb = 0xFF00E5FF.toInt(),
    textArgb = 0xFFFFFFFF.toInt(),
  ),
  LUXURY_GOLD(
    wireValue = "LUXURY_GOLD",
    label = "Luxury Gold",
    bgStartArgb = 0xFF14110B.toInt(),
    bgEndArgb = 0xFF2C2210.toInt(),
    accentArgb = 0xFFFFB800.toInt(),
    badgeBgArgb = 0xFFFFD54F.toInt(),
    textArgb = 0xFFFFFBF0.toInt(),
  ),
  CLEAN_MINIMAL(
    wireValue = "CLEAN_MINIMAL",
    label = "Clean Minimal",
    bgStartArgb = 0xFFF5F4FA.toInt(),
    bgEndArgb = 0xFFE3E5F5.toInt(),
    accentArgb = 0xFFD81B54.toInt(),
    badgeBgArgb = 0xFF151421.toInt(),
    textArgb = 0xFF151421.toInt(),
  ),
  FLASH_SALE(
    wireValue = "FLASH_SALE",
    label = "Flash Sale",
    bgStartArgb = 0xFF240711.toInt(),
    bgEndArgb = 0xFF590D22.toInt(),
    accentArgb = 0xFFFFD600.toInt(),
    badgeBgArgb = 0xFFFF3366.toInt(),
    textArgb = 0xFFFFFFFF.toInt(),
  );

  companion object {
    fun fromWire(value: String): PromoVideoTheme =
      entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: NEON_PROMO
  }
}

enum class SlideTransition(val label: String) {
  ZOOM_IN("Zoom Halus"),
  SLIDE_UP("Geser Naik"),
  FADE("Fade Sinematik"),
}

data class PromoSlideDraft(
  val id: String,
  val headline: String,
  val subtitle: String,
  val durationSeconds: Int = 3,
  val imageUriString: String? = null,
  val generatedImagePath: String? = null,
  val transition: SlideTransition = SlideTransition.ZOOM_IN,
)

@Keep
@IgnoreExtraProperties
data class PromoVideoProject(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val aspectRatio: String = VideoAspectRatio.PORTRAIT_9_16.wireValue,
  val themeStyle: String = PromoVideoTheme.NEON_PROMO.wireValue,
  val badgeText: String = "",
  val ctaText: String = "",
  val slideCount: Long = 3L,
  val totalDurationSeconds: Long = 10L,
  val slidesPreview: List<String> = emptyList(),
  val lastExportName: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class AgentChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
  val toolActions: List<String> = emptyList(),
  val hasVideoDraftReady: Boolean = false,
)
