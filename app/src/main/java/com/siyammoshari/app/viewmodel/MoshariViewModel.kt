package com.siyammoshari.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.siyammoshari.app.data.entity.CustomerEntity
import com.siyammoshari.app.data.entity.OrderEntity
import com.siyammoshari.app.data.entity.OrderWithItems
import com.siyammoshari.app.data.entity.ProductEntity
import com.siyammoshari.app.data.repository.MoshariRepository
import com.siyammoshari.app.domain.LinePricingInput
import com.siyammoshari.app.domain.OrderPricingSummary
import com.siyammoshari.app.domain.WholesalePricingCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderDraftState(
    val selectedCustomerId: Long? = null,
    val quantities: Map<Long, Int> = emptyMap(),
    val note: String = ""
)

class MoshariViewModel(
    private val repository: MoshariRepository
) : ViewModel() {

    val products: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customers: StateFlow<List<CustomerEntity>> = repository.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val orders: StateFlow<List<OrderWithItems>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _orderDraft = MutableStateFlow(OrderDraftState())
    val orderDraft: StateFlow<OrderDraftState> = _orderDraft.asStateFlow()

    val selectedCustomer: StateFlow<CustomerEntity?> = combine(
        customers,
        orderDraft
    ) { customerList, draft ->
        customerList.find { it.id == draft.selectedCustomerId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val orderPricing: StateFlow<OrderPricingSummary> = combine(
        products,
        orderDraft
    ) { productList, draft ->
        val inputs = productList.mapNotNull { product ->
            val qty = draft.quantities[product.id] ?: 0
            if (qty > 0) {
                LinePricingInput(
                    productId = product.id,
                    productName = product.name,
                    productSize = product.size,
                    quantity = qty,
                    piecePrice = product.piecePrice,
                    wholesalePrice = product.wholesalePrice,
                    minWholesaleQty = product.minWholesaleQty,
                    buyQtyForFree = product.buyQtyForFree,
                    freeQty = product.freeQty
                )
            } else {
                null
            }
        }
        WholesalePricingCalculator.calculateOrder(inputs)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        OrderPricingSummary(
            lines = emptyList(),
            subtotalBeforeDiscount = 0.0,
            wholesaleDiscount = 0.0,
            totalAmount = 0.0,
            totalPaidPieces = 0,
            totalFreePieces = 0
        )
    )

    // --- Product actions ---

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.saveProduct(product)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            _orderDraft.update { draft ->
                draft.copy(quantities = draft.quantities - product.id)
            }
        }
    }

    // --- Customer actions ---

    fun saveCustomer(customer: CustomerEntity, selectForOrder: Boolean = false) {
        viewModelScope.launch {
            val savedId = repository.saveCustomer(customer)
            if (selectForOrder) {
                _orderDraft.update { it.copy(selectedCustomerId = savedId) }
            }
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            _orderDraft.update { draft ->
                if (draft.selectedCustomerId == customer.id) {
                    draft.copy(selectedCustomerId = null)
                } else {
                    draft
                }
            }
        }
    }

    // --- Order draft actions ---

    fun selectCustomer(customerId: Long) {
        _orderDraft.update { it.copy(selectedCustomerId = customerId) }
    }

    fun setProductQuantity(productId: Long, quantity: Int) {
        val safeQty = quantity.coerceIn(0, 99_999)
        _orderDraft.update { draft ->
            val updated = if (safeQty == 0) {
                draft.quantities - productId
            } else {
                draft.quantities + (productId to safeQty)
            }
            draft.copy(quantities = updated)
        }
    }

    fun adjustProductQuantity(productId: Long, delta: Int) {
        val current = _orderDraft.value.quantities[productId] ?: 0
        setProductQuantity(productId, current + delta)
    }

    fun updateOrderNote(note: String) {
        _orderDraft.update { it.copy(note = note) }
    }

    fun clearOrderDraft() {
        _orderDraft.value = OrderDraftState()
    }

    fun submitOrder(onSuccess: (Long) -> Unit) {
        val customer = selectedCustomer.value ?: return
        val pricing = orderPricing.value
        if (pricing.isEmpty) return
        val note = _orderDraft.value.note

        viewModelScope.launch {
            val orderId = repository.placeOrder(
                customer = customer,
                pricing = pricing,
                note = note
            )
            _orderDraft.value = OrderDraftState()
            onSuccess(orderId)
        }
    }

    fun deleteOrder(order: OrderEntity) {
        viewModelScope.launch {
            repository.deleteOrder(order)
        }
    }
}

class MoshariViewModelFactory(
    private val repository: MoshariRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoshariViewModel::class.java)) {
            return MoshariViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
