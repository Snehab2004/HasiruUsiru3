package com.example.hasiruusiru.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "trees")
data class Tree(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    val lat: Double = 0.0,

    val lng: Double = 0.0,

    val species: String = "",

    val girth: Double = 0.0,

    val oxygen: Double = 0.0,

    val isEmptyPit: Boolean = false,

    val imageUri: String? = null,

    val timestamp: Long = System.currentTimeMillis(),

    val isSynced: Boolean = false
)