package com.ecosurveillance.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class EspeceWithHabitats(
    @Embedded val espece: Espece,
    @Relation(parentColumn = "id", entityColumn = "especeId")
    val habitats: List<Habitat>
)


