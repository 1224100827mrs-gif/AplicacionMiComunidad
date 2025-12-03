package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelMapaPublico

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaMapaPublico(
    onNavegarAtras: () -> Unit,
    viewModel: ViewModelMapaPublico = hiltViewModel()
) {
    val reportes by viewModel.reportesPublicos.collectAsState()
    val estaCargando by viewModel.estaCargando.collectAsState()

    // Posición inicial: Dolores Hidalgo
    val doloresHidalgo = LatLng(21.156100, -100.934200)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(doloresHidalgo, 14f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mapa de Reportes - Público") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Mostrar información */ }) {
                        Icon(Icons.Default.Info, contentDescription = "Información")
                    }
                }
            )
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
                properties = MapProperties(
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = true,
                    compassEnabled = true
                )
            ) {
                // Marcador de Dolores Hidalgo
                Marker(
                    state = MarkerState(position = doloresHidalgo),
                    title = "Dolores Hidalgo, Gto.",
                    snippet = "Cuna de la Independencia Nacional"
                )

                // Marcadores de reportes públicos (solo aprobados y resueltos)
                reportes.forEach { reporte ->
                    Marker(
                        state = MarkerState(
                            position = LatLng(reporte.latitud, reporte.longitud)
                        ),
                        title = reporte.titulo,
                        snippet = "Tipo: ${reporte.tipo.name} • Estado: ${reporte.estado.name}"
                    )
                }
            }

            // Leyenda
            LeyendaMapaPublico(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            )

            // Indicador de carga
            if (estaCargando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Información para usuarios no autenticados
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Inicia sesión para crear reportes y ver más detalles",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun LeyendaMapaPublico(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                "Leyenda",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            LeyendaItemPublico("Baches", Color(0xFFF44336))
            LeyendaItemPublico("Alumbrado", Color(0xFFFFC107))
            LeyendaItemPublico("Basura", Color(0xFF4CAF50))
            LeyendaItemPublico("Agua", Color(0xFF2196F3))
            LeyendaItemPublico("Otros", Color(0xFFFF9800))
        }
    }
}

@Composable
fun LeyendaItemPublico(tipo: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = tipo,
            style = MaterialTheme.typography.labelSmall
        )
    }
}