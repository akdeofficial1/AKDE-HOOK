package com.example.data

import com.example.model.HookCategory
import com.example.model.ViralTemplateItem

object ViralTemplateCatalog {
  val trendingTemplates: List<ViralTemplateItem> =
    listOf(
      // CURIOSITY
      ViralTemplateItem(
        id = "cur_1",
        title = "Jangan Lakukan Ini Sebelum...",
        category = HookCategory.CURIOSITY,
        formulaPattern = "Jangan pernah [Aksi Umum] sebelum kamu tahu [Rahasia/Fakta] ini...",
        exampleLine = "Jangan pernah checkout skincare viral ini sebelum kamu cek kandungan di bagian belakangnya!",
        visualTip = "Pegang produk dekat kamera, lalu tarik mundur cepat sambil geleng kepala.",
        viralTrigger = "Memicu Loss Aversion (takut salah beli/rugi) sehingga penonton bertahan 5+ detik.",
      ),
      ViralTemplateItem(
        id = "cur_2",
        title = "Ada yang Aneh Sama...",
        category = HookCategory.CURIOSITY,
        formulaPattern = "Baru sadar ada yang aneh banget sama [Topik/Produk] yang lagi rame ini...",
        exampleLine = "Baru sadar ada yang aneh banget sama tren kerja remote yang katanya santai itu...",
        visualTip = "Zoom-in perlahan ke wajah dengan ekspresi mikir + teks besar di atas kepala.",
        viralTrigger = "Open-loop curiosity gap yang memaksa otak penonton mencari jawaban.",
      ),
      ViralTemplateItem(
        id = "cur_3",
        title = "Kenapa Baru Tahu Sekarang?!",
        category = HookCategory.CURIOSITY,
        formulaPattern = "Kenapa baru tahu sekarang kalau [Topik] ternyata bisa [Hasil Tak Terduga]?",
        exampleLine = "Kenapa baru tahu sekarang kalau fitur gratis ini bisa hemat waktu editing sampai 2 jam?!",
        visualTip = "Mulai di tengah aksi menunjukkan hasil akhir sebelum jelasin caranya.",
        viralTrigger = "Relatable FOMO yang mendorong share dan save tinggi.",
      ),
      ViralTemplateItem(
        id = "cur_4",
        title = "Tonton Sampai Detik Terakhir",
        category = HookCategory.CURIOSITY,
        formulaPattern = "99% orang nggak nyangka [Objek/Situasi] ini ujungnya bakal jadi kayak gini...",
        exampleLine = "99% orang nggak nyangka modal Rp15 ribu di dapur bisa berubah jadi camilan selaris ini.",
        visualTip = "Split screen 'Sebelum vs Sesudah' dengan blur tipis di hasil akhir.",
        viralTrigger = "Janji payoff visual di akhir meningkatkan completion rate.",
      ),

      // CONTROVERSIAL
      ViralTemplateItem(
        id = "con_1",
        title = "Unpopular Opinion Jujur",
        category = HookCategory.CONTROVERSIAL,
        formulaPattern = "Unpopular opinion: [Kebiasaan Populer] itu sebenarnya bikin [Dampak Negatif]!",
        exampleLine = "Unpopular opinion: bangun jam 5 pagi nggak bikin kamu otomatis sukses kalau kerjaanmu belum jelas.",
        visualTip = "Tatap lensa tanpa senyum selama 1 detik pertama, lalu langsung bicara tegas.",
        viralTrigger = "Memicu pro-kontra sehat yang meledakkan jumlah komentar di algoritma TikTok.",
      ),
      ViralTemplateItem(
        id = "con_2",
        title = "Berhenti Percaya Mitos Ini",
        category = HookCategory.CONTROVERSIAL,
        formulaPattern = "Maaf harus bilang, tapi [Nasihat Populer] itu bohong besar buat [Target Audiens].",
        exampleLine = "Maaf harus bilang, tapi 'ikutin passion aja' itu nasihat jebakan buat fresh graduate.",
        visualTip = "Coret teks mitos di layar dengan efek suara 'buzz' di detik ke-1.",
        viralTrigger = "Pattern interrupt yang menantang keyakinan mayoritas penonton.",
      ),
      ViralTemplateItem(
        id = "con_3",
        title = "Alasan Jujur Kenapa Gagal",
        category = HookCategory.CONTROVERSIAL,
        formulaPattern = "Bukan karena [Alasan Klise], ini alasan jujur kenapa [Masalah Audiens] terus terjadi.",
        exampleLine = "Bukan karena algoritma lagi jelek, ini alasan jujur kenapa videomu stuck di 200 views.",
        visualTip = "Tunjukkan screenshot analitik real atau gestur menunjuk ke arah teks.",
        viralTrigger = "Menyerang ego secara halus namun akurat sehingga audiens merasa tertantang.",
      ),

      // EDUCATIONAL
      ViralTemplateItem(
        id = "edu_1",
        title = "3 Kesalahan Fatal Pemula",
        category = HookCategory.EDUCATIONAL,
        formulaPattern = "3 kesalahan sepele waktu [Aktivitas] yang diam-diam bikin [Hasil Buruk].",
        exampleLine = "3 kesalahan sepele waktu bikin video TikTok yang bikin penonton skip di detik ke-2.",
        visualTip = "Acungkan 3 jari di frame sambil jalan atau sambil merapikan setup kamera.",
        viralTrigger = "Struktur angka ganjil terasa cepat dicerna dan memicu tombol Save.",
      ),
      ViralTemplateItem(
        id = "edu_2",
        title = "Rumus Cepat Dalam 30 Detik",
        category = HookCategory.EDUCATIONAL,
        formulaPattern = "Catat rumus [Topik] ini biar kamu nggak bingung lagi pas [Situasi].",
        exampleLine = "Catat rumus 3 detik pertama ini biar konten jualanmu nggak dianggap iklan.",
        visualTip = "Tulis kata kunci di sticky note atau papan kecil lalu tempel ke kamera.",
        viralTrigger = "Menawarkan nilai praktis instan dengan durasi belajar sangat singkat.",
      ),
      ViralTemplateItem(
        id = "edu_3",
        title = "Cara Bedain yang Asli vs Salah",
        category = HookCategory.EDUCATIONAL,
        formulaPattern = "Jangan ketipu! Gini cara bedain [Hal A] vs [Hal B] dalam 5 detik.",
        exampleLine = "Jangan ketipu! Gini cara bedain sunscreen yang beneran melindungi vs yang cuma klaim.",
        visualTip = "Pegang dua barang berbeda di tangan kiri dan kanan dengan label 'A vs B'.",
        viralTrigger = "Perbandingan visual langsung memberi kepuasan edukatif tinggi.",
      ),

      // STORYTELLING
      ViralTemplateItem(
        id = "sto_1",
        title = "POV Relatable Harian",
        category = HookCategory.STORYTELLING,
        formulaPattern = "POV: Kamu lagi [Situasi Spesifik], terus tiba-tiba [Plot Twist].",
        exampleLine = "POV: Kamu baru mau istirahat jam 11 malam, tapi klien nge-chat 'revisi dikit ya'.",
        visualTip = "Rekam ekspresi kaget/pasrah dengan pencahayaan kamar redup.",
        viralTrigger = "Penonton langsung merasa 'ini gue banget' dan mengirim ke teman.",
      ),
      ViralTemplateItem(
        id = "sto_2",
        title = "Dari Nol Sampai Titik Balik",
        category = HookCategory.STORYTELLING,
        formulaPattern = "Dulu aku pernah [Kondisi Terpuruk], sampai satu keputusan ini ngubah semuanya.",
        exampleLine = "Dulu akun jualanku cuma ditonton 40 orang, sampai aku ganti 1 kalimat di awal video.",
        visualTip = "Tampilkan foto/klip lama yang kontras dengan kondisi sekarang.",
        viralTrigger = "Busur transformasi emosional membangun koneksi personal yang kuat.",
      ),

      // PROBLEM-SOLUTION
      ViralTemplateItem(
        id = "pro_1",
        title = "Khusus Buat yang Sering Mengalami...",
        category = HookCategory.PROBLEM_SOLUTION,
        formulaPattern = "Buat kamu yang sering [Masalah Spesifik], coba trik 10 detik ini sekarang.",
        exampleLine = "Buat kamu yang sering grogi depan kamera, taruh stiker mata di sebelah lensa HP.",
        visualTip = "Langsung praktekkan masalah dan solusinya dalam 1 frame tanpa intro basa-basi.",
        viralTrigger = "Hyper-targeted callout langsung mengunci audiens yang tepat.",
      ),
      ViralTemplateItem(
        id = "pro_2",
        title = "Capek Nggak Sih Kalau...",
        category = HookCategory.PROBLEM_SOLUTION,
        formulaPattern = "Capek nggak sih tiap kali [Masalah Berulang], padahal solusinya cuma [Trik Simpel]?",
        exampleLine = "Capek nggak sih tiap bikin script video selalu buntu 1 jam cuma buat mikirin pembuka?",
        visualTip = "Ekspresi menghela napas sambil memegang kepala, lalu transisi cepat ke solusi.",
        viralTrigger = "Empati emosional diikuti kelegaan solusi cepat.",
      ),

      // SOFT-SELLING
      ViralTemplateItem(
        id = "sof_1",
        title = "Barang Receh Penyelamat Hidup",
        category = HookCategory.SOFT_SELLING,
        formulaPattern = "Nyesel nggak beli dari dulu! [Produk] harga [Rentang Harga] ini nyelametin [Situasi].",
        exampleLine = "Nyesel nggak beli dari dulu! Mic clip-on seharga kopi susu ini bikin suara video jernih banget.",
        visualTip = "Demo suara 'sebelum vs sesudah' memakai produk secara nyata di detik ke-1.",
        viralTrigger = "Bukti nyata sebelum menyebut produk menghindari resistensi penonton terhadap iklan.",
      ),
      ViralTemplateItem(
        id = "sof_2",
        title = "Dipaksa Temen Nyobain...",
        category = HookCategory.SOFT_SELLING,
        formulaPattern = "Awalnya males nyobain [Produk/Layanan], eh ternyata hasilnya beneran kayak gini...",
        exampleLine = "Awalnya males nyobain tripod mini ini karena murah banget, eh ternyata kokoh buat vlog outdoor.",
        visualTip = "Buka paket atau uji ketahanan produk di detik ke-1 dengan suara ASMR.",
        viralTrigger = "Nada skeptis di awal terasa lebih jujur dan autentik di mata pembeli TikTok.",
      ),
    )

