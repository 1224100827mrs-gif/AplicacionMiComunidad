package mx.edu.utng.mrs.mycomunidad.presentacion.pantallas

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelCrearReporte

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearReporte(
    navController: NavController,
    onReporteCreado: () -> Unit,
    onNavegarAtras: () -> Unit,
    viewModel: ViewModelCrearReporte = hiltViewModel()
) {
    val contexto = LocalContext.current
    val estadoUI by viewModel.estadoUI.collectAsStateWithLifecycle()
    val ubicacion by viewModel.ubicacionActual.collectAsStateWithLifecycle()
    val estaObteniendoUbicacion by viewModel.estaObteniendoUbicacion.collectAsStateWithLifecycle()
    val errorUbicacion by viewModel.errorUbicacion.collectAsStateWithLifecycle()
    val titulo by remember { derivedStateOf { viewModel.titulo } }
    val descripcion by remember { derivedStateOf { viewModel.descripcion } }
    val tipoSeleccionado by remember { derivedStateOf { viewModel.tipoSeleccionado } }
    val gravedadSeleccionada by remember { derivedStateOf { viewModel.gravedadSeleccionada } }
    val mostrarError by remember { derivedStateOf { viewModel.mostrarError } }
    val mensajeError by remember { derivedStateOf { viewModel.mensajeError } }
    val imagenes by remember { derivedStateOf { viewModel.imagenes } }
    val seleccionarImagenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.agregarImagen(it) }
    }
    LaunchedEffect(estadoUI) {
        if (estadoUI is ViewModelCrearReporte.EstadoUI.Exito) {
            onReporteCreado()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear Reporte") },
                navigationIcon = {
                    IconButton(onClick = onNavegarAtras) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    if (viewModel.tieneDatos()) {
                        IconButton(onClick = { viewModel.limpiarFormulario() }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar formulario")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.crearReporte() },
                icon = { Icon(Icons.Default.Send, contentDescription = "Enviar reporte") },
                text = { Text("Enviar Reporte") },
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { viewModel.actualizarTitulo(it) },
                label = { Text("Título del reporte *") },
                placeholder = { Text("Ej: Bache grande en avenida principal") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = mostrarError && titulo.isBlank(),
                supportingText = {
                    if (mostrarError && titulo.isBlank()) Text("El título es requerido")
                    else Text("${titulo.length}/100")
                },
                trailingIcon = {
                    if (titulo.isNotBlank()) {
                        IconButton(onClick = { viewModel.actualizarTitulo("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                }
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { viewModel.actualizarDescripcion(it) },
                label = { Text("Descripción detallada *") },
                placeholder = { Text("Describe el problema con detalle...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                singleLine = false,
                maxLines = 5,
                isError = mostrarError && descripcion.isBlank(),
                supportingText = {
                    if (mostrarError && descripcion.isBlank()) Text("La descripción es requerida")
                    else Text("${descripcion.length}/500")
                }
            )

            Text("Tipo de problema:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoReporte.entries.forEach { tipo ->
                    TipoReporteItem(
                        tipo = tipo,
                        seleccionado = tipoSeleccionado == tipo,
                        onSeleccionar = { viewModel.actualizarTipo(tipo) }
                    )
                }
            }

            Text("Nivel de gravedad:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Baja", "Media", "Alta", "Urgente").forEach { gravedad ->
                    GravedadChip(
                        texto = gravedad,
                        seleccionado = gravedadSeleccionada == gravedad,
                        onClick = { viewModel.actualizarGravedad(gravedad) }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (ubicacion != null) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn,
                            contentDescription = "Ubicación",
                            tint = if (ubicacion != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text("Ubicación del Reporte *",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ubicacion != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (ubicacion != null) {
                        Text("Ubicación establecida correctamente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text("Lat: ${"%.6f".format(ubicacion?.latitude)}", style = MaterialTheme.typography.bodySmall)
                        Text("Lng: ${"%.6f".format(ubicacion?.longitude)}", style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text("Presiona un botón para establecer la ubicación",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.obtenerUbicacionActual() },
                            modifier = Modifier.weight(1f),
                            enabled = !estaObteniendoUbicacion
                        ) {
                            if (estaObteniendoUbicacion) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("Obteniendo...")
                            } else {
                                Icon(Icons.Default.MyLocation, contentDescription = "Ubicación actual", modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Actual")
                            }
                        }
                        Button(onClick = { navController.navigate("seleccion_ubicacion") { launchSingleTop = true } }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Map, contentDescription = "Seleccionar en mapa", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Mapa")
                        }
                        Button(onClick = { navController.navigate("input_coordenadas") { launchSingleTop = true } }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Edit, contentDescription = "Ingresar coordenadas", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Manual")
                        }
                    }
                    errorUbicacion?.let { error ->
                        Spacer(Modifier.height(8.dp))
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Imágenes (opcional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Puedes agregar hasta 5 imágenes. ${imagenes.size}/5",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    if (imagenes.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                            Text("No hay imágenes seleccionadas",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            itemsIndexed(imagenes, key = { index, imagen -> "$index-${imagen.hashCode()}" }) { index, imagenUri ->
                                Box(modifier = Modifier.size(100.dp)) {
                                    AsyncImage(model = imagenUri,
                                        contentDescription = "Imagen del reporte",
                                        modifier = Modifier.size(100.dp).clip(MaterialTheme.shapes.medium),
                                        contentScale = ContentScale.Crop)
                                    IconButton(onClick = { viewModel.eliminarImagen(index) }, modifier = Modifier.align(Alignment.TopEnd).size(24.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Eliminar imagen", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { seleccionarImagenLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.weight(1f), enabled = imagenes.size < 5) {
                            Icon(Icons.Default.Photo, contentDescription = "Seleccionar imagen")
                            Spacer(Modifier.width(8.dp))
                            Text("Agregar Imagen")
                        }
                        if (imagenes.isNotEmpty()) {
                            OutlinedButton(onClick = { viewModel.limpiarImagenes() }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                                Icon(Icons.Default.Delete, contentDescription = "Limpiar imágenes")
                                Spacer(Modifier.width(8.dp))
                                Text("Limpiar")
                            }
                        }
                    }
                    if (imagenes.size >= 5) {
                        Spacer(Modifier.height(8.dp))
                        Text("Límite de 5 imágenes alcanzado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (mostrarError) {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(Modifier.width(12.dp))
                        Text(mensajeError, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.mostrarError = false; viewModel.mensajeError = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            if (estadoUI is ViewModelCrearReporte.EstadoUI.Cargando) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(8.dp))
                        Text("Creando reporte...")
                    }
                }
            }

            if (estadoUI is ViewModelCrearReporte.EstadoUI.Exito) {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Éxito", tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text("¡Reporte creado exitosamente!", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun TipoReporteItem(tipo: TipoReporte, seleccionado: Boolean, onSeleccionar: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().selectable(selected = seleccionado, onClick = onSeleccionar).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = when (tipo) {
                TipoReporte.BACHE -> "Bache"
                TipoReporte.ALUMBRADO -> "Alumbrado público"
                TipoReporte.BASURA -> "Basura acumulada"
                TipoReporte.AGUA -> "Problema de agua"
                TipoReporte.OTRO -> "Otro"
            }, style = MaterialTheme.typography.bodyMedium)
            Text(text = when (tipo) {
                TipoReporte.BACHE -> "Huecos o daños en el pavimento"
                TipoReporte.ALUMBRADO -> "Lámparas quemadas o dañadas"
                TipoReporte.BASURA -> "Basura en vía pública"
                TipoReporte.AGUA -> "Fugas o falta de agua"
                TipoReporte.OTRO -> "Otro tipo de problema"
            }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GravedadChip(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val colors = when (texto) {
        "Baja" -> Color(0xFF4CAF50) to Color(0xFFE8F5E8)
        "Media" -> Color(0xFF2196F3) to Color(0xFFE3F2FD)
        "Alta" -> Color(0xFFFF9800) to Color(0xFFFFF3E0)
        else -> Color(0xFFF44336) to Color(0xFFFFEBEE)
    }
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(text = texto) },
        colors = FilterChipDefaults.filterChipColors(
            selectedLabelColor = colors.first,
            selectedContainerColor = colors.second
        )
    )
}
