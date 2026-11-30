package com.servicetracker.ui.device

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.servicetracker.data.device.Device
import com.servicetracker.data.record.ServiceRecord
import com.servicetracker.ui.DeviceViewModel
import com.servicetracker.ui.components.DevicePhoto
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
    deviceId: Long,
    viewModel: DeviceViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddRecord: () -> Unit,
    onRecordClick: (Long) -> Unit
) {
    var device by remember { mutableStateOf<Device?>(null) }
    var records by remember { mutableStateOf(listOf<ServiceRecord>()) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deviceId) {
        device = viewModel.getDevice(deviceId)
        records = viewModel.getRecords(deviceId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail zariadenia") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Späť")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Upraviť")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Zmazať")
                    }
                }
            )
        }
    ) { padding ->
        val d = device
        if (d != null) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DevicePhoto(
                    photoPath = d.photoPath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                InfoRow("Názov", d.name)
                InfoRow("Model", d.model)
                InfoRow("Sériové číslo", d.serialNumber)
                InfoRow("Zákazník", d.customer)
                InfoRow("Umiestnenie", d.location)
                InfoRow("Poznámka", d.note)
                InfoRow("Pridané", SimpleDateFormat("d. M. yyyy HH:mm").format(Date(d.createdAt)))

                Text("História zásahov", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onAddRecord) {
                    Text("Pridať zásah")
                }
                if (records.isEmpty()) {
                    Text("Zatiaľ žiadne zásahy")
                }
                records.forEach { record ->
                    RecordRow(record = record, onClick = { onRecordClick(record.id) })
                }
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Zmazať zariadenie?") },
                    text = { Text("Zariadenie, jeho fotka aj zásahy budú odstránené.") },
                    confirmButton = {
                        TextButton(onClick = { viewModel.delete(d, onBack) }) {
                            Text("Zmazať")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Zrušiť")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(Modifier.padding(top = 8.dp))
    }
}

@Composable
fun RecordRow(record: ServiceRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(record.description, style = MaterialTheme.typography.titleMedium)
            Text(SimpleDateFormat("d. M. yyyy HH:mm").format(Date(record.createdAt)))
            Text(if (record.done) "Hotové" else "Otvorené")
            if (record.note.isNotBlank()) {
                Text(record.note)
            }
        }
    }
}