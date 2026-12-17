const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_scholar_01";
const BOB_UID = "bob_scholar_02";
const ADMIN_UID = "admin_curator_01";
const ADMIN_EMAIL = "mahatabmahine@gmail.com";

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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("courses").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("enrollments").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
});

test("UserProfile: owner create/update succeeds; cross-user, ghost field, and future timestamp fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Nadia Rahman",
      academicTrack: "HSC",
      targetExam: "BUET Admission 2027",
      dailyGoalMinutes: 90,
      streakDays: 3,
      totalMinutesStudied: 120,
      darkThemeMode: "SYSTEM",
      notificationsEnabled: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalMinutes: 120,
      totalMinutesStudied: 165,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hijacked" }));

  // Ghost field / Shadow update fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp fails
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      academicTrack: "SSC",
      targetExam: "Dhaka Board",
      dailyGoalMinutes: 60,
      streakDays: 0,
      totalMinutesStudied: 0,
      darkThemeMode: "LIGHT",
      notificationsEnabled: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("CourseEnrollment: owner enrolls and updates progress; cross-user and immutable enrolledAt fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const enrolledAt = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("hsc_physics_01").set({
      userId: ALICE_UID,
      courseId: "hsc_physics_01",
      courseTitle: "HSC Physics I: Mechanics & Waves",
      paymentMethod: "BKASH",
      amountPaidBdt: 1250,
      receiptCode: "EMB-BK-88421",
      completedLessonIds: [],
      progressPercent: 0,
      enrolledAt: enrolledAt,
      updatedAt: enrolledAt,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("hsc_physics_01").update({
      completedLessonIds: ["les_1"],
      progressPercent: 25,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot tamper payment receipt after enrollment
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("hsc_physics_01").update({
      amountPaidBdt: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("enrollments").get());
});

test("StudyNotes and QuizAttempts: owner isolation and immutability of quizAttempts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      courseId: "hsc_physics_01",
      courseTitle: "HSC Physics I",
      title: "Simple Harmonic Motion Phase",
      body: "v = omega * sqrt(A^2 - x^2). Max velocity at equilibrium.",
      tag: "Formula",
      pinned: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      pinned: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").set({
      userId: ALICE_UID,
      courseId: "hsc_physics_01",
      courseTitle: "HSC Physics I",
      score: 80,
      correctCount: 4,
      totalQuestions: 5,
      durationSeconds: 145,
      createdAt: now,
    })
  );

  // Quiz attempts are immutable
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").update({
      score: 100,
    })
  );

  // Bob cannot list Alice's notes or quizAttempts
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
});

test("CatalogCourses: admin creates/updates; students query published only; email spoof rejected", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const spoofedAdminDb = testEnv.authenticatedContext(BOB_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 3000);

  // Unverified email spoof rejected
  await assertFails(
    spoofedAdminDb.collection("courses").doc("course_spoof").set({
      title: "Spoof Course",
      subtitle: "Should fail",
      discipline: "PHYSICS",
      track: "HSC",
      instructorName: "Mallory",
      instructorTitle: "None",
      feeBdt: 0,
      status: "published",
      lessonCount: 4,
      durationHours: 10,
      summary: "Should fail due to unverified email.",
      createdBy: BOB_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student cannot create courses
  await assertFails(
    studentDb.collection("courses").doc("course_stu").set({
      title: "Student Course",
      subtitle: "Should fail",
      discipline: "PHYSICS",
      track: "HSC",
      instructorName: "Alice",
      instructorTitle: "Student",
      feeBdt: 0,
      status: "published",
      lessonCount: 4,
      durationHours: 10,
      summary: "Should fail because Alice is not admin.",
      createdBy: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin creates published and draft courses
  await assertSucceeds(
    adminDb.collection("courses").doc("course_live_1").set({
      title: "BUET Mechanics Intensive",
      subtitle: "Rotational Dynamics & Gravitation",
      discipline: "PHYSICS",
      track: "ADMISSION",
      instructorName: "Dr. Farhan Chowdhury",
      instructorTitle: "Dept. of Physics, Dhaka",
      feeBdt: 1500,
      status: "published",
      lessonCount: 8,
      durationHours: 24,
      summary: "Deep problem-solving studio covering rigid body dynamics and orbital mechanics.",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("courses").doc("course_draft_1").set({
      title: "Organic Synthesis Draft",
      subtitle: "Reaction Mechanisms",
      discipline: "BIOLOGY",
      track: "HSC",
      instructorName: "Tasnim Akter",
      instructorTitle: "Senior Lecturer",
      feeBdt: 900,
      status: "draft",
      lessonCount: 6,
      durationHours: 18,
      summary: "Upcoming draft module for HSC Chemistry and Biochemistry.",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student filtered query for published succeeds
  await assertSucceeds(
    studentDb.collection("courses").where("status", "==", "published").get()
  );

  // Student unfiltered query fails because draft document exists and rules are not filters
  await assertFails(studentDb.collection("courses").get());

  // Admin can list all courses including drafts
  await assertSucceeds(adminDb.collection("courses").get());
});
