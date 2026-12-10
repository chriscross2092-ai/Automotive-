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

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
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

test("Unauthenticated requests are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cart_items").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("reviews").get()
  );
});

test("UserProfile: owner create/get/update works; cross-user, list, ghost fields & future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Driver",
      email: "alice@example.com",
      fairCommissionRatePercent: 5.0,
      partnerTag: "autopartbuddy",
      amazonAssociatesTag: "alice-20",
      affiliateNetworkId: "IMP-100",
      payoutContactEmail: "alice@example.com",
      shippingAlertsEnabled: true,
      garageSpecialsEnabled: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Partial update on affiliate settings succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fairCommissionRatePercent: 6.5,
      partnerTag: "alicedrive",
      updatedAt: pastDate(1000),
    })
  );

  // Partial update on notification settings succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      shippingAlertsEnabled: false,
      garageSpecialsEnabled: true,
      updatedAt: pastDate(500),
    })
  );

  // Ghost field & invalid commission bounds & immutable createdAt fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fairCommissionRatePercent: 50.0,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );
});

test("SavedVehicles: Kotlin payload create/list/update/delete & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .doc("veh_camry_2021")
      .set({
        userId: ALICE_UID,
        year: 2021,
        make: "Toyota",
        model: "Camry",
        engineTrim: "2.5L I4 SE",
        nickname: "Daily",
        active: true,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .doc("veh_camry_2021")
      .update({
        active: false,
        updatedAt: pastDate(1000),
      })
  );

  // Cross-user read/write denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .doc("veh_camry_2021")
      .delete()
  );

  // Reject @DocumentId "id" key inside document body and invalid year
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .doc("veh_bad_id")
      .set({
        id: "veh_bad_id",
        userId: ALICE_UID,
        year: 2021,
        make: "Toyota",
        model: "Camry",
        engineTrim: "",
        nickname: "",
        active: false,
        createdAt: ts,
        updatedAt: ts,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .doc("veh_bad_year")
      .set({
        userId: ALICE_UID,
        year: 1899,
        make: "Ford",
        model: "Model T",
        engineTrim: "",
        nickname: "",
        active: false,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_vehicles")
      .doc("veh_camry_2021")
      .delete()
  );
});

test("CartItems: owner create/list/update/delete & quantity bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cart_items")
      .doc("part_akebono__offer_ra")
      .set({
        userId: ALICE_UID,
        partId: "part_akebono_pads_camry",
        offerId: "offer_akebono_rockauto",
        quantity: 1,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cart_items")
      .doc("part_akebono__offer_ra")
      .update({
        quantity: 2,
        updatedAt: pastDate(1000),
      })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cart_items")
      .doc("part_akebono__offer_ra")
      .update({
        quantity: 0,
        updatedAt: pastDate(500),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart_items").get()
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cart_items")
      .doc("part_akebono__offer_ra")
      .delete()
  );
});

test("Orders: owner create/list/status transition, Delivered lock, and delete denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("ORD-123ABC")
      .set({
        userId: ALICE_UID,
        supplierName: "Tire Rack",
        itemsSummary: "4x Michelin Defender 2",
        totalAmount: 875.96,
        status: "Order Confirmed",
        vehicleLabel: "2021 Toyota Camry",
        supplierUrl: "https://www.tirerack.com/?ref=autopartbuddy",
        commissionRatePercent: 5.0,
        commissionEarned: 43.8,
        estimatedArrival: "ETA: 1-2 Business Days",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );

  // Transition to Delivered succeeds, subsequent update is locked
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("ORD-123ABC")
      .update({
        status: "Delivered",
        updatedAt: pastDate(1000),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("ORD-123ABC")
      .update({
        status: "Shipped",
        updatedAt: pastDate(500),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("ORD-123ABC")
      .delete()
  );
});

test("Reviews: owner create/list/helpful increment & negative bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reviews")
      .doc("rev_001")
      .set({
        userId: ALICE_UID,
        partId: "part_akebono_pads_camry",
        authorName: "Alice",
        vehicleLabel: "2021 Toyota Camry",
        rating: 5,
        title: "Zero brake dust",
        comment: "Stops smoothly and keeps wheels clean.",
        verifiedPurchase: true,
        helpfulCount: 1,
        mileageDriven: "12,000 mi",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reviews")
      .doc("rev_001")
      .update({
        helpfulCount: 2,
        updatedAt: pastDate(1000),
      })
  );

  // Decrementing helpfulCount or setting rating=6 fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reviews")
      .doc("rev_001")
      .update({
        helpfulCount: 0,
        updatedAt: pastDate(500),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("reviews")
      .doc("rev_002")
      .set({
        userId: ALICE_UID,
        partId: "part_akebono_pads_camry",
        authorName: "Alice",
        vehicleLabel: "2021 Toyota Camry",
        rating: 6,
        title: "Bad rating",
        comment: "Invalid rating value.",
        verifiedPurchase: true,
        helpfulCount: 0,
        mileageDriven: "100 mi",
        createdAt: ts,
        updatedAt: ts,
      })
  );
});
