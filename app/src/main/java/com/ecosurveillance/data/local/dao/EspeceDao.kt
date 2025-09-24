package com.ecosurveillance.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.data.local.entity.EspeceWithHabitats

@Dao
interface EspeceDao {
    @Query("SELECT * FROM espece ORDER BY nom ASC")
    fun observeAll(): LiveData<List<Espece>>

    @Query("SELECT * FROM espece WHERE id = :id")
    suspend fun getById(id: Long): Espece?

    @Query("SELECT * FROM espece ORDER BY nom ASC")
    suspend fun getAll(): List<Espece>

    @Transaction
    @Query("SELECT * FROM espece WHERE id = :id")
    suspend fun getWithHabitats(id: Long): EspeceWithHabitats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(espece: Espece): Long

    @Update
    suspend fun update(espece: Espece)

    @Delete
    suspend fun delete(espece: Espece)
}


