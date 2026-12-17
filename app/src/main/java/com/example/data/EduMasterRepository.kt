package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class EduMasterRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserProfileExists(
        userId: String,
        displayName: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "EduMaster Scholar" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "academicTrack" to AcademicTrack.HSC.code,
                    "targetExam" to "HSC Board & Admission",
                    "dailyGoalMinutes" to 90,
                    "streakDays" to 1,
                    "totalMinutesStudied" to 0,
                    "darkThemeMode" to ThemeMode.SYSTEM.code,
                    "notificationsEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        academicTrack: AcademicTrack,
        targetExam: String,
        dailyGoalMinutes: Int,
        darkThemeMode: ThemeMode,
        notificationsEnabled: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val cleanName = displayName.trim().take(80)
            val cleanExam = targetExam.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            require(cleanExam.isNotEmpty()) { "Target exam cannot be empty." }
            val safeGoal = dailyGoalMinutes.coerceIn(15, 480)
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "academicTrack" to academicTrack.code,
                    "targetExam" to cleanExam,
                    "dailyGoalMinutes" to safeGoal,
                    "darkThemeMode" to darkThemeMode.code,
                    "notificationsEnabled" to notificationsEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addStudiedMinutes(userId: String, minutes: Int): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeMinutes = minutes.coerceIn(1, 240)
            db.collection("users").document(uid).update(
                mapOf(
                    "totalMinutesStudied" to FieldValue.increment(safeMinutes.toLong()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeEnrollments(userId: String): Flow<List<CourseEnrollment>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/enrollments"
        emitAll(
            db.collection("users").document(uid).collection("enrollments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CourseEnrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.enrolledAt ?: com.google.firebase.Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun enrollInCourse(
        userId: String,
        course: CourseBundle,
        paymentMethod: PaymentMethod
    ): Result<String> {
        val safeCourseId = course.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        val docPath = "users/$userId/enrollments/$safeCourseId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(safeCourseId.isNotBlank()) { "Invalid course ID" }
            val receiptCode = "EMB-${paymentMethod.code.take(2)}-${Random.nextInt(10000, 99999)}"
            val amount = if (paymentMethod == PaymentMethod.FREE_SCHOLARSHIP) 0 else course.feeBdt.coerceIn(0, 100000)
            val payload = mapOf(
                "userId" to uid,
                "courseId" to safeCourseId,
                "courseTitle" to course.title.take(120),
                "paymentMethod" to paymentMethod.code,
                "amountPaidBdt" to amount,
                "receiptCode" to receiptCode,
                "completedLessonIds" to emptyList<String>(),
                "progressPercent" to 0,
                "enrolledAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("enrollments").document(safeCourseId)
                .set(payload)
                .await()
            Result.success(receiptCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonCompletion(
        userId: String,
        course: CourseBundle,
        lessonId: String,
        currentCompletedIds: List<String>
    ): Result<Boolean> {
        val safeCourseId = course.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        val docPath = "users/$userId/enrollments/$safeCourseId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
                .collection("enrollments").document(safeCourseId)
            val nowCompleted = if (lessonId in currentCompletedIds) {
                currentCompletedIds - lessonId
            } else {
                (currentCompletedIds + lessonId).distinct().take(50)
            }
            val totalLessons = course.lessons.size.coerceAtLeast(1)
            val percent = ((nowCompleted.size.toFloat() / totalLessons.toFloat()) * 100f)
                .toInt()
                .coerceIn(0, 100)

            val snap = docRef.get().await()
            if (!snap.exists()) {
                val receiptCode = "EMB-FR-${Random.nextInt(10000, 99999)}"
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "courseId" to safeCourseId,
                        "courseTitle" to course.title.take(120),
                        "paymentMethod" to PaymentMethod.FREE_SCHOLARSHIP.code,
                        "amountPaidBdt" to 0,
                        "receiptCode" to receiptCode,
                        "completedLessonIds" to nowCompleted,
                        "progressPercent" to percent,
                        "enrolledAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedLessonIds" to nowCompleted,
                        "progressPercent" to percent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(lessonId in nowCompleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeStudyNotes(userId: String): Flow<List<StudyNote>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/notes"
        emitAll(
            db.collection("users").document(uid).collection("notes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<StudyNote> { it.pinned }
                                .thenByDescending { it.updatedAt ?: it.createdAt ?: com.google.firebase.Timestamp(0, 0) }
                        )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addStudyNote(
        userId: String,
        courseId: String,
        courseTitle: String,
        title: String,
        body: String,
        tag: String,
        pinned: Boolean = false
    ): Result<Unit> {
        var docPath = "users/$userId/notes"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val cleanTitle = title.trim().take(120)
            val cleanBody = body.trim().take(2000)
            val cleanTag = tag.trim().ifEmpty { "Concept" }.take(40)
            require(cleanTitle.isNotEmpty() && cleanBody.isNotEmpty()) { "Note title and body are required." }
            val docRef = db.collection("users").document(uid).collection("notes").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "courseId" to courseId.take(64).ifBlank { "general" },
                    "courseTitle" to courseTitle.take(120).ifBlank { "General Study" },
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "tag" to cleanTag,
                    "pinned" to pinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleNotePin(userId: String, noteId: String, pinned: Boolean): Result<Unit> {
        val docPath = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(noteId.isNotBlank()) { "Note ID required." }
            db.collection("users").document(uid).collection("notes").document(noteId)
                .update(
                    mapOf(
                        "pinned" to pinned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyNote(userId: String, noteId: String): Result<Unit> {
        val docPath = "users/$userId/notes/$noteId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(noteId.isNotBlank()) { "Note ID required." }
            db.collection("users").document(uid).collection("notes").document(noteId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/quizAttempts"
        emitAll(
            db.collection("users").document(uid).collection("quizAttempts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: com.google.firebase.Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordQuizAttempt(
        userId: String,
        courseId: String,
        courseTitle: String,
        correctCount: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ): Result<Int> {
        var docPath = "users/$userId/quizAttempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val safeTotal = totalQuestions.coerceIn(1, 50)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val score = ((safeCorrect.toFloat() / safeTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val docRef = db.collection("users").document(uid).collection("quizAttempts").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "courseId" to courseId.take(64),
                    "courseTitle" to courseTitle.take(120),
                    "score" to score,
                    "correctCount" to safeCorrect,
                    "totalQuestions" to safeTotal,
                    "durationSeconds" to durationSeconds.coerceIn(0, 7200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(score)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // Matches firestore.rules: allow list if isSignedIn() && (existing().status == 'published' || isAdmin())
    fun observePublishedCourses(): Flow<List<CatalogCourse>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CatalogCourse::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: com.google.firebase.Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllCoursesForAdmin(): Flow<List<CatalogCourse>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CatalogCourse::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: com.google.firebase.Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun checkIsAdmin(userId: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email == "mahatabmahine@gmail.com") return true
        return try {
            val snap = db.collection("admins").document(userId).get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun upsertAdminCourse(
        courseId: String?,
        title: String,
        subtitle: String,
        discipline: Discipline,
        track: AcademicTrack,
        instructorName: String,
        instructorTitle: String,
        feeBdt: Int,
        status: String,
        lessonCount: Int,
        durationHours: Int,
        summary: String
    ): Result<Unit> {
        var docPath = "courses"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSubtitle = subtitle.trim().take(200)
            val cleanInstructor = instructorName.trim().take(80)
            val cleanInstructorTitle = instructorTitle.trim().take(100)
            val cleanSummary = summary.trim().take(1200)
            require(cleanTitle.length >= 3) { "Course title must be at least 3 characters." }
            require(cleanSubtitle.length >= 3) { "Subtitle must be at least 3 characters." }
            require(cleanInstructor.length >= 2) { "Instructor name must be at least 2 characters." }
            require(cleanInstructorTitle.length >= 2) { "Instructor title must be at least 2 characters." }
            require(cleanSummary.length >= 10) { "Summary must be at least 10 characters." }
            val cleanStatus = if (status == "draft") "draft" else "published"
            val cleanFee = feeBdt.coerceIn(0, 100000)
            val cleanLessons = lessonCount.coerceIn(1, 50)
            val cleanHours = durationHours.coerceIn(1, 500)

            val docRef = if (courseId.isNullOrBlank()) {
                db.collection("courses").document()
            } else {
                db.collection("courses").document(courseId)
            }
            docPath = docRef.path

            if (courseId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "discipline" to discipline.code,
                        "track" to track.code,
                        "instructorName" to cleanInstructor,
                        "instructorTitle" to cleanInstructorTitle,
                        "feeBdt" to cleanFee,
                        "status" to cleanStatus,
                        "lessonCount" to cleanLessons,
                        "durationHours" to cleanHours,
                        "summary" to cleanSummary,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "discipline" to discipline.code,
                        "track" to track.code,
                        "instructorName" to cleanInstructor,
                        "instructorTitle" to cleanInstructorTitle,
                        "feeBdt" to cleanFee,
                        "status" to cleanStatus,
                        "lessonCount" to cleanLessons,
                        "durationHours" to cleanHours,
                        "summary" to cleanSummary,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (courseId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAdminCourse(courseId: String): Result<Unit> {
        val docPath = "courses/$courseId"
        return try {
            requireUserId()
            require(courseId.isNotBlank()) { "Course ID required." }
            db.collection("courses").document(courseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
