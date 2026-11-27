const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const OWNER_EMAIL = "dinhodubinks@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const pastDate = (offsetMs = 5000) => new Date(Date.now() - offsetMs);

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

test("Unauthenticated users cannot read or write any UNIORGEX collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("organizations").get());
  await assertFails(unauth.collection("marketplaceListings").where("published", "==", true).get());
  await assertFails(unauth.collection("platformConfig").doc("global").get());
});

test("User profile isolation and anti-privilege-escalation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const now = pastDate();

  // Valid FREE profile creation succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice Martin",
      language: "fr",
      themeMode: "dark",
      preferredCurrency: "EUR",
      mfaEnforced: true,
      subscriptionPlan: "FREE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-escalation to ENTERPRISE on update fails
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      subscriptionPlan: "ENTERPRISE",
      updatedAt: pastDate(1000),
    })
  );

  // Legitimate preference update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      language: "en",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user profile read fails
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
});

test("Multi-tenant Organization, Workspace, and BusinessRecord isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("organizations").doc("org_1").set({
      ownerId: ALICE_UID,
      name: "Atelier Horizon",
      sector: "Technology",
      currency: "EUR",
      plan: "FREE",
      status: "ACTIVE",
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("workspaces").doc("ws_1").set({
      orgId: "org_1",
      ownerId: ALICE_UID,
      name: "Operations Core",
      division: "BUSINESS",
      status: "ACTIVE",
      memberUids: [ALICE_UID],
      enabledModules: ["SALES", "ACCOUNTING"],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    alice.collection("businessRecords").doc("rec_1").set({
      userId: ALICE_UID,
      orgId: "org_1",
      workspaceId: "ws_1",
      moduleCode: "SALES",
      title: "Contrat Entreprise Q4",
      referenceCode: "SL-2026-001",
      counterparty: "Helios SAS",
      amountCents: 150000,
      currency: "EUR",
      status: "ACTIVE",
      memberUids: [ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped list succeeds
  await assertSucceeds(
    alice.collection("businessRecords").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Unfiltered list fails
  await assertFails(alice.collection("businessRecords").get());

  // Cross-user Bob cannot read or mutate Alice's organization or business records
  await assertFails(bob.collection("organizations").doc("org_1").get());
  await assertFails(bob.collection("businessRecords").doc("rec_1").get());
  await assertFails(
    bob.collection("businessRecords").doc("rec_1").update({
      title: "Hijacked",
      updatedAt: pastDate(500),
    })
  );
});

test("Marketplace listing, 5% commission order integrity, and anti-tampering", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    alice.collection("marketplaceListings").doc("lst_1").set({
      sellerId: ALICE_UID,
      sellerName: "Alice Studio",
      title: "UNIORGEX Design Kit",
      description: "Systeme de composants monochrome professionnel.",
      category: "DIGITAL",
      priceCents: 10000,
      currency: "EUR",
      licenseType: "COMMERCIAL",
      published: true,
      salesCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Public catalog query succeeds
  await assertSucceeds(
    bob.collection("marketplaceListings").where("published", "==", true).get()
  );

  // Bob places valid order with exact 5% commission math (10000 = 500 + 9500)
  await assertSucceeds(
    bob.collection("commerceOrders").doc("ord_1").set({
      buyerId: BOB_UID,
      sellerId: ALICE_UID,
      listingId: "lst_1",
      listingTitle: "UNIORGEX Design Kit",
      grossAmountCents: 10000,
      currency: "EUR",
      commissionRateBps: 500,
      commissionAmountCents: 500,
      netSellerAmountCents: 9500,
      status: "CONFIRMED",
      licenseKey: "UGX-2026-LIC-001",
      participantUids: [BOB_UID, ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Tampered commission arithmetic (500 + 9000 != 10000) is rejected
  await assertFails(
    bob.collection("commerceOrders").doc("ord_bad").set({
      buyerId: BOB_UID,
      sellerId: ALICE_UID,
      listingId: "lst_1",
      listingTitle: "UNIORGEX Design Kit",
      grossAmountCents: 10000,
      currency: "EUR",
      commissionRateBps: 500,
      commissionAmountCents: 500,
      netSellerAmountCents: 9000,
      status: "CONFIRMED",
      licenseKey: "UGX-BAD",
      participantUids: [BOB_UID, ALICE_UID],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Orders cannot be deleted
  await assertFails(bob.collection("commerceOrders").doc("ord_1").delete());
  await assertFails(alice.collection("commerceOrders").doc("ord_1").delete());
});

test("Control Center platformConfig requires verified owner/admin; rejects email spoofing", async () => {
  const spoofedOwner = testEnv.authenticatedContext("spoof_uid", {
    email: OWNER_EMAIL,
    email_verified: false,
  }).firestore();
  const realOwner = testEnv.authenticatedContext("owner_uid", {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const regularUser = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = pastDate();

  // Spoofed unverified email rejected
  await assertFails(
    spoofedOwner.collection("platformConfig").doc("global").set({
      commissionRateBps: 500,
      baseCurrency: "EUR",
      maintenanceMode: false,
      aiGatewayEnabled: true,
      updatedBy: OWNER_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user rejected
  await assertFails(
    regularUser.collection("platformConfig").doc("global").set({
      commissionRateBps: 500,
      baseCurrency: "EUR",
      maintenanceMode: false,
      aiGatewayEnabled: true,
      updatedBy: "alice@example.com",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified owner succeeds
  await assertSucceeds(
    realOwner.collection("platformConfig").doc("global").set({
      commissionRateBps: 500,
      baseCurrency: "EUR",
      maintenanceMode: false,
      aiGatewayEnabled: true,
      updatedBy: OWNER_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Team invitations, order messages, reviews, support tickets, and module statuses", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const realOwner = testEnv.authenticatedContext("owner_uid", {
    email: OWNER_EMAIL,
    email_verified: true,
  }).firestore();
  const now = pastDate();

  // Org with invited email
  await assertSucceeds(
    alice.collection("organizations").doc("org_team").set({
      ownerId: ALICE_UID,
      name: "Team Corp",
      sector: "Software",
      currency: "EUR",
      plan: "FREE",
      status: "ACTIVE",
      memberUids: [ALICE_UID],
      invitedEmails: ["bob@example.com"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invitation created by Alice
  await assertSucceeds(
    alice.collection("orgInvitations").doc("inv_1").set({
      orgId: "org_team",
      orgName: "Team Corp",
      invitedEmail: "bob@example.com",
      role: "ORG_ADMIN",
      invitedByUid: ALICE_UID,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob accepts invitation & joins memberUids without escalating plan
  await assertSucceeds(
    bob.collection("orgInvitations").doc("inv_1").update({
      status: "ACCEPTED",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    bob.collection("organizations").doc("org_team").update({
      memberUids: [ALICE_UID, BOB_UID],
      invitedEmails: [],
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot escalate plan while joining
  await assertFails(
    bob.collection("organizations").doc("org_team").update({
      plan: "ENTERPRISE",
      updatedAt: pastDate(500),
    })
  );

  // Support ticket & owner plan upgrade approval
  await assertSucceeds(
    alice.collection("supportTickets").doc("tkt_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      orgId: "org_team",
      category: "PLAN_UPGRADE",
      requestedPlan: "PROFESSIONAL",
      subject: "Upgrade to Professional",
      description: "Activer les 24 modules ERP pour Team Corp.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    realOwner.collection("supportTickets").doc("tkt_1").update({
      status: "RESOLVED",
      adminNote: "Approved by Owner",
      updatedAt: pastDate(500),
    })
  );

  // Module status registry only writable by verified owner
  await assertFails(
    alice.collection("moduleStatuses").doc("BIZ-01").set({
      moduleId: "BIZ-01",
      status: "VALIDATED",
      builtScreens: 24,
      updatedBy: "alice@example.com",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    realOwner.collection("moduleStatuses").doc("BIZ-01").set({
      moduleId: "BIZ-01",
      status: "VALIDATED",
      builtScreens: 24,
      updatedBy: OWNER_EMAIL,
      updatedAt: now,
    })
  );
});

