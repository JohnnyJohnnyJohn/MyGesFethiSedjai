package com.example.mygesfethisedjai.ui.screen.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mygesfethisedjai.R
import com.example.mygesfethisedjai.domain.model.AgendaItem
import com.example.mygesfethisedjai.ui.component.ErrorView
import com.example.mygesfethisedjai.ui.component.LoadingView
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.ui.theme.PrimaryBlueDark
import com.example.mygesfethisedjai.utils.date.AgendaRange
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun AgendaScreen(
    uiState: UiState<List<AgendaItem>>,
    loadedRange: AgendaRange?,
    onRefresh: () -> Unit
) {
    when {
        uiState.isLoading -> LoadingView()
        uiState.error != null -> ErrorView(
            message = uiState.error,
            onRetry = onRefresh
        )
        uiState.data == null -> ErrorView(
            message = null,
            onRetry = onRefresh
        )
        else -> AgendaCalendarContent(
            items = uiState.data,
            loadedRange = loadedRange
        )
    }
}

// ---------------------------------------------------------------------------
// Main content
// ---------------------------------------------------------------------------

@Composable
private fun AgendaCalendarContent(
    items: List<AgendaItem>,
    loadedRange: AgendaRange?
) {
    val zoneId = ZoneId.systemDefault()
    val firstMonth = loadedRange?.let { yearMonthFromMs(it.startMs, zoneId) }
    val lastMonth = loadedRange?.let { yearMonthFromMs(it.endMs - 1, zoneId) }
    val today = LocalDate.now()

    var selectedMonth by remember(firstMonth) {
        mutableStateOf(firstMonth ?: YearMonth.now())
    }
    var selectedDate by remember { mutableStateOf<LocalDate?>(today) }

    if (firstMonth != null && selectedMonth < firstMonth) selectedMonth = firstMonth
    if (lastMonth != null && selectedMonth > lastMonth) selectedMonth = lastMonth

    val itemsByDate = remember(items) {
        items.groupBy { it.startDate.withZoneSameInstant(zoneId).toLocalDate() }
    }
    val dayEvents = selectedDate?.let {
        itemsByDate[it]?.sortedBy { e -> e.startDate }
    }.orEmpty()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            MonthHeader(
                month = selectedMonth,
                canGoPrev = firstMonth == null || selectedMonth > firstMonth,
                canGoNext = lastMonth == null || selectedMonth < lastMonth,
                onPrev = { selectedMonth = selectedMonth.minusMonths(1) },
                onNext = { selectedMonth = selectedMonth.plusMonths(1) }
            )
        }

        item {
            CalendarCard(
                month = selectedMonth,
                today = today,
                selectedDate = selectedDate,
                itemsByDate = itemsByDate,
                onDayClick = { selectedDate = it }
            )
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            DayEventsHeader(date = selectedDate ?: today, count = dayEvents.size)
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (dayEvents.isEmpty()) {
            item { EmptyEventsCard() }
        } else {
            items(dayEvents) { event ->
                AgendaEventCard(item = event)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private fun yearMonthFromMs(ms: Long, zoneId: ZoneId): YearMonth =
    YearMonth.from(Instant.ofEpochMilli(ms).atZone(zoneId))

// ---------------------------------------------------------------------------
// Gradient month header
// ---------------------------------------------------------------------------

@Composable
private fun MonthHeader(
    month: YearMonth,
    canGoPrev: Boolean,
    canGoNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val monthTitle = month
        .format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
        .replaceFirstChar { it.uppercase(Locale.getDefault()) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = stringResource(id = R.string.tab_agenda),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavArrow(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    description = stringResource(id = R.string.agenda_prev_month),
                    enabled = canGoPrev,
                    onClick = onPrev
                )
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                NavArrow(
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    description = stringResource(id = R.string.agenda_next_month),
                    enabled = canGoNext,
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
private fun NavArrow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                MaterialTheme.colorScheme.onPrimary.copy(
                    alpha = if (enabled) 0.15f else 0.06f
                )
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onPrimary.copy(
                alpha = if (enabled) 1f else 0.3f
            )
        )
    }
}

// ---------------------------------------------------------------------------
// Calendar card with grid
// ---------------------------------------------------------------------------

@Composable
private fun CalendarCard(
    month: YearMonth,
    today: LocalDate,
    selectedDate: LocalDate?,
    itemsByDate: Map<LocalDate, List<AgendaItem>>,
    onDayClick: (LocalDate) -> Unit
) {
    val firstDay = month.atDay(1)
    val firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek

    var start = firstDay
    while (start.dayOfWeek != firstDayOfWeek) start = start.minusDays(1)

    val days = (0 until 42).map { start.plusDays(it.toLong()) }
    val weekDayOrder = (0..6).map {
        DayOfWeek.of(((firstDayOfWeek.value - 1 + it) % 7) + 1)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                weekDayOrder.forEach { dayOfWeek ->
                    Text(
                        text = dayOfWeek.getDisplayName(
                            java.time.format.TextStyle.SHORT,
                            Locale.getDefault()
                        ).uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 8.dp)
                    )
                }
            }
            days.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        DayCell(
                            date = date,
                            isCurrentMonth = date.month == month.month,
                            isToday = date == today,
                            isSelected = date == selectedDate,
                            hasEvents = !itemsByDate[date].isNullOrEmpty(),
                            modifier = Modifier.weight(1f),
                            onClick = { onDayClick(date) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isCurrentMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    hasEvents: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    val fg = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.secondary
        isCurrentMonth -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    }
    val weight = when {
        isSelected || isToday -> FontWeight.Bold
        else -> FontWeight.Normal
    }

    Column(
        modifier = modifier
            .padding(2.dp)
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = weight,
            color = fg
        )
        if (hasEvents) {
            Spacer(modifier = Modifier.height(1.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.secondary
                    )
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Day events section
// ---------------------------------------------------------------------------

@Composable
private fun DayEventsHeader(date: LocalDate, count: Int) {
    val dateStr = date
        .format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))
        .replaceFirstChar { it.uppercase(Locale.getDefault()) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.secondary)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = dateStr,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        if (count > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyEventsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text = stringResource(id = R.string.agenda_no_events_day),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// Event card with accent strip and time column
// ---------------------------------------------------------------------------

@Composable
private fun AgendaEventCard(item: AgendaItem) {
    val fmt = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
    val startTime = item.startDate.format(fmt)
    val endTime = item.endDate.format(fmt)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.secondary)
            )

            Column(
                modifier = Modifier
                    .width(56.dp)
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = startTime,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = endTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .padding(vertical = 10.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val hasRoomOrTeacher = item.roomName != null || !item.teacher.isNullOrBlank()
                if (hasRoomOrTeacher) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.roomName != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = item.roomName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (!item.teacher.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = item.teacher,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                val hasTypeInfo = item.type != null || item.modality != null || item.campus != null
                if (hasTypeInfo) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOfNotNull(item.type, item.modality, item.campus).forEach { label ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
