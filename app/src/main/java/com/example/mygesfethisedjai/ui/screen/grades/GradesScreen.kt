package com.example.mygesfethisedjai.ui.screen.grades

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.mygesfethisedjai.domain.model.GradeItem
import com.example.mygesfethisedjai.ui.component.ErrorView
import com.example.mygesfethisedjai.ui.component.LoadingView
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.ui.theme.PrimaryBlueDark

private const val DEFAULT_GRADES_YEAR = "2025"
private val GRADES_YEAR_OPTIONS = (2022..2030).map { it.toString() }

@Composable
fun GradesScreen(
    uiState: UiState<List<GradeItem>>,
    onYearSelected: (String) -> Unit
) {
    var year by remember { mutableStateOf(DEFAULT_GRADES_YEAR) }

    LaunchedEffect(Unit) {
        onYearSelected(DEFAULT_GRADES_YEAR)
    }

    val grades = uiState.data.orEmpty()

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { GradesHeader(grades = grades) }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            YearChipsRow(
                years = GRADES_YEAR_OPTIONS,
                selectedYear = year,
                onYearClick = { y ->
                    year = y
                    onYearSelected(y)
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        when {
            uiState.isLoading -> item { LoadingView() }
            uiState.error != null -> item {
                ErrorView(
                    message = uiState.error,
                    onRetry = { onYearSelected(year) }
                )
            }
            uiState.data.isNullOrEmpty() -> item { EmptyGradesCard() }
            else -> {
                items(uiState.data) { grade ->
                    GradeCard(item = grade)
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// ---------------------------------------------------------------------------
// Gradient header
// ---------------------------------------------------------------------------

@Composable
private fun GradesHeader(grades: List<GradeItem>) {
    val overallAvg = remember(grades) {
        val withAvg = grades.filter { it.average != null }
        if (withAvg.isEmpty()) null
        else {
            val coefs = withAvg.map { g ->
                val c = g.coefficient?.toDoubleOrNull() ?: 1.0
                g.average!! to c
            }
            val totalWeighted = coefs.sumOf { it.first * it.second }
            val totalCoef = coefs.sumOf { it.second }
            if (totalCoef > 0) totalWeighted / totalCoef else null
        }
    }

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
                text = stringResource(id = R.string.tab_grades),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            if (overallAvg != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(id = R.string.grades_header_average)} : ${String.format("%.2f", overallAvg)} / 20",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Year pill chips
// ---------------------------------------------------------------------------

@Composable
private fun YearChipsRow(
    years: List<String>,
    selectedYear: String,
    onYearClick: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(years) { y ->
            val selected = y == selectedYear
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (selected) MaterialTheme.colorScheme.primary
                        else Color.Transparent,
                border = if (!selected) BorderStroke(
                    1.dp, MaterialTheme.colorScheme.outline
                ) else null,
                modifier = Modifier.clickable { onYearClick(y) }
            ) {
                Text(
                    text = y,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Grade card
// ---------------------------------------------------------------------------

private fun fmtGrade(value: Double?): String =
    value?.let {
        if (it == it.toLong().toDouble()) it.toLong().toString()
        else String.format("%.1f", it)
    } ?: "—"

@Composable
private fun GradeCard(item: GradeItem) {
    val emptyStr = stringResource(id = R.string.grades_value_empty)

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
                    .weight(1f)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.courseName ?: emptyStr,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        val hasMeta = item.trimesterName != null ||
                                !item.teacherDisplay.isNullOrBlank()
                        if (hasMeta) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.trimesterName != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondary
                                            .copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = item.trimesterName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.padding(
                                                horizontal = 8.dp,
                                                vertical = 3.dp
                                            )
                                        )
                                    }
                                }
                                if (!item.teacherDisplay.isNullOrBlank()) {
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
                                            text = item.teacherDisplay,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme
                                                .onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (item.average != null) {
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                )
                            ) {
                                Text(
                                    text = fmtGrade(item.average),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text(
                                    text = stringResource(
                                        id = R.string.grades_header_average
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary
                                        .copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GradeChip(
                        label = stringResource(id = R.string.grades_header_cc1),
                        value = fmtGrade(item.cc1)
                    )
                    GradeChip(
                        label = stringResource(id = R.string.grades_header_cc2),
                        value = fmtGrade(item.cc2)
                    )
                    GradeChip(
                        label = stringResource(id = R.string.grades_header_exam),
                        value = fmtGrade(item.exam)
                    )
                    GradeChip(
                        label = stringResource(id = R.string.grades_header_coef),
                        value = item.coefficient ?: emptyStr
                    )
                    GradeChip(
                        label = stringResource(id = R.string.grades_header_ects),
                        value = item.ects ?: emptyStr
                    )
                    if (item.letterMark != null) {
                        GradeChip(
                            label = stringResource(id = R.string.grades_header_letter),
                            value = item.letterMark
                        )
                    }
                }

                if (item.absences > 0 || item.lates > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            id = R.string.grades_absences_lates_format,
                            item.absences,
                            item.lates
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GradeChip(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Empty state
// ---------------------------------------------------------------------------

@Composable
private fun EmptyGradesCard() {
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
            text = stringResource(id = R.string.grades_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    }
}
