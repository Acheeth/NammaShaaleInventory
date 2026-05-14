package com.mindmatrix.nammashaale.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class Asset(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val assetName: String,

    val category: String,

    val condition: String,

    val location: String,

    val remarks: String,

    val imageUri: String
)