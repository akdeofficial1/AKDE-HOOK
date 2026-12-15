package com.example.data

import com.example.model.GeneratedHookDraft
import com.example.model.HookCategory
import com.example.model.HookFormInput
import kotlinx.coroutines.delay
import java.util.UUID

/**
 * Single AI interface for generating hook variations.
 * Can be backed by Firebase AI Logic when Firebase is enabled,
 * or by PlaceholderHookAiRepository when Firebase is not enabled.
 */
interface HookAiRepository {
  val isUsingPlaceholder: Boolean
  suspend fun generateHooks(input: HookFormInput): List<GeneratedHookDraft>
}

/**
 * Local placeholder implementation used when Firebase is not enabled.
 * Returns clearly labeled sample responses tailored to the user's form inputs.
 */
class PlaceholderHookAiRepository : HookAiRepository {
  override val isUsingPlaceholder: Boolean = true

  override suspend fun generateHooks(input: HookFormInput): List<GeneratedHookDraft> {
    val cleanTopic = input.topic.trim()
    require(cleanTopic.isNotEmpty()) { "Topik atau produk konten wajib diisi." }

    // Brief simulated delay so loading state is responsive and realistic
    delay(450)

    val audience = input.targetAudience.trim().ifBlank { "Penonton FYP" }
    val avoidPrice = input.videoConstraints.any { it.contains("harga", ignoreCase = true) }
    val keepPosition = input.videoConstraints.any { it.contains("posisi", ignoreCase = true) }
    val keepClosed = input.videoConstraints.any { it.contains("jangan dibuka", ignoreCase = true) }

    val visualConstraintNote = buildString {
      if (keepPosition) append("Jaga posisi objek tetap stabil sesuai frame referensi. ")
      if (keepClosed) append("Tampilkan tampak luar saja tanpa membuka produk/tas. ")
      if (isEmpty()) append("Close-up fokus ke detail utama produk sejak detik ke-0. ")
    }.trim()

    val priceSafeCue =
      if (avoidPrice) "Tanpa menyebut harga — fokus ke value & tampilan."
      else "Sisipkan detail keunggulan utama di detik ke-3."

    val templateNote =
      if (input.templateFormulaHint.isNotBlank()) {
        "Mengikuti pola: \"${input.templateFormulaHint.trim()}\". "
      } else {
        ""
      }

    val topicSlug =
      cleanTopic
        .lowercase()
        .replace(Regex("[^a-z0-9\\s]"), "")
        .split(Regex("\\s+"))
        .filter { it.length >= 3 }
        .take(2)
        .joinToString("")
        .ifBlank { "kontenviral" }

    val sampleHashtags =
      listOf(
        "#$topicSlug",
        "#fypindonesia",
        "#${input.platform.shortLabel.lowercase().replace(" ", "")}",
        "#${input.category.wireValue.lowercase().replace("-", "")}",
        "#tipsngonten",
      ).distinct().take(5)

    val angleHooks =
      when (input.category) {
        HookCategory.CURIOSITY ->
          listOf(
            "Jangan lewatkan detail kecil soal $cleanTopic ini sebelum kamu nyesel belakangan.",
            "Baru sadar ada satu hal dari $cleanTopic yang bikin $audience betah nonton sampai habis!",
            "99% orang belum ngeh kenapa $cleanTopic ini beda banget dari yang biasa lewat di FYP.",
          )
        HookCategory.CONTROVERSIAL ->
          listOf(
            "Jujur aja, banyak yang masih salah kaprah soal $cleanTopic buat $audience!",
            "Unpopular opinion: pilih $cleanTopic itu nggak usah ribet asal tahu 1 patokan ini.",
            "Stop percaya mitos lama soal $cleanTopic—lihat dulu bukti aslinya di sini.",
          )
        HookCategory.EDUCATIONAL ->
          listOf(
            "Catat trik cepat soal $cleanTopic ini biar $audience nggak bingung lagi di awal.",
            "3 hal penting dari $cleanTopic yang sering kelewat padahal paling ngaruh.",
            "Ini cara simpel bedain kualitas $cleanTopic dalam hitungan detik.",
          )
        HookCategory.STORYTELLING ->
          listOf(
            "POV: Kamu lagi butuh $cleanTopic yang pas buat aktivitas harian sebagai $audience...",
            "Awalnya aku ragu sama $cleanTopic ini, sampai akhirnya nyoba sendiri dan ketagihan.",
            "Cerita singkat kenapa $cleanTopic ini jadi andalan banget tiap hari.",
          )
        HookCategory.PROBLEM_SOLUTION ->
          listOf(
            "Buat $audience yang sering kewalahan urusan $cleanTopic, coba cara simpel ini.",
            "Capek nggak sih kalau $cleanTopic bikin ribet? Padahal kuncinya cuma satu ini.",
            "Masalah klasik soal $cleanTopic langsung beres begitu kamu pakai pendekatan ini.",
          )
        HookCategory.SOFT_SELLING ->
          listOf(
            "Sumpah, tampilan $cleanTopic ini kelihatan jauh lebih niat dari yang kamu kira!",
            "Buat $audience yang suka gaya rapi, $cleanTopic ini langsung bikin look naik kelas.",
            "Nggak perlu dijelasin panjang lebar, lihat sendiri detail $cleanTopic ini di frame.",
          )
      }

    val overlays =
      listOf(
        "[SAMPEL] Cek Detail $cleanTopic ✨",
        "[SAMPEL] Wajib Tahu Sebelum Pilih!",
        "[SAMPEL] Kok Bisa Rapi Banget?!",
      )

    return angleHooks.mapIndexed { idx, hook ->
      val body = buildString {
        append("[Contoh Sampel • ${input.narrationStructure} • ${input.durationSeconds}d] ")
        append(hook)
        append(" Keunggulan utamanya langsung kelihatan dari tampilan yang rapi, praktis dipakai untuk $audience, dan cocok dengan gaya ${input.tone.lowercase()}. ")
        append("Kalau mau versi lengkapnya, langsung cek keranjang atau simpan video ini sekarang!")
      }.take(1200)

      GeneratedHookDraft(
        localId = UUID.randomUUID().toString(),
        topic = cleanTopic.take(200),
        targetAudience = audience.take(120),
        category = input.category,
        platform = input.platform,
        tone = input.tone.trim().take(60),
        durationSeconds = input.durationSeconds.coerceIn(5, 180),
        hookLine = "[Contoh Sampel] $hook".take(400),
        visualCue = "$visualConstraintNote$priceSafeCue".take(400),
        textOverlay = overlays[idx].take(250),
        bodyAndCta = body,
        viralReason =
          "[Contoh Sampel] ${templateNote}Membuka dengan sudut ${input.category.labelId} untuk $audience agar retensi 3 detik pertama terjaga.",
        viralScore = (92 - idx * 3).coerceIn(82, 99),
        hashtags = sampleHashtags,
        videoBrief = "[Mode Sampel] ${input.builtVideoBrief()}".take(800),
        isPlaceholder = true,
      )
    }
  }
}
