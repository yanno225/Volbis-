package com.dev.maquis_mobile

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "maquis_manager.db"
        private const val DATABASE_VERSION = 2

        // Tables
        const val TABLE_BOISSON = "Boisson"
        const val TABLE_STOCK = "Stock"
        const val TABLE_COMMANDE = "Commande"
        const val TABLE_BOISSON_COMMANDE = "BoissonCommande"
        const val TABLE_VENTE_JOURNALIERE = "VenteJournalier"
        const val TABLE_HISTORIQUE = "Historique"

        // Colonnes communes
        const val COLUMN_ID = "id"
        const val COLUMN_DATE = "date"

        // Colonnes Boisson
        const val COLUMN_MARQUE = "marque"
        const val COLUMN_FORMAT = "format"
        const val COLUMN_PRIX = "prix_unitaire"

        // Colonnes Stock
        const val COLUMN_ID_BOISSON = "id_boisson"
        const val COLUMN_QUANTITE = "quantite"

        // Colonnes Commande
        const val COLUMN_ID_CLIENT = "id_client"
        const val COLUMN_ID_SERVEUSE = "id_serveuse"
        const val COLUMN_TABLE_NUM = "table_num"
        const val COLUMN_TOTAL = "total_commande"
        const val COLUMN_STATUT = "statut"

        // Colonnes BoissonCommande
        const val COLUMN_ID_COMMANDE = "id_commande"
        const val COLUMN_QUANTITE_COMMANDE = "quantite"
        const val COLUMN_PRIX_UNITAIRE = "prix_unitaire"
        const val COLUMN_SOUS_TOTAL = "sous_total"

        // Colonnes VenteJournaliere
        const val COLUMN_DATE_JOUR = "date_jour"
        const val COLUMN_TOTAL_UNITES = "total_unites_vendues"
        const val COLUMN_REVENU_BRUT = "revenu_brut"
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Table Boisson (corrigée)
        db.execSQL("""
            CREATE TABLE $TABLE_BOISSON (
                ${COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MARQUE TEXT NOT NULL,
                $COLUMN_FORMAT TEXT NOT NULL,
                $COLUMN_PRIX INTEGER NOT NULL
            );
        """.trimIndent())

        // Table Stock
        db.execSQL("""
            CREATE TABLE $TABLE_STOCK (
                ${COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ID_BOISSON INTEGER NOT NULL,
                $COLUMN_QUANTITE INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_ID_BOISSON) REFERENCES $TABLE_BOISSON($COLUMN_ID)
            );
        """.trimIndent())

        // Table Commande
        db.execSQL("""
            CREATE TABLE $TABLE_COMMANDE (
                ${COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TABLE_NUM TEXT NOT NULL,
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_TOTAL INTEGER NOT NULL,
                $COLUMN_STATUT TEXT DEFAULT 'en cours'
            );
        """.trimIndent())

        // Table BoissonCommande
        db.execSQL("""
            CREATE TABLE $TABLE_BOISSON_COMMANDE (
                ${COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ID_COMMANDE INTEGER NOT NULL,
                $COLUMN_ID_BOISSON INTEGER NOT NULL,
                $COLUMN_QUANTITE_COMMANDE INTEGER NOT NULL,
                $COLUMN_PRIX_UNITAIRE INTEGER NOT NULL,
                $COLUMN_SOUS_TOTAL INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_ID_COMMANDE) REFERENCES $TABLE_COMMANDE($COLUMN_ID),
                FOREIGN KEY ($COLUMN_ID_BOISSON) REFERENCES $TABLE_BOISSON($COLUMN_ID)
            );
        """.trimIndent())

        // Table VenteJournaliere
        db.execSQL("""
            CREATE TABLE $TABLE_VENTE_JOURNALIERE (
                ${COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_DATE_JOUR TEXT UNIQUE NOT NULL,
                $COLUMN_TOTAL_UNITES INTEGER DEFAULT 0,
                $COLUMN_REVENU_BRUT INTEGER DEFAULT 0
            );
        """.trimIndent())

        // Données initiales
        insererDonneesInitiales(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOISSON_COMMANDE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_COMMANDE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STOCK")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOISSON")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VENTE_JOURNALIERE")
        onCreate(db)
    }

    private fun insererDonneesInitiales(db: SQLiteDatabase) {
        // Insérer des boissons de base
        val boissons = listOf(
            arrayOf("Coca Cola", "33cl", "300"),
            arrayOf("Coca Cola", "50cl", "500"),
            arrayOf("Biere Flag", "65cl", "1000"),
            arrayOf("Vin Rouge", "75cl", "5000"),
            arrayOf("Eau Minérale", "50cl", "200")
        )

        boissons.forEach { boisson ->
            val values = ContentValues().apply {
                put(COLUMN_MARQUE, boisson[0])
                put(COLUMN_FORMAT, boisson[1])
                put(COLUMN_PRIX, boisson[2].toInt())
            }
            val idBoisson = db.insert(TABLE_BOISSON, null, values)

            // Insérer le stock initial
            val stockValues = ContentValues().apply {
                put(COLUMN_ID_BOISSON, idBoisson)
                put(COLUMN_QUANTITE, 20)
            }
            db.insert(TABLE_STOCK, null, stockValues)
        }
    }

    // region METHODES BOISSON
    fun insertBoisson(marque: String, format: String, prix: Int): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MARQUE, marque)
            put(COLUMN_FORMAT, format)
            put(COLUMN_PRIX, prix)
        }
        val id = db.insert(TABLE_BOISSON, null, values)

        // Créer une entrée de stock par défaut
        if (id != -1L) {
            val stockValues = ContentValues().apply {
                put(COLUMN_ID_BOISSON, id)
                put(COLUMN_QUANTITE, 0)
            }
            db.insert(TABLE_STOCK, null, stockValues)
        }

        return id
    }

    fun getAllBoissons(): List<Boisson> {
        val boissons = mutableListOf<Boisson>()
        val db = readableDatabase
        val query = """
            SELECT b.*, s.$COLUMN_QUANTITE 
            FROM $TABLE_BOISSON b 
            LEFT JOIN $TABLE_STOCK s ON b.$COLUMN_ID = s.$COLUMN_ID_BOISSON
        """.trimIndent()

        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            val boisson = Boisson(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MARQUE)),
                format = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FORMAT)),
                prix = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIX)),
                quantite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITE))
            )
            boissons.add(boisson)
        }
        cursor.close()
        return boissons
    }

    fun getDerniereBoisson(): Boisson? {
        val db = readableDatabase
        val query = """
            SELECT b.*, s.$COLUMN_QUANTITE 
            FROM $TABLE_BOISSON b 
            LEFT JOIN $TABLE_STOCK s ON b.$COLUMN_ID = s.$COLUMN_ID_BOISSON 
            ORDER BY b.$COLUMN_ID DESC LIMIT 1
        """.trimIndent()

        val cursor = db.rawQuery(query, null)
        return if (cursor.moveToFirst()) {
            val boisson = Boisson(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MARQUE)),
                format = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FORMAT)),
                prix = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIX)),
                quantite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITE))
            )
            cursor.close()
            boisson
        } else {
            cursor.close()
            null
        }
    }

    fun updateStock(idBoisson: Int, nouvelleQuantite: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_QUANTITE, nouvelleQuantite)
        }
        val whereClause = "$COLUMN_ID_BOISSON = ?"
        val whereArgs = arrayOf(idBoisson.toString())
        return db.update(TABLE_STOCK, values, whereClause, whereArgs) > 0
    }
    // endregion

    // region METHODES COMMANDE
    fun creerCommande(tableNum: String): Long {
        val db = writableDatabase
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val date = dateFormat.format(Date())

        val values = ContentValues().apply {
            put(COLUMN_TABLE_NUM, tableNum)
            put(COLUMN_DATE, date)
            put(COLUMN_TOTAL, 0)
            put(COLUMN_STATUT, "en cours")
        }
        return db.insert(TABLE_COMMANDE, null, values)
    }

    fun ajouterBoissonACommande(idCommande: Long, idBoisson: Int, quantite: Int, prixUnitaire: Int): Boolean {
        val db = writableDatabase
        val sousTotal = quantite * prixUnitaire

        val values = ContentValues().apply {
            put(COLUMN_ID_COMMANDE, idCommande)
            put(COLUMN_ID_BOISSON, idBoisson)
            put(COLUMN_QUANTITE_COMMANDE, quantite)
            put(COLUMN_PRIX_UNITAIRE, prixUnitaire)
            put(COLUMN_SOUS_TOTAL, sousTotal)
        }

        // Mettre à jour le stock
        val boisson = getBoissonById(idBoisson)
        if (boisson != null) {
            val nouveauStock = boisson.quantite - quantite
            if (nouveauStock >= 0) {
                updateStock(idBoisson, nouveauStock)
            } else {
                return false // Stock insuffisant
            }
        }

        return db.insert(TABLE_BOISSON_COMMANDE, null, values) != -1L
    }

    fun getCommandesDuJour(): List<Commande> {
        val commandes = mutableListOf<Commande>()
        val db = readableDatabase
        val dateAujourdhui = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) // Adapter le format si besoin

        val query = """
            SELECT * FROM $TABLE_COMMANDE 
            WHERE $COLUMN_DATE LIKE '$dateAujourdhui%'
            ORDER BY $COLUMN_ID DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            val dateString = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
            val date = try { dateFormat.parse(dateString) } catch (e: Exception) { null }
            val statusString = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUT))
            val status = try { CommandeStatus.valueOf(statusString.uppercase(Locale.getDefault())) } catch (e: Exception) { CommandeStatus.EN_COURS }
            val commande = Commande(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                tableNum = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TABLE_NUM)),
                date = date ?: Date(),
                total = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL)),
                status = status
            )
            commandes.add(commande)
        }
        cursor.close()
        return commandes
    }

    fun getBoissonsDeCommande(idCommande: Int): List<BoissonCommande> {
        val boissons = mutableListOf<BoissonCommande>()
        val db = readableDatabase

        val query = """
            SELECT bc.*, b.$COLUMN_MARQUE, b.$COLUMN_FORMAT 
            FROM $TABLE_BOISSON_COMMANDE bc
            JOIN $TABLE_BOISSON b ON bc.$COLUMN_ID_BOISSON = b.$COLUMN_ID
            WHERE bc.$COLUMN_ID_COMMANDE = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(idCommande.toString()))
        while (cursor.moveToNext()) {
            val boissonCommande = BoissonCommande(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                idCommande = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_COMMANDE)),
                idBoisson = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID_BOISSON)),
                quantite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITE_COMMANDE)),
                prixUnitaire = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIX_UNITAIRE)),
                sousTotal = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SOUS_TOTAL)),
                marque = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MARQUE)),
                format = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FORMAT))
            )
            boissons.add(boissonCommande)
        }
        cursor.close()
        return boissons
    }
    // endregion

    // region METHODES VENTES JOURNALIERES
    fun getVentesAujourdhui(): VenteJournaliere {
        val db = readableDatabase
        val dateAujourdhui = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // Vérifier si une entrée existe pour aujourd'hui
        var query = "SELECT * FROM $TABLE_VENTE_JOURNALIERE WHERE $COLUMN_DATE_JOUR = ?"
        var cursor = db.rawQuery(query, arrayOf(dateAujourdhui))

        return if (cursor.moveToFirst()) {
            val vente = VenteJournaliere(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                dateJour = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_JOUR)),
                totalUnitesVendues = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_UNITES)),
                revenuBrut = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REVENU_BRUT))
            )
            cursor.close()
            vente
        } else {
            cursor.close()
            // Créer une nouvelle entrée pour aujourd'hui
            val values = ContentValues().apply {
                put(COLUMN_DATE_JOUR, dateAujourdhui)
                put(COLUMN_TOTAL_UNITES, 0)
                put(COLUMN_REVENU_BRUT, 0)
            }
            db.insert(TABLE_VENTE_JOURNALIERE, null, values)
            VenteJournaliere(0, dateAujourdhui, 0, 0)
        }
    }
    /**
     * Récupère toutes les boissons vendues (items de commande),
     * en les joignant avec leur commande parente pour obtenir la date.
     * Les résultats sont triés de la plus récente à la plus ancienne.
     */
    fun getAllVentes(): List<Vente> {
        val listeVentes = mutableListOf<Vente>()
        val db = this.readableDatabase

        // Requête SQL complexe pour joindre les tables et obtenir toutes les informations nécessaires.
        // On récupère chaque boisson de chaque commande et on y attache la date de la commande.
        val query = """
            SELECT
                bc.$COLUMN_ID,
                b.$COLUMN_MARQUE,
                b.$COLUMN_FORMAT,
                bc.$COLUMN_QUANTITE_COMMANDE,
                bc.$COLUMN_SOUS_TOTAL,
                c.$COLUMN_DATE
            FROM
                $TABLE_BOISSON_COMMANDE AS bc
            JOIN
                $TABLE_BOISSON AS b ON bc.$COLUMN_ID_BOISSON = b.$COLUMN_ID
            JOIN
                $TABLE_COMMANDE AS c ON bc.$COLUMN_ID_COMMANDE = c.$COLUMN_ID
            ORDER BY
                c.$COLUMN_ID DESC, bc.$COLUMN_ID DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                // Création du nom complet du produit (ex: "Biere Flag (65cl)")
                val nomProduit = "${cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MARQUE))} (${cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FORMAT))})"

                val vente = Vente(
                    // L'ID de l'item de vente individuel (depuis TABLE_BOISSON_COMMANDE)
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    // Le nom formaté du produit
                    nomProduit = nomProduit,
                    // La quantité vendue pour cet item
                    quantite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITE_COMMANDE)),
                    // Le prix total pour cet item
                    prixTotal = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SOUS_TOTAL)).toDouble(),
                    // La date de la commande parente
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                )
                listeVentes.add(vente)
            } while (cursor.moveToNext())
        }

        cursor.close()
        // Il n'est généralement pas recommandé de fermer la db ici si le helper est utilisé ailleurs.
        // L'instance du helper gère le cycle de vie de la connexion.
        // db.close()
        return listeVentes
    }

    fun updateVentesJournalieres(unitesVendues: Int, revenu: Int) {
        val db = writableDatabase
        val dateAujourdhui = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val values = ContentValues().apply {
            put(COLUMN_TOTAL_UNITES, unitesVendues)
            put(COLUMN_REVENU_BRUT, revenu)
        }

        val whereClause = "$COLUMN_DATE_JOUR = ?"
        val whereArgs = arrayOf(dateAujourdhui)
        db.update(TABLE_VENTE_JOURNALIERE, values, whereClause, whereArgs)
    }
    // endregion

    // region METHODES UTILITAIRES
    private fun getBoissonById(id: Int): Boisson? {
        val db = readableDatabase
        val query = """
            SELECT b.*, s.$COLUMN_QUANTITE 
            FROM $TABLE_BOISSON b 
            LEFT JOIN $TABLE_STOCK s ON b.$COLUMN_ID = s.$COLUMN_ID_BOISSON 
            WHERE b.$COLUMN_ID = ?
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(id.toString()))
        return if (cursor.moveToFirst()) {
            val boisson = Boisson(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                nom = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MARQUE)),
                format = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FORMAT)),
                prix = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRIX)),
                quantite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITE))
            )
            cursor.close()
            boisson
        } else {
            cursor.close()
            null
        }
    }
    // endregion
}