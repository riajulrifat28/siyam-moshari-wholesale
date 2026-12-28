package com.siyammoshari.app.data.repository

import com.siyammoshari.app.data.dao.CustomerDao
import com.siyammoshari.app.data.dao.OrderDao
import com.siyammoshari.app.data.dao.ProductDao
import com.siyammoshari.app.data.entity.CustomerEntity
import com.siyammoshari.app.data.entity.OrderEntity
import com.siyammoshari.app.data.entity.OrderItemEntity
import com.siyammoshari.app.data.entity.OrderWithItems
import com.siyammoshari.app.data.entity.ProductEntity
import com.siyammoshari.app.domain.OrderPricingSummary
import kotlinx.coroutines.flow.Flow

class MoshariRepository(
    private val productDao: ProductDao,
    private val customerDao: CustomerDao,
    private val orderDao: OrderDao
) {
    val products: Flow<List<ProductEntity>> = productDao.getAllProducts()
    val customers: Flow<List<CustomerEntity>> = customerDao.getAllCustomers()
    val orders: Flow<List<OrderWithItems>> = orderDao.getAllOrdersWithItems()

    suspend fun saveProduct(product: ProductEntity): Long {
        return if (product.id == 0L) {
            productDao.insertProduct(product)
        } else {
            productDao.updateProduct(product)
            product.id
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        productDao.deleteProduct(product)
    }

    suspend fun saveCustomer(customer: CustomerEntity): Long {
        return if (customer.id == 0L) {
            customerDao.insertCustomer(customer)
        } else {
            customerDao.updateCustomer(customer)
            customer.id
        }
    }

    suspend fun deleteCustomer(customer: CustomerEntity) {
        customerDao.deleteCustomer(customer)
    }

    suspend fun placeOrder(
        customer: CustomerEntity,
        pricing: OrderPricingSummary,
        note: String
    ): Long {
        val order = OrderEntity(
            customerId = customer.id,
            customerName = customer.name,
            customerPhone = customer.phone,
            customerArea = customer.area,
            orderDate = System.currentTimeMillis(),
            subtotal = pricing.subtotalBeforeDiscount,
            wholesaleDiscount = pricing.wholesaleDiscount,
            totalFreePieces = pricing.totalFreePieces,
            totalAmount = pricing.totalAmount,
            note = note.trim()
        )
        val items = pricing.lines.map { line ->
            OrderItemEntity(
                orderId = 0L,
                productId = line.productId,
                productName = line.productName,
                productSize = line.productSize,
                quantity = line.quantity,
                freePieces = line.freePieces,
                unitPriceUsed = line.unitPriceUsed,
                isWholesaleRate = line.isWholesaleRate,
                lineTotal = line.lineTotal
            )
        }
        return orderDao.insertOrderWithItems(order, items)
    }

    suspend fun deleteOrder(order: OrderEntity) {
        orderDao.deleteOrder(order)
    }
}
