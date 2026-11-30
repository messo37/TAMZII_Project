package com.servicetracker.ui.record

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.servicetracker.data.record.ServiceRecord
import com.servicetracker.ui.DeviceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordEditScreen(
    deviceId: Long,
    recordId: Long,
    viewModel: DeviceViewModel,
    onDone: () -> Unit
) {
    var original by remember { mutableStateOf<ServiceRecord?>(null) }
    var description by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var descriptionError by remember { mutableStateOf(false) }

    LaunchedEffect(recordId) {
        val record = viewModel.getRecord(recordId)
        if (record != null) {
            original = record
            if (description.isEmpty()) {
                description = record.description
                note = record.note
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (recordId == 0L) "Nový zásah" else "Upraviť zásah") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Späť")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    descriptionError = false
                },
                label = { Text("Popis práce *") },
                isError = descriptionError,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Poznámka") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    if (description.isBlank()) {
                        descriptionError = true
                    } else {
                        val record = (original ?: ServiceRecord(deviceId = deviceId, description = "")).copy(
                            description = description,
                            note = note
                        )
                        viewModel.saveRecord(record, onDone)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Uložiť")
            }
        }
    }
}