package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelSeleccionUbicacion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSeleccionUbicacionCompleta(
    navController: NavController,
    ubicacionInicial: LatLng = LatLng(19.4326, -99.1332),
    onUbicacionSeleccionada: (LatLng) -> Unit,
    onCancelar: () -> Unit,
    viewModel: ViewModelSeleccionUbicacion = hiltViewModel()
) {
    val ubicacionSeleccionada by viewModel.ubicacionSeleccionada.collectAsState()
    val ubicacionActual by viewModel.ubicacionActual.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        if (ubicacionSeleccionada == null) {
            viewModel.seleccionarUbicacion(ubicacionInicial)
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            ubicacionSeleccionada ?: ubicacionInicial,
            15f
        )
    }

    LaunchedEffect(ubicacionSeleccionada) {
        ubicacionSeleccionada?.let { ubicacion ->
            cameraPositionState.position = CameraPosition.fromLatLngZoom(ubicacion, 15f)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Seleccionar Ubicación") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Cancelar")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            ubicacionSeleccionada?.let { onUbicacionSeleccionada(it) }
                        },
                        enabled = ubicacionSeleccionada != null
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Confirmar")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FloatingActionButton(
                    onClick = { viewModel.obtenerUbicacionActual() },
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    if (estaCargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.MyLocation, contentDescription = "Mi ubicación")
                    }
                }

                // Botón para input manual
                FloatingActionButton(
                    onClick = {
                        navController.navigate("input_coordenadas") {
                            launchSingleTop = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Ingresar coordenadas")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapClick = { nuevaUbicacion ->
                    viewModel.seleccionarUbicacion(nuevaUbicacion)
                },
                properties = MapProperties(
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    compassEnabled = true,
                    mapToolbarEnabled = true
                )
            ) {
                ubicacionSeleccionada?.let { ubicacion ->
                    Marker(
                        state = MarkerState(position = ubicacion),
                        title = "Ubicación seleccionada",
                        snippet = "Lat: ${"%.6f".format(ubicacion.latitude)}, Lng: ${"%.6f".format(ubicacion.longitude)}"
                    )
                }
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Ubicación seleccionada:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (ubicacionSeleccionada != null) {
                        Text(
                            text = "Lat: ${"%.6f".format(ubicacionSeleccionada!!.latitude)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Lng: ${"%.6f".format(ubicacionSeleccionada!!.longitude)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "Presiona en el mapa para seleccionar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Mostrar errores
            error?.let { mensajeError ->
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = mensajeError,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.limpiarError() }
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Cerrar",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}