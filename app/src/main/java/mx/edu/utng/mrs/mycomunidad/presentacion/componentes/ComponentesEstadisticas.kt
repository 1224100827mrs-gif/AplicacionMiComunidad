package mx.edu.utng.mrs.mycomunidad.presentacion.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.FiltrosEstadisticas
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogoFiltros(
    filtrosActuales: FiltrosEstadisticas,
    onFiltrosActualizados: (FiltrosEstadisticas) -> Unit,
    onLimpiarFiltros: () -> Unit,
    onCancelar: () -> Unit
) {
    var tipoSeleccionado by remember { mutableStateOf(filtrosActuales.tipo) }
    var estadoSeleccionado by remember { mutableStateOf(filtrosActuales.estado) }
    var gravedadSeleccionada by remember { mutableStateOf(filtrosActuales.gravedad) }

    Dialog(onDismissRequest = onCancelar) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 500.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "Filtrar Estadísticas",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Text(
                    "Tipo de Reporte",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                TipoReporte.values().forEach { tipo ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = tipoSeleccionado == tipo,
                            onClick = {
                                tipoSeleccionado = if (tipoSeleccionado == tipo) null else tipo
                            }
                        )
                        Text(
                            text = tipo.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Estado del Reporte",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                EstadoReporte.values().forEach { estado ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = estadoSeleccionado == estado,
                            onClick = {
                                estadoSeleccionado = if (estadoSeleccionado == estado) null else estado
                            }
                        )
                        Text(
                            text = estado.name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Gravedad",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                val nivelesGravedad = listOf("Baja", "Media", "Alta", "Crítica")
                nivelesGravedad.forEach { gravedad ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(
                            selected = gravedadSeleccionada == gravedad,
                            onClick = {
                                gravedadSeleccionada = if (gravedadSeleccionada == gravedad) null else gravedad
                            }
                        )
                        Text(
                            text = gravedad,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onLimpiarFiltros) {
                        Text("Limpiar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = onCancelar) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onFiltrosActualizados(
                                FiltrosEstadisticas(
                                    fechaInicio = filtrosActuales.fechaInicio,
                                    fechaFin = filtrosActuales.fechaFin,
                                    tipo = tipoSeleccionado,
                                    estado = estadoSeleccionado,
                                    gravedad = gravedadSeleccionada
                                )
                            )
                        }
                    ) {
                        Text("Aplicar")
                    }
                }
            }
        }
    }
}

@Composable
fun GraficaBarrasTipoReal(distribucion: Map<TipoReporte, Int>) {
    if (distribucion.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val maxValue = distribucion.values.maxOrNull() ?: 1
    val tipos = distribucion.entries.sortedBy { it.key.ordinal }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val barWidth = size.width / (tipos.size * 2)
            val maxBarHeight = size.height * 0.6f
            val spacing = barWidth / 2

            tipos.forEachIndexed { index, (tipo, cantidad) ->
                val barHeight = (cantidad.toFloat() / maxValue) * maxBarHeight
                val x = spacing + index * (barWidth + spacing)
                val y = size.height - barHeight - 40f

                drawRect(
                    color = obtenerColorTipo(tipo),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    style = Fill
                )

                drawRect(
                    color = Color.Black,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    style = Stroke(width = 1f)
                )

                drawTextSimple(
                    text = cantidad.toString(),
                    topLeft = Offset(x + barWidth / 4, y - 20f),
                    color = Color.Black,
                    fontSize = 12f
                )

                val nombreTipo = when (tipo) {
                    TipoReporte.BACHE -> "Bache"
                    TipoReporte.ALUMBRADO -> "Alumbrado"
                    TipoReporte.BASURA -> "Basura"
                    TipoReporte.AGUA -> "Agua"
                    TipoReporte.OTRO -> "Otro"
                }

                drawTextSimple(
                    text = nombreTipo,
                    topLeft = Offset(x - 5f, size.height - 10f),
                    color = Color.Black,
                    fontSize = 10f
                )
            }
        }
    }
}

@Composable
fun GraficaPastelEstadoReal(distribucion: Map<EstadoReporte, Int>) {
    if (distribucion.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val total = distribucion.values.sum().toFloat()
    val estados = distribucion.entries.toList()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val center = Offset(size.width / 2, size.height / 2)
            val radius = min(size.width, size.height) * 0.25f
            var startAngle = -90f

            estados.forEach { (estado, cantidad) ->
                val sweepAngle = (cantidad / total) * 360f
                val color = obtenerColorEstado(estado)

                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Fill
                )

                drawArc(
                    color = Color.Black,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = 1f)
                )

                startAngle += sweepAngle
            }

            estados.forEachIndexed { index, (estado, cantidad) ->
                val yPosition = 20f + index * 25f
                val porcentaje = if (total > 0) (cantidad * 100 / total) else 0

                drawRect(
                    color = obtenerColorEstado(estado),
                    topLeft = Offset(20f, yPosition),
                    size = Size(15f, 15f)
                )

                val nombreEstado = when (estado) {
                    EstadoReporte.PENDIENTE -> "Pendiente"
                    EstadoReporte.APROBADO -> "Aprobado"
                    EstadoReporte.RECHAZADO -> "Rechazado"
                    EstadoReporte.RESUELTO -> "Resuelto"
                }

                val texto = "$nombreEstado: $cantidad (${porcentaje.toInt()}%)"
                drawTextSimple(
                    text = texto,
                    topLeft = Offset(45f, yPosition + 12f),
                    color = Color.Black,
                    fontSize = 12f
                )
            }
        }
    }
}

