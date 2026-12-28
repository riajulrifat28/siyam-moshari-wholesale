package com.siyammoshari.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.siyammoshari.app.ui.navigation.Screen
import com.siyammoshari.app.ui.screens.CustomerListScreen
import com.siyammoshari.app.ui.screens.OrderEntryScreen
import com.siyammoshari.app.ui.screens.OrderHistoryScreen
import com.siyammoshari.app.ui.screens.ProductCatalogScreen
import com.siyammoshari.app.ui.theme.Cream
import com.siyammoshari.app.ui.theme.DeepInk
import com.siyammoshari.app.ui.theme.DeepTeal
import com.siyammoshari.app.ui.theme.MutedInk
import com.siyammoshari.app.ui.theme.PureWhite
import com.siyammoshari.app.ui.theme.TealContainer
import com.siyammoshari.app.viewmodel.MoshariViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiyamMoshariApp(viewModel: MoshariViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Screen.ProductCatalog.route

    val products by viewModel.products.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val orderDraft by viewModel.orderDraft.collectAsStateWithLifecycle()
    val selectedCustomer by viewModel.selectedCustomer.collectAsStateWithLifecycle()
    val orderPricing by viewModel.orderPricing.collectAsStateWithLifecycle()

    val navigateTo: (Screen) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = Cream,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "সিয়াম মশারি হাউজ",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "রূপগঞ্জ পাইকারি অর্ডার খাতা",
                            style = MaterialTheme.typography.labelSmall,
                            color = Cream.copy(alpha = 0.88f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepTeal,
                    titleContentColor = PureWhite
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = PureWhite,
                contentColor = DeepInk
            ) {
                Screen.entries.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateTo(screen) },
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label
                            )
                        },
                        label = {
                            Text(
                                text = screen.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepTeal,
                            selectedTextColor = DeepTeal,
                            indicatorColor = TealContainer,
                            unselectedIconColor = MutedInk,
                            unselectedTextColor = MutedInk
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.ProductCatalog.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.ProductCatalog.route) {
                ProductCatalogScreen(
                    products = products,
                    onSaveProduct = viewModel::saveProduct,
                    onDeleteProduct = viewModel::deleteProduct
                )
            }
            composable(Screen.OrderEntry.route) {
                OrderEntryScreen(
                    products = products,
                    customers = customers,
                    selectedCustomer = selectedCustomer,
                    draft = orderDraft,
                    pricingSummary = orderPricing,
                    onSelectCustomer = viewModel::selectCustomer,
                    onQuickAddCustomer = { customer ->
                        viewModel.saveCustomer(customer, selectForOrder = true)
                    },
                    onSetQuantity = viewModel::setProductQuantity,
                    onAdjustQuantity = viewModel::adjustProductQuantity,
                    onUpdateNote = viewModel::updateOrderNote,
                    onClearDraft = viewModel::clearOrderDraft,
                    onSubmitOrder = viewModel::submitOrder,
                    onNavigateToHistory = { navigateTo(Screen.OrderHistory) }
                )
            }
            composable(Screen.CustomerList.route) {
                CustomerListScreen(
                    customers = customers,
                    onSaveCustomer = { customer -> viewModel.saveCustomer(customer) },
                    onDeleteCustomer = viewModel::deleteCustomer
                )
            }
            composable(Screen.OrderHistory.route) {
                OrderHistoryScreen(
                    orders = orders,
                    onDeleteOrder = viewModel::deleteOrder
                )
            }
        }
    }
}
