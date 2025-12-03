package mx.edu.utng.mrs.mycomunidad.datos.repositorio

import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SnapshotMetadata
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Comentario
import mx.edu.utng.mrs.mycomunidad.datos.modelo.EstadoReporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.Reporte
import mx.edu.utng.mrs.mycomunidad.datos.modelo.TipoReporte
import java.util.*
import javax.inject.Inject

class RepositorioReportes @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    companion object {
        private const val TAG = "RepositorioReportes"
    }

    suspend fun obtenerReportesPorUsuario(usuarioId: String): List<Reporte> {
        return try {
            Log.d(TAG, "🔍 [REPOSITORIO] INICIANDO CONSULTA DETALLADA PARA: $usuarioId")
            Log.d(TAG, "📡 Verificando conexión Firestore...")

            val query = db.collection("reportes")
                .whereEqualTo("usuarioId", usuarioId)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)

            Log.d(TAG, "📊 Ejecutando consulta: collection('reportes').whereEqualTo('usuarioId', '$usuarioId')")

            val snapshot = query.get().await()

            Log.d(TAG, "📊 [REPOSITORIO] RESULTADO CONSULTA FIRESTORE:")
            Log.d(TAG, "   📄 Documentos encontrados: ${snapshot.documents.size}")
            Log.d(TAG, "   🔍 Consulta exitosa: ${!snapshot.isEmpty}")
            Log.d(TAG, "   ⏰ Desde caché: ${snapshot.metadata.isFromCache}")

            if (snapshot.documents.isEmpty()) {
                Log.w(TAG, "⚠️ [REPOSITORIO] NO SE ENCONTRARON DOCUMENTOS")
                Log.w(TAG, "🔍 Posibles causas:")
                Log.w(TAG, "   1. No hay reportes para usuarioId: $usuarioId")
                Log.w(TAG, "   2. El campo 'usuarioId' tiene otro nombre")
                Log.w(TAG, "   3. Hay problemas de permisos en Firestore")
                Log.w(TAG, "   4. El usuarioId en Firebase es diferente")

                try {
                    val todosLosDocumentos = db.collection("reportes").limit(5).get().await()
                    Log.w(TAG, "📋 Primeros 5 documentos en colección 'reportes':")
                    if (todosLosDocumentos.documents.isEmpty()) {
                        Log.w(TAG, "   ❌ LA COLECCIÓN 'reportes' ESTÁ VACÍA")
                    } else {
                        todosLosDocumentos.documents.forEachIndexed { index, doc ->
                            Log.w(TAG, "   Documento $index:")
                            Log.w(TAG, "      ID: ${doc.id}")
                            Log.w(TAG, "      Campos disponibles: ${doc.data?.keys?.joinToString(", ")}")
                            Log.w(TAG, "      usuarioId: '${doc.getString("usuarioId")}'")
                            Log.w(TAG, "      userId: '${doc.getString("userId")}'")
                            Log.w(TAG, "      userID: '${doc.getString("userID")}'")
                            Log.w(TAG, "      Titulo: '${doc.getString("titulo")}'")
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "❌ ERROR al verificar colección completa: ${e.message}")
                }
            } else {
                Log.d(TAG, "🎯 DOCUMENTOS ENCONTRADOS - DETALLES:")
                snapshot.documents.forEachIndexed { index, documento ->
                    Log.d(TAG, "   📋 Documento $index:")
                    Log.d(TAG, "      🆔 ID: ${documento.id}")
                    Log.d(TAG, "      📝 Título: '${documento.getString("titulo")}'")
                    Log.d(TAG, "      👤 usuarioId: '${documento.getString("usuarioId")}'")
                    Log.d(TAG, "      📍 Estado: '${documento.getString("estado")}'")
                    Log.d(TAG, "      📅 Fecha: ${documento.getLong("fechaCreacion")}")
                    Log.d(TAG, "      📧 Email: '${documento.getString("usuarioEmail")}'")
                    Log.d(TAG, "      🔍 TODOS LOS CAMPOS: ${documento.data?.keys?.joinToString(", ")}")

                    val usuarioIdEnDocumento = documento.getString("usuarioId")
                    Log.d(TAG, "      🔎 COMPARACIÓN usuarioId:")
                    Log.d(TAG, "         Buscado: '$usuarioId'")
                    Log.d(TAG, "         Encontrado: '$usuarioIdEnDocumento'")
                    Log.d(TAG, "         ¿Coinciden?: ${usuarioId == usuarioIdEnDocumento}")
                }
            }

            val reportes = snapshot.documents.mapNotNull { documento ->
                try {
                    Log.d(TAG, "🔄 Intentando convertir documento: ${documento.id}")
                    val reporte = documento.toReporte()
                    Log.d(TAG, "   ✅ CONVERSIÓN EXITOSA: '${reporte.titulo}'")
                    Log.d(TAG, "   👤 usuarioId en Reporte: '${reporte.usuarioId}'")
                    reporte
                } catch (e: Exception) {
                    Log.e(TAG, "❌ ERROR en conversión documento ${documento.id}: ${e.message}")
                    Log.e(TAG, "🔍 Datos del documento: ${documento.data}")
                    null
                }
            }

            Log.d(TAG, "🎯 [REPOSITORIO] REPORTES FINALES CONVERTIDOS: ${reportes.size}")
            if (reportes.size != snapshot.documents.size) {
                Log.w(TAG, "⚠️  PERDIDA DE DATOS: ${snapshot.documents.size} documentos → ${reportes.size} reportes")
            }

            reportes

        } catch (e: Exception) {
            Log.e(TAG, "❌ [REPOSITORIO] ERROR CRÍTICO EN CONSULTA: ${e.message}")
            Log.e(TAG, "📝 Stack trace completo:", e)
            emptyList()
        }
    }

    suspend fun editarReporte(
        reporteId: String,
        titulo: String,
        descripcion: String,
        tipo: TipoReporte,
        gravedad: String,
        latitud: Double,
        longitud: Double
    ): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
            val reporte = obtenerReportePorId(reporteId)

            if (reporte != null && reporte.usuarioId == usuarioId) {
                val updates = hashMapOf<String, Any>(
                    "titulo" to titulo,
                    "descripcion" to descripcion,
                    "tipo" to tipo.name,
                    "gravedad" to gravedad,
                    "latitud" to latitud,
                    "longitud" to longitud,
                    "fechaActualizacion" to System.currentTimeMillis()
                )

                db.collection("reportes")
                    .document(reporteId)
                    .update(updates)
                    .await()

                Log.d(TAG, "✅ Reporte editado: $reporteId")
                Result.success(true)
            } else {
                Result.failure(Exception("No tienes permisos para editar este reporte"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error editando reporte: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun actualizarEstadoReporte(reporteId: String, estado: EstadoReporte): Result<Boolean> {
        return try {
            db.collection("reportes")
                .document(reporteId)
                .update("estado", estado.name)
                .await()

            Log.d(TAG, "✅ Estado actualizado: $reporteId -> $estado")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error actualizando estado: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun obtenerReportesPublicos(): List<Reporte> {
        return try {
            val snapshot = db.collection("reportes")
                .whereIn("estado", listOf(EstadoReporte.APROBADO.name, EstadoReporte.RESUELTO.name))
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()

            val reportes = snapshot.documents.map { documento ->
                documento.toReporte()
            }

            Log.d(TAG, "📊 Reportes públicos encontrados: ${reportes.size}")
            reportes
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error obteniendo reportes públicos: ${e.message}")
            emptyList()
        }
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toReporte(): Reporte {
        return try {
            val id = getString("id") ?: this.id
            val titulo = getString("titulo") ?: "Sin título"
            val descripcion = getString("descripcion") ?: "Sin descripción"

            val tipo = try {
                TipoReporte.valueOf(getString("tipo") ?: "OTRO")
            } catch (e: Exception) {
                TipoReporte.OTRO
            }

            val gravedad = getString("gravedad") ?: "Media"
            val latitud = getDouble("latitud") ?: 0.0
            val longitud = getDouble("longitud") ?: 0.0
            val usuarioId = getString("usuarioId") ?: ""
            val usuarioNombre = getString("usuarioNombre") ?: "Usuario"
            val usuarioEmail = getString("usuarioEmail") ?: ""
            val fechaCreacion = getLong("fechaCreacion") ?: System.currentTimeMillis()

            val estado = try {
                EstadoReporte.valueOf(getString("estado") ?: "PENDIENTE")
            } catch (e: Exception) {
                EstadoReporte.PENDIENTE
            }

            val imagenUrls = (get("imagenUrls") as? List<String>) ?: emptyList()

            val comentariosFirestore = get("comentarios") as? List<Map<String, Any>> ?: emptyList()
            val comentarios = comentariosFirestore.mapNotNull { mapaComentario ->
                try {
                    Comentario(
                        id = mapaComentario["id"] as? String ?: "",
                        texto = mapaComentario["texto"] as? String ?: "",
                        usuarioId = mapaComentario["usuarioId"] as? String ?: "",
                        usuarioNombre = mapaComentario["usuarioNombre"] as? String ?: "Usuario",
                        fecha = mapaComentario["fecha"] as? Long ?: System.currentTimeMillis(),
                        editado = mapaComentario["editado"] as? Boolean ?: false
                    )
                } catch (e: Exception) {
                    null
                }
            }

            val meGustas = (get("meGustas") as? List<String>) ?: emptyList()

            Reporte(
                id = id,
                titulo = titulo,
                descripcion = descripcion,
                tipo = tipo,
                gravedad = gravedad,
                latitud = latitud,
                longitud = longitud,
                usuarioId = usuarioId,
                usuarioNombre = usuarioNombre,
                usuarioEmail = usuarioEmail,
                fechaCreacion = fechaCreacion,
                estado = estado,
                imagenUrls = imagenUrls,
                comentarios = comentarios,
                meGustas = meGustas
            )
        } catch (e: Exception) {
            Log.e(TAG, "❌ ERROR en toReporte: ${e.message}")
            Reporte(
                id = this.id,
                titulo = "Error al cargar",
                descripcion = "No se pudo cargar la información del reporte",
                tipo = TipoReporte.OTRO,
                gravedad = "Media",
                latitud = 0.0,
                longitud = 0.0,
                usuarioId = "",
                usuarioNombre = "Usuario",
                usuarioEmail = "",
                fechaCreacion = System.currentTimeMillis(),
                estado = EstadoReporte.PENDIENTE,
                imagenUrls = emptyList(),
                comentarios = emptyList(),
                meGustas = emptyList()
            )
        }
    }

    suspend fun crearReporte(
        titulo: String,
        descripcion: String,
        tipo: TipoReporte,
        gravedad: String,
        latitud: Double,
        longitud: Double,
        imagenes: List<Uri> = emptyList()
    ): Result<Reporte> {
        return try {
            val usuario = auth.currentUser
            if (usuario == null) {
                return Result.failure(Exception("Usuario no autenticado"))
            }

            val urlsImagenes = mutableListOf<String>()
            imagenes.forEach { uri ->
                val url = subirImagen(uri)
                urlsImagenes.add(url)
            }

            val reporte = Reporte(
                id = UUID.randomUUID().toString(),
                titulo = titulo,
                descripcion = descripcion,
                tipo = tipo,
                gravedad = gravedad,
                latitud = latitud,
                longitud = longitud,
                usuarioId = usuario.uid,
                usuarioNombre = usuario.displayName ?: "Usuario",
                usuarioEmail = usuario.email ?: "",
                fechaCreacion = System.currentTimeMillis(),
                estado = EstadoReporte.PENDIENTE,
                imagenUrls = urlsImagenes,
                meGustas = emptyList()
            )

            db.collection("reportes")
                .document(reporte.id)
                .set(reporte.toMap())
                .await()

            Log.d(TAG, "✅ Reporte creado: ${reporte.id} para usuario: ${usuario.uid}")
            Result.success(reporte)
        } catch (e: Exception) {
            Log.e(TAG, "❌ Error creando reporte: ${e.message}")
            Result.failure(e)
        }
    }

    private suspend fun subirImagen(uri: Uri): String {
        val nombreArchivo = "reportes/${UUID.randomUUID()}.jpg"
        val referencia = storage.reference.child(nombreArchivo)
        referencia.putFile(uri).await()
        return referencia.downloadUrl.await().toString()
    }

    suspend fun obtenerTodosLosReportes(): List<Reporte> {
        return try {
            val snapshot = db.collection("reportes")
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.map { documento ->
                documento.toReporte()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun alternarMeGusta(reporteId: String): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
            val reporte = obtenerReportePorId(reporteId)

            reporte?.let {
                val meGustas = it.meGustas.toMutableList()
                if (meGustas.contains(usuarioId)) {
                    meGustas.remove(usuarioId)
                } else {
                    meGustas.add(usuarioId)
                }

                db.collection("reportes")
                    .document(reporteId)
                    .update("meGustas", meGustas)
                    .await()

                Result.success(true)
            } ?: Result.failure(Exception("Reporte no encontrado"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerReportePorId(reporteId: String): Reporte? {
        return try {
            val documento = db.collection("reportes")
                .document(reporteId)
                .get()
                .await()
            if (documento.exists()) {
                documento.toReporte()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun eliminarReporte(reporteId: String): Result<Boolean> {
        return try {
            val usuarioId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
            val reporte = obtenerReportePorId(reporteId)

            if (reporte != null && reporte.usuarioId == usuarioId) {
                reporte.imagenUrls.forEach { url ->
                    try {
                        storage.getReferenceFromUrl(url).delete().await()
                    } catch (e: Exception) {
                    }
                }

                db.collection("reportes")
                    .document(reporteId)
                    .delete()
                    .await()

                Result.success(true)
            } else {
                Result.failure(Exception("No tienes permisos para eliminar este reporte"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun agregarComentario(
        reporteId: String,
        comentario: String,
        usuarioId: String,
        usuarioNombre: String
    ): Result<Boolean> {
        return try {
            val comentarioData = mapOf(
                "id" to UUID.randomUUID().toString(),
                "texto" to comentario,
                "usuarioId" to usuarioId,
                "usuarioNombre" to usuarioNombre,
                "fecha" to System.currentTimeMillis(),
                "editado" to false
            )

            db.collection("reportes")
                .document(reporteId)
                .update("comentarios", FieldValue.arrayUnion(comentarioData))
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarReporte(
        reporteId: String,
        titulo: String,
        descripcion: String,
        tipo: TipoReporte
    ): Result<Boolean> {
        return try {
            val updates = hashMapOf<String, Any>(
                "titulo" to titulo,
                "descripcion" to descripcion,
                "tipo" to tipo.name
            )

            db.collection("reportes")
                .document(reporteId)
                .update(updates)
                .await()

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerReportesPorEstado(estado: EstadoReporte): List<Reporte> {
        return try {
            val snapshot = db.collection("reportes")
                .whereEqualTo("estado", estado.name)
                .orderBy("fechaCreacion", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.documents.map { documento ->
                documento.toReporte()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
