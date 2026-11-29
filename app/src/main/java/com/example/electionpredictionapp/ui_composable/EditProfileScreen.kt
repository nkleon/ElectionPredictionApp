package com.example.electionpredictionapp.ui_composable

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.electionpredictionapp.dataclasses.User
import com.example.electionpredictionapp.ui.theme.ElectionPredictionAppTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

@Preview(showBackground = true)
@Composable
private fun PreviewEditProfileScreen() {
    val sampleUser = User(
        "", "John", "Doe", "1995-01-15", "Male",
        "Administrator"
    )
    ElectionPredictionAppTheme {
        EditProfileScreen(
            user = sampleUser,
            onCancel = {},
            onSave = { _, _, _, _, /*_*/ -> }
        )
    }
}

@Composable
fun EditProfileScreen(
    user: User, onCancel: () -> Unit,
    onSave: (
        firstName: String, lastName: String, dateOfBirth: String, gender: String,
    ) -> Unit
) {
    var firstName by remember(user.id, user.firstName) { mutableStateOf(user.firstName) }
    var lastName by remember(user.id, user.lastName) { mutableStateOf(user.lastName) }
    var dateOfBirth by remember(user.id, user.dateOfBirth) { mutableStateOf(user.dateOfBirth) }
    var gender by remember(user.id, user.gender) { mutableStateOf(user.gender) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val initialSelectedMillis = remember(user.dateOfBirth) {
        try {
            LocalDate.parse(user.dateOfBirth).atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli()
        } catch (_: DateTimeParseException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialSelectedMillis)

    Scaffold(
        topBar = { MenuTopBar(title = "Edit Profile", onBackClick = onCancel) }
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize().padding(innerPadding).padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = firstName,
                onValueChange = {
                    firstName = it
                    error = null
                },
                label = { Text("First name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = {
                    lastName = it
                    error = null
                },
                label = { Text("Last name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Date of birth", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(dateOfBirth.ifBlank { "Select date of birth" })
            }

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let { millis ->
                                    dateOfBirth = Instant.ofEpochMilli(millis)
                                        .atZone(ZoneOffset.UTC)
                                        .toLocalDate()
                                        .toString()
                                    error = null
                                }
                                showDatePicker = false
                            }
                        ) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            Text("Gender", style = MaterialTheme.typography.titleMedium)
            Row(
                Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf("Male", "Female").forEach { option ->
                    val isSelected = gender == option
                    Row(
                        modifier = Modifier.selectable(
                            selected = isSelected,
                            onClick = {
                                gender = option
                                error = null
                            },
                            role = Role.RadioButton
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = null
                        )
                        Text(
                            text = option,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val trimmedFirstName = firstName.trim()
                        val trimmedLastName = lastName.trim()
                        val trimmedDob = dateOfBirth.trim()
                        val trimmedGender = gender.trim()

                        val parsedDate = try {
                            LocalDate.parse(trimmedDob)
                        } catch (_: DateTimeParseException) {
                            null
                        } catch (_: IllegalArgumentException) {
                            null
                        }

                        error = when {
                            trimmedFirstName.isBlank() || trimmedLastName.isBlank() ->
                                "Enter your first and last name."
                            parsedDate == null || parsedDate.isAfter(LocalDate.now()) ->
                                "Enter a valid date of birth in YYYY-MM-DD format."
                            trimmedGender.isBlank() ->
                                "Select a gender."
                            else -> null
                        }

                        if (error == null) {
                            onSave(
                                trimmedFirstName,
                                trimmedLastName,
                                trimmedDob,
                                trimmedGender
                            )
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
private fun MenuTopBar(title: String, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 10.dp
    ) {
        Row(
            Modifier.statusBarsPadding().fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Go back"
                )
            }
            Text(
                text = title,
                modifier = Modifier.padding(start = 12.dp),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}