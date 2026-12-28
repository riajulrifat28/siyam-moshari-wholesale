package com.siyammoshari.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.siyammoshari.app.data.entity.OrderEntity
import com.siyammoshari.app.data.entity.OrderWithItems
import com.siyammoshari.app.domain.BengaliFormatter
import com.siyammoshari.app.ui.components.EmptyStateCard
import com.siyammoshari.app.ui.components.OfferBadge
import com.siyammoshari.app.ui.components.TealBadge
import com.siyammoshari.app.ui.theme.BrandGold
import com.siyammoshari.app.ui.theme.Cream
import com.siyammoshari.app.ui.theme.DeepInk
import com.siyammoshari.app.ui.theme.DeepTeal
import com.siyammoshari.app.ui.theme.ErrorRed
import com.siyammoshari.app.ui.theme.MutedInk
import com.siyammoshari.app.ui.theme.PureWhite
import com.siyammoshari.app.ui.theme.SoftOutline

@Composable
fun OrderHistoryScreen(
    orders: List<OrderWithItems>,
    onDeleteOrder: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var deletingOrder by remember { mutableStateOf<OrderEntity?>(null) }

    val totalSales = remember(orders) { orders.sumOf { it.order.totalAmount } }
    val totalFreePieces = remember(orders) { orders.sumOf { it.order.totalFreePieces } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        // Branded Summary Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DeepTeal)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "বিক্রয় সারসংক্ষেপ",
                        style = MaterialTheme.typography.titleMedium,
                        color = Cream
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SummaryStat(
                            label = "মোট অর্ডার",
                            value = BengaliFormatter.formatInt(orders.size)
                        )
                        SummaryStat(
                            label = "মোট বিক্রয়",
                            value = BengaliFormatter.formatTaka(totalSales)
                        )
                        SummaryStat(
                            label = "ফ্রি দেওয়া পিস",
                            value = BengaliFormatter.formatInt(totalFreePieces)
                        )
                    }
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.ReceiptLong,
                    title = "এখনো কোনো অর্ডার নেই",
                    subtitle = "'নতুন অর্ডার' ট্যাব থেকে পাইকারি অর্ডার নিলে এখানে তারিখ ও বিস্তারিত বিবরণসহ দেখা যাবে।"
                )
            }
        } else {
            items(orders, key = { it.order.id }) { orderWithItems ->
                OrderHistoryCard(
                    orderWithItems = orderWithItems,
                    onDeleteClick = { deletingOrder = orderWithItems.order }
                )
            }
        }
    }

    deletingOrder?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingOrder = null },
            containerColor = PureWhite,
            title = { Text("অর্ডার মুছে ফেলবেন?") },
            text = {
                Text(
                    "অর্ডার #${BengaliFormatter.formatInt(target.id.toInt())} (${target.customerName}) স্থায়ীভাবে মুছে ফেলা হবে।"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteOrder(target)
                        deletingOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("মুছে ফেলুন", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingOrder = null }) {
                    Text("বাতিল", color = DeepInk)
                }
            }
        )
    }
}

@Composable
private fun SummaryStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Cream.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
    }
}

@Composable
private fun OrderHistoryCard(
    orderWithItems: OrderWithItems,
    onDeleteClick: () -> Unit
) {
    val order = orderWithItems.order
    val items = orderWithItems.items
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SoftOutline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Text(
                        text = "${order.customerArea} • ${order.customerPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = BengaliFormatter.formatDateTime(order.orderDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepTeal
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = BengaliFormatter.formatTaka(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepTeal
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "সংক্ষিপ্ত করুন" else "বিস্তারিত দেখুন",
                        tint = MutedInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TealBadge(text = "${BengaliFormatter.formatInt(items.size)}টি আইটেম")
                if (order.totalFreePieces > 0) {
                    OfferBadge(text = "+${BengaliFormatter.formatInt(order.totalFreePieces)} পিস ফ্রি")
                }
                if (order.wholesaleDiscount > 0.0) {
                    Text(
                        text = "ছাড় ${BengaliFormatter.formatTaka(order.wholesaleDiscount)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandGold
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = SoftOutline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.productName} (${item.productSize})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = DeepInk
                                )
                                val rateLabel = if (item.isWholesaleRate) "পাইকারি দর" else "একক দর"
                                val freeLabel = if (item.freePieces > 0) {
                                    " + ${BengaliFormatter.formatInt(item.freePieces)} ফ্রি"
                                } else {
                                    ""
                                }
                                Text(
                                    text = "${BengaliFormatter.formatInt(item.quantity)} পিস$freeLabel × ${BengaliFormatter.formatTaka(item.unitPriceUsed)} ($rateLabel)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedInk
                                )
                            }
                            Text(
                                text = BengaliFormatter.formatTaka(item.lineTotal),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepInk
                            )
                        }
                    }

                    if (order.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Cream
                        ) {
                            Text(
                                text = "নোট: ${order.note}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "অর্ডার #${BengaliFormatter.formatInt(order.id.toInt())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedInk
                        )
                        IconButton(
                            onClick = onDeleteClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "অর্ডার মুছুন",
                                tint = ErrorRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
