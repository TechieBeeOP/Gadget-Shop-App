package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SaleCartItem
import com.example.model.CustomerEntity
import com.example.model.PaymentMethod
import com.example.model.ProductCategory
import com.example.model.ProductEntity
import com.example.ui.components.EmptyView
import com.example.ui.components.StockBadge
import com.example.ui.components.formatCurrency
import coil.compose.AsyncImage
import com.example.ui.theme.*
import com.example.viewmodel.ShopDialog
import com.example.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    viewModel: ShopViewModel,
    onSaleCompleted: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val products by viewModel.products.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val posDiscount by viewModel.posDiscount.collectAsState()
    val posPaymentMethod by viewModel.posPaymentMethod.collectAsState()
    val posPaidAmount by viewModel.posPaidAmount.collectAsState()
    val posSplitCash by viewModel.posSplitCash.collectAsState()
    val posSplitBkash by viewModel.posSplitBkash.collectAsState()
    val posSplitNagad by viewModel.posSplitNagad.collectAsState()
    val posSplitCard by viewModel.posSplitCard.collectAsState()
    val posNotes by viewModel.posNotes.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(ProductCategory.ALL) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var showSplitPaymentSheet by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val subtotal = remember(cartItems) {
        cartItems.sumOf { it.product.sellingPrice * it.quantity }
    }
    val grandTotal = remember(subtotal, posDiscount) {
        (subtotal - posDiscount).coerceAtLeast(0.0)
    }
    val dueAmount = remember(grandTotal, posPaidAmount) {
        (grandTotal - posPaidAmount).coerceAtLeast(0.0)
    }

    val availableProducts = remember(products, searchQuery, selectedCat) {
        products.filter { p ->
            val matchCat = selectedCat == ProductCategory.ALL || p.category == selectedCat
            val matchQuery = searchQuery.isBlank() ||
                    p.name.contains(searchQuery, ignoreCase = true) ||
                    p.brand.contains(searchQuery, ignoreCase = true) ||
                    p.sku.contains(searchQuery, ignoreCase = true) ||
                    p.barcode.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery && p.stockQuantity > 0
        }
    }

    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Cart & Catalog Switch Tabs or Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PointOfSale,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "POS Cashier Counter",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TechNavy
                            )
                        }

                        // Customer Selection Button
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PurpleContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showCustomerPicker = true }
                                .testTag("pos_customer_picker_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = PurplePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = selectedCustomer?.name ?: "Walk-in Customer",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PurpleDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = PurpleDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Barcode & Product Search
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search product name, scan barcode or SKU...") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PurplePrimary)
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                                    }
                                }
                                IconButton(onClick = {
                                    // Quick barcode simulator: find first phone or charger
                                    val quickItem = products.firstOrNull { it.stockQuantity > 0 }
                                    if (quickItem != null) {
                                        viewModel.addToCart(quickItem)
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = "Simulate Scan",
                                        tint = PurplePrimary
                                    )
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_search_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurplePrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category filter chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(ProductCategory.values(), key = { it.name }) { category ->
                            val isSelected = category == selectedCat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCat = category },
                                label = { Text(category.displayName, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PurplePrimary,
                                    selectedLabelColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }
            }

            // Main Content: Split between Quick Add Carousel & Cart items
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Available products quick strip (horizontal scroll)
                item {
                    Text(
                        text = "Quick Tap to Add (${availableProducts.size} items)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(availableProducts.take(8), key = { it.id }) { product ->
                            QuickCatalogCard(
                                product = product,
                                onAdd = { viewModel.addToCart(product) }
                            )
                        }
                    }
                }

                // Active Cart Section
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Current Sale Cart (${cartItems.size} items)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TechNavy
                        )
                        if (cartItems.isNotEmpty()) {
                            TextButton(onClick = { viewModel.clearCart() }) {
                                Text("Clear Cart", color = StatusError, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                if (cartItems.isEmpty()) {
                    item {
                        EmptyView(
                            icon = Icons.Default.ShoppingCart,
                            title = "Cart is Empty",
                            message = "Tap any gadget above or scan a barcode to add to this invoice"
                        )
                    }
                } else {
                    items(cartItems, key = { "${it.product.id}_${it.selectedImei ?: ""}" }) { item ->
                        CartItemRow(
                            item = item,
                            onIncrement = { viewModel.updateCartQuantity(item.product.id, item.selectedImei, 1) },
                            onDecrement = { viewModel.updateCartQuantity(item.product.id, item.selectedImei, -1) },
                            onRemove = { viewModel.removeFromCart(item.product.id, item.selectedImei) }
                        )
                    }
                }

                // Invoice Summary Box
                if (cartItems.isNotEmpty()) {
                    item {
                        ElevatedCard(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Payment & Totals",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Subtotal
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatCurrency(subtotal), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Discount input
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Special Discount (৳)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    OutlinedTextField(
                                        value = if (posDiscount > 0) posDiscount.toInt().toString() else "",
                                        onValueChange = {
                                            viewModel.setPosDiscount(it.toDoubleOrNull() ?: 0.0)
                                        },
                                        placeholder = { Text("0") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .width(120.dp)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(10.dp))

                                // Grand Total
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Payable Amount",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TechNavy
                                    )
                                    Text(
                                        text = formatCurrency(grandTotal),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = PurplePrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Payment Method Chips
                                Text(
                                    text = "Payment Channel",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(PaymentMethod.values(), key = { it.name }) { method ->
                                        val isSelected = method == posPaymentMethod
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                viewModel.setPosPaymentMethod(method)
                                                if (method == PaymentMethod.SPLIT) {
                                                    showSplitPaymentSheet = true
                                                }
                                            },
                                            label = { Text(method.displayName, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(method.brandColor),
                                                selectedLabelColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Paid vs Due
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Amount Paid (৳)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    OutlinedTextField(
                                        value = if (posPaidAmount > 0) posPaidAmount.toInt().toString() else "",
                                        onValueChange = {
                                            viewModel.setPosPaidAmount(it.toDoubleOrNull() ?: 0.0)
                                        },
                                        placeholder = { Text(grandTotal.toInt().toString()) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .width(130.dp)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )
                                }

                                if (dueAmount > 0) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Due Balance (Recorded)",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = StatusError
                                        )
                                        Text(
                                            text = formatCurrency(dueAmount),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = StatusError
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Complete Sale Button
                    item {
                        Button(
                            onClick = {
                                viewModel.completeSale(
                                    onSuccess = { sale ->
                                        onSaleCompleted(sale.id)
                                    },
                                    onError = { err ->
                                        errorMessage = err
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("complete_sale_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Complete Sale • ${formatCurrency(posPaidAmount.coerceAtMost(grandTotal))}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(115.dp))
                }
            }
        }
    }

    // Customer Selection Dialog
    if (showCustomerPicker) {
        AlertDialog(
            onDismissRequest = { showCustomerPicker = false },
            title = { Text("Select Customer", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PurpleContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setPosCustomer(null)
                                showCustomerPicker = false
                            }
                            .padding(12.dp)
                    ) {
                        Text("Walk-in Customer (Instant Cash)", fontWeight = FontWeight.Bold, color = PurpleDark)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Registered Clients:", style = MaterialTheme.typography.labelSmall)
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        modifier = Modifier.heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(customers, key = { it.id }) { c ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.setPosCustomer(c)
                                        showCustomerPicker = false
                                    }
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(c.name, fontWeight = FontWeight.Bold)
                                        Text(c.phone, style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (c.dueBalance > 0) {
                                        Text("Due: ৳${c.dueBalance.toInt()}", color = StatusError, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = {
                        showCustomerPicker = false
                        viewModel.openDialog(ShopDialog.AddCustomer)
                    }) {
                        Text("+ Add New Customer Profile", color = PurplePrimary)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCustomerPicker = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Split Payment Dialog
    if (showSplitPaymentSheet) {
        var cashInput by remember { mutableStateOf(posSplitCash.toString()) }
        var bkashInput by remember { mutableStateOf(posSplitBkash.toString()) }
        var nagadInput by remember { mutableStateOf(posSplitNagad.toString()) }
        var cardInput by remember { mutableStateOf(posSplitCard.toString()) }

        AlertDialog(
            onDismissRequest = { showSplitPaymentSheet = false },
            title = { Text("Split Payment Breakdown", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Total Due: ${formatCurrency(grandTotal)}", fontWeight = FontWeight.Bold, color = PurplePrimary)

                    OutlinedTextField(
                        value = cashInput,
                        onValueChange = { cashInput = it },
                        label = { Text("Cash Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bkashInput,
                        onValueChange = { bkashInput = it },
                        label = { Text("bKash Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = nagadInput,
                        onValueChange = { nagadInput = it },
                        label = { Text("Nagad Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cardInput,
                        onValueChange = { cardInput = it },
                        label = { Text("Card Amount (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val c = cashInput.toDoubleOrNull() ?: 0.0
                        val b = bkashInput.toDoubleOrNull() ?: 0.0
                        val n = nagadInput.toDoubleOrNull() ?: 0.0
                        val cr = cardInput.toDoubleOrNull() ?: 0.0
                        viewModel.setPosSplitAmounts(c, b, n, cr)
                        showSplitPaymentSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("Apply Split")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSplitPaymentSheet = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("Sale Alert", fontWeight = FontWeight.Bold) },
            text = { Text(errorMessage ?: "") },
            confirmButton = {
                Button(onClick = { errorMessage = null }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
private fun QuickCatalogCard(
    product: ProductEntity,
    onAdd: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(135.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onAdd() }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = product.brand.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                color = PurplePrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatCurrency(product.sellingPrice),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = TechNavy
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StockBadge(product.stockQuantity, product.lowStockThreshold)
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = "Add",
                    tint = PurplePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: SaleCartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (item.product.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = item.product.imageUrl,
                    contentDescription = item.product.name,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(10.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.product.brand} • ${formatCurrency(item.product.sellingPrice)} each",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.selectedImei != null) {
                    Text(
                        text = "IMEI: ${item.selectedImei}",
                        style = MaterialTheme.typography.labelSmall.copy(color = PurplePrimary, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Stepper
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(imageVector = Icons.Default.RemoveCircleOutline, contentDescription = "Decrement", tint = PurplePrimary)
                }

                Text(
                    text = "${item.quantity}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(imageVector = Icons.Default.AddCircleOutline, contentDescription = "Increment", tint = PurplePrimary)
                }

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = formatCurrency(item.product.sellingPrice * item.quantity),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = TechNavy
                )

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Remove", tint = StatusError)
                }
            }
        }
    }
}
