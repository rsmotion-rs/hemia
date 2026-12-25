const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

const pastTime = (offsetMs = 5000) => new Date(Date.now() - offsetMs);

test("Unauthenticated users cannot read or write any HEMIA collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.doc(`users/${ALICE_UID}`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/medicines`).get());
  await assertFails(
    db.doc(`users/${ALICE_UID}/medicines/med_1`).set({
      userId: ALICE_UID,
      name: "Vitamin D3",
      dosage: "1000 IU",
      hour: 8,
      minute: 0,
      mealInstruction: "AFTER_FOOD",
      reminderEnabled: true,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
  await assertFails(db.collection(`users/${ALICE_UID}/doseLogs`).get());
  await assertFails(db.collection(`users/${ALICE_UID}/chatMessages`).get());
});

test("UserProfile: owner create, partial update, shadow field denial, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).set({
      userId: ALICE_UID,
      displayName: "Elena",
      onboardingCompleted: true,
      themeMode: "SYSTEM",
      fontScale: "LARGE",
      reducedMotion: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      themeMode: "DARK",
      reducedMotion: true,
      updatedAt: pastTime(1000),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      createdAt: pastTime(500),
      updatedAt: pastTime(500),
    })
  );

  // Ghost field denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}`).update({
      isAdmin: true,
      updatedAt: pastTime(500),
    })
  );

  // Future timestamp denied
  await assertFails(
    bobDb.doc(`users/${BOB_UID}`).set({
      userId: BOB_UID,
      displayName: "Bob",
      onboardingCompleted: true,
      themeMode: "LIGHT",
      fontScale: "NORMAL",
      reducedMotion: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.doc(`users/${ALICE_UID}`).get());
  await assertFails(
    bobDb.doc(`users/${ALICE_UID}`).update({
      displayName: "Hijacked",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(aliceDb.collection("users").get());
});

test("Medicines: owner CRUD, list, optional notes omission, validation bounds, cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastTime(10000);

  // Valid create without optional notes
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/medicines/med_1`).set({
      userId: ALICE_UID,
      name: "Omega-3 Fish Oil",
      dosage: "1000 mg",
      hour: 8,
      minute: 30,
      mealInstruction: "WITH_FOOD",
      reminderEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid create with notes
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/medicines/med_2`).set({
      userId: ALICE_UID,
      name: "Magnesium",
      dosage: "200 mg",
      hour: 21,
      minute: 0,
      mealInstruction: "BEFORE_FOOD",
      reminderEnabled: true,
      notes: "Take with a full glass of water",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid list matching Kotlin repository query
  await assertSucceeds(
    aliceDb.collection(`users/${ALICE_UID}/medicines`).orderBy("hour").orderBy("minute").get()
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/medicines/med_1`).update({
      dosage: "1200 mg",
      reminderEnabled: false,
      updatedAt: pastTime(1000),
    })
  );

  // Reject @DocumentId `id` inside payload
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/medicines/med_bad_id`).set({
      id: "med_bad_id",
      userId: ALICE_UID,
      name: "Aspirin",
      dosage: "81 mg",
      hour: 9,
      minute: 0,
      mealInstruction: "AFTER_FOOD",
      reminderEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject out-of-range hour
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/medicines/med_bad_hour`).set({
      userId: ALICE_UID,
      name: "Zinc",
      dosage: "15 mg",
      hour: 25,
      minute: 0,
      mealInstruction: "ANY_TIME",
      reminderEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.collection(`users/${ALICE_UID}/medicines`).get());
  await assertFails(bobDb.doc(`users/${ALICE_UID}/medicines/med_1`).delete());

  // Owner delete succeeds
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/medicines/med_2`).delete());
});

test("DoseLogs: owner create/list/delete, update denied, date format enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/doseLogs/2026-12-24_med_1`).set({
      userId: ALICE_UID,
      medicineId: "med_1",
      dateKey: "2026-12-24",
      takenAt: pastTime(2000),
    })
  );

  // Query aligned with Kotlin repo
  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/doseLogs`)
      .where("dateKey", "==", "2026-12-24")
      .get()
  );

  // Update disallowed
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/doseLogs/2026-12-24_med_1`).update({
      dateKey: "2026-12-25",
    })
  );

  // Invalid date format denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/doseLogs/bad_date_med_1`).set({
      userId: ALICE_UID,
      medicineId: "med_1",
      dateKey: "12-24-2026",
      takenAt: pastTime(2000),
    })
  );

  // Cross-user list denied
  await assertFails(bobDb.collection(`users/${ALICE_UID}/doseLogs`).get());

  // Owner delete (undo mark taken) succeeds
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/doseLogs/2026-12-24_med_1`).delete());
});

test("ChatMessages: owner create/list/delete, update denied, enum and size checks", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/chatMessages/msg_1`).set({
      userId: ALICE_UID,
      assistantType: "HEALTH_INFO",
      role: "USER",
      text: "What does HDL cholesterol mean?",
      createdAt: pastTime(2000),
    })
  );

  await assertSucceeds(
    aliceDb
      .collection(`users/${ALICE_UID}/chatMessages`)
      .where("assistantType", "==", "HEALTH_INFO")
      .orderBy("createdAt")
      .get()
  );

  // Invalid assistantType denied
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/chatMessages/msg_bad`).set({
      userId: ALICE_UID,
      assistantType: "UNKNOWN_BOT",
      role: "USER",
      text: "Hello",
      createdAt: pastTime(2000),
    })
  );

  // Cross-user read denied
  await assertFails(bobDb.collection(`users/${ALICE_UID}/chatMessages`).get());

  // Update disallowed
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/chatMessages/msg_1`).update({
      text: "Tampered",
    })
  );

  // Owner clear chat message succeeds
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/chatMessages/msg_1`).delete());
});
