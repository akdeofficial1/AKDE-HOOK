const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_creator_1";
const BOB_UID = "bob_creator_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validHookPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    topic: "Serum Vitamin C untuk kulit kusam",
    targetAudience: "Gen Z & mahasiswa",
    category: "Curiosity",
    platform: "TikTok",
    tone: "Santai & Relatable",
    durationSeconds: 30,
    hookLine: "Jangan pakai serum vitamin C sebelum kamu tahu 1 kesalahan fatal ini!",
    visualCue: "Close-up memegang botol serum sambil menggelengkan kepala di depan kamera",
    textOverlay: "STOP! Kesalahan pakai Vit C 😭",
    bodyAndCta: "Jelaskan urutan pemakaian pagi vs malam, lalu ajak komen 'MAU' untuk link.",
    viralReason: "Memicu rasa takut rugi dan rasa penasaran dalam 2 detik pertama.",
    viralScore: 93,
    status: "DRAFT",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validTemplatePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Rahasia yang jarang dibahas",
    category: "Controversial",
    formulaPattern: "Unpopular opinion: [Kebiasaan Umum] sebenarnya bikin [Masalah] makin parah.",
    exampleLine: "Unpopular opinion: begadang lembur tiap hari justru bikin karirmu jalan di tempat.",
    visualTip: "Tatap kamera serius sambil menaruh gelas kopi dengan cepat.",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validProductAnalysisPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    productName: "Tas Selempang Minimalis Anti Air",
    category: "Fashion & Aksesoris",
    priceInfo: "Rp89.000",
    fypScore: 91,
    verdictLabel: "Sangat Mudah FYP",
    whyFyp: "Visual rapi, mudah didemokan tahan air dalam 3 detik pertama, dan cocok untuk komuter harian.",
    targetAudience: "Mahasiswa & pekerja muda aktif",
    contentAngle: "Uji siram air langsung di detik ke-1 sambil tunjukkan kapasitas kompartemen.",
    hookIdeas: [
      "Tas Rp80 ribuan tapi disiram air tetep aman?!",
      "Jangan beli tas selempang sebelum cek uji tahan air ini!",
    ],
    promoScript: "HOOK: Disiram air nggak tembus? KEUNGGULAN: Muat HP, dompet, powerbank. CTA: Cek keranjang kuning!",
    hashtags: ["#taswanita", "#tasantiair", "#racuntiktok", "#fypindonesia", "#ootdkampus"],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validTikTokAnalysisPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Audit Video Demo Tas Selempang",
    sourceType: "VIDEO_DRAFT",
    hookScore: 78,
    retentionScore: 74,
    summary: "Pembukaan visual sudah jelas, namun teks overlay masih terlalu kecil dan CTA terlambat muncul.",
    strengths: ["Pencahayaan produk cerah", "Produk langsung terlihat di frame pertama"],
    improvements: ["Perbesar teks hook di bagian atas", "Tambahkan transisi cepat di detik ke-3"],
    rewrittenHook: "Stop! Tas sekecil ini ternyata muat payung lipat + botol minum?",
    recommendedCta: "Klik keranjang kuning sebelum stok warna hitam habis!",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validVideoProjectPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Promo Tas Anti Air 10 Detik",
    aspectRatio: "PORTRAIT_9_16",
    themeStyle: "NEON_PROMO",
    badgeText: "BEST SELLER",
    ctaText: "Cek Keranjang Kuning Sekarang!",
    slideCount: 3,
    totalDurationSeconds: 10,
    slidesPreview: [
      "Tas Anti Air | Disiram hujan tetap aman",
      "Muat Banyak | HP, Dompet, Powerbank masuk",
      "Promo Hari Ini | Stok warna terbatas",
    ],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceRoot = unauthDb.collection("users").doc(ALICE_UID);

  await assertFails(aliceRoot.collection("hooks").get());
  await assertFails(aliceRoot.collection("hooks").doc("hook_1").set(validHookPayload(ALICE_UID)));
  await assertFails(aliceRoot.collection("custom_templates").get());
  await assertFails(aliceRoot.collection("product_analyses").get());
  await assertFails(aliceRoot.collection("product_analyses").doc("pa_1").set(validProductAnalysisPayload(ALICE_UID)));
  await assertFails(aliceRoot.collection("tiktok_analyses").get());
  await assertFails(aliceRoot.collection("tiktok_analyses").doc("ta_1").set(validTikTokAnalysisPayload(ALICE_UID)));
  await assertFails(aliceRoot.collection("video_projects").get());
  await assertFails(aliceRoot.collection("video_projects").doc("vp_1").set(validVideoProjectPayload(ALICE_UID)));
});

