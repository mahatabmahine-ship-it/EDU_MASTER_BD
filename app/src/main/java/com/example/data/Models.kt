package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AcademicTrack(val code: String, val label: String, val subtitle: String) {
    SSC("SSC", "SSC Foundation", "Classes 9–10 · NCTB Board Mastery"),
    HSC("HSC", "HSC Core", "Classes 11–12 · Science & Humanities"),
    ADMISSION("ADMISSION", "University Admission", "BUET · Medical · Dhaka Univ."),
    SKILL("SKILL", "Applied Tech", "Programming · Olympiad · Research");

    companion object {
        fun fromCode(raw: String?): AcademicTrack =
            entries.firstOrNull { it.code == raw } ?: HSC
    }
}

enum class Discipline(val code: String, val label: String) {
    PHYSICS("PHYSICS", "Physics"),
    MATHEMATICS("MATHEMATICS", "Higher Math"),
    ICT("ICT", "ICT & CS"),
    BIOLOGY("BIOLOGY", "Biology & Chem"),
    HUMANITIES("HUMANITIES", "Bangla & History"),
    ENGLISH("ENGLISH", "Academic English");

    companion object {
        fun fromCode(raw: String?): Discipline =
            entries.firstOrNull { it.code == raw } ?: PHYSICS
    }
}

enum class ThemeMode(val code: String, val label: String) {
    SYSTEM("SYSTEM", "Follow System"),
    LIGHT("LIGHT", "Ivory Paper"),
    DARK("DARK", "Midnight Lamp");

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.code == raw } ?: SYSTEM
    }
}

enum class PaymentMethod(val code: String, val label: String) {
    FREE_SCHOLARSHIP("FREE_SCHOLARSHIP", "Merit Scholarship Pass"),
    BKASH("BKASH", "bKash Wallet"),
    NAGAD("NAGAD", "Nagad Mobile Pay"),
    CARD("CARD", "Visa / Mastercard");

    companion object {
        fun fromCode(raw: String?): PaymentMethod =
            entries.firstOrNull { it.code == raw } ?: FREE_SCHOLARSHIP
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val academicTrack: String = AcademicTrack.HSC.code,
    val targetExam: String = "HSC Board & Admission",
    val dailyGoalMinutes: Long = 90L,
    val streakDays: Long = 1L,
    val totalMinutesStudied: Long = 0L,
    val darkThemeMode: String = ThemeMode.SYSTEM.code,
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseEnrollment(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val paymentMethod: String = PaymentMethod.FREE_SCHOLARSHIP.code,
    val amountPaidBdt: Long = 0L,
    val receiptCode: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val progressPercent: Long = 0L,
    @ServerTimestamp val enrolledAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val title: String = "",
    val body: String = "",
    val tag: String = "Concept",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 1L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CatalogCourse(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val discipline: String = Discipline.PHYSICS.code,
    val track: String = AcademicTrack.HSC.code,
    val instructorName: String = "",
    val instructorTitle: String = "",
    val feeBdt: Long = 0L,
    val status: String = "published",
    val lessonCount: Long = 4L,
    val durationHours: Long = 12L,
    val summary: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class LessonItem(
    val id: String,
    val moduleNumber: String,
    val title: String,
    val durationMinutes: Int,
    val keyConcept: String,
    val formulaHighlight: String,
    val readingBody: String
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class CourseBundle(
    val id: String,
    val title: String,
    val subtitle: String,
    val discipline: Discipline,
    val track: AcademicTrack,
    val instructorName: String,
    val instructorTitle: String,
    val feeBdt: Int,
    val durationHours: Int,
    val summary: String,
    val status: String = "published",
    val liveFromAdmin: Boolean = false,
    val lessons: List<LessonItem>,
    val quiz: List<QuizQuestion>
)

data class AuthUserSummary(
    val uid: String,
    val displayName: String,
    val email: String,
    val isEmailVerified: Boolean
)
