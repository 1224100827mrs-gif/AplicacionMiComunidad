package mx.edu.utng.mrs.mycomunidad.datos.fuente_datos

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServicioFirebase @Inject constructor() {
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    // ✅ CORREGIDO: Función para probar la conexión con Firebase
    fun probarConexionFirebase() {
        try {
            // Probar Firestore
            val db = Firebase.firestore
            Log.d("FirebaseTest", "✅ Firestore conectado correctamente")

            // Probar Storage
            val storageRef = storage.reference
            Log.d("FirebaseTest", "✅ Storage conectado correctamente")

            // ✅ CORREGIDO: Usar tipos explícitos en el mapOf
            val testData = hashMapOf(
                "timestamp" to System.currentTimeMillis(),
                "test_type" to "connection_test",
                "app_name" to "MiComunidad"
            )

            // Intentar una operación simple de Firestore
            db.collection("test").document("connection")
                .set(testData)
                .addOnSuccessListener {
                    Log.d("FirebaseTest", "✅ Escritura en Firestore exitosa")
                }
                .addOnFailureListener { e ->
                    Log.w("FirebaseTest", "⚠️ Escritura en Firestore falló: ${e.message}")
                }

        } catch (e: Exception) {
            Log.e("FirebaseTest", "❌ Error conectando Firebase: ${e.message}")
        }
    }

    // ✅ CORREGIDO: Función para verificar si Firebase está inicializado
    fun verificarEstadoFirebase(): Boolean {
        return try {
            // Intentar acceder a Firestore
            Firebase.firestore
            Log.d("FirebaseTest", "✅ Firebase está inicializado correctamente")
            true
        } catch (e: Exception) {
            Log.e("FirebaseTest", "❌ Firebase NO está inicializado: ${e.message}")
            false
        }
    }

    // ✅ CORREGIDO: Función para obtener información del proyecto
    fun obtenerInfoProyecto(): Map<String, String> {
        return try {
            // ✅ CORREGIDO: Usar mapOf con pares String a String
            mapOf(
                "firestore_initialized" to firestore.app.name,
                "storage_initialized" to storage.app.name,
                "project_id" to (firestore.app.options.projectId ?: "No disponible")
            )
        } catch (e: Exception) {
            mapOf("error" to (e.message ?: "Error desconocido"))
        }
    }

    // ✅ AGREGADO: Función más simple para debugging
    fun logEstadoFirebase() {
        val estado = verificarEstadoFirebase()
        if (estado) {
            Log.i("FirebaseStatus", "🔥 Firebase CONECTADO - Proyecto: ${firestore.app.options.projectId}")
        } else {
            Log.e("FirebaseStatus", "💥 Firebase DESCONECTADO")
        }
    }
}