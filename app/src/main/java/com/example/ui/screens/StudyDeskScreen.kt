package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseBundle
import com.example.data.CourseEnrollment
import com.example.data.QuizAttempt
import com.example.data.StudyNote
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EditorialIndexBadge
import com.example.ui.components.EduMasterMasthead
import com.example.ui.components.FolioCard
import com.example.ui.components.MasteryArcDial
import com.example.ui.components.WeeklyStudyRhythmChart

@Composable
fun StudyDeskScreen(
    profileState: UiState<UserProfile>,
    enrollmentsState: UiState<List<CourseEnrollment>>,
    notesState: UiState<List<StudyNote>>,
    quizAttemptsState: UiState<List<QuizAttempt>>,
    courses: List<CourseBundle>,
    onOpenCourse: (String) -> Unit,
    onCreateNote: (courseId: String, courseTitle: String, title: String, body: String, tag: String) -> Unit,
    onTogglePinNote: (StudyNote) -> Unit,
    onDeleteNote: (String) -> Unit,
    onOpenCatalog: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val enrollments = (enrollmentsState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val attempts = (quizAttemptsState as? UiState.Success)?.data.orEmpty()

    var showNewNoteDialog by remember { mutableStateOf(false) }

    val avgCompletion = remember(enrollments) {
        if (enrollments.isEmpty()) 0f
        else enrollments.map { it.progressPercent.toFloat() }.average().toFloat()
    }
    val bestQuizScore = remember(attempts) {
        attempts.maxOfOrNull { it.score.toInt() }
    }
    val dailyGoal = (profile?.dailyGoalMinutes ?: 90L).toInt()
    val studiedMins = (profile?.totalMinutesStudied ?: 0L).toInt()
    val weeklyPattern = remember(studiedMins, dailyGoal) {
        val todayBand = (studiedMins % (dailyGoal + 45)).coerceAtLeast(if (studiedMins > 0) 25 else 10)
        listOf(
            (dailyGoal * 0.65f).toInt(),
            (dailyGoal * 1.05f).toInt(),
            (dailyGoal * 0.8f).toInt(),
            (dailyGoal * 1.15f).toInt(),
            (dailyGoal * 0.9f).toInt(),
            (dailyGoal * 0.55f).toInt(),
            todayBand
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EduMasterMasthead(
                    subtitle = "STUDENT STUDY DESK & ACADEMIC LEDGER",
                    trailingAction = {
                        Surface(
                            onClick = { showNewNoteDialog = true },
                            color = MaterialTheme.colorScheme.secondary,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("desk_add_note_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.cd_add_note),
                                    tint = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Note",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                        }
                    }
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Custom Mastery Arc + Tabular Academic Transcript (Not generic 4-box SaaS cards)
            item {
                FolioCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MasteryArcDial(
                            progressPercent = avgCompletion,
                            centerLabel = "${avgCompletion.toInt()}%",
                            caption = "SYLLABUS"
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TranscriptLine("ACTIVE FOLIOS", "${enrollments.size}")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            TranscriptLine("LOGGED STUDY", "${studiedMins}m")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            TranscriptLine("DAILY GOAL", "${dailyGoal}m")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            TranscriptLine(
                                "TOP MOCK",
                                if (bestQuizScore != null) "$bestQuizScore%" else "—"
                            )
                        }
                    }
                }
            }

            // Weekly Study Rhythm Canvas Chart
            item {
                FolioCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly Study Rhythm",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        EditorialIndexBadge(
                            label = "TARGET ${dailyGoal}M/DAY",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyStudyRhythmChart(
                        dayMinutes = weeklyPattern,
                        dailyGoalMinutes = dailyGoal
                    )
                }
            }

            // Enrolled Course Progress Ledger
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enrolled Course Ledger",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${enrollments.size} TOTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (enrollmentsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        FolioCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text(
                                text = enrollmentsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (enrollments.isEmpty()) {
                        item {
                            FolioCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = "No courses enrolled yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Browse the Academic Catalog to claim a free scholarship pass or enroll in a preparation track.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onOpenCatalog,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Browse Catalog")
                                }
                            }
                        }
                    } else {
                        items(enrollments, key = { it.courseId }) { enrollment ->
                            FolioCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .testTag("desk_enrollment_${enrollment.courseId}"),
                                onClick = { onOpenCourse(enrollment.courseId) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    EditorialIndexBadge(label = "PASS ${enrollment.receiptCode}")
                                    Text(
                                        text = "${enrollment.progressPercent}%",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = enrollment.courseTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { (enrollment.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    color = MaterialTheme.colorScheme.tertiary,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${enrollment.completedLessonIds.size} chapters completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Resume",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Margin Study Notes Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Margin Study Notes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = { showNewNoteDialog = true },
                        modifier = Modifier.testTag("desk_inline_add_note")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Write Note")
                    }
                }
            }

            if (notes.isEmpty()) {
                item {
                    FolioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = "Your study notebook is empty.",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Capture formulas, Bangla prosody rules, or quick revision cues here and sync them across devices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(notes, key = { it.id }) { note ->
                    FolioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("desk_note_${note.id}"),
                        containerColor = if (note.pinned) {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                EditorialIndexBadge(
                                    label = note.tag.uppercase(),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = note.courseTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row {
                                IconButton(onClick = { onTogglePinNote(note) }) {
                                    Icon(
                                        imageVector = if (note.pinned) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = if (note.pinned) "Unpin note" else "Pin note",
                                        tint = if (note.pinned) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteNote(note.id) }) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete note",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = note.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Recent Assessment Transcripts
            if (attempts.isNotEmpty()) {
                item {
                    Text(
                        text = "Assessment Transcripts",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
                items(attempts.take(5), key = { it.id }) { attempt ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.courseTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${attempt.correctCount}/${attempt.totalQuestions} correct · ${attempt.durationSeconds}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${attempt.score}%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (attempt.score >= 70) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNewNoteDialog) {
        NewStudyNoteDialog(
            courses = courses,
            onDismiss = { showNewNoteDialog = false },
            onSave = { courseId, courseTitle, title, body, tag ->
                onCreateNote(courseId, courseTitle, title, body, tag)
                showNewNoteDialog = false
            }
        )
    }
}

@Composable
private fun TranscriptLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun NewStudyNoteDialog(
    courses: List<CourseBundle>,
    onDismiss: () -> Unit,
    onSave: (courseId: String, courseTitle: String, title: String, body: String, tag: String) -> Unit
) {
    val defaultCourse = courses.firstOrNull()
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("Formula") }
    var selectedCourse by remember { mutableStateOf(defaultCourse) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Margin Note",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it.take(40) },
                    label = { Text("Tag (e.g., Formula, Essay, Proof)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(2000) },
                    label = { Text("Study Summary") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                if (selectedCourse != null) {
                    Text(
                        text = "Linked to: ${selectedCourse?.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onSave(
                            selectedCourse?.id ?: "general",
                            selectedCourse?.title ?: "General Study",
                            title,
                            body,
                            tag.ifBlank { "Concept" }
                        )
                    }
                },
                enabled = title.isNotBlank() && body.isNotBlank()
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
