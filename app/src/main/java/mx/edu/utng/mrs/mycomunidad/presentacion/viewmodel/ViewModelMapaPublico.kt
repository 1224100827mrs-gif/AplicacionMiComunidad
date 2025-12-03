package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import javax.inject.Inject

@HiltViewModel
class ViewModelMapaPublico @Inject constructor(
    private val repositorioReportes: RepositorioReportes
) : ViewModel() {

    private val _reportesPublicos = MutableStateFlow<List<Reporte>>(emptyList())
    val reportesPublicos: StateFlow<List<Reporte>> = _reportesPublicos

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando

    init {
        cargarReportesPublicos()
    }

    fun cargarReportesPublicos() {
        _estaCargando.value = true
        viewModelScope.launch {
            try {
                val todosReportes = repositorioReportes.obtenerTodosLosReportes()
                // Filtrar solo reportes aprobados o resueltos para vista pública
                val reportesPublicos = todosReportes.filter { reporte ->
                    reporte.estado == mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte.APROBADO ||
                            reporte.estado == mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte.RESUELTO
                }
                _reportesPublicos.value = reportesPublicos
            } catch (e: Exception) {
                // Manejar error
            } finally {
                _estaCargando.value = false
            }
        }
    }
}