package com.siyammoshari.app.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.siyammoshari.app.data.entity.OrderEntity
import com.siyammoshari.app.data.entity.OrderItemEntity
import com.siyammoshari.app.data.entity.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Transaction
    @Query("SELECT * FROM orders ORDER BY orderDate DESC")
    fun getAllOrdersWithItems(): Flow<List<OrderWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Transaction
    suspend fun insertOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>): Long {
        val newOrderId = insertOrder(order)
        val itemsWithOrderId = items.map { it.copy(orderId = newOrderId) }
        insertOrderItems(itemsWithOrderId)
        return newOrderId
    }

    @Delete
    suspend fun deleteOrder(order: OrderEntity)
}
