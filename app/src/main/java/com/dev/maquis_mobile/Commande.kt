package com.dev.maquis_mobile

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date

// Enum pour le statut d'une commande
enum class CommandeStatus {
    EN_COURS,
    TERMINE,
    ANNULE
}

// Converter pour CommandeStatus
class StatusConverters {
    @TypeConverter
    fun fromStatus(status: CommandeStatus): String = status.name

    @TypeConverter
    fun toStatus(name: String): CommandeStatus = CommandeStatus.valueOf(name)
}

// Converter pour Date

// Entité Commande
@Entity(tableName = "commandes")
@TypeConverters(Converters::class, StatusConverters::class) // Appliquer les deux converters ici
data class Commande(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tableNum: String,
    val date: Date = Date(),
    val total: Int,
    val status: CommandeStatus = CommandeStatus.EN_COURS
)

// Entité pour la table de jointure entre Boisson et Commande
@Entity(
    tableName = "boisson_commande_join",
    primaryKeys = ["boissonId", "commandeId"],
    foreignKeys = [
        ForeignKey(entity = Boisson::class, parentColumns = ["id"], childColumns = ["boissonId"]),
        ForeignKey(entity = Commande::class, parentColumns = ["id"], childColumns = ["commandeId"])
    ]
)
data class BoissonCommandeJoin(
    val boissonId: Int,
    val commandeId: Int,
    val quantite: Int
)
