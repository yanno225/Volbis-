package com.dev.maquis_mobile

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "maquis_database"
        )
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Pré-remplir la base de données lors de la première création
                CoroutineScope(Dispatchers.IO).launch {
                    val database = Room.databaseBuilder(
                        appContext,
                        AppDatabase::class.java,
                        "maquis_database"
                    ).build()
                    val dao = database.boissonDao()
                    dao.insert(Boisson(nom = "Coca Cola", format = "33cl", prix = 300, quantite = 20))
                    dao.insert(Boisson(nom = "Coca Cola", format = "50cl", prix = 500, quantite = 20))
                    dao.insert(Boisson(nom = "Biere Flag", format = "65cl", prix = 1000, quantite = 20))
                    dao.insert(Boisson(nom = "Vin Rouge", format = "75cl", prix = 5000, quantite = 20))
                    dao.insert(Boisson(nom = "Eau Minérale", format = "50cl", prix = 200, quantite = 20))
                }
            }
        })
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideCommandeDao(db: AppDatabase): CommandeDao = db.commandeDao()

    @Provides
    @Singleton
    fun provideBoissonDao(db: AppDatabase): BoissonDao = db.boissonDao()

    @Provides
    @Singleton
    fun provideDatabaseHelper(@ApplicationContext context: Context): DatabaseHelper {
        return DatabaseHelper(context)
    }

    @Provides
    @Singleton
    fun provideMaquisRepository(
        boissonDao: BoissonDao,
        commandeDao: CommandeDao
    ): MaquisRepository {
        return MaquisRepository(boissonDao, commandeDao)
    }
}
