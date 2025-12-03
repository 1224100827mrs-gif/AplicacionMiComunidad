package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioComentarios
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject

@HiltViewModel
class ViewModelDetalleReporte @Inject constructor(
    private val repositorioReportes: RepositorioReportes,
    private val repositorioComentarios: RepositorioComentarios
) : ViewModel() {

    private val _estadoUI = MutableStateFlow<EstadoUI>(EstadoUI.Inicial)
    val estadoUI: StateFlow<EstadoUI> = _estadoUI

    private val _cantidadComentarios = MutableStateFlow(0)
    val cantidadComentarios: StateFlow<Int> = _cantidadComentarios

    fun cargarReporte(reporteId: String) {
        _estadoUI.value = EstadoUI.Cargando
        viewModelScope.launch {
            try {
                val reporte = repositorioReportes.obtenerReportePorId(reporteId)
                if (reporte != null) {
                    _estadoUI.value = EstadoUI.Exito(reporte)
                    // Cargar cantidad de comentarios
                    cargarCantidadComentarios(reporteId)
                } else {
                    _estadoUI.value = EstadoUI.Error("Reporte no encontrado")
                }
            } catch (e: Exception) {
                _estadoUI.value = EstadoUI.Error("Error al cargar el reporte: ${e.message}")
            }
        }
    }

    private fun cargarCantidadComentarios(reporteId: String) {
        viewModelScope.launch {
            try {
                val cantidad = repositorioComentarios.obtenerCantidadComentarios(reporteId)
                _cantidadComentarios.value = cantidad
            } catch (e: Exception) {
                // Ignorar error de cantidad de comentarios
            }
        }
    }

    fun actualizarCantidadComentarios(reporteId: String) {
        cargarCantidadComentarios(reporteId)
    }

    sealed class EstadoUI {
        object Inicial : EstadoUI()
        object Cargando : EstadoUI()
        data class Exito(val reporte: Reporte) : EstadoUI()
        data class Error(val mensaje: String) : EstadoUI()
    }
}