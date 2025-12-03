package mx.edu.utng.mrs.mycomunidad

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import mx.edu.utng.mrs.mycomunidad.datos.fuente_datos.ServicioFirebase
import mx.edu.utng.mrs.mycomunidad.presentacion.navegacion.NavegacionPrincipal
import mx.edu.utng.mrs.mycomunidad.presentacion.tema.MyComunidadTheme
import mx.edu.utng.mrs.mycomunidad.presentacion.viewmodel.ViewModelAutenticacion
import mx.edu.utng.mrs.mycomunidad.servicios.AdministradorNotificaciones
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModelAutenticacion: ViewModelAutenticacion by viewModels()

    @Inject
    lateinit var servicioFirebase: ServicioFirebase

    @Inject
    lateinit var administradorNotificaciones: AdministradorNotificaciones

    companion object {
        private const val TAG = "MainActivity"
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.d(TAG, "Permiso de notificaciones concedido")
            inicializarNotificaciones()
        } else {
            Log.w(TAG, "Permiso de notificaciones denegado")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configurarFirebaseLogs()
        inicializarSistemaNotificacionesCompleto()

        setContent {
            MyComunidadTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    LaunchedEffect(Unit) {
                        servicioFirebase.probarConexionFirebase()
                        servicioFirebase.logEstadoFirebase()
                        viewModelAutenticacion.cargarUsuarioActual()
                        manejarNotificacionAlAbrir(intent)
                    }

                    NavegacionPrincipal(
                        navController = navController,
                        viewModelAutenticacion = viewModelAutenticacion
                    )
                }
            }
        }
    }

    private fun configurarFirebaseLogs() {
        try {
            FirebaseFirestore.setLoggingEnabled(true)
            val db = FirebaseFirestore.getInstance()
            db.collection("usuarios").limit(1).get()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d("FIREBASE_DEBUG", "Conexión Firestore exitosa")
                        Log.d("FIREBASE_DEBUG", "Documentos en 'usuarios': ${task.result?.size()}")
                    } else {
                        Log.e("FIREBASE_DEBUG", "Error Firestore: ${task.exception?.message}")
                    }
                }
            Log.d("FIREBASE_DEBUG", "Logs de Firestore habilitados")
        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "Error configurando Firebase: ${e.message}")
        }
    }

    private fun inicializarSistemaNotificacionesCompleto() {
        Log.d(TAG, "Iniciando sistema de notificaciones")
        administradorNotificaciones.inicializarSistemaNotificaciones(this)
        solicitarPermisosNotificaciones()
    }

    private fun solicitarPermisosNotificaciones() {
        Log.d(TAG, "Verificando permisos de notificación")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> Log.d(TAG, "Permiso de notificaciones ya concedido")
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            Log.d(TAG, "Android <13 - No se necesitan permisos explícitos")
        }
    }

    private fun inicializarNotificaciones() {
        Log.d(TAG, "Inicialización adicional de notificaciones")
    }

    private fun manejarNotificacionAlAbrir(intent: Intent) {
        val desdeNotificacion = intent.getBooleanExtra("desde_notificacion", false)
        val tipoNotificacion = intent.getStringExtra("tipo_notificacion")
        val reporteId = intent.getStringExtra("reporte_id")
        val titulo = intent.getStringExtra("titulo")
        val mensaje = intent.getStringExtra("mensaje")

        if (desdeNotificacion) {
            Log.d(TAG, "App abierta desde notificación: tipo=$tipoNotificacion, reporteId=$reporteId, titulo=$titulo, mensaje=$mensaje")
            if (!reporteId.isNullOrEmpty()) {
                Log.d(TAG, "Intentando navegar al reporte: $reporteId")
            }
        } else {
            intent.extras?.let { extras ->
                if (extras.containsKey("google.message_id") || extras.containsKey("gcm.message_id")) {
                    val tipo = extras.getString("tipo")
                    val tituloFcm = extras.getString("titulo")
                    val mensajeFcm = extras.getString("mensaje")
                    val reporteIdFcm = extras.getString("reporteId")
                    Log.d(TAG, "Datos FCM: tipo=$tipo, titulo=$tituloFcm, mensaje=$mensajeFcm, reporteId=$reporteIdFcm")
                }
            }
        }

        intent.action?.let { action -> Log.d(TAG, "Action del intent: $action") }
    }

    fun probarNotificacionManual() {
        administradorNotificaciones.mostrarNotificacion(
            context = this,
            titulo = "Prueba Manual",
            mensaje = "Esta es una notificación de prueba manual",
            tipo = "prueba_manual",
            reporteId = "manual-test"
        )
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { manejarNotificacionAlAbrir(it) }
    }

    override fun onResume() {
        super.onResume()
        servicioFirebase.verificarEstadoFirebase()
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity iniciada")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "MainActivity en segundo plano")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "MainActivity destruida")
    }
}
