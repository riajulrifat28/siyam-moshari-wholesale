package com.siyammoshari.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.siyammoshari.app.data.db.SeedData
import com.siyammoshari.app.data.entity.ProductEntity
import com.siyammoshari.app.domain.BengaliFormatter
import com.siyammoshari.app.ui.components.ColorChip
import com.siyammoshari.app.ui.components.EmptyStateCard
import com.siyammoshari.app.ui.components.OfferBadge
import com.siyammoshari.app.ui.components.TealBadge
import com.siyammoshari.app.ui.theme.Cream
import com.siyammoshari.app.ui.theme.DeepInk
import com.siyammoshari.app.ui.theme.DeepTeal
import com.siyammoshari.app.ui.theme.ErrorRed
import com.siyammoshari.app.ui.theme.MutedInk
import com.siyammoshari.app.ui.theme.PureWhite
import com.siyammoshari.app.ui.theme.SoftOutline

@Composable
fun ProductCatalogScreen(
    products: List<ProductEntity>,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedQuality by remember { mutableStateOf("সব") }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductDialog by remember { mutableStateOf(false) }
    var deletingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val meshFilters = remember(products) {
        listOf("সব") + products.map { it.meshQuality }.distinct()
    }

    val filteredProducts = remember(products, searchQuery, selectedQuality) {
        products.filter { product ->
            val matchesQuality = selectedQuality == "সব" || product.meshQuality == selectedQuality
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                product.name.contains(q, ignoreCase = true) ||
                product.size.contains(q, ignoreCase = true) ||
                product.meshQuality.contains(q, ignoreCase = true) ||
                product.color.contains(q, ignoreCase = true)
            matchesQuality && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Cream,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingProduct = null
                    showProductDialog = true
                },
                containerColor = DeepTeal,
                contentColor = PureWhite,
                icon = { Icon(Icons.Default.Add, contentDescription = "নতুন পণ্য যোগ করুন") },
                text = { Text("নতুন পণ্য") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("পণ্য, সাইজ, জাল বা রঙ খুঁজুন...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = DeepTeal
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = DeepTeal,
                    unfocusedBorderColor = SoftOutline
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(meshFilters) { filter ->
                    val selected = filter == selectedQuality
                    FilterChip(
                        selected = selected,
                        onClick = { selectedQuality = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepTeal,
                            selectedLabelColor = PureWhite,
                            containerColor = PureWhite,
                            labelColor = DeepInk
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredProducts.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Inventory2,
                    title = "কোনো মশারি পাওয়া যায়নি",
                    subtitle = "অন্য নাম দিয়ে খুঁজুন অথবা নিচের 'নতুন পণ্য' বাটনে ট্যাপ করে নতুন মশারি যোগ করুন।"
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 92.dp)
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onEdit = {
                                editingProduct = product
                                showProductDialog = true
                            },
                            onDelete = { deletingProduct = product }
                        )
                    }
                }
            }
        }
    }

    if (showProductDialog) {
        ProductEditorDialog(
            initial = editingProduct,
            onDismiss = { showProductDialog = false },
            onSave = { saved ->
                onSaveProduct(saved)
                showProductDialog = false
            }
        )
    }

    deletingProduct?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProduct = null },
            containerColor = PureWhite,
            title = { Text("পণ্য মুছে ফেলবেন?") },
            text = {
                Text("আপনি কি "${target.name}" তালিকা থেকে মুছে ফেলতে চান?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target)
                        deletingProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("মুছে ফেলুন", color = PureWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProduct = null }) {
                    Text("বাতিল", color = DeepInk)
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = product.meshQuality,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedInk
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "সম্পাদনা",
                            tint = DeepTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "মুছুন",
                            tint = MutedInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TealBadge(text = product.size)
                ColorChip(colorName = product.color)
            }

            if (product.buyQtyForFree > 0 && product.freeQty > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                OfferBadge(
                    text = "${BengaliFormatter.formatInt(product.buyQtyForFree)}টি কিনলে ${BengaliFormatter.formatInt(product.freeQty)}টি ফ্রি"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = SoftOutline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "একক দর (পিস)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedInk
                    )
                    Text(
                        text = BengaliFormatter.formatTaka(product.piecePrice),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "পাইকারি দর (সর্বনিম্ন ${BengaliFormatter.formatInt(product.minWholesaleQty)} পিস)",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepTeal
                    )
                    Text(
                        text = BengaliFormatter.formatTaka(product.wholesalePrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepTeal
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductEditorDialog(
    initial: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var size by remember { mutableStateOf(initial?.size ?: SeedData.sizeSuggestions.first()) }
    var meshQuality by remember {
        mutableStateOf(initial?.meshQuality ?: SeedData.meshQualitySuggestions.first())
    }
    var color by remember { mutableStateOf(initial?.color ?: SeedData.colorSuggestions.first()) }
    var piecePriceText by remember {
        mutableStateOf(initial?.piecePrice?.toInt()?.toString() ?: "")
    }
    var wholesalePriceText by remember {
        mutableStateOf(initial?.wholesalePrice?.toInt()?.toString() ?: "")
    }
    var minWholesaleQtyText by remember {
        mutableStateOf((initial?.minWholesaleQty ?: 10).toString())
    }
    var buyQtyForFreeText by remember {
        mutableStateOf((initial?.buyQtyForFree ?: 10).toString())
    }
    var freeQtyText by remember {
        mutableStateOf((initial?.freeQty ?: 1).toString())
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = if (initial == null) "নতুন মশারি যোগ করুন" else "পণ্যের তথ্য সম্পাদনা",
                color = DeepInk
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("পণ্যের নাম *") },
                    placeholder = { Text("যেমন: কিং সাইজ প্যারাসুট মশারি") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = size,
                    onValueChange = { size = it },
                    label = { Text("সাইজ *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SeedData.sizeSuggestions) { suggestion ->
                        SuggestionChip(
                            onClick = { size = suggestion },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = meshQuality,
                    onValueChange = { meshQuality = it },
                    label = { Text("জালের মান *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SeedData.meshQualitySuggestions) { suggestion ->
                        SuggestionChip(
                            onClick = { meshQuality = suggestion },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = color,
                    onValueChange = { color = it },
                    label = { Text("রঙ *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SeedData.colorSuggestions) { suggestion ->
                        SuggestionChip(
                            onClick = { color = suggestion },
                            label = { Text(suggestion, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = piecePriceText,
                        onValueChange = { piecePriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("একক দর (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wholesalePriceText,
                        onValueChange = { wholesalePriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("পাইকারি দর (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minWholesaleQtyText,
                        onValueChange = { minWholesaleQtyText = it.filter(Char::isDigit) },
                        label = { Text("ন্যূনতম পাইকারি") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = buyQtyForFreeText,
                        onValueChange = { buyQtyForFreeText = it.filter(Char::isDigit) },
                        label = { Text("কতটিতে ফ্রি") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = freeQtyText,
                        onValueChange = { freeQtyText = it.filter(Char::isDigit) },
                        label = { Text("ফ্রি পিস") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(84.dp)
                    )
                }

                errorMessage?.let { msg ->
                    Text(
                        text = msg,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val piece = piecePriceText.toDoubleOrNull()
                    val wholesale = wholesalePriceText.toDoubleOrNull()
                    val minQty = minWholesaleQtyText.toIntOrNull() ?: 10
                    val buyForFree = buyQtyForFreeText.toIntOrNull() ?: 10
                    val freePieces = freeQtyText.toIntOrNull() ?: 1

                    when {
                        name.isBlank() -> errorMessage = "পণ্যের নাম লিখুন"
                        size.isBlank() -> errorMessage = "সাইজ লিখুন"
                        meshQuality.isBlank() -> errorMessage = "জালের মান লিখুন"
                        color.isBlank() -> errorMessage = "রঙ লিখুন"
                        piece == null || piece <= 0.0 -> errorMessage = "সঠিক একক দর লিখুন"
                        wholesale == null || wholesale <= 0.0 -> errorMessage = "সঠিক পাইকারি দর লিখুন"
                        else -> {
                            onSave(
                                ProductEntity(
                                    id = initial?.id ?: 0L,
                                    name = name.trim(),
                                    size = size.trim(),
                                    meshQuality = meshQuality.trim(),
                                    color = color.trim(),
                                    piecePrice = piece,
                                    wholesalePrice = wholesale,
                                    minWholesaleQty = minQty.coerceAtLeast(1),
                                    buyQtyForFree = buyForFree.coerceAtLeast(0),
                                    freeQty = freePieces.coerceAtLeast(0)
                                )
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
            ) {
                Text("সংরক্ষণ করুন", color = PureWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = DeepInk)
            }
        }
    )
}
