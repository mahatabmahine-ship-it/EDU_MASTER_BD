package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.signOut
import com.example.data.AcademicTrack
import com.example.data.AuthUserSummary
import com.example.data.CatalogCourse
import com.example.data.Discipline
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.EditorialIndexBadge
import com.example.ui.components.EduMasterMasthead
import com.example.ui.components.FolioCard
import kotlin.math.roundToInt

@Composable
fun ScholarProfileScreen(
    userSummary: AuthUserSummary,
    profileState: UiState<UserProfile>,
    isAdmin: Boolean,
    isMutating: Boolean,
    onSaveSettings: (
        displayName: String,
        track: AcademicTrack,
        targetExam: String,
        dailyGoalMinutes: Int,
        themeMode: ThemeMode,
        notificationsEnabled: Boolean
    ) -> Unit,
    onOpenAdminStudio: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profile = (profileState as? UiState.Success)?.data
    var displayName by remember { mutableStateOf(userSummary.displayName.ifBlank { "EduMaster Scholar" }) }
    var selectedTrack by remember { mutableStateOf(AcademicTrack.HSC) }
    var targetExam by remember { mutableStateOf("HSC Board & Admission") }
    var dailyGoal by remember { mutableIntStateOf(90) }
    var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName.ifBlank { userSummary.displayName.ifBlank { "EduMaster Scholar" } }
            selectedTrack = AcademicTrack.fromCode(profile.academicTrack)
            targetExam = profile.targetExam.ifBlank { "HSC Board & Admission" }
            dailyGoal = profile.dailyGoalMinutes.toInt().coerceIn(15, 480)
            themeMode = ThemeMode.fromCode(profile.darkThemeMode)
            notificationsEnabled = profile.notificationsEnabled
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EduMasterMasthead(subtitle = "SCHOLAR DOSSIER & SETTINGS")
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // Scholar ID Dossier Card
            item {
                FolioCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialIndexBadge(
                            label = "SCHOLAR ID · ${selectedTrack.code}",
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                        if (isAdmin) {
                            EditorialIndexBadge(
                                label = "CURATOR ADMIN",
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = userSummary.email.ifBlank { "Verified Google Account" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "STREAK: ${profile?.streakDays ?: 1} DAYS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "LOGGED: ${profile?.totalMinutesStudied ?: 0} MIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            // Curator / Admin Panel Entry (visible to authorized admins)
            if (isAdmin) {
                item {
                    FolioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .testTag("scholar_admin_studio_card"),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        onClick = onOpenAdminStudio
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = stringResource(R.string.cd_admin_studio),
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Curator & Admin Studio",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Publish live courses, edit syllabi, and manage catalog status.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "OPEN",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }

            // Academic Preferences & Reading Surface Settings
            item {
                FolioCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Academic & Reading Preferences",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(80) },
                        label = { Text("Scholar Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = targetExam,
                        onValueChange = { targetExam = it.take(80) },
                        label = { Text("Target Exam / Milestone") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Primary Academic Division",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AcademicTrack.entries.forEach { track ->
                            val selected = selectedTrack == track
                            Surface(
                                onClick = { selectedTrack = track },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Text(
                                    text = track.code,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daily Study Goal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$dailyGoal min / day",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Slider(
                        value = dailyGoal.toFloat(),
                        onValueChange = { dailyGoal = ((it / 15f).roundToInt() * 15).coerceIn(15, 360) },
                        valueRange = 15f..360f
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Reading Surface Mode",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = themeMode == mode
                            Surface(
                                onClick = { themeMode = mode },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Study Cadence Reminders",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Keep evening revision prompts active on your dossier.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            onSaveSettings(
                                displayName,
                                selectedTrack,
                                targetExam,
                                dailyGoal,
                                themeMode,
                                notificationsEnabled
                            )
                        },
                        enabled = !isMutating && displayName.isNotBlank() && targetExam.isNotBlank(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("scholar_save_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Dossier & Preferences")
                    }
                }
            }

            // Sign Out Card
            item {
                OutlinedButton(
                    onClick = {
                        signOut(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = onSignedOut
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(50.dp)
                        .testTag("scholar_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.cd_sign_out),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out of EduMaster BD")
                }
            }
        }
    }
}

@Composable
fun AdminStudioScreen(
    adminCatalogState: UiState<List<CatalogCourse>>,
    isAdmin: Boolean,
    isMutating: Boolean,
    onBack: () -> Unit,
    onSaveCourse: (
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
        onSaved: () -> Unit
    ) -> Unit,
    onDeleteCourse: (String) -> Unit
) {
    var editingCourse by remember { mutableStateOf<CatalogCourse?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    val liveCourses = (adminCatalogState as? UiState.Success)?.data.orEmpty()
    val publishedCount = liveCourses.count { it.status == "published" }
    val draftCount = liveCourses.count { it.status == "draft" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("admin_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                        Text(
                            text = "Curator Admin Studio",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (isAdmin) {
                        Button(
                            onClick = {
                                editingCourse = null
                                showEditorDialog = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_new_course_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish Course")
                        }
                    }
                }
            }

            if (!isAdmin) {
                item {
                    FolioCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Text(
                            text = "Curator authorization required",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Only verified EduMaster BD curators can publish or modify live courses.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Admin Catalog Metrics Strip
                item {
                    FolioCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AdminMetricCell("LIVE PUBLISHED", "$publishedCount")
                            AdminMetricCell("DRAFTS", "$draftCount")
                            AdminMetricCell("TOTAL IN DB", "${liveCourses.size}")
                        }
                    }
                }

                if (liveCourses.isEmpty()) {
                    item {
                        FolioCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = "No live Firestore courses yet.",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Use 'Publish Course' above to add a live course directly into /courses in Firestore. Published courses immediately appear in every student's Catalog.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(liveCourses, key = { it.id }) { item ->
                        FolioCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .testTag("admin_course_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EditorialIndexBadge(
                                    label = item.status.uppercase(),
                                    containerColor = if (item.status == "published") {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    contentColor = if (item.status == "published") {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    }
                                )
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingCourse = item
                                            showEditorDialog = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Edit course"
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCourse(item.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete course",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.track} · ${item.discipline} · ৳${item.feeBdt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        AdminCourseEditorDialog(
            initial = editingCourse,
            isMutating = isMutating,
            onDismiss = { showEditorDialog = false },
            onSave = { title, subtitle, discipline, track, instructor, instTitle, fee, status, lessons, hours, summary ->
                onSaveCourse(
                    editingCourse?.id,
                    title,
                    subtitle,
                    discipline,
                    track,
                    instructor,
                    instTitle,
                    fee,
                    status,
                    lessons,
                    hours,
                    summary
                ) {
                    showEditorDialog = false
                }
            }
        )
    }
}

@Composable
private fun AdminMetricCell(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun AdminCourseEditorDialog(
    initial: CatalogCourse?,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember { mutableStateOf(initial?.subtitle ?: "") }
    var discipline by remember { mutableStateOf(Discipline.fromCode(initial?.discipline)) }
    var track by remember { mutableStateOf(AcademicTrack.fromCode(initial?.track)) }
    var instructorName by remember { mutableStateOf(initial?.instructorName ?: "Dr. Anisur Rahman") }
    var instructorTitle by remember { mutableStateOf(initial?.instructorTitle ?: "Senior Faculty · Dhaka") }
    var feeText by remember { mutableStateOf((initial?.feeBdt ?: 0L).toString()) }
    var status by remember { mutableStateOf(initial?.status ?: "published") }
    var summary by remember {
        mutableStateOf(
            initial?.summary ?: "Comprehensive seminar designed for Bangladesh national curriculum mastery."
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Publish Live Course" else "Edit Course",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Course Title (min 3 chars)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it.take(200) },
                    label = { Text("Subtitle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademicTrack.entries.forEach { t ->
                        Surface(
                            onClick = { track = t },
                            shape = RoundedCornerShape(6.dp),
                            color = if (track == t) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Text(
                                text = t.code,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (track == t) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Discipline.entries.forEach { d ->
                        Surface(
                            onClick = { discipline = d },
                            shape = RoundedCornerShape(6.dp),
                            color = if (discipline == d) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Text(
                                text = d.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (discipline == d) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = instructorName,
                    onValueChange = { instructorName = it.take(80) },
                    label = { Text("Faculty Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = feeText,
                    onValueChange = { feeText = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text("Tuition BDT (0 for free)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("published", "draft").forEach { st ->
                        Surface(
                            onClick = { status = st },
                            shape = RoundedCornerShape(6.dp),
                            color = if (status == st) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Text(
                                text = st.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (status == st) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it.take(1200) },
                    label = { Text("Syllabus Summary (min 10 chars)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        subtitle,
                        discipline,
                        track,
                        instructorName,
                        instructorTitle.ifBlank { "Faculty · Dhaka" },
                        feeText.toIntOrNull() ?: 0,
                        status,
                        initial?.lessonCount?.toInt() ?: 4,
                        initial?.durationHours?.toInt() ?: 12,
                        summary
                    )
                },
                enabled = !isMutating && title.trim().length >= 3 && subtitle.trim().length >= 3 && summary.trim().length >= 10
            ) {
                Text(if (initial == null) "Publish" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
