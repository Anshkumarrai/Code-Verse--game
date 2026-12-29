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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Ansh Player",
    email: "player@example.com",
    gamerTag: "MoonSeeker",
    wishlistActive: true,
    preferredEdition: "STANDARD",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validPreorder(uid, edition, amount, ts) {
  return {
    userId: uid,
    gameSlug: "lost-half-moon-of-shiv",
    edition,
    amountInr: amount,
    upiId: "anshkumarrair-1@okaxis",
    mandateRef: "LHMS-ORD-1024",
    mandateFrequency: "ONE_TIME",
    status: "AWAITING_PAYMENT",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("library").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("preorders").get());
});

test("Owner can create and partially update profile; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gamerTag: "TridentKnight",
      preferredEdition: "DELUXE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read and update
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ gamerTag: "Hijacked" }));

  // Reject listing root users collection
  await assertFails(aliceDb.collection("users").get());

  // Reject shadow/ghost field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID, ts),
      role: "admin",
    })
  );
});

test("Library subcollection enforces ownership, status allowlist, and empty list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Empty list query succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("library").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("library").get());

  // Create valid library entry (no @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("lost-half-moon-of-shiv").set({
      userId: ALICE_UID,
      gameSlug: "lost-half-moon-of-shiv",
      title: "Lost Half Moon of Shiv",
      edition: "STANDARD",
      status: "WISHLISTED",
      favoriteFlag: true,
      hoursPlayed: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject self-setting PREORDERED directly from client
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("lhms-hack").set({
      userId: ALICE_UID,
      gameSlug: "lost-half-moon-of-shiv",
      title: "Lost Half Moon of Shiv",
      edition: "DELUXE",
      status: "PREORDERED",
      favoriteFlag: false,
      hoursPlayed: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update toggling favorite and notes succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("lost-half-moon-of-shiv").update({
      favoriteFlag: false,
      notes: "Waiting for release trailer!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("library").doc("lost-half-moon-of-shiv").update({
      favoriteFlag: true,
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Preorder mandates lock pricing, payee UPI ID, and prevent self-confirmation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Valid Standard (676.94) and Deluxe (1206.24) orders
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_std_1")
      .set(validPreorder(ALICE_UID, "STANDARD", 676.94, ts))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_dlx_1")
      .set(validPreorder(ALICE_UID, "DELUXE", 1206.24, ts))
  );

  // Reject tampered price
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_tamper_price")
      .set(validPreorder(ALICE_UID, "DELUXE", 1.0, ts))
  );

  // Reject spoofed UPI ID
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_tamper_upi").set({
      ...validPreorder(ALICE_UID, "STANDARD", 676.94, ts),
      upiId: "attacker@okaxis",
    })
  );

  // Reject direct self-confirmation on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_self_confirm").set({
      ...validPreorder(ALICE_UID, "STANDARD", 676.94, ts),
      status: "CONFIRMED",
    })
  );

  // Valid UTR verification submission succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_std_1").update({
      utrReference: "436198204512",
      status: "VERIFICATION_SUBMITTED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject self-confirm on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_std_1").update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cancel awaiting payment order succeeds, then terminal lock blocks further updates
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_dlx_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_dlx_1").update({
      utrReference: "123456789012",
      status: "VERIFICATION_SUBMITTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delete is forbidden on preorder audit records
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("preorders").doc("ord_std_1").delete()
  );
});
