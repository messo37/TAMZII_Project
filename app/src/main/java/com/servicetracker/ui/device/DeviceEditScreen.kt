package com.servicetracker.ui.device

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.servicetracker.data.device.Device
import com.servicetracker.ui.DeviceViewModel
import com.servicetracker.ui.components.DevicePhoto
import com.servicetracker.util.PhotoStorage
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceEditScreen(
    deviceId: Long,
    viewModel: DeviceViewModel,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val scanner = GmsBarcodeScanning.getClient(context)

    var original by remember { mutableStateOf<Device?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var serialNumber by rememberSaveable { mutableStateOf("") }
    var customer by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var newPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }

    LaunchedEffect(deviceId) {
        val device = viewModel.getDevice(deviceId)
        if (device != null) {
            original = device
            if (name.isEmpty()) {
                name = device.name
                model = device.model
                serialNumber = device.serialNumber
                customer = device.customer
                location = device.location
                note = device.note
                photoPath = device.photoPath
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            photoPath = newPhotoPath
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = PhotoStorage.createImageFile(context)
            newPhotoPath = file.absolutePath
            cameraLauncher.launch(PhotoStorage.uriFor(context, file))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (deviceId == 0L) "Nové zariadenie" else "Upraviť zariadenie") },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DevicePhoto(
                photoPath = photoPath,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Odfotiť zariadenie")
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = false
                },
                label = { Text("Názov zariadenia *") },
                isError = nameError,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Model") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = serialNumber,
                onValueChange = { serialNumber = it },
                label = { Text("Sériové číslo") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                scanner.startScan()
                    .addOnSuccessListener { barcode ->
                        serialNumber = barcode.rawValue ?: ""
                    }
            }) {
                Text("Skenovať sériové číslo")
            }
            OutlinedTextField(
                value = customer,
                onValueChange = { customer = it },
                label = { Text("Zákazník") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Umiestnenie") },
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
                    if (name.isBlank()) {
                        nameError = true
                    } else {
                        val device = (original ?: Device(name = "")).copy(
                            name = name,
                            model = model,
                            serialNumber = serialNumber,
                            customer = customer,
                            location = location,
                            note = note,
                            photoPath = photoPath
                        )
                        viewModel.save(device, original?.photoPath, onDone)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Uložiť")
            }
        }
    }
}