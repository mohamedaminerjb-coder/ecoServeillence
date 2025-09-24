package com.ecosurveillance.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.ecosurveillance.data.local.entity.Habitat

@Dao
interface HabitatDao {
    @Query("SELECT * FROM habitat WHERE especeId = :especeId")
    fun observeByEspece(especeId: Long): LiveData<List<Habitat>>

    @Query("SELECT adresse FROM habitat WHERE especeId = :especeId ORDER BY id DESC LIMIT 1")
    suspend fun getLastAddress(especeId: Long): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(habitat: Habitat): Long

    @Update
    suspend fun update(habitat: Habitat)

    @Delete
    suspend fun delete(habitat: Habitat)
}



