package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Discipline
import com.example.ui.theme.BengalTerracotta
import com.example.ui.theme.BotanicalEmerald
import com.example.ui.theme.BurnishedOchre
import com.example.ui.theme.ScholarIndigo

@DrawableRes
fun disciplineArtwork(discipline: Discipline): Int = when (discipline) {
    Discipline.PHYSICS, Discipline.BIOLOGY -> R.drawable.img_track_science
    Discipline.MATHEMATICS, Discipline.ICT -> R.drawable.img_track_math
    Discipline.HUMANITIES, Discipline.ENGLISH -> R.drawable.img_track_humanities
}

/**
 * Custom geometric Open Folio & Compass Star emblem drawn directly on Canvas,
 * ensuring razor-sharp vector branding in both Light & Dark themes.
 */
@Composable
fun EduMasterLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val bgColor = MaterialTheme.colorScheme.primary
    val pageColor = MaterialTheme.colorScheme.onPrimary
    Canvas(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp, bottomStart = 12.dp))
            .background(bgColor)
    ) {
        val w = this.size.width
        val h = this.size.height

        // Left & right open folio wings
        val leftWing = Path().apply {
            moveTo(w * 0.16f, h * 0.38f)
            lineTo(w * 0.48f, h * 0.50f)
            lineTo(w * 0.48f, h * 0.80f)
            lineTo(w * 0.16f, h * 0.68f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(w * 0.84f, h * 0.38f)
            lineTo(w * 0.52f, h * 0.50f)
            lineTo(w * 0.52f, h * 0.80f)
            lineTo(w * 0.84f, h * 0.68f)
            close()
        }
        drawPath(leftWing, color = pageColor.copy(alpha = 0.92f))
        drawPath(rightWing, color = BurnishedOchre)

        // Upward architectural compass chevron
        val beacon = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.68f, h * 0.42f)
            lineTo(w * 0.50f, h * 0.34f)
            lineTo(w * 0.32f, h * 0.42f)
            close()
        }
        drawPath(beacon, color = BengalTerracotta)
    }
}

@Composable
fun EduMasterMasthead(
    subtitle: String,
    modifier: Modifier = Modifier,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            EduMasterLogoMark(size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.brand_wordmark),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.brand_region_stamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailingAction != null) {
            trailingAction()
        }
    }
}

/**
 * Editorial FolioCard with asymmetric bookplate corners and hairline rule border,
 * deliberately avoiding generic flat rounded white SaaS cards.
 */
@Composable
fun FolioCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp)
    val baseModifier = modifier
        .clip(shape)
        .then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        )
    Surface(
        modifier = baseModifier,
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun EditorialIndexBadge(
    label: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun MasteryArcDial(
    progressPercent: Float,
    centerLabel: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progressPercent.coerceIn(0f, 100f) / 100f) * 260f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 260f),
        label = "mastery_arc"
    )
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val activeColor = MaterialTheme.colorScheme.secondary
    val accentDot = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier.size(148.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = activeColor,
                startAngle = 140f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawCircle(
                color = accentDot,
                radius = 4.dp.toPx(),
                center = Offset(size.width / 2f, size.height - 10.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun WeeklyStudyRhythmChart(
    dayMinutes: List<Int>,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier
) {
    val days = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
    val maxVal = (dayMinutes + dailyGoalMinutes).maxOrNull()?.coerceAtLeast(30) ?: 90
    val barColor = MaterialTheme.colorScheme.primary
    val goalReachedColor = MaterialTheme.colorScheme.tertiary
    val goalLineColor = MaterialTheme.colorScheme.secondary

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val count = dayMinutes.size.coerceAtLeast(1)
            val spacing = 12.dp.toPx()
            val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(8.dp.toPx())
            val goalY = size.height - (dailyGoalMinutes.toFloat() / maxVal.toFloat()) * size.height

            // Goal reference hairline
            drawLine(
                color = goalLineColor.copy(alpha = 0.65f),
                start = Offset(0f, goalY.coerceIn(4f, size.height - 4f)),
                end = Offset(size.width, goalY.coerceIn(4f, size.height - 4f)),
                strokeWidth = 1.5.dp.toPx()
            )

            dayMinutes.forEachIndexed { idx, mins ->
                val ratio = (mins.toFloat() / maxVal.toFloat()).coerceIn(0.06f, 1f)
                val barHeight = ratio * size.height
                val x = idx * (barWidth + spacing)
                val y = size.height - barHeight
                drawRoundRect(
                    color = if (mins >= dailyGoalMinutes) goalReachedColor else barColor.copy(alpha = 0.78f),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            days.forEach { day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun EduMasterAdaptiveShell(
    useRail: Boolean,
    destinations: List<NavDestinationItem>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    content: @Composable () -> Unit
) {
    if (useRail) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxHeight()
                    .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                EduMasterLogoMark(size = 38.dp)
                Spacer(modifier = Modifier.height(24.dp))
                destinations.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier.testTag(item.testTag),
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            indicatorColor = MaterialTheme.colorScheme.secondary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                content()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    destinations.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier.testTag(item.testTag),
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                                selectedTextColor = MaterialTheme.colorScheme.secondary,
                                indicatorColor = MaterialTheme.colorScheme.secondary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    }
}
