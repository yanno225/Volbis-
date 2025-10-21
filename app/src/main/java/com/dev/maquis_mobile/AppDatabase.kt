package com.dev.maquis_mobile

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Boisson::class, Commande::class, BoissonCommandeJoin::class, User::class],
    version = 3, // Augmentation de la version pour correspondre au nouveau schéma
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun boissonDao(): BoissonDao
    abstract fun commandeDao(): CommandeDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "maquis_database"
                )
                .fallbackToDestructiveMigration() // Ajouter cette ligne pour réinitialiser la base en cas de changement de schéma
                .addCallback(AppDatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let {
                CoroutineScope(Dispatchers.IO).launch {
                    // Pré-remplir la base de données
                    val dao = it.boissonDao()
                    dao.insert(Boisson(nom = "Coca Cola", format = "33cl", prix = 300, quantite = 20))
                    dao.insert(Boisson(nom = "Coca Cola", format = "50cl", prix = 500, quantite = 20))
                    dao.insert(Boisson(nom = "Biere Flag", format = "65cl", prix = 1000, quantite = 20))
                    dao.insert(Boisson(nom = "Vin Rouge", format = "75cl", prix = 5000, quantite = 20))
                    dao.insert(Boisson(nom = "Eau Minérale", format = "50cl", prix = 200, quantite = 20))
                }
            }
        }
    }
}
