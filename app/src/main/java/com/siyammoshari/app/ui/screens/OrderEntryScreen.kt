package com.siyammoshari.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.siyammoshari.app.data.entity.CustomerEntity
import com.siyammoshari.app.data.entity.ProductEntity
import com.siyammoshari.app.domain.BengaliFormatter
import com.siyammoshari.app.domain.LinePricingInput
import com.siyammoshari.app.domain.OrderPricingSummary
import com.siyammoshari.app.domain.WholesalePricingCalculator
import com.siyammoshari.app.ui.components.ColorChip
import com.siyammoshari.app.ui.components.OfferBadge
import com.siyammoshari.app.ui.components.TealBadge
import com.siyammoshari.app.ui.theme.BrandGold
import com.siyammoshari.app.ui.theme.Cream
import com.siyammoshari.app.ui.theme.DeepInk
import com.siyammoshari.app.ui.theme.DeepTeal
import com.siyammoshari.app.ui.theme.GoldContainer
import com.siyammoshari.app.ui.theme.MutedInk
import com.siyammoshari.app.ui.theme.OnGoldContainer
import com.siyammoshari.app.ui.theme.PureWhite
import com.siyammoshari.app.ui.theme.SoftOutline
import com.siyammoshari.app.ui.theme.TealContainer
import com.siyammoshari.app.viewmodel.OrderDraftState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderEntryScreen(
    products: List<ProductEntity>,
    customers: List<CustomerEntity>,
    selectedCustomer: CustomerEntity?,
    draft: OrderDraftState,
    pricingSummary: OrderPricingSummary,
    onSelectCustomer: (Long) -> Unit,
    onQuickAddCustomer: (CustomerEntity) -> Unit,
    onSetQuantity: (Long, Int) -> Unit,
    onAdjustQuantity: (Long, Int) -> Unit,
    onUpdateNote: (String) -> Unit,
    onClearDraft: () -> Unit,
    onSubmitOrder: (onSuccess: (Long) -> Unit) -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomerSheet by remember { mutableStateOf(false) }
    var showQuickAddCustomer by remember { mutableStateOf(false) }
    var confirmedOrderId by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        // 1. Customer Selection Card
        item {
            CustomerPickerCard(
                selectedCustomer = selectedCustomer,
                onPickCustomer = { showCustomerSheet = true },
                onQuickAdd = { showQuickAddCustomer = true }
            )
        }

        // 2. Section header + Clear button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পণ্য ও পরিমাণ নির্বাচন করুন",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepInk
                )
                if (!pricingSummary.isEmpty) {
                    TextButton(onClick = onClearDraft) {
                        Text("সব মুছুন", color = DeepTeal)
                    }
                }
            }
        }

        // 3. Product selector cards
        items(products, key = { it.id }) { product ->
            val qty = draft.quantities[product.id] ?: 0
            val lineResult = remember(product, qty) {
                WholesalePricingCalculator.calculateLine(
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
                )
            }
            OrderProductRowCard(
                product = product,
                quantity = qty,
                lineTotal = lineResult.lineTotal,
                isWholesaleRate = lineResult.isWholesaleRate,
                freePieces = lineResult.freePieces,
                wholesaleSavings = lineResult.wholesaleSavings,
                onSetQuantity = { newQty -> onSetQuantity(product.id, newQty) },
                onAdjustQuantity = { delta -> onAdjustQuantity(product.id, delta) }
            )
        }

        // 4. Order note input
        item {
            OutlinedTextField(
                value = draft.note,
                onValueChange = onUpdateNote,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("অর্ডার নোট / ডেলিভারি নির্দেশনা (ঐচ্ছিক)") },
                placeholder = { Text("যেমন: ভুলতা বাজারে সকাল ১০টায় পাঠাতে হবে") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = DeepTeal,
                    unfocusedBorderColor = SoftOutline
                )
            )
        }

        // 5. Live Wholesale Pricing Summary Card
        item {
            LivePricingSummaryCard(
                summary = pricingSummary,
                canSubmit = selectedCustomer != null && !pricingSummary.isEmpty,
                missingCustomer = selectedCustomer == null,
                onConfirmOrder = {
                    onSubmitOrder { newOrderId ->
                        confirmedOrderId = newOrderId
                    }
                }
            )
        }
    }

    // Customer Picker Bottom Sheet
    if (showCustomerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCustomerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Cream
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "পাইকারি ক্রেতা নির্বাচন করুন",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    TextButton(
                        onClick = {
                            showCustomerSheet = false
                            showQuickAddCustomer = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = DeepTeal
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("নতুন ক্রেতা", color = DeepTeal)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    items(customers, key = { it.id }) { customer ->
                        val isSelected = selectedCustomer?.id == customer.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCustomer(customer.id)
                                    showCustomerSheet = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) TealContainer else PureWhite,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) DeepTeal else SoftOutline.copy(alpha = 0.7f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = customer.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepInk
                                )
                                if (customer.shopName.isNotBlank()) {
                                    Text(
                                        text = customer.shopName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedInk
                                    )
                                }
                                Text(
                                    text = "${customer.phone} • ${customer.area}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DeepTeal
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAddCustomer) {
        CustomerEditorDialog(
            initial = null,
            onDismiss = { showQuickAddCustomer = false },
            onSave = { newCustomer ->
                onQuickAddCustomer(newCustomer)
                showQuickAddCustomer = false
            }
        )
    }

    confirmedOrderId?.let { orderId ->
        AlertDialog(
            onDismissRequest = { confirmedOrderId = null },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = DeepTeal,
                    modifier = Modifier.size(40.dp)
                )
            },
            title = { Text("অর্ডার সফলভাবে সংরক্ষিত হয়েছে!", color = DeepInk) },
            text = {
                Text(
                    "অর্ডার নং #${BengaliFormatter.formatInt(orderId.toInt())} স্থানীয় ডেটাবেজে সংরক্ষণ করা হয়েছে। আপনি এখন অর্ডার ইতিহাসে সম্পূর্ণ বিবরণ দেখতে পারবেন।",
                    color = MutedInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmedOrderId = null
                        onNavigateToHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
                ) {
                    Text("অর্ডার ইতিহাস দেখুন", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmedOrderId = null }) {
                    Text("নতুন অর্ডার করুন", color = DeepInk)
                }
            }
        )
    }
}

