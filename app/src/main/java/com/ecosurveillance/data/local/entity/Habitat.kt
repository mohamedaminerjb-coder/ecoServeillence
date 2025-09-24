package com.ecosurveillance.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habitat",
    foreignKeys = [
        ForeignKey(
            entity = Espece::class,
            parentColumns = ["id"],
            childColumns = ["especeId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["especeId"])]
)
data class Habitat(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val especeId: Long,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val adresse: String? = null
)


