package com.example.model

import java.util.UUID

enum class HookCategory(
  val wireValue: String,
  val labelId: String,
  val description: String,
) {
  CURIOSITY(
    wireValue = "Curiosity",
    labelId = "Curiosity",
    description = "Bikin kepo & tahan nonton sampai akhir",
  ),
  CONTROVERSIAL(
    wireValue = "Controversial",
    labelId = "Controversial",
    description = "Pancing opini & diskusi di kolom komentar",
  ),
  EDUCATIONAL(
    wireValue = "Educational",
    labelId = "Educational",
    description = "Tips cepat, fakta unik & tutorial padat",
  ),
  STORYTELLING(
    wireValue = "Storytelling",
    labelId = "Storytelling",
    description = "POV & cerita relatable yang bikin nempel",
  ),
  PROBLEM_SOLUTION(
    wireValue = "Problem-Solution",
    labelId = "Problem-Solution",
    description = "Sentil masalah audiens lalu beri solusi instan",
  ),
  SOFT_SELLING(
    wireValue = "Soft-Selling",
    labelId = "Soft-Selling",
    description = "Racun produk halus & klik keranjang kuning",
  );

  companion object {
    fun fromWire(value: String): HookCategory =
      entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: CURIOSITY
  }
}

enum class HookPlatform(val wireValue: String, val shortLabel: String) {
  TIKTOK("TikTok", "TikTok"),
  REELS("Instagram Reels", "IG Reels"),
  SHORTS("YouTube Shorts", "YT Shorts");

  companion object {
    fun fromWire(value: String): HookPlatform =
      entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: TIKTOK
  }
}

enum class HookStatus(val wireValue: String, val label: String) {
  DRAFT("DRAFT", "Draft"),
  READY("READY", "Siap Syuting"),
  POSTED("POSTED", "Sudah Tayang");

  companion object {
    fun fromWire(value: String): HookStatus =
      entries.firstOrNull { it.wireValue.equals(value, ignoreCase = true) } ?: DRAFT
  }
}

data class HookFormInput(
  val topic: String = "",
  val targetAudience: String = "Gen Z & Pengguna TikTok Indonesia",
  val category: HookCategory = HookCategory.CURIOSITY,
  val platform: HookPlatform = HookPlatform.TIKTOK,
  val tone: String = "Santai & Relatable",
  val durationSeconds: Int = 10,
  val templateFormulaHint: String = "",
  val narrationStructure: String = "HOOK - KEUNGGULAN PRODUK - CTA",
  val videoConstraints: Set<String> =
    setOf(
      "Posisi produk tetap sama",
      "Produk sesuai referensi",
      "Jangan sebut harga",
      "Narasi nyambung tanpa terpotong",
      "Teks di layar kece",
    ),
  val videoCustomPrompt: String = "",
) {
  fun builtVideoBrief(): String = buildString {
    append("Struktur: $narrationStructure (${durationSeconds}d)")
    if (videoConstraints.isNotEmpty()) {
      append(" | Aturan: ${videoConstraints.joinToString(", ")}")
    }
    if (videoCustomPrompt.isNotBlank()) {
      append(" | Catatan: ${videoCustomPrompt.trim()}")
    }
  }.take(800)
}

data class GeneratedHookDraft(
  val localId: String,
  val topic: String,
  val targetAudience: String,
  val category: HookCategory,
  val platform: HookPlatform,
  val tone: String,
  val durationSeconds: Int,
  val hookLine: String,
  val visualCue: String,
  val textOverlay: String,
  val bodyAndCta: String,
  val viralReason: String,
  val viralScore: Int,
  val hashtags: List<String> = emptyList(),
  val videoBrief: String = "",
  val isPlaceholder: Boolean = true,
) {
  fun toSavedHook(): SavedHook =
    SavedHook(
      id = UUID.randomUUID().toString(),
      topic = topic.trim().take(200),
      targetAudience = targetAudience.trim().take(120),
      category = category.wireValue,
      platform = platform.wireValue,
      tone = tone.trim().take(60),
      durationSeconds = durationSeconds.toLong().coerceIn(5L, 180L),
      hookLine = hookLine.trim().take(400),
      visualCue = visualCue.trim().take(400),
      textOverlay = textOverlay.trim().take(250),
      bodyAndCta = bodyAndCta.trim().take(1200),
      viralReason = viralReason.trim().take(500),
      viralScore = viralScore.toLong().coerceIn(1L, 100L),
      status = HookStatus.DRAFT.wireValue,
      hashtags = hashtags.take(5),
      videoBrief = videoBrief.trim().take(800).ifBlank { null },
    )

  fun formattedScript(): String = buildString {
    appendLine("🎯 HOOK (${category.labelId} • ${platform.wireValue} • ${durationSeconds}d)")
    appendLine("Topik: $topic")
    appendLine()
    appendLine("🎥 Visual & Aturan Frame:")
    appendLine(visualCue)
    appendLine()
    appendLine("📝 Teks di Layar (Kece):")
    appendLine(textOverlay)
    appendLine()
    appendLine("🎙️ Spoken Hook:")
    appendLine("\"$hookLine\"")
    appendLine()
    appendLine("📌 Narasi Nyambung:")
    appendLine(bodyAndCta)
    if (videoBrief.isNotBlank()) {
      appendLine()
      appendLine("🎬 Brief Produksi Video:")
      appendLine(videoBrief)
    }
    if (hashtags.isNotEmpty()) {
      appendLine()
      appendLine("🏷️ Rekomendasi Hashtag:")
      appendLine(hashtags.joinToString(" "))
    }
  }
}

data class SavedHook(
  val id: String = "",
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
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
) {
  fun formattedScript(): String = buildString {
    appendLine("🎯 HOOK ($category • $platform • ${durationSeconds}d)")
    appendLine("Topik: $topic")
    appendLine()
    appendLine("🎥 Visual 0-3 Detik:")
    appendLine(visualCue)
    appendLine()
    appendLine("📝 Teks di Layar:")
    appendLine(textOverlay)
    appendLine()
    appendLine("🎙️ Kalimat Hook:")
    appendLine("\"$hookLine\"")
    appendLine()
    appendLine("📌 Isi & CTA:")
    appendLine(bodyAndCta)
    if (!videoBrief.isNullOrBlank()) {
      appendLine()
      appendLine("🎬 Brief Video:")
      appendLine(videoBrief)
    }
    if (hashtags.isNotEmpty()) {
      appendLine()
      appendLine("🏷️ Hashtag:")
      appendLine(hashtags.joinToString(" "))
    }
  }
}

data class CustomTemplate(
  val id: String = "",
  val title: String = "",
  val category: String = HookCategory.CURIOSITY.wireValue,
  val formulaPattern: String = "",
  val exampleLine: String = "",
  val visualTip: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class ViralTemplateItem(
  val id: String,
  val title: String,
  val category: HookCategory,
  val formulaPattern: String,
  val exampleLine: String,
  val visualTip: String,
  val viralTrigger: String,
  val customSaved: Boolean = false,
)
