package com.example.hasiru_usiru.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File

@Composable
fun AddTreeBottomSheet(
    onSave: (String, Float, String?) -> Unit,
    onClose: () -> Unit
) {

    val context = LocalContext.current

    var species by remember { mutableStateOf("") }
    var girth by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // 📷 Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            species = listOf("Neem", "Peepal", "Honge").random()
        }
    }

    // 🔐 Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera(context, cameraLauncher) { uri ->
                imageUri = uri
            }
        }
    }

    fun openCamera() {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            launchCamera(context, cameraLauncher) { uri ->
                imageUri = uri
            }
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // 🔥 FIXED COLUMN (keyboard-safe)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()) // ✅ scroll
            .imePadding() // ✅ move above keyboard
    ) {

        Text("Add Tree 🌳", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { openCamera() }) {
            Text("📷 Take Photo")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 🖼 Image preview
        imageUri?.let {
            AsyncImage(
                model = it,
                contentDescription = "Tree Image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = species,
            onValueChange = { species = it },
            label = { Text("Species") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = girth,
            onValueChange = { girth = it },
            label = { Text("Girth (cm)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (species.isNotEmpty() && girth.isNotEmpty()) {
                    onSave(species, girth.toFloat(), imageUri?.toString())
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Tree")
        }

        TextButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }

        // ✅ EXTRA SPACE (prevents keyboard overlap)
        Spacer(modifier = Modifier.height(32.dp))
    }
}


// 📷 CAMERA HELPER
fun launchCamera(
    context: android.content.Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Uri>,
    onUriReady: (Uri) -> Unit
) {
    try {
        val file = File(
            context.cacheDir,
            "tree_${System.currentTimeMillis()}.jpg"
        )

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        onUriReady(uri)
        launcher.launch(uri)

    } catch (e: Exception) {
        e.printStackTrace()
    }
}