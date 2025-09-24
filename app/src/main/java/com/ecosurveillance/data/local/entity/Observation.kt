package com.ecosurveillance.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "observation",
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
data class Observation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val especeId: Long,
    val date: Long,
    val temperature: Float? = null,
    val humidite: Float? = null
)



