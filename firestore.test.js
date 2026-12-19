const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("watchlist").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anurag",
      parentalEnabled: false,
      preferredLanguage: "Hindi",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can manage UserSettings, reject shadow fields and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anurag",
      email: "anurag@example.com",
      activeProfileId: "profile_main",
      parentalEnabled: true,
      parentalPin: "1234",
      preferredLanguage: "Hindi",
      promoCodeApplied: "WELCOME50",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "English",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ preferredLanguage: "Tamil", updatedAt: new Date(Date.now() - 1000) }));

  // Shadow field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "Telugu",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can manage ViewerProfiles, Watchlist, and WatchProgress; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Empty subcollection list works
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("profiles").get());

  // Profile create + update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_kids").set({
      userId: ALICE_UID,
      name: "Kids",
      kidsMode: true,
      avatarKey: "kids",
      language: "Hindi",
      maxMaturity: "U",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("profiles").get()
  );

  // Watchlist create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("mov_monsoon").set({
      userId: ALICE_UID,
      contentId: "mov_monsoon",
      title: "Monsoon Noir",
      contentType: "MOVIE",
      language: "Hindi",
      addedAt: past,
    })
  );

  // Extra @DocumentId 'id' field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("watchlist").doc("mov_extra").set({
      id: "mov_extra",
      userId: ALICE_UID,
      contentId: "mov_extra",
      title: "Bad",
      contentType: "MOVIE",
      language: "Hindi",
      addedAt: past,
    })
  );

  // Progress create + partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("mov_monsoon").set({
      userId: ALICE_UID,
      contentId: "mov_monsoon",
      title: "Monsoon Noir",
      positionMs: 120000,
      durationMs: 600000,
      profileId: "profile_main",
      language: "Hindi",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("mov_monsoon").update({
      positionMs: 240000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("progress").doc("mov_monsoon").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin Panel custom_content, custom_banners, and custom_categories rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_content").doc("adm_1").set({
      userId: ALICE_UID,
      title: "Orbit Dawn",
      description: "An epic sci-fi voyage across the solar frontier.",
      contentType: "MOVIE",
      category: "Sci-Fi",
      language: "Hindi",
      maturityRating: "UA13",
      platformName: "ANUFLIX Originals",
      year: 2026,
      rating: "4.8",
      durationLabel: "2h 12m",
      posterKey: "hero_cosmos",
      subtitleLanguages: ["Hindi", "English"],
      featured: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_content").doc("adm_1").update({
      title: "Orbit Dawn: Director Cut",
      featured: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("custom_content").doc("adm_1").delete()
  );

  // Banner CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_banners").doc("ban_1").set({
      userId: ALICE_UID,
      title: "Weekend Premiere",
      subtitle: "Stream in 4K HDR with Dolby-style audio.",
      badge: "PREMIERE",
      ctaLabel: "Watch Now",
      contentId: "adm_1",
      posterKey: "hero_cosmos",
      sortOrder: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Category CRUD
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_categories").doc("cat_1").set({
      userId: ALICE_UID,
      name: "Blockbusters",
      kind: "MOVIE",
      sortOrder: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Invalid category kind rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_categories").doc("cat_bad").set({
      userId: ALICE_UID,
      name: "Bad",
      kind: "PIRATED",
      sortOrder: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
});
