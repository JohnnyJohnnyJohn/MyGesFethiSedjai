package com.example.mygesfethisedjai.ui.screen.student

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mygesfethisedjai.R
import com.example.mygesfethisedjai.domain.model.StudentDetails
import com.example.mygesfethisedjai.ui.component.ErrorView
import com.example.mygesfethisedjai.ui.component.LoadingView
import com.example.mygesfethisedjai.ui.model.UiState

@Composable
fun StudentDetailsScreen(
    uiState: UiState<StudentDetails>
) {
    when {
        uiState.isLoading -> LoadingView()
        uiState.error != null -> ErrorView(
            message = uiState.error,
            onRetry = null
        )
        uiState.data == null -> ErrorView(
            message = null,
            onRetry = null
        )
        else -> StudentContent(student = uiState.data)
    }
}

@Composable
private fun StudentContent(student: StudentDetails) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (!student.photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = stringResource(id = R.string.student_photo_content_desc)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        Text(
            text = "${student.firstName} ${student.lastName}",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = student.email)
    }
}

