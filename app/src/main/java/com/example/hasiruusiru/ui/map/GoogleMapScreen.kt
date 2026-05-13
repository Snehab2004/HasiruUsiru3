package com.example.hasiru_usiru.ui.map
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.hasiru_usiru.utils.calculateOxygen
import com.example.hasiru_usiru.viewmodel.TreeViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.example.hasiruusiru.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleMapScreen(
    selectedMode: String,
    viewModel: TreeViewModel
) {

    val context = LocalContext.current

    val fusedClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(12.9716, 77.5946),
            15f
        )
    }

    val trees by viewModel.trees.observeAsState(emptyList())
    // ✅ Prevent stale selectedMode in GoogleMap callbacks
    val currentMode by rememberUpdatedState(selectedMode)

    var selectedLocation by remember {
        mutableStateOf<LatLng?>(null)
    }

    var currentLocation by remember {
        mutableStateOf<LatLng?>(null)
    }

    val sheetState = rememberModalBottomSheetState()

    // 📍 Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {

            getCurrentLocation(
                context,
                fusedClient
            ) {

                currentLocation = it

                cameraPositionState.position =
                    CameraPosition.fromLatLngZoom(it, 17f)
            }
        }
    }

    // 📍 Initial location fetch
    LaunchedEffect(Unit) {

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            getCurrentLocation(
                context,
                fusedClient
            ) {

                currentLocation = it

                cameraPositionState.position =
                    CameraPosition.fromLatLngZoom(it, 17f)
            }

        } else {

            permissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    // 🌳 TREE BOTTOM SHEET
    if (
        selectedLocation != null &&
        selectedMode == "tree"
    ) {

        ModalBottomSheet(
            onDismissRequest = {
                selectedLocation = null
            },
            sheetState = sheetState
        ) {

            AddTreeBottomSheet(

                onSave = { species, girth, imageUri ->

                    val oxygen =
                        calculateOxygen(girth, species)

                    viewModel.addTree(
                        lat = selectedLocation!!.latitude,
                        lng = selectedLocation!!.longitude,
                        species = species,
                        girth = girth.toDouble(),
                        oxygen = oxygen.toDouble(),
                        isEmptyPit = false,
                        imageUri = imageUri
                    )

                    selectedLocation = null
                },

                onClose = {
                    selectedLocation = null
                }
            )
        }
    }

    // 🌍 MAIN UI
    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        GoogleMap(

            modifier = Modifier.fillMaxSize(),

            cameraPositionState = cameraPositionState,

            onMapClick = { latLng ->

                when (currentMode){

                    "tree" -> {

                        selectedLocation = latLng
                    }

                    "empty" -> {

                        viewModel.addTree(

                            lat = latLng.latitude,

                            lng = latLng.longitude,

                            species = "Empty Pit",

                            girth = 0.0,

                            oxygen = 0.0,

                            isEmptyPit = true,

                            imageUri = null
                        )
                    }
                }
            }
        ) {

            // 📍 CURRENT LOCATION
            currentLocation?.let {

                Marker(

                    state = rememberMarkerState(
                        position = it
                    ),

                    title = "📍 You",

                    icon = bitmapDescriptorFromVector(
                        context,
                        R.drawable.ic_tree
                    )
                )
            }

            // 🌳 TREES + 🚫 EMPTY PITS
            trees.forEach { tree ->

                val position = LatLng(
                    tree.lat,
                    tree.lng
                )

                val markerState =
                    rememberMarkerState(
                        position = position
                    )

                // 🚫 EMPTY PIT
                if (tree.isEmptyPit) {

                    Marker(

                        state = markerState,

                        title = "🚫 Empty Pit",

                        snippet = "Available planting spot",

                        icon = bitmapDescriptorFromVector(
                            context,
                            R.drawable.ic_empty
                        ),

                        onClick = {

                            // ✅ Show info window
                            markerState.showInfoWindow()

                            // ✅ Prevent red Google marker
                            true
                        }
                    )

                } else {

                    // 🌳 TREE MARKER
                    MarkerInfoWindowContent(

                        state = markerState,

                        onClick = {

                            // ✅ Allow popup behavior
                            false
                        }

                    ) {

                        Card(

                            modifier = Modifier.width(250.dp),

                            shape = RoundedCornerShape(24.dp),

                            elevation = CardDefaults.cardElevation(10.dp)

                        ) {

                            Column {

                                tree.imageUri?.let {

                                    AsyncImage(

                                        model = it,

                                        contentDescription = null,

                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp),

                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Column(
                                    modifier = Modifier.padding(14.dp)
                                ) {

                                    Text(
                                        text = "🌳 ${tree.species}",
                                        style = MaterialTheme.typography.titleLarge
                                    )

                                    Spacer(
                                        modifier = Modifier.height(8.dp)
                                    )

                                    Text("🌬 Oxygen: ${tree.oxygen}")

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text("📏 Girth: ${tree.girth} cm")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 📍 LOCATION BUTTON
        FloatingActionButton(

            onClick = {

                currentLocation?.let {

                    cameraPositionState.position =
                        CameraPosition.fromLatLngZoom(
                            it,
                            17f
                        )
                }
            },

            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)

        ) {

            Text("📍")
        }
    }
}

// 📍 LOCATION HELPER
fun getCurrentLocation(

    context: Context,

    client: com.google.android.gms.location.FusedLocationProviderClient,

    onResult: (LatLng) -> Unit

) {

    if (
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) != PackageManager.PERMISSION_GRANTED
    ) return

    client.lastLocation.addOnSuccessListener { location ->

        location?.let {

            onResult(
                LatLng(
                    it.latitude,
                    it.longitude
                )
            )
        }
    }
}