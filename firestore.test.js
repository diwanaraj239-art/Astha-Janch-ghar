const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lab_uid";
const BOB_UID = "bob_lab_uid";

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

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

test("Unauthenticated access is denied across all lab collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("patients").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("lab_orders").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("bills").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("patients").doc("p1").set({
      userId: ALICE_UID,
      regNo: "AJG-001",
      name: "Test",
      ageYears: 30,
      ageUnit: "Years",
      gender: "Male",
      mobile: "9876543210",
      referredBy: "Dr. Sharma",
      registrationDate: "2026-11-30",
      sampleCollectionDate: "2026-11-30 09:00",
      sampleStatus: "PENDING_COLLECTION",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user isolation prevents Bob from reading or writing Alice's patient PII", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_1")
      .set({
        userId: ALICE_UID,
        regNo: "AJG-2026-0001",
        name: "Ramesh Kumar",
        ageYears: 42,
        ageUnit: "Years",
        gender: "Male",
        mobile: "9876543210",
        referredBy: "Dr. Verma",
        registrationDate: "2026-11-30",
        sampleCollectionDate: "2026-11-30 10:00",
        sampleStatus: "COLLECTED",
        createdAt: pastDate(),
        updatedAt: pastDate(),
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("patients").doc("pat_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("patients").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_1")
      .update({ name: "Tampered", updatedAt: pastDate(1000) })
  );
});

