package com.dev.maquis_mobile

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BoissonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(boisson: Boisson)

    @Update
    suspend fun update(boisson: Boisson)

    @Delete
    suspend fun delete(boisson: Boisson)

    @Query("SELECT * FROM boissons ORDER BY nom ASC")
    fun getAllBoissons(): Flow<List<Boisson>>

    @Query("SELECT * FROM boissons WHERE id = :id")
    suspend fun getBoissonById(id: Int): Boisson?

    @Query("UPDATE boissons SET quantite = quantite + :quantiteAjoutee WHERE id = :boissonId")
    suspend fun increaseStock(boissonId: Int, quantiteAjoutee: Int)

    @Query("UPDATE boissons SET quantite = quantite - :quantiteRetiree WHERE id = :boissonId AND quantite >= :quantiteRetiree")
    suspend fun decreaseStock(boissonId: Int, quantiteRetiree: Int)
}
