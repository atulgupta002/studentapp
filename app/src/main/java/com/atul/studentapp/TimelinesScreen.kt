package com.atul.studentapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateParseFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val dateDisplayFmt = SimpleDateFormat("MMM d, yyyy", Locale.US)

private fun formatDate(dateStr: String): String = try {
    dateDisplayFmt.format(dateParseFmt.parse(dateStr)!!)
} catch (e: Exception) { dateStr }

private fun isPast(dateStr: String): Boolean = try {
    dateParseFmt.parse(dateStr)!!.before(Date())
} catch (e: Exception) { false }

private enum class MilestoneStatus { PAST, NEXT, FUTURE }

@Composable
fun TimelinesScreen(
    modifier: Modifier = Modifier,
    viewModel: TimelineViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val pinnedIds by viewModel.pinnedIds.collectAsState()

    when (val state = uiState) {
        is TimelineUiState.Loading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is TimelineUiState.Error -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Could not load timelines", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.fetchTimelines() }) { Text("Retry") }
                }
            }
        }
        is TimelineUiState.Success -> {
            val sorted = state.timelines.sortedWith(
                compareByDescending { it.id in pinnedIds }
            )
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(sorted, key = { it.id }) { item ->
                    TimelineCard(
                        item = item,
                        isPinned = item.id in pinnedIds,
                        onTogglePin = { viewModel.togglePin(item.id) },
                    )
                }
            }
        }
    }
}

@Composable
fun TimelineCard(
    item: TimelineItem,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
) {
    val nextIdx = item.milestones.indexOfFirst { !isPast(it.date) }
    val cardColor = if (isPinned)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.surfaceVariant

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardColor,
        tonalElevation = if (isPinned) 4.dp else 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.institution,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${item.program} · ${item.term}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = item.type,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (isPinned) "Unpin" else "Pin to top",
                            tint = if (isPinned)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))
            item.milestones.forEachIndexed { index, milestone ->
                val status = when {
                    isPast(milestone.date) -> MilestoneStatus.PAST
                    index == nextIdx -> MilestoneStatus.NEXT
                    else -> MilestoneStatus.FUTURE
                }
                MilestoneRow(
                    milestone = milestone,
                    status = status,
                    isLast = index == item.milestones.lastIndex,
                )
            }
        }
    }
}

@Composable
private fun MilestoneRow(milestone: Milestone, status: MilestoneStatus, isLast: Boolean) {
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    val surface = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    val dotColor: Color = when (status) {
        MilestoneStatus.PAST -> muted
        MilestoneStatus.NEXT -> primary
        MilestoneStatus.FUTURE -> surface
    }
    val textColor: Color = when (status) {
        MilestoneStatus.PAST -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        MilestoneStatus.NEXT -> primary
        MilestoneStatus.FUTURE -> MaterialTheme.colorScheme.onSurface
    }
    val weight = if (status == MilestoneStatus.NEXT) FontWeight.SemiBold else FontWeight.Normal

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(20.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(28.dp)
                        .background(muted),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (!isLast) 4.dp else 0.dp),
        ) {
            Text(
                text = milestone.label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = weight,
                color = textColor,
            )
            Text(
                text = formatDate(milestone.date),
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
            )
        }
    }
}
