package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import java.util.*
import javax.inject.Inject


@HiltViewModel
class ViewModelEstadisticas @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _estadisticas = MutableStateFlow(Estadisticas())
    val estadisticas: StateFlow<Estadisticas> = _estadisticas

    private val _filtros = MutableStateFlow(FiltrosEstadisticas())
    val filtros: StateFlow<FiltrosEstadisticas> = _filtros

    private val _estadoUI = MutableStateFlow<EstadoUIEstadisticas>(EstadoUIEstadisticas.Cargando)
    val estadoUI: StateFlow<EstadoUIEstadisticas> = _estadoUI

    private val _pestanaSeleccionada = MutableStateFlow(0)
    val pestanaSeleccionada: StateFlow<Int> = _pestanaSeleccionada

    private val _mostrarDialogoFiltros = MutableStateFlow(false)
    val mostrarDialogoFiltros: StateFlow<Boolean> = _mostrarDialogoFiltros

    init {
        cargarEstadisticas()
    }

    fun cargarEstadisticas() {
        viewModelScope.launch {
            _estadoUI.value = EstadoUIEstadisticas.Cargando
            try {
                val reportes = repositorioReportes.obtenerTodosLosReportes()
                val reportesFiltrados = aplicarFiltros(reportes)

                val estadisticasCalculadas = calcularEstadisticasAvanzadas(reportesFiltrados)
                _estadisticas.value = estadisticasCalculadas
                _estadoUI.value = EstadoUIEstadisticas.Exito
            } catch (e: Exception) {
                _estadoUI.value = EstadoUIEstadisticas.Error(e.message ?: "Error al cargar estadísticas")
            }
        }
    }

    fun actualizarFiltros(nuevosFiltros: FiltrosEstadisticas) {
        _filtros.value = nuevosFiltros
        cargarEstadisticas()
    }

    fun cambiarPestana(indice: Int) {
        _pestanaSeleccionada.value = indice
    }

    fun mostrarDialogoFiltros() {
        _mostrarDialogoFiltros.value = true
    }

    fun ocultarDialogoFiltros() {
        _mostrarDialogoFiltros.value = false
    }

    fun limpiarFiltros() {
        _filtros.value = FiltrosEstadisticas()
        cargarEstadisticas()
    }

    private fun aplicarFiltros(reportes: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte>): List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte> {
        return reportes.filter { reporte ->
            val coincideFecha = _filtros.value.fechaInicio?.let { inicio ->
                _filtros.value.fechaFin?.let { fin ->
                    reporte.fechaCreacion in inicio..fin
                } ?: true
            } ?: true

            val coincideTipo = _filtros.value.tipo?.let { it == reporte.tipo } ?: true
            val coincideEstado = _filtros.value.estado?.let { it == reporte.estado } ?: true
            val coincideGravedad = _filtros.value.gravedad?.let { it == reporte.gravedad } ?: true

            coincideFecha && coincideTipo && coincideEstado && coincideGravedad
        }
    }

    private fun calcularEstadisticasAvanzadas(reportes: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte>): Estadisticas {
        val total = reportes.size
        val resueltos = reportes.count { it.estado == EstadoReporte.RESUELTO }
        val pendientes = reportes.count { it.estado == EstadoReporte.PENDIENTE }
        val aprobados = reportes.count { it.estado == EstadoReporte.APROBADO }
        val rechazados = reportes.count { it.estado == EstadoReporte.RECHAZADO }

        val porcentajeResueltos = if (total > 0) (resueltos * 100.0 / total) else 0.0

        // Distribución por tipo
        val porTipo = reportes.groupBy { it.tipo }.mapValues { it.value.size }

        // Distribución por estado
        val porEstado = reportes.groupBy { it.estado }.mapValues { it.value.size }

        // Distribución por gravedad
        val porGravedad = reportes.groupBy { it.gravedad }.mapValues { it.value.size }

        // Tendencia mensual (últimos 6 meses)
        val tendenciaMensual = calcularTendenciaMensual(reportes)

        // Reportes más activos (con más comentarios)
        val reportesMasActivos = reportes.sortedByDescending { it.comentarios.size }.take(5)

        // Eficiencia por tipo (porcentaje resuelto por tipo)
        val eficienciaPorTipo = TipoReporte.values().associateWith { tipo ->
            val reportesTipo = reportes.filter { it.tipo == tipo }
            if (reportesTipo.isEmpty()) 0.0
            else (reportesTipo.count { it.estado == EstadoReporte.RESUELTO } * 100.0 / reportesTipo.size)
        }

        return Estadisticas(
            totalReportes = total,
            reportesResueltos = resueltos,
            reportesPendientes = pendientes,
            reportesAprobados = aprobados,
            reportesRechazados = rechazados,
            porcentajeResueltos = porcentajeResueltos,
            distribucionPorTipo = porTipo,
            distribucionPorEstado = porEstado,
            distribucionPorGravedad = porGravedad,
            tendenciaMensual = tendenciaMensual,
            reportesMasActivos = reportesMasActivos,
            eficienciaPorTipo = eficienciaPorTipo
        )
    }

    private fun calcularTendenciaMensual(reportes: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte>): Map<String, Int> {
        val calendario = Calendar.getInstance()
        val tendencia = mutableMapOf<String, Int>()

        // Últimos 6 meses
        repeat(6) { i ->
            calendario.time = Date()
            calendario.add(Calendar.MONTH, -i)
            val mes = calendario.get(Calendar.MONTH)
            val año = calendario.get(Calendar.YEAR)
            val clave = "${obtenerNombreMes(mes)} $año"

            val cantidad = reportes.count { reporte ->
                val fechaReporte = Calendar.getInstance().apply { time = Date(reporte.fechaCreacion) }
                fechaReporte.get(Calendar.MONTH) == mes && fechaReporte.get(Calendar.YEAR) == año
            }

            tendencia[clave] = cantidad
        }

        return tendencia.toList().reversed().toMap()
    }

    private fun obtenerNombreMes(mes: Int): String {
        return when (mes) {
            0 -> "Ene"
            1 -> "Feb"
            2 -> "Mar"
            3 -> "Abr"
            4 -> "May"
            5 -> "Jun"
            6 -> "Jul"
            7 -> "Ago"
            8 -> "Sep"
            9 -> "Oct"
            10 -> "Nov"
            11 -> "Dic"
            else -> ""
        }
    }

    fun exportarDatos() {
        viewModelScope.launch {
            _estadoUI.value = EstadoUIEstadisticas.Exportando
            try {
                // Simulamos exportación
                kotlinx.coroutines.delay(2000)
                _estadoUI.value = EstadoUIEstadisticas.ExitoExportacion("Datos exportados exitosamente")
            } catch (e: Exception) {
                _estadoUI.value = EstadoUIEstadisticas.Error("Error al exportar: ${e.message}")
            }
        }
    }
}

data class Estadisticas(
    val totalReportes: Int = 0,
    val reportesResueltos: Int = 0,
    val reportesPendientes: Int = 0,
    val reportesAprobados: Int = 0,
    val reportesRechazados: Int = 0,
    val porcentajeResueltos: Double = 0.0,
    val distribucionPorTipo: Map<TipoReporte, Int> = emptyMap(),
    val distribucionPorEstado: Map<EstadoReporte, Int> = emptyMap(),
    val distribucionPorGravedad: Map<String, Int> = emptyMap(),
    val tendenciaMensual: Map<String, Int> = emptyMap(),
    val reportesMasActivos: List<mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte> = emptyList(),
    val eficienciaPorTipo: Map<TipoReporte, Double> = emptyMap()
)

data class FiltrosEstadisticas(
    val fechaInicio: Long? = null,
    val fechaFin: Long? = null,
    val tipo: TipoReporte? = null,
    val estado: EstadoReporte? = null,
    val gravedad: String? = null
) {
    val tieneFiltros: Boolean
        get() = fechaInicio != null || fechaFin != null || tipo != null || estado != null || gravedad != null
}