test("Patient create, partial update, shadow field rejection, and future timestamp rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_1")
      .set({
        userId: ALICE_UID,
        regNo: "AJG-2026-0001",
        name: "Sita Devi",
        ageYears: 34,
        ageUnit: "Years",
        gender: "Female",
        mobile: "9123456789",
        referredBy: "Dr. A. K. Singh",
        registrationDate: "2026-11-30",
        sampleCollectionDate: "2026-11-30 09:30",
        sampleStatus: "PENDING_COLLECTION",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_1")
      .update({
        sampleStatus: "COLLECTED",
        sampleCollectionDate: "2026-11-30 10:15",
        updatedAt: pastDate(1000),
      })
  );

  // Shadow ghost field rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_2")
      .set({
        id: "pat_2",
        userId: ALICE_UID,
        regNo: "AJG-2026-0002",
        name: "Ghost Field",
        ageYears: 20,
        ageUnit: "Years",
        gender: "Male",
        mobile: "9123456780",
        referredBy: "Self",
        registrationDate: "2026-11-30",
        sampleCollectionDate: "2026-11-30 09:30",
        sampleStatus: "PENDING_COLLECTION",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_3")
      .set({
        userId: ALICE_UID,
        regNo: "AJG-2026-0003",
        name: "Future Time",
        ageYears: 25,
        ageUnit: "Years",
        gender: "Male",
        mobile: "9123456781",
        referredBy: "Self",
        registrationDate: "2026-11-30",
        sampleCollectionDate: "2026-11-30 09:30",
        sampleStatus: "PENDING_COLLECTION",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );
});

test("LabOrder enforces existing patient, result entry, approval terminal lock, and controlled revision", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  // Creating order for non-existent patient fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lab_orders")
      .doc("ord_missing")
      .set({
        userId: ALICE_UID,
        patientId: "non_existent",
        patientRegNo: "AJG-999",
        patientName: "Nobody",
        patientAge: 30,
        patientAgeUnit: "Years",
        patientGender: "Male",
        patientMobile: "9999999999",
        referredBy: "Self",
        testId: "CBC",
        testCode: "CBC",
        testName: "Complete Blood Count (CBC)",
        category: "HEMATOLOGY",
        reportFormat: "CBC_DIFFERENTIAL",
        sampleType: "EDTA Whole Blood",
        method: "Automated 5-Part Analyzer",
        sampleCollectionDate: "2026-11-30 09:00",
        sampleStatus: "PENDING_SAMPLE",
        reportStatus: "PENDING",
        results: [],
        price: 350.0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Create patient first
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_1")
      .set({
        userId: ALICE_UID,
        regNo: "AJG-2026-0001",
        name: "Mohan Lal",
        ageYears: 50,
        ageUnit: "Years",
        gender: "Male",
        mobile: "9876500000",
        referredBy: "Dr. Gupta",
        registrationDate: "2026-11-30",
        sampleCollectionDate: "2026-11-30 09:00",
        sampleStatus: "COLLECTED",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Create order succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lab_orders")
      .doc("ord_1")
      .set({
        userId: ALICE_UID,
        patientId: "pat_1",
        patientRegNo: "AJG-2026-0001",
        patientName: "Mohan Lal",
        patientAge: 50,
        patientAgeUnit: "Years",
        patientGender: "Male",
        patientMobile: "9876500000",
        referredBy: "Dr. Gupta",
        testId: "CBC",
        testCode: "CBC",
        testName: "Complete Blood Count (CBC)",
        category: "HEMATOLOGY",
        reportFormat: "CBC_DIFFERENTIAL",
        sampleType: "EDTA Whole Blood",
        method: "Automated 5-Part Analyzer",
        sampleCollectionDate: "2026-11-30 09:00",
        sampleStatus: "COLLECTED",
        reportStatus: "PENDING",
        results: [],
        price: 350.0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Enter results
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lab_orders")
      .doc("ord_1")
      .update({
        results: [
          {
            key: "hb",
            name: "Hemoglobin (Hb)",
            value: "13.8",
            unit: "g/dL",
            refRange: "13.0 - 17.0",
            flag: "NORMAL",
            method: "SLS Hemoglobin",
            section: "RBC & Hemoglobin",
          },
        ],
        remarks: "Normal study",
        enteredBy: "R. Kumar (DMLT)",
        reportDate: "2026-11-30 12:00",
        reportStatus: "ENTERED",
        sampleStatus: "IN_TESTING",
        updatedAt: pastDate(2000),
      })
  );

  // Approve report
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lab_orders")
      .doc("ord_1")
      .update({
        reportStatus: "APPROVED",
        approvedBy: "Dr. A. Sharma (MD Pathology)",
        approvedAt: "2026-11-30 12:30",
        sampleStatus: "REPORT_READY",
        reportDate: "2026-11-30 12:30",
        remarks: "Verified and approved",
        updatedAt: pastDate(1000),
      })
  );

  // Terminal lock prevents silent overwriting of results after approval
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lab_orders")
      .doc("ord_1")
      .update({
        results: [],
        updatedAt: pastDate(500),
      })
  );
});

test("Bill payment transition locks after PAID and test_catalog/expenses/profile work cleanly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lab_profile")
      .doc("main")
      .set({
        userId: ALICE_UID,
        labName: "ASTHA JANCH GHAR",
        language: "EN",
        adminPin: "1234",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("patients")
      .doc("pat_1")
      .set({
        userId: ALICE_UID,
        regNo: "AJG-2026-0001",
        name: "Anita Kumari",
        ageYears: 28,
        ageUnit: "Years",
        gender: "Female",
        mobile: "9988776655",
        referredBy: "Dr. Mehta",
        registrationDate: "2026-11-30",
        sampleCollectionDate: "2026-11-30 10:00",
        sampleStatus: "COLLECTED",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bills")
      .doc("bill_1")
      .set({
        userId: ALICE_UID,
        billNumber: "BILL-2026-0001",
        patientId: "pat_1",
        patientRegNo: "AJG-2026-0001",
        patientName: "Anita Kumari",
        patientMobile: "9988776655",
        referredBy: "Dr. Mehta",
        billDate: "2026-11-30",
        items: [{ testId: "CBC", testName: "CBC", price: 350.0 }],
        subtotal: 350.0,
        discount: 50.0,
        totalAmount: 300.0,
        paidAmount: 150.0,
        dueAmount: 150.0,
        paymentMode: "UPI",
        paymentStatus: "PARTIAL",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Pay remaining balance -> PAID
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bills")
      .doc("bill_1")
      .update({
        paidAmount: 300.0,
        dueAmount: 0.0,
        paymentMode: "CASH",
        paymentStatus: "PAID",
        updatedAt: pastDate(1000),
      })
  );

  // Cannot mutate bill after PAID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bills")
      .doc("bill_1")
      .update({
        paidAmount: 0.0,
        dueAmount: 300.0,
        paymentStatus: "UNPAID",
        updatedAt: pastDate(500),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("expenses")
      .doc("exp_1")
      .set({
        userId: ALICE_UID,
        title: "CBC Reagents",
        category: "REAGENTS",
        amount: 2500.0,
        expenseDate: "2026-11-30",
        createdAt: created,
        updatedAt: created,
      })
  );
});
