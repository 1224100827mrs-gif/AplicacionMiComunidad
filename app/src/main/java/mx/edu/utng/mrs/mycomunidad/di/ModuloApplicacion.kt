package mx.edu.utng.mrs.mycomunidad.di

import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioComentarios
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioNotificaciones // ✅ NUEVO
import mx.edu.utng.mrs.mycomunidad.datos.repositorio.RepositorioReportes
import mx.edu.utng.mrs.mycomunidad.servicios.AdministradorNotificaciones // ✅ NUEVO
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object ModuloAplicacion {

    @Provides
    @Singleton
    fun proporcionarFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun proporcionarRepositorioComentarios(): RepositorioComentarios {
        return RepositorioComentarios()
    }

    @Provides
    @Singleton
    fun proporcionarRepositorioNotificaciones(): RepositorioNotificaciones {
        return RepositorioNotificaciones()
    }

    @Provides
    @Singleton
    fun proporcionarAdministradorNotificaciones(): AdministradorNotificaciones {
        return AdministradorNotificaciones()
    }

    @Provides
    @Singleton
    fun proporcionarRepositorioReportes(): RepositorioReportes {
        return RepositorioReportes()
    }
}