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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function buildValidProfile(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    studentName: "Atris",
    avatarEmoji: "🚀",
    soundEnabled: true,
    totalStars: 0,
    quizzesCompleted: 0,
    gamesCompleted: 0,
    completedLessonIds: [],
    createdAt: now,
    updatedAt: now,
  };
}

function buildValidLeaderboard(uid, stars = 35, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    studentName: "Atris",
    avatarEmoji: "🚀",
    totalStars: stars,
    lessonsCount: 3,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write student profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID))
  );
  await assertFails(unauthDb.collection("leaderboard").where("totalStars", ">=", 0).get());
});

test("Authenticated owner can create, read, update settings, advance progress, and reset progress", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Profile settings update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      studentName: "Atris K.",
      avatarEmoji: "🦁",
      soundEnabled: false,
      updatedAt: new Date(Date.now() - 3000),
    })
  );

  // Progress advance update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 25,
      quizzesCompleted: 1,
      gamesCompleted: 1,
      completedLessonIds: ["gjuhe_shqipe_p1_m1"],
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Progress reset update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalStars: 0,
      quizzesCompleted: 0,
      gamesCompleted: 0,
      completedLessonIds: [],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user access, ghost fields, immutable createdAt/userId, and invalid timestamps are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildValidProfile(ALICE_UID, created))
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      studentName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...buildValidProfile(BOB_UID, created),
      isAdmin: true,
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      buildValidProfile(BOB_UID, new Date(Date.now() + 60000))
    )
  );
});

test("Leaderboard allows own writes and filtered class queries while blocking cross-user writes and unfiltered scraping", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set(buildValidLeaderboard(ALICE_UID, 55, created))
  );
  await assertSucceeds(
    bobDb.collection("leaderboard").doc(BOB_UID).set(buildValidLeaderboard(BOB_UID, 40, created))
  );

  // Partial update on own leaderboard entry
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      totalStars: 70,
      lessonsCount: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Signed-in user can query leaderboard with rule-aligned filter
  await assertSucceeds(
    bobDb.collection("leaderboard").where("totalStars", ">=", 0).orderBy("totalStars", "desc").limit(30).get()
  );

  // Unfiltered leaderboard query is denied
  await assertFails(bobDb.collection("leaderboard").get());

  // Bob cannot overwrite Alice's leaderboard score
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({
      totalStars: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
