package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicTrack
import com.example.data.AuthUserSummary
import com.example.data.CatalogCourse
import com.example.data.CourseBundle
import com.example.data.CourseEnrollment
import com.example.data.CurriculumCatalog
import com.example.data.Discipline
import com.example.data.EduMasterRepository
import com.example.data.PaymentMethod
import com.example.data.QuizAttempt
import com.example.data.StudyNote
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.unwrapFirestoreRootError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EduMasterViewModel(
    private val repository: EduMasterRepository,
    private val userSummary: AuthUserSummary
) : ViewModel() {

    private val currentUserId: String = userSummary.uid

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            UiState.Success(
                profile ?: UserProfile(
                    userId = currentUserId,
                    displayName = userSummary.displayName.ifBlank { "EduMaster Scholar" },
                    academicTrack = AcademicTrack.HSC.code,
                    targetExam = "HSC Board & Admission",
                    dailyGoalMinutes = 90L,
                    streakDays = 1L,
                    totalMinutesStudied = 0L,
                    darkThemeMode = ThemeMode.SYSTEM.code,
                    notificationsEnabled = true
                )
            )
        }
        .catch { error ->
            val root = unwrapFirestoreRootError(error)
            Log.w(TAG, "Profile stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val enrollmentsState: StateFlow<UiState<List<CourseEnrollment>>> = repository.observeEnrollments(currentUserId)
        .map<List<CourseEnrollment>, UiState<List<CourseEnrollment>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreRootError(error)
            Log.w(TAG, "Enrollments stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load enrollments"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val notesState: StateFlow<UiState<List<StudyNote>>> = repository.observeStudyNotes(currentUserId)
        .map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreRootError(error)
            Log.w(TAG, "Notes stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load study notes"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> = repository.observeQuizAttempts(currentUserId)
        .map<List<QuizAttempt>, UiState<List<QuizAttempt>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreRootError(error)
            Log.w(TAG, "Quiz attempts stream error", root)
            emit(UiState.Error(root.message ?: "Failed to load quiz attempts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val livePublishedCoursesState: StateFlow<List<CourseBundle>> =
        repository.observePublishedCourses()
            .map { list -> list.map(CurriculumCatalog::fromCatalogCourse) }
            .catch { error ->
                val root = unwrapFirestoreRootError(error)
                Log.w(TAG, "Published courses stream error", root)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val allCourses: StateFlow<List<CourseBundle>> = livePublishedCoursesState
        .map { liveCourses ->
            val existingIds = liveCourses.mapTo(mutableSetOf()) { it.id }
            liveCourses + CurriculumCatalog.foundationalCourses.filterNot { it.id in existingIds }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            CurriculumCatalog.foundationalCourses
        )

    val adminCatalogState: StateFlow<UiState<List<CatalogCourse>>> =
        isAdmin.combine(repository.observeAllCoursesForAdmin().catch { error ->
            val root = unwrapFirestoreRootError(error)
            Log.w(TAG, "Admin catalog stream error", root)
            emit(emptyList())
        }) { admin, list ->
            if (admin) UiState.Success(list) else UiState.Success(emptyList())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists(
                userId = currentUserId,
                displayName = userSummary.displayName
            )
            _isAdmin.value = repository.checkIsAdmin(
                userId = currentUserId,
                email = userSummary.email,
                emailVerified = userSummary.isEmailVerified
            )
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun updateProfileSettings(
        displayName: String,
        track: AcademicTrack,
        targetExam: String,
        dailyGoalMinutes: Int,
        themeMode: ThemeMode,
        notificationsEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.updateUserProfile(
                userId = currentUserId,
                displayName = displayName,
                academicTrack = track,
                targetExam = targetExam,
                dailyGoalMinutes = dailyGoalMinutes,
                darkThemeMode = themeMode,
                notificationsEnabled = notificationsEnabled
            )
            _isMutating.value = false
            _statusMessage.value = res.fold(
                onSuccess = { "Academic dossier updated." },
                onFailure = { it.localizedMessage ?: "Failed to update profile." }
            )
        }
    }

    fun quickSelectTrack(track: AcademicTrack) {
        val current = (profileState.value as? UiState.Success)?.data ?: return
        updateProfileSettings(
            displayName = current.displayName.ifBlank { userSummary.displayName.ifBlank { "EduMaster Scholar" } },
            track = track,
            targetExam = current.targetExam.ifBlank { "HSC Board & Admission" },
            dailyGoalMinutes = current.dailyGoalMinutes.toInt().coerceIn(15, 480),
            themeMode = ThemeMode.fromCode(current.darkThemeMode),
            notificationsEnabled = current.notificationsEnabled
        )
    }

    fun enrollInCourse(course: CourseBundle, paymentMethod: PaymentMethod, onReceipt: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.enrollInCourse(currentUserId, course, paymentMethod)
            _isMutating.value = false
            res.fold(
                onSuccess = { receipt ->
                    _statusMessage.value = "Enrolled in ${course.title} · Receipt $receipt"
                    onReceipt(receipt)
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Enrollment failed."
                }
            )
        }
    }

    fun toggleLessonComplete(course: CourseBundle, lessonId: String, minutesWeight: Int) {
        val enrollments = (enrollmentsState.value as? UiState.Success)?.data.orEmpty()
        val existingCompleted = enrollments.firstOrNull { it.courseId == course.id }?.completedLessonIds.orEmpty()
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.toggleLessonCompletion(currentUserId, course, lessonId, existingCompleted)
            res.onSuccess { newlyCompleted ->
                if (newlyCompleted) {
                    repository.addStudiedMinutes(currentUserId, minutesWeight)
                }
            }
            _isMutating.value = false
            res.fold(
                onSuccess = { completed ->
                    _statusMessage.value = if (completed) {
                        "Chapter marked complete (+$minutesWeight min logged)."
                    } else {
                        "Chapter moved back to pending."
                    }
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Failed to update chapter progress."
                }
            )
        }
    }

    fun createStudyNote(
        courseId: String,
        courseTitle: String,
        title: String,
        body: String,
        tag: String,
        pinned: Boolean = false
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.addStudyNote(currentUserId, courseId, courseTitle, title, body, tag, pinned)
            _isMutating.value = false
            _statusMessage.value = res.fold(
                onSuccess = { "Study note saved to your Desk." },
                onFailure = { it.localizedMessage ?: "Could not save study note." }
            )
        }
    }

    fun toggleNotePin(note: StudyNote) {
        viewModelScope.launch {
            val res = repository.toggleNotePin(currentUserId, note.id, !note.pinned)
            res.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not update note."
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val res = repository.deleteStudyNote(currentUserId, noteId)
            _statusMessage.value = res.fold(
                onSuccess = { "Study note removed." },
                onFailure = { it.localizedMessage ?: "Could not delete note." }
            )
        }
    }

    fun submitQuizAttempt(
        course: CourseBundle,
        correctCount: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.recordQuizAttempt(
                userId = currentUserId,
                courseId = course.id,
                courseTitle = course.title,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                durationSeconds = durationSeconds
            )
            val studyMins = (durationSeconds / 60).coerceAtLeast(5)
            repository.addStudiedMinutes(currentUserId, studyMins)
            _isMutating.value = false
            res.fold(
                onSuccess = { score ->
                    _statusMessage.value = "Assessment recorded: $score% ($correctCount/$totalQuestions)."
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Could not record assessment."
                }
            )
        }
    }

    fun saveAdminCourse(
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
        summary: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.upsertAdminCourse(
                courseId = courseId,
                title = title,
                subtitle = subtitle,
                discipline = discipline,
                track = track,
                instructorName = instructorName,
                instructorTitle = instructorTitle,
                feeBdt = feeBdt,
                status = status,
                lessonCount = lessonCount,
                durationHours = durationHours,
                summary = summary
            )
            _isMutating.value = false
            res.fold(
                onSuccess = {
                    _statusMessage.value = if (courseId == null) "Course published to catalog." else "Course updated."
                    onSaved()
                },
                onFailure = {
                    _statusMessage.value = it.localizedMessage ?: "Admin write failed."
                }
            )
        }
    }

    fun deleteAdminCourse(courseId: String) {
        viewModelScope.launch {
            _isMutating.value = true
            val res = repository.deleteAdminCourse(courseId)
            _isMutating.value = false
            _statusMessage.value = res.fold(
                onSuccess = { "Course removed from live catalog." },
                onFailure = { it.localizedMessage ?: "Could not delete course." }
            )
        }
    }

    private companion object {
        const val TAG = "EduMasterVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
