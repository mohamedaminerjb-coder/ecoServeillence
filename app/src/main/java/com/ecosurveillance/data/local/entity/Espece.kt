package com.ecosurveillance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "espece")
data class Espece(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nom: String,
    val statutConservation: String? = null,
    val populationEstimee: Int? = null,
    val tempMin: Float,
    val tempMax: Float,
    val humiditeMin: Float? = null,
    val humiditeMax: Float? = null,
    val ownerUserId: String,
    val createdAtMillis: Long
)


