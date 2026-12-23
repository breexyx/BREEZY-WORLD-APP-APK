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
const ADMIN_UID = "admin_breezy_1";
const ADMIN_EMAIL = "aissa25cheddad@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function futureTime(msAhead = 60000) {
  return new Date(Date.now() + msAhead);
}

function validVideoPayload(creatorId, status = "PENDING", overrides = {}) {
  const ts = pastTime(5000);
  return {
    creatorId,
    creatorUsername: "NeonKid",
    creatorAvatarPreset: "neon",
    title: "Algiers Night Glitch Edit",
    description: "Cyberpunk cut from the rooftop studio.",
    category: "CYBERPUNK",
    videoSourceType: "REMOTE_URL",
    videoUri: "https://example.com/edit.mp4",
    thumbnailPreset: "neon",
    durationLabel: "00:42",
    status,
    likesCount: 0,
    createdAt: ts,
    updatedAt: ts,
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

test("Public visitors can browse APPROVED videos and publicProfiles, NOT private users, pending videos, or writes", async () => {
  const ts = pastTime(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceNeon",
      displayName: "Alice",
      role: "USER",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceNeon",
      displayName: "Alice",
      bio: "Creator",
      avatarPreset: "neon",
      updatedAt: ts,
    });
    await db
      .collection("videos")
      .doc("vid_public_approved")
      .set(validVideoPayload(ALICE_UID, "APPROVED"));
    await db
      .collection("videos")
      .doc("vid_hidden_pending")
      .set(validVideoPayload(ALICE_UID, "PENDING"));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();

  // Allowed public reads
  await assertSucceeds(
    unauthDb.collection("videos").where("status", "==", "APPROVED").get()
  );
  await assertSucceeds(
    unauthDb.collection("videos").doc("vid_public_approved").get()
  );
  await assertSucceeds(unauthDb.collection("publicProfiles").get());
  await assertSucceeds(
    unauthDb.collection("publicProfiles").doc(ALICE_UID).get()
  );

  // Denied private reads & writes
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("videos").get());
  await assertFails(
    unauthDb.collection("videos").doc("vid_hidden_pending").get()
  );
  await assertFails(
    unauthDb.collection("videos").doc("vid_guest").set(validVideoPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("publicProfiles").doc("guest").set({
      userId: "guest",
      username: "GuestHack",
      updatedAt: ts,
    })
  );
});

test("Public profile write isolation prevents editing others or injecting role fields", async () => {
  const ts = pastTime(3000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Alice cannot inject privileged role into publicProfiles
  await assertFails(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceNeon",
      role: "ADMIN",
      updatedAt: ts,
    })
  );

  // Alice creates valid public profile
  await assertSucceeds(
    aliceDb.collection("publicProfiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceNeon",
      displayName: "Alice",
      bio: "Algiers edits",
      avatarPreset: "neon",
      updatedAt: ts,
    })
  );

  // Bob cannot update or delete Alice's public profile
  await assertFails(
    bobDb.collection("publicProfiles").doc(ALICE_UID).update({
      username: "Hacked",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(bobDb.collection("publicProfiles").doc(ALICE_UID).delete());
});

test("User profile isolation, creation, update, and role escalation denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastTime(5000);

  // Regular user cannot self-assign ADMIN role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "Alice",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid USER profile creation with displayName
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceNeon",
      displayName: "Alice From Algiers",
      bio: "Glitch editor",
      avatarPreset: "neon",
      role: "USER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read or mutate Alice's private profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      username: "Hacked",
      updatedAt: pastTime(1000),
    })
  );

  // Alice can update allowed fields including displayName
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "AliceV2",
      displayName: "Alice Neo",
      avatarPreset: "arcade",
      updatedAt: pastTime(1000),
    })
  );

  // Overlong displayName (> 50 chars) must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "A".repeat(51),
      updatedAt: pastTime(800),
    })
  );

  // Alice cannot escalate role or mutate createdAt or add ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastTime(500),
    })
  );
});