test("Owner can CRUD hooks and custom_templates with strict schema checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const hooksRef = aliceDb.collection("users").doc(ALICE_UID).collection("hooks");
  const tplRef = aliceDb.collection("users").doc(ALICE_UID).collection("custom_templates");

  await assertSucceeds(hooksRef.get());
  await assertSucceeds(hooksRef.doc("hook_1").set(validHookPayload(ALICE_UID)));
  await assertSucceeds(
    hooksRef.doc("hook_1").update({
      status: "READY",
      notes: "Rekam jam 4 sore",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(hooksRef.doc("hook_bad_id").set(validHookPayload(ALICE_UID, { id: "hook_bad_id" })));
  await assertFails(hooksRef.doc("hook_ghost").set(validHookPayload(ALICE_UID, { isVerified: true })));
  await assertFails(
    hooksRef.doc("hook_1").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertSucceeds(hooksRef.doc("hook_1").delete());

  await assertSucceeds(tplRef.get());
  await assertSucceeds(tplRef.doc("tpl_1").set(validTemplatePayload(ALICE_UID)));
  await assertSucceeds(
    tplRef.doc("tpl_1").update({
      title: "3 Kesalahan Pemula",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(tplRef.doc("tpl_1").delete());
});

test("Owner can CRUD product_analyses, tiktok_analyses, and video_projects", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceRoot = aliceDb.collection("users").doc(ALICE_UID);

  // Product analyses
  await assertSucceeds(aliceRoot.collection("product_analyses").get());
  await assertSucceeds(
    aliceRoot.collection("product_analyses").doc("pa_1").set(validProductAnalysisPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceRoot.collection("product_analyses").doc("pa_1").update({
      notes: "Siap syuting batch 1",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    aliceRoot.collection("product_analyses").doc("pa_bad").set(
      validProductAnalysisPayload(ALICE_UID, { fypScore: 150 })
    )
  );
  await assertFails(
    aliceRoot.collection("product_analyses").doc("pa_ghost").set(
      validProductAnalysisPayload(ALICE_UID, { id: "pa_ghost" })
    )
  );
  await assertSucceeds(aliceRoot.collection("product_analyses").doc("pa_1").delete());

  // TikTok analyses
  await assertSucceeds(aliceRoot.collection("tiktok_analyses").get());
  await assertSucceeds(
    aliceRoot.collection("tiktok_analyses").doc("ta_1").set(validTikTokAnalysisPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceRoot.collection("tiktok_analyses").doc("ta_1").update({
      title: "Audit Video Demo Tas (Revisi)",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    aliceRoot.collection("tiktok_analyses").doc("ta_bad_type").set(
      validTikTokAnalysisPayload(ALICE_UID, { sourceType: "INVALID" })
    )
  );
  await assertSucceeds(aliceRoot.collection("tiktok_analyses").doc("ta_1").delete());

  // Video projects
  await assertSucceeds(aliceRoot.collection("video_projects").get());
  await assertSucceeds(
    aliceRoot.collection("video_projects").doc("vp_1").set(validVideoProjectPayload(ALICE_UID))
  );
  await assertSucceeds(
    aliceRoot.collection("video_projects").doc("vp_1").update({
      lastExportName: "promo_tas_9_16.mp4",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    aliceRoot.collection("video_projects").doc("vp_bad_ratio").set(
      validVideoProjectPayload(ALICE_UID, { aspectRatio: "4_5" })
    )
  );
  await assertSucceeds(aliceRoot.collection("video_projects").doc("vp_1").delete());
});

test("Cross-user isolation: Bob cannot read or write Alice's analyses or video projects", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminRoot = ctx.firestore().collection("users").doc(ALICE_UID);
    await adminRoot.collection("product_analyses").doc("pa_alice").set(validProductAnalysisPayload(ALICE_UID));
    await adminRoot.collection("tiktok_analyses").doc("ta_alice").set(validTikTokAnalysisPayload(ALICE_UID));
    await adminRoot.collection("video_projects").doc("vp_alice").set(validVideoProjectPayload(ALICE_UID));
  });

  const bobRoot = testEnv.authenticatedContext(BOB_UID).firestore().collection("users").doc(ALICE_UID);
  await assertFails(bobRoot.collection("product_analyses").get());
  await assertFails(bobRoot.collection("product_analyses").doc("pa_alice").delete());
  await assertFails(
    bobRoot.collection("product_analyses").doc("bob_spoof").set(validProductAnalysisPayload(ALICE_UID))
  );
  await assertFails(bobRoot.collection("tiktok_analyses").get());
  await assertFails(bobRoot.collection("tiktok_analyses").doc("ta_alice").delete());
  await assertFails(bobRoot.collection("video_projects").get());
  await assertFails(
    bobRoot.collection("video_projects").doc("vp_alice").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});