@Composable
private fun CustomerPickerCard(
    selectedCustomer: CustomerEntity?,
    onPickCustomer: () -> Unit,
    onQuickAdd: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(
            width = if (selectedCustomer != null) 1.5.dp else 1.dp,
            color = if (selectedCustomer != null) DeepTeal else SoftOutline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "পাইকারি ক্রেতা",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepTeal
                )
                TextButton(onClick = onQuickAdd) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = BrandGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("নতুন যোগ করুন", color = BrandGold)
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onPickCustomer),
                shape = RoundedCornerShape(12.dp),
                color = Cream
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (selectedCustomer != null) {
                            Text(
                                text = selectedCustomer.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepInk
                            )
                            Text(
                                text = "${selectedCustomer.phone} • ${selectedCustomer.area}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedInk
                            )
                        } else {
                            Text(
                                text = "ক্রেতা নির্বাচন করতে ট্যাপ করুন",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DeepTeal
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderProductRowCard(
    product: ProductEntity,
    quantity: Int,
    lineTotal: Double,
    isWholesaleRate: Boolean,
    freePieces: Int,
    wholesaleSavings: Double,
    onSetQuantity: (Int) -> Unit,
    onAdjustQuantity: (Int) -> Unit
) {
    val isActive = quantity > 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) PureWhite else PureWhite.copy(alpha = 0.92f)
        ),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) DeepTeal else SoftOutline.copy(alpha = 0.65f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TealBadge(text = product.size)
                        ColorChip(colorName = product.color)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "একক: ${BengaliFormatter.formatTaka(product.piecePrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk
                    )
                    Text(
                        text = "পাইকারি: ${BengaliFormatter.formatTaka(product.wholesalePrice)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepTeal
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quantity controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = { onAdjustQuantity(-1) },
                        enabled = quantity > 0,
                        modifier = Modifier.size(36.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Cream,
                            contentColor = DeepInk
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "কমান",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    OutlinedTextField(
                        value = if (quantity == 0) "" else quantity.toString(),
                        onValueChange = { raw ->
                            val digits = raw.filter(Char::isDigit)
                            onSetQuantity(digits.toIntOrNull() ?: 0)
                        },
                        modifier = Modifier.width(74.dp),
                        placeholder = {
                            Text(
                                text = "০",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        },
                        textStyle = MaterialTheme.typography.titleSmall.copy(
                            textAlign = TextAlign.Center
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp)
                    )

                    FilledTonalIconButton(
                        onClick = { onAdjustQuantity(1) },
                        modifier = Modifier.size(36.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = TealContainer,
                            contentColor = DeepTeal
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "বাড়ান",
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = { onAdjustQuantity(10) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp),
                        border = BorderStroke(1.dp, DeepTeal.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "+১০",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepTeal
                        )
                    }
                }

                if (isActive) {
                    Text(
                        text = BengaliFormatter.formatTaka(lineTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepInk
                    )
                }
            }

            if (isActive) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isWholesaleRate) {
                        TealBadge(
                            text = "পাইকারি দর চালু • সাশ্রয় ${BengaliFormatter.formatTaka(wholesaleSavings)}"
                        )
                    } else if (product.minWholesaleQty > quantity) {
                        val remaining = product.minWholesaleQty - quantity
                        Text(
                            text = "আরও ${BengaliFormatter.formatInt(remaining)}টি নিলে পাইকারি দর ও ফ্রি অফার চালু হবে",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedInk
                        )
                    }
                    if (freePieces > 0) {
                        OfferBadge(text = "+${BengaliFormatter.formatInt(freePieces)} পিস ফ্রি")
                    }
                }
            }
        }
    }
}

@Composable
private fun LivePricingSummaryCard(
    summary: OrderPricingSummary,
    canSubmit: Boolean,
    missingCustomer: Boolean,
    onConfirmOrder: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DeepInk)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = BrandGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "অর্ডার হিসাব (স্বয়ংক্রিয় পাইকারি ছাড়)",
                    style = MaterialTheme.typography.titleMedium,
                    color = Cream
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SummaryRow(
                label = "মোট পিস (পরিশোধিত)",
                value = "${BengaliFormatter.formatInt(summary.totalPaidPieces)} পিস",
                valueColor = Cream
            )

            if (summary.totalFreePieces > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ফ্রি বোনাস মশারি (১০+১ অফার)",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnGoldContainer
                        )
                        Text(
                            text = "+${BengaliFormatter.formatInt(summary.totalFreePieces)} পিস ফ্রি",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = OnGoldContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            SummaryRow(
                label = "নিয়মিত মূল্য",
                value = BengaliFormatter.formatTaka(summary.subtotalBeforeDiscount),
                valueColor = Cream.copy(alpha = 0.85f)
            )

            if (summary.wholesaleDiscount > 0.0) {
                Spacer(modifier = Modifier.height(4.dp))
                SummaryRow(
                    label = "পাইকারি ছাড় / সাশ্রয়",
                    value = "- ${BengaliFormatter.formatTaka(summary.wholesaleDiscount)}",
                    valueColor = BrandGold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Cream.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "সর্বমোট পরিশোধযোগ্য",
                        style = MaterialTheme.typography.titleSmall,
                        color = Cream
                    )
                    if (summary.totalDeliveredPieces > 0) {
                        Text(
                            text = "সর্বমোট ডেলিভারি: ${BengaliFormatter.formatInt(summary.totalDeliveredPieces)} পিস",
                            style = MaterialTheme.typography.labelSmall,
                            color = Cream.copy(alpha = 0.75f)
                        )
                    }
                }
                Text(
                    text = BengaliFormatter.formatTaka(summary.totalAmount),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Cream
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onConfirmOrder,
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepTeal,
                    contentColor = PureWhite,
                    disabledContainerColor = Cream.copy(alpha = 0.2f),
                    disabledContentColor = Cream.copy(alpha = 0.55f)
                )
            ) {
                Text(
                    text = when {
                        missingCustomer -> "প্রথমে ক্রেতা নির্বাচন করুন"
                        summary.isEmpty -> "অন্তত ১টি পণ্য যোগ করুন"
                        else -> "অর্ডার নিশ্চিত করুন"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Cream.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}
