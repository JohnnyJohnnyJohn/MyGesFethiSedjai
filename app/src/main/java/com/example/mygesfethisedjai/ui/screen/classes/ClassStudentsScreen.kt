package com.example.mygesfethisedjai.ui.screen.classes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.mygesfethisedjai.R
import com.example.mygesfethisedjai.domain.model.StudentSummary
import com.example.mygesfethisedjai.ui.component.ErrorView
import com.example.mygesfethisedjai.ui.component.LoadingView
import com.example.mygesfethisedjai.ui.model.UiState

@Composable
fun ClassStudentsScreen(
    uiState: UiState<List<StudentSummary>>,
    onStudentClick: (StudentSummary) -> Unit
) {
    when {
        uiState.isLoading -> LoadingView()
        uiState.error != null -> ErrorView(
            message = uiState.error,
            onRetry = null
        )
        uiState.data == null -> Text(text = stringResource(id = R.string.class_students_empty))
        else -> StudentsList(items = uiState.data, onStudentClick = onStudentClick)
    }
}

@Composable
private fun StudentsList(
    items: List<StudentSummary>,
    onStudentClick: (StudentSummary) -> Unit
) {
    if (items.isEmpty()) {
        Text(text = stringResource(id = R.string.class_students_empty))
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(items) { student ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStudentClick(student) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "${student.firstName} ${student.lastName}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = student.email)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