test("Only verified admin can list and delete other user profiles", async () => {
  const ts = pastTime(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "AliceNeon",
      displayName: "Alice",
      role: "USER",
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      username: "BobCyber",
      displayName: "Bob",
      role: "USER",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  // Regular user cannot list all users or delete Bob
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).delete());

  // Verified admin can list and delete user profiles
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(adminDb.collection("users").doc(BOB_UID).delete());
});

test("Regular users can only submit PENDING videos and cannot self-approve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertFails(
    aliceDb
      .collection("videos")
      .doc("vid_cheat")
      .set(validVideoPayload(ALICE_UID, "APPROVED"))
  );

  await assertFails(
    aliceDb
      .collection("videos")
      .doc("vid_id_field")
      .set(validVideoPayload(ALICE_UID, "PENDING", { id: "vid_id_field" }))
  );

  await assertFails(
    aliceDb
      .collection("videos")
      .doc("vid_future")
      .set(validVideoPayload(ALICE_UID, "PENDING", { createdAt: futureTime() }))
  );

  await assertSucceeds(
    aliceDb
      .collection("videos")
      .doc("vid_pending_1")
      .set(validVideoPayload(ALICE_UID, "PENDING"))
  );

  await assertFails(
    aliceDb.collection("videos").doc("vid_pending_1").update({
      status: "APPROVED",
      updatedAt: pastTime(1000),
    })
  );
});

test("Admin email spoofing rejected; verified admin can moderate and list all", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("videos")
      .doc("vid_mod_1")
      .set(validVideoPayload(ALICE_UID, "PENDING"));
  });

  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofDb.collection("videos").get());
  await assertFails(
    spoofDb.collection("videos").doc("vid_mod_1").update({
      status: "APPROVED",
      reviewedBy: "spoof_uid",
      updatedAt: pastTime(1000),
    })
  );

  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  await assertSucceeds(adminDb.collection("videos").get());
  await assertSucceeds(
    adminDb.collection("videos").doc("vid_mod_1").update({
      status: "APPROVED",
      moderationNote: "Welcome to BREEZY WORLD!",
      reviewedBy: ADMIN_UID,
      updatedAt: pastTime(1000),
    })
  );
});

test("Query alignment: public sees APPROVED only, creator sees own, unfiltered fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("videos")
      .doc("vid_approved")
      .set(validVideoPayload(ALICE_UID, "APPROVED"));
    await db
      .collection("videos")
      .doc("vid_private_pending")
      .set(validVideoPayload(ALICE_UID, "PENDING"));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    bobDb.collection("videos").where("status", "==", "APPROVED").get()
  );
  await assertFails(bobDb.collection("videos").get());
  await assertFails(
    bobDb.collection("videos").doc("vid_private_pending").get()
  );
  await assertSucceeds(
    aliceDb.collection("videos").where("creatorId", "==", ALICE_UID).get()
  );
});

test("Atomic likes succeed only in batch on APPROVED videos", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("videos")
      .doc("vid_like_1")
      .set(validVideoPayload(ALICE_UID, "APPROVED"));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertFails(
    bobDb.collection("videos").doc("vid_like_1").update({
      likesCount: 1,
      updatedAt: pastTime(1000),
    })
  );

  const batch = bobDb.batch();
  batch.set(
    bobDb
      .collection("videos")
      .doc("vid_like_1")
      .collection("likes")
      .doc(BOB_UID),
    { userId: BOB_UID, createdAt: pastTime(1000) }
  );
  batch.update(bobDb.collection("videos").doc("vid_like_1"), {
    likesCount: 1,
    updatedAt: pastTime(1000),
  });
  await assertSucceeds(batch.commit());

  const unlikeBatch = bobDb.batch();
  unlikeBatch.delete(
    bobDb
      .collection("videos")
      .doc("vid_like_1")
      .collection("likes")
      .doc(BOB_UID)
  );
  unlikeBatch.update(bobDb.collection("videos").doc("vid_like_1"), {
    likesCount: 0,
    updatedAt: pastTime(500),
  });
  await assertSucceeds(unlikeBatch.commit());
});
