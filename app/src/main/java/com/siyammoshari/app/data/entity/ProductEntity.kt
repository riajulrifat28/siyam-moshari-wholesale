package com.siyammoshari.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val size: String,
    val meshQuality: String,
    val color: String,
    val piecePrice: Double,
    val wholesalePrice: Double,
    val minWholesaleQty: Int = 10,
    val buyQtyForFree: Int = 10,
    val freeQty: Int = 1
)