@Composable
fun GraficaLineasTendenciaReal(tendencia: Map<String, Int>) {
    if (tendencia.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val valores = tendencia.values.toList()
    val etiquetas = tendencia.keys.toList()
    val maxValue = valores.maxOrNull() ?: 1

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp)
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val chartHeight = size.height * 0.7f
            val chartWidth = size.width * 0.9f
            val startX = size.width * 0.05f
            val startY = size.height * 0.15f

            for (i in 0..4) {
                val y = startY + (chartHeight / 4) * i
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(startX, y),
                    end = Offset(startX + chartWidth, y),
                    strokeWidth = 1f
                )

                val value = (maxValue * (4 - i) / 4)
                drawTextSimple(
                    text = value.toInt().toString(),
                    topLeft = Offset(5f, y - 5f),
                    color = Color.Black,
                    fontSize = 10f
                )
            }

            val points = valores.mapIndexed { index, value ->
                val x = startX + (chartWidth / (valores.size - 1)) * index
                val y = startY + chartHeight - (value.toFloat() / maxValue) * chartHeight
                Offset(x, y)
            }

            if (points.size > 1) {
                for (i in 0 until points.size - 1) {
                    drawLine(
                        color = Color(0xFF2196F3),
                        start = points[i],
                        end = points[i + 1],
                        strokeWidth = 3f
                    )
                }
            }

            points.forEach { point ->
                drawCircle(
                    color = Color(0xFF2196F3),
                    center = point,
                    radius = 5f
                )
            }

            etiquetas.forEachIndexed { index, etiqueta ->
                val x = startX + (chartWidth / (etiquetas.size - 1)) * index
                drawTextSimple(
                    text = etiqueta,
                    topLeft = Offset(x - 10f, startY + chartHeight + 15f),
                    color = Color.Black,
                    fontSize = 10f
                )
            }
        }
    }
}

@Composable
fun GraficaBarrasEficienciaReal(eficiencia: Map<TipoReporte, Double>) {
    if (eficiencia.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay datos para mostrar",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val tipos = eficiencia.entries.sortedBy { it.key.ordinal }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val barWidth = size.width / (tipos.size * 2)
            val maxBarHeight = size.height * 0.6f
            val spacing = barWidth / 2

            tipos.forEachIndexed { index, (tipo, porcentaje) ->
                val barHeight = (porcentaje.toFloat() / 100f) * maxBarHeight
                val x = spacing + index * (barWidth + spacing)
                val y = size.height - barHeight - 40f

                drawRect(
                    color = obtenerColorTipo(tipo).copy(alpha = 0.8f),
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    style = Fill
                )

                drawRect(
                    color = Color.Black,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barHeight),
                    style = Stroke(width = 1f)
                )

                drawTextSimple(
                    text = "${porcentaje.toInt()}%",
                    topLeft = Offset(x + barWidth / 4, y - 20f),
                    color = Color.Black,
                    fontSize = 12f
                )

                val nombreTipo = when (tipo) {
                    TipoReporte.BACHE -> "Bache"
                    TipoReporte.ALUMBRADO -> "Alumbrado"
                    TipoReporte.BASURA -> "Basura"
                    TipoReporte.AGUA -> "Agua"
                    TipoReporte.OTRO -> "Otro"
                }

                drawTextSimple(
                    text = nombreTipo,
                    topLeft = Offset(x - 5f, size.height - 10f),
                    color = Color.Black,
                    fontSize = 10f
                )
            }
        }
    }
}

private fun obtenerColorTipo(tipo: TipoReporte): Color {
    return when (tipo) {
        TipoReporte.BACHE -> Color(0xFFFF6B6B)
        TipoReporte.ALUMBRADO -> Color(0xFF4ECDC4)
        TipoReporte.BASURA -> Color(0xFF45B7D1)
        TipoReporte.AGUA -> Color(0xFF96CEB4)
        TipoReporte.OTRO -> Color(0xFFFFEAA7)
    }
}

private fun obtenerColorEstado(estado: EstadoReporte): Color {
    return when (estado) {
        EstadoReporte.PENDIENTE -> Color(0xFFFFA000)
        EstadoReporte.APROBADO -> Color(0xFF4CAF50)
        EstadoReporte.RECHAZADO -> Color(0xFFF44336)
        EstadoReporte.RESUELTO -> Color(0xFF2196F3)
    }
}

private fun DrawScope.drawTextSimple(
    text: String,
    topLeft: Offset,
    color: Color,
    fontSize: Float
) {
    drawContext.canvas.nativeCanvas.apply {
        drawText(
            text,
            topLeft.x,
            topLeft.y,
            android.graphics.Paint().apply {
                this.color = color.toArgb()
                textSize = fontSize * density
                isAntiAlias = true
            }
        )
    }
}

private fun obtenerNombreTipo(tipo: TipoReporte): String {
    return when (tipo) {
        TipoReporte.BACHE -> "Baches"
        TipoReporte.ALUMBRADO -> "Alumbrado"
        TipoReporte.BASURA -> "Basura"
        TipoReporte.AGUA -> "Agua"
        TipoReporte.OTRO -> "Otros"
    }
}

private fun obtenerNombreEstado(estado: EstadoReporte): String {
    return when (estado) {
        EstadoReporte.PENDIENTE -> "Pendiente"
        EstadoReporte.APROBADO -> "Aprobado"
        EstadoReporte.RECHAZADO -> "Rechazado"
        EstadoReporte.RESUELTO -> "Resuelto"
    }
}
