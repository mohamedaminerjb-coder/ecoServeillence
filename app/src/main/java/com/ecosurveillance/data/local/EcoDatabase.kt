package com.ecosurveillance.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ecosurveillance.data.local.dao.EspeceDao
import com.ecosurveillance.data.local.dao.HabitatDao
import com.ecosurveillance.data.local.dao.ObservationDao
import com.ecosurveillance.data.local.entity.Espece
import com.ecosurveillance.data.local.entity.Habitat
import com.ecosurveillance.data.local.entity.Observation

@Database(
    entities = [Espece::class, Habitat::class, Observation::class],
    version = 1,
    exportSchema = false
)
abstract class EcoDatabase : RoomDatabase() {
    abstract fun especeDao(): EspeceDao
    abstract fun habitatDao(): HabitatDao
    abstract fun observationDao(): ObservationDao

    companion object {
        @Volatile private var INSTANCE: EcoDatabase? = null

        fun getInstance(context: Context): EcoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EcoDatabase::class.java,
                    "eco_surveillance.db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}