  val quickTopicSuggestions: List<String> =
    listOf(
      "Skincare serum untuk kulit kusam",
      "Tips produktif kerja remote",
      "Ide bisnis modal kecil di rumah",
      "Review mic clip-on murah buat ngonten",
      "Kesalahan pemula saat bikin video TikTok",
    )

  val quickAudienceSuggestions: List<String> =
    listOf(
      "Gen Z & Mahasiswa",
      "Pekerja Kantoran",
      "Ibu Muda",
      "Pemula Bisnis & UMKM",
      "Kreator Pemula",
    )

  val toneOptions: List<String> =
    listOf(
      "Santai & Relatable",
      "Tegas & To-the-point",
      "Lucu & Ekspresif",
      "Dramatis & Emosional",
      "Profesional & Rapi",
    )

  val narrationStructures: List<String> =
    listOf(
      "HOOK - KEUNGGULAN PRODUK - CTA",
      "HOOK - MASALAH - SOLUSI - CTA",
      "HOOK - CERITA SINGKAT - CTA",
      "Bebas & Natural",
    )

  val videoConstraintOptions: List<String> =
    listOf(
      "Posisi produk tetap sama",
      "Produk sesuai referensi",
      "Tas/produk jangan dibuka",
      "Jangan sebut harga",
      "Narasi nyambung tanpa terpotong",
      "Teks di layar kece",
    )

  const val PROMO_TAS_10S_PROMPT =
    "Buatkan video promosi TikTok Bahasa Indonesia dengan hook menarik. Tas harus tetap di posisi yang sama agar video menarik dan sesuai referensi, tasnya jangan dibuka, tambah teks di layar yang kece, jangan sebut harganya, durasi 10 detik, narasi harus nyambung utuh HOOK - KEUNGGULAN PRODUK - CTA tanpa terpotong."
}
