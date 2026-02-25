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
import com.example.mygesfethisedjai.domain.model.ClassItem
import com.example.mygesfethisedjai.ui.component.ErrorView
import com.example.mygesfethisedjai.ui.component.LoadingView
import com.example.mygesfethisedjai.ui.model.UiState

@Composable
fun ClassesScreen(
    uiState: UiState<List<ClassItem>>,
    onClassClick: (ClassItem) -> Unit
) {
    when {
        uiState.isLoading -> LoadingView()
        uiState.error != null -> ErrorView(
            message = uiState.error,
            onRetry = null
        )
        uiState.data == null -> Text(text = stringResource(id = R.string.classes_empty))
        else -> ClassesList(items = uiState.data, onClassClick = onClassClick)
    }
}

@Composable
private fun ClassesList(
    items: List<ClassItem>,
    onClassClick: (ClassItem) -> Unit
) {
    if (items.isEmpty()) {
        Text(text = stringResource(id = R.string.classes_empty))
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(items) { classItem ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClassClick(classItem) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (classItem.name != null) {
                        Text(text = classItem.name)
                    }
                    if (classItem.year != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                id = R.string.classes_year_format,
                                classItem.year
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

