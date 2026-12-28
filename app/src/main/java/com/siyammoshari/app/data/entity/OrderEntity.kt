package com.siyammoshari.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val customerId: Long? = null,
    val customerName: String,
    val customerPhone: String,
    val customerArea: String,
    val orderDate: Long = System.currentTimeMillis(),
    val subtotal: Double,
    val wholesaleDiscount: Double,
    val totalFreePieces: Int,
    val totalAmount: Double,
    val note: String = ""
)
