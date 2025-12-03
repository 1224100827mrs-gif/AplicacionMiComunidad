package mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.edu.utng.mrs.mycomunidad.servicios.ServicioUbicacionManager
import javax.inject.Inject

@HiltViewModel
class ViewModelSeleccionUbicacion @Inject constructor(
    private val servicioUbicacion: ServicioUbicacionManager
) : ViewModel() {

    private val _ubicacionSeleccionada = MutableStateFlow<LatLng?>(null)
    val ubicacionSeleccionada: StateFlow<LatLng?> = _ubicacionSeleccionada.asStateFlow()

    private val _ubicacionActual = MutableStateFlow<Location?>(null)
    val ubicacionActual: StateFlow<Location?> = _ubicacionActual.asStateFlow()

    private val _estaCargando = MutableStateFlow(false)
    val estaCargando: StateFlow<Boolean> = _estaCargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun seleccionarUbicacion(latLng: LatLng) {
        _ubicacionSeleccionada.value = latLng
    }

    fun establecerUbicacionManual(latitud: Double, longitud: Double) {
        _ubicacionSeleccionada.value = LatLng(latitud, longitud)
    }

    fun obtenerUbicacionActual() {
        _estaCargando.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                servicioUbicacion.obtenerUbicacionActualUnaVez().collect { location ->
                    _ubicacionActual.value = location
                    _ubicacionSeleccionada.value = LatLng(location.latitude, location.longitude)
                    _estaCargando.value = false
                }
            } catch (e: Exception) {
                _error.value = "Error al obtener ubicación: ${e.message}"
                _estaCargando.value = false
            }
        }
    }

    fun obtenerUltimaUbicacionConocida() {
        viewModelScope.launch {
            servicioUbicacion.obtenerUltimaUbicacionConocida()?.let { location ->
                _ubicacionActual.value = location
                _ubicacionSeleccionada.value = LatLng(location.latitude, location.longitude)
            }
        }
    }

    fun limpiarError() {
        _error.value = null
    }
}