package no.uio.ifi.in2000.team39.dependencyInjection

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import no.uio.ifi.in2000.team39.AppDatabase
import no.uio.ifi.in2000.team39.data.HomeDao
import javax.inject.Singleton


/**
 * DatabaseModule
 *
 * - Registrerer AppDatabase som en singleton med Hilt
 * - Gir ut HomeDao som en dependency
 * - Gjør at Room kan brukes overalt i prosjektet via @Inject
 */

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "wattWise_database"
        ).build()
    }

    @Provides
    fun provideHomeDao(appDatabase: AppDatabase): HomeDao {
        return appDatabase.homeDao()
    }
}
