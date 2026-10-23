package com.servicetracker.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material3.OutlinedButton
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
import androidx.core.content.ContextCompat
import com.servicetracker.data.Device
import com.servicetracker.ui.DeviceViewModel
import com.servicetracker.util.PhotoStorage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceEditScreen(
    deviceId: Long,
    viewModel: DeviceViewModel,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val isNew = deviceId == 0L

    var name by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var serialNumber by rememberSaveable { mutableStateOf("") }
    var customer by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var savedPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPhotoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var nameError by rememberSaveable { mutableStateOf(false) }
    var formFilled by rememberSaveable { mutableStateOf(isNew) }
    var saving by rememberSaveable { mutableStateOf(false) }

    var original by remember { mutableStateOf<Device?>(null) }

    LaunchedEffect(deviceId) {
        if (!isNew) {
            val device = viewModel.getDevice(deviceId)
            original = device
            if (device != null && !formFilled) {
                name = device.name
                model = device.model
                serialNumber = device.serialNumber
                customer = device.customer
                location = device.location
                note = device.note
                photoPath = device.photoPath
                savedPhotoPath = device.photoPath
                formFilled = true
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val newPath = pendingPhotoPath
        if (success && newPath != null) {
            if (photoPath != null && photoPath != savedPhotoPath) {
                PhotoStorage.delete(photoPath)
            }
            photoPath = newPath
        } else {
            PhotoStorage.delete(newPath)
        }
        pendingPhotoPath = null
    }

    fun openCamera() {
        val file = PhotoStorage.createImageFile(context)
        pendingPhotoPath = file.absolutePath
        try {
            takePictureLauncher.launch(PhotoStorage.uriFor(context, file))
        } catch (e: ActivityNotFoundException) {
            PhotoStorage.delete(file.absolutePath)
            pendingPhotoPath = null
            Toast.makeText(context, "Fotoaparát nie je dostupný", Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openCamera()
        else Toast.makeText(context, "Bez povolenia nie je možné fotiť", Toast.LENGTH_SHORT).show()
    }

    fun onTakePhotoClick() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) openCamera() else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    fun cancel() {
        if (photoPath != null && photoPath != savedPhotoPath) {
            PhotoStorage.delete(photoPath)
        }
        onDone()
    }

    fun save() {
        if (name.isBlank()) {
            nameError = true
            return
        }
        if (saving) return
        saving = true
        val base = original ?: Device(name = "")
        val device = base.copy(
            name = name.trim(),
            model = model.trim(),
            serialNumber = serialNumber.trim(),
            customer = customer.trim(),
            location = location.trim(),
            note = note.trim(),
            photoPath = photoPath
        )
        viewModel.save(device, originalPhotoPath = savedPhotoPath, onDone = onDone)
    }

    BackHandler { cancel() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Nové zariadenie" else "Upraviť zariadenie") },
                navigationIcon = {
                    IconButton(onClick = { cancel() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Späť")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .imePadding()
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onTakePhotoClick() }) {
                    Text(if (photoPath == null) "Odfotiť zariadenie" else "Odfotiť znova")
                }
                if (photoPath != null) {
                    OutlinedButton(onClick = {
                        if (photoPath != savedPhotoPath) PhotoStorage.delete(photoPath)
                        photoPath = null
                    }) {
                        Text("Odstrániť fotku")
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = false },
                label = { Text("Názov zariadenia *") },
                isError = nameError,
                supportingText = if (nameError) {
                    { Text("Názov je povinný") }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = serialNumber,
                onValueChange = { serialNumber = it },
                label = { Text("Sériové číslo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customer,
                onValueChange = { customer = it },
                label = { Text("Zákazník") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Umiestnenie") },
                singleLine = true,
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
                onClick = { save() },
                enabled = (isNew || original != null) && !saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Uložiť")
            }
        }
    }
}