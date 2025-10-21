package com.dev.maquis_mobile

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BoissonRepository @Inject constructor(private val boissonDao: BoissonDao) {

    val allBoissons: Flow<List<Boisson>> = boissonDao.getAllBoissons()

    suspend fun insert(boisson: Boisson) {
        boissonDao.insert(boisson)
    }

    suspend fun update(boisson: Boisson) {
        boissonDao.update(boisson)
    }

    suspend fun delete(boisson: Boisson) {
        boissonDao.delete(boisson)
    }

    suspend fun getBoissonById(id: Int): Boisson? {
        return boissonDao.getBoissonById(id)
    }
}
