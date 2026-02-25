package com.example.mygesfethisedjai.ui.screen.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.mygesfethisedjai.R
import com.example.mygesfethisedjai.domain.model.EmergencyContact
import com.example.mygesfethisedjai.domain.model.Profile
import com.example.mygesfethisedjai.ui.component.ErrorView
import com.example.mygesfethisedjai.ui.component.LoadingView
import com.example.mygesfethisedjai.ui.model.UiState
import com.example.mygesfethisedjai.ui.theme.PrimaryBlueDark
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ProfileScreen(
    uiState: UiState<Profile>,
    onLogout: () -> Unit,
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
        else -> ProfileContent(
            profile = uiState.data,
            onLogout = onLogout
        )
    }
}

// ---------------------------------------------------------------------------
// Main content
// ---------------------------------------------------------------------------

@Composable
private fun ProfileContent(
    profile: Profile,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = stringResource(id = R.string.action_logout),
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(stringResource(id = R.string.logout_confirm_message))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(id = R.string.action_logout))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(id = R.string.logout_cancel))
                }
            }
        )
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item { ProfileHero(profile = profile) }

        item {
            Spacer(modifier = Modifier.height(20.dp))
            IdentitySection(profile = profile)
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
            ContactSection(profile = profile)
        }

        item {
            val hasAddress = listOf(
                profile.address1, profile.address2,
                profile.city, profile.zipcode, profile.country
            ).any { !it.isNullOrBlank() }
            if (hasAddress) {
                Spacer(modifier = Modifier.height(12.dp))
                AddressSection(profile = profile)
            }
        }

        profile.emergencyContact?.let { ec ->
            val hasData = ec.firstname != null || ec.name != null ||
                    ec.mobile != null || ec.telephone != null
            if (hasData) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    EmergencySection(contact = ec)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text(
                    text = stringResource(id = R.string.action_logout),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Hero header with avatar
// ---------------------------------------------------------------------------

@Composable
private fun ProfileHero(profile: Profile) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(id = R.string.tab_profile),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            val initials = buildString {
                profile.firstName.firstOrNull()?.let { append(it) }
                profile.lastName.firstOrNull()?.let { append(it) }
            }.uppercase()

            if (!profile.photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = profile.photoUrl,
                    contentDescription = stringResource(id = R.string.profile_photo_content_desc),
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                        )
                        .border(
                            3.dp,
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "${profile.firstName} ${profile.lastName}",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )

            if (profile.email.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                )
            }

            if (profile.studentId != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${stringResource(id = R.string.profile_student_id)} : ${profile.studentId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Section cards with accent strip
// ---------------------------------------------------------------------------

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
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
                    .padding(16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                content()
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.4f)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = if (label.isNotBlank()) TextAlign.End else TextAlign.Start,
            modifier = Modifier.weight(0.6f)
        )
    }
}

// ---------------------------------------------------------------------------
// Sections
// ---------------------------------------------------------------------------

@Composable
private fun IdentitySection(profile: Profile) {
    SectionCard(title = stringResource(id = R.string.profile_identity)) {
        profile.civility?.let {
            InfoRow(stringResource(id = R.string.profile_civility), it)
        }
        profile.ine?.let {
            InfoRow(stringResource(id = R.string.profile_ine), it)
        }
        profile.birthdayMs?.let { ms ->
            val dateStr = try {
                Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault())
                    .format(
                        DateTimeFormatter.ofPattern(
                            "d MMMM yyyy", Locale.getDefault()
                        )
                    )
            } catch (_: Exception) {
                ms.toString()
            }
            InfoRow(stringResource(id = R.string.profile_birthday), dateStr)
        }
        profile.birthplace?.let {
            InfoRow(stringResource(id = R.string.profile_birthplace), it)
        }
        profile.birthCountry?.let {
            InfoRow(stringResource(id = R.string.profile_country), it)
        }
        profile.nationality?.let {
            InfoRow(stringResource(id = R.string.profile_nationality), it)
        }
    }
}

@Composable
private fun ContactSection(profile: Profile) {
    SectionCard(title = stringResource(id = R.string.profile_contact)) {
        InfoRow(
            stringResource(id = R.string.profile_email),
            profile.email.takeIf { it.isNotBlank() }
        )
        profile.personalMail?.let {
            InfoRow(stringResource(id = R.string.profile_personal_mail), it)
        }
        profile.mobile?.let {
            InfoRow(stringResource(id = R.string.profile_mobile), it)
        }
        profile.telephone?.let {
            InfoRow(stringResource(id = R.string.profile_telephone), it)
        }
    }
}

@Composable
private fun AddressSection(profile: Profile) {
    SectionCard(title = stringResource(id = R.string.profile_address)) {
        profile.address1?.let { InfoRow("", it) }
        profile.address2?.let { InfoRow("", it) }
        if (profile.city != null || profile.zipcode != null) {
            InfoRow(
                stringResource(id = R.string.profile_city_zip),
                listOfNotNull(profile.city, profile.zipcode).joinToString(" ")
            )
        }
        profile.country?.let {
            InfoRow(stringResource(id = R.string.profile_country), it)
        }
    }
}

@Composable
private fun EmergencySection(contact: EmergencyContact) {
    SectionCard(title = stringResource(id = R.string.profile_emergency)) {
        val fullName = listOfNotNull(contact.firstname, contact.name)
            .joinToString(" ")
            .takeIf { it.isNotBlank() }
        fullName?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        contact.mobile?.let {
            InfoRow(stringResource(id = R.string.profile_mobile), it)
        }
        contact.telephone?.let {
            InfoRow(stringResource(id = R.string.profile_telephone), it)
        }
        contact.workPhone?.let {
            InfoRow(stringResource(id = R.string.profile_telephone), it)
        }
    }
}
