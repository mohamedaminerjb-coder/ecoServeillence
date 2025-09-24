package com.ecosurveillance.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ecosurveillance.data.local.entity.Observation

@Dao
interface ObservationDao {
    @Query("SELECT * FROM observation WHERE especeId = :especeId ORDER BY date DESC")
    fun observeByEspece(especeId: Long): LiveData<List<Observation>>

    @Query("SELECT * FROM observation WHERE especeId = :especeId ORDER BY date DESC")
    suspend fun getByEspece(especeId: Long): List<Observation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(observation: Observation): Long

    @Update
    suspend fun update(observation: Observation)

    @Delete
    suspend fun delete(observation: Observation)
}


