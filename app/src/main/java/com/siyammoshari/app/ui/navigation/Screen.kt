package com.siyammoshari.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.ui.graphics.vector.ImageVector

enum class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    ProductCatalog(
        route = "products",
        label = "পণ্য তালিকা",
        icon = Icons.Default.Inventory2
    ),
    OrderEntry(
        route = "order_entry",
        label = "নতুন অর্ডার",
        icon = Icons.Default.AddShoppingCart
    ),
    CustomerList(
        route = "customers",
        label = "ক্রেতা তালিকা",
        icon = Icons.Default.People
    ),
    OrderHistory(
        route = "order_history",
        label = "অর্ডার ইতিহাস",
        icon = Icons.Default.History
    )
}
