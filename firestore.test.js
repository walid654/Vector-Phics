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

function validDesignPayload(uid) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    title: "Lumina Tech Banner",
    presetName: "Instagram Post",
    widthPx: 1080,
    heightPx: 1080,
    activePageId: "page_1",
    pages: [
      {
        id: "page_1",
        name: "Page 1",
        backgroundColorHex: "#FFFFFF",
        elements: [],
      },
    ],
    elementCount: 0,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot list or create designs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("designs").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("designs").doc("design_1").set(validDesignPayload(ALICE_UID))
  );
});

test("Authenticated user can create, list, update, and delete own design", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const designRef = aliceDb.collection("users").doc(ALICE_UID).collection("designs").doc("design_1");

  await assertSucceeds(designRef.set(validDesignPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("designs").get());
  await assertSucceeds(
    designRef.update({
      title: "Updated Banner",
      elementCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(designRef.delete());
});

test("Authenticated user cannot read, write, or list another user's designs", async () => {
  const now = new Date(Date.now() - 1000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(BOB_UID).collection("designs").doc("bob_design").set({
      userId: BOB_UID,
      title: "Bob Private",
      presetName: "Poster",
      widthPx: 1800,
      heightPx: 2400,
      activePageId: "page_1",
      pages: [{ id: "page_1", name: "Page 1", backgroundColorHex: "#FFFFFF", elements: [] }],
      elementCount: 0,
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("designs").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("designs").doc("bob_design").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("designs").doc("bob_design").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Shadow update with ghost field or spoofed userId fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const designRef = aliceDb.collection("users").doc(ALICE_UID).collection("designs").doc("design_shadow");

  await assertFails(
    designRef.set({
      ...validDesignPayload(ALICE_UID),
      isAdmin: true,
    })
  );

  await assertFails(
    designRef.set(validDesignPayload(BOB_UID))
  );
});

test("Invalid dimensions or empty title fails validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const designRef = aliceDb.collection("users").doc(ALICE_UID).collection("designs").doc("design_bad");

  await assertFails(
    designRef.set({
      ...validDesignPayload(ALICE_UID),
      widthPx: 10,
    })
  );

  await assertFails(
    designRef.set({
      ...validDesignPayload(ALICE_UID),
      title: "",
    })
  );
});
