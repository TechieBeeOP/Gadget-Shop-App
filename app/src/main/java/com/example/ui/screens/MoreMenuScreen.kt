package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CustomerEntity
import com.example.model.ExpenseEntity
import com.example.model.InventoryMovementEntity
import com.example.model.PurchaseEntity
import com.example.model.SupplierEntity
import com.example.ui.components.EmptyView
import com.example.ui.components.PaymentMethodPill
import com.example.ui.components.formatCurrency
import com.example.ui.theme.*
import com.example.viewmodel.ShopDialog
import com.example.viewmodel.ShopViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MoreSubSection(val displayName: String, val icon: ImageVector) {
    PURCHASES("Purchases", Icons.Default.LocalShipping),
    CUSTOMERS("Customers", Icons.Default.People),
    SUPPLIERS("Suppliers", Icons.Default.Business),
    EXPENSES("Expenses", Icons.Default.Receipt),
    INVENTORY_LEDGER("Stock Ledger", Icons.Default.History),
    SETTINGS("Shop & Cloud", Icons.Default.Settings)
}

@Composable
fun MoreMenuScreen(
    viewModel: ShopViewModel,
    initialSection: MoreSubSection = MoreSubSection.PURCHASES,
    modifier: Modifier = Modifier
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    val role by viewModel.userRole.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Navigation Tabs for Modules
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            ScrollableTabRow(
                selectedTabIndex = activeSection.ordinal,
                edgePadding = 16.dp,
                divider = {},
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = PurplePrimary
            ) {
                MoreSubSection.values().forEach { section ->
                    Tab(
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        text = {
                            Text(
                                text = section.displayName,
                                fontWeight = if (activeSection == section) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = section.icon,
                                contentDescription = section.displayName,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }

        // Section Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSection) {
                MoreSubSection.PURCHASES -> PurchasesSection(viewModel = viewModel)
                MoreSubSection.CUSTOMERS -> CustomersSection(viewModel = viewModel)
                MoreSubSection.SUPPLIERS -> SuppliersSection(viewModel = viewModel)
                MoreSubSection.EXPENSES -> ExpensesSection(viewModel = viewModel)
                MoreSubSection.INVENTORY_LEDGER -> StockLedgerSection(viewModel = viewModel)
                MoreSubSection.SETTINGS -> SettingsSection(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PurchasesSection(viewModel: ShopViewModel) {
    val purchases by viewModel.purchases.collectAsState()
    val role by viewModel.userRole.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Vendor Purchases & Stock Receiving",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TechNavy
                    )
                    Text(
                        text = "Receiving stock updates weighted-average cost",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (role.canManagePurchases()) {
                    Button(
                        onClick = { viewModel.openDialog(ShopDialog.NewPurchase) },
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("new_purchase_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ New Purchase", fontSize = 12.sp)
                    }
                }
            }
        }

        if (purchases.isEmpty()) {
            item {
                EmptyView(
                    icon = Icons.Default.LocalShipping,
                    title = "No Purchases Recorded",
                    message = "Tap '+ New Purchase' to record incoming gadget stock from suppliers",
                    actionButtonText = if (role.canManagePurchases()) "+ Record First Purchase" else null,
                    onActionClick = { viewModel.openDialog(ShopDialog.NewPurchase) }
                )
            }
        } else {
            items(purchases, key = { it.id }) { purchase ->
                PurchaseCard(purchase = purchase)
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun PurchaseCard(purchase: PurchaseEntity) {
    val dateStr = remember(purchase.timestamp) {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        sdf.format(Date(purchase.timestamp))
    }

    ElevatedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(purchase.supplierName, fontWeight = FontWeight.Bold, color = TechNavy)
                    Text("PO: ${purchase.invoiceNumber} • $dateStr", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = StatusSuccessBg
                ) {
                    Text(
                        text = "RECEIVED IN STOCK",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                        color = StatusSuccess,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Invoice", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCurrency(purchase.totalAmount), fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Paid to Vendor", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCurrency(purchase.paidAmount), fontWeight = FontWeight.Bold, color = StatusSuccess)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Payable Due", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        formatCurrency(purchase.dueAmount),
                        fontWeight = FontWeight.Bold,
                        color = if (purchase.dueAmount > 0) StatusError else StatusSuccess
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomersSection(viewModel: ShopViewModel) {
    val customers by viewModel.customers.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Customer Directory & Dues",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TechNavy
                    )
                    Text(
                        text = "Track customer balances and due collections",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.openDialog(ShopDialog.AddCustomer) },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("add_customer_btn")
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Add Client", fontSize = 12.sp)
                }
            }
        }

        items(customers, key = { it.id }) { customer ->
            CustomerCard(
                customer = customer,
                onCollectDue = { viewModel.openDialog(ShopDialog.CollectCustomerDue(customer)) }
            )
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun CustomerCard(
    customer: CustomerEntity,
    onCollectDue: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(customer.name, fontWeight = FontWeight.Bold, color = TechNavy)
                    Text("${customer.phone} • ${customer.address.ifBlank { "Dhaka" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (customer.dueBalance > 0) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StatusErrorBg
                    ) {
                        Text(
                            text = "DUE: ${formatCurrency(customer.dueBalance)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                            color = StatusError,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = StatusSuccessBg
                    ) {
                        Text(
                            text = "NO DUES",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = StatusSuccess,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Purchased: ${formatCurrency(customer.totalPurchases)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (customer.dueBalance > 0) {
                    Button(
                        onClick = onCollectDue,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusWarning),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Collect Due", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SuppliersSection(viewModel: ShopViewModel) {
    val suppliers by viewModel.suppliers.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Vendors & Distributor Accounts",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TechNavy
                    )
                    Text(
                        text = "Official gadget distributors and payables",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { viewModel.openDialog(ShopDialog.AddSupplier) },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Add Vendor", fontSize = 12.sp)
                }
            }
        }

        items(suppliers, key = { it.id }) { supplier ->
            ElevatedCard(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(supplier.name, fontWeight = FontWeight.Bold, color = TechNavy)
                            Text("Contact: ${supplier.contactPerson} • ${supplier.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        if (supplier.payableDue > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = StatusWarningBg
                            ) {
                                Text(
                                    text = "PAYABLE: ${formatCurrency(supplier.payableDue)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                    color = StatusWarning,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Purchased: ${formatCurrency(supplier.totalPurchases)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (supplier.payableDue > 0) {
                            Button(
                                onClick = { viewModel.openDialog(ShopDialog.PaySupplierDue(supplier)) },
                                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Pay Vendor", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun ExpensesSection(viewModel: ShopViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val role by viewModel.userRole.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Shop Operating Expenses",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TechNavy
                    )
                    Text(
                        text = "Rent, electricity, staff salary, maintenance",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (role.canManageExpenses()) {
                    Button(
                        onClick = { viewModel.openDialog(ShopDialog.AddExpense) },
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Expense", fontSize = 12.sp)
                    }
                }
            }
        }

        items(expenses, key = { it.id }) { expense ->
            val dateStr = remember(expense.timestamp) {
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                sdf.format(Date(expense.timestamp))
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(expense.title, fontWeight = FontWeight.Bold)
                        Text("${expense.category.displayName} • $dateStr", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (expense.notes.isNotBlank()) {
                            Text(expense.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "- ${formatCurrency(expense.amount)}",
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusError
                        )
                        PaymentMethodPill(expense.paymentMethod)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun StockLedgerSection(viewModel: ShopViewModel) {
    val movements by viewModel.movements.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column {
                Text(
                    text = "Permanent Inventory Movement Ledger",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TechNavy
                )
                Text(
                    text = "Audit trail for sales, purchases, audits, and returns",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(movements, key = { it.id }) { movement ->
            val dateStr = remember(movement.timestamp) {
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                sdf.format(Date(movement.timestamp))
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(movement.productName, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(
                            "${movement.movementType.displayName} • Ref: ${movement.referenceNo} • $dateStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (movement.notes.isNotBlank()) {
                            Text(movement.notes, style = MaterialTheme.typography.labelSmall, color = PurplePrimary)
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        val isAdd = movement.quantityChange > 0
                        Text(
                            text = if (isAdd) "+${movement.quantityChange}" else "${movement.quantityChange}",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isAdd) StatusSuccess else StatusError
                        )
                        Text(
                            text = "Stock: ${movement.resultingStock}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun SettingsSection(viewModel: ShopViewModel) {
    val settings by viewModel.settings.collectAsState()
    val role by viewModel.userRole.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val context = LocalContext.current

    var showResetConfirm by remember { mutableStateOf(false) }
    var restoreMessageDialog by remember { mutableStateOf<String?>(null) }

    val restoreFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreBackup(context, uri) { success, msg ->
                restoreMessageDialog = msg
            }
        }
    }

    if (restoreMessageDialog != null) {
        AlertDialog(
            onDismissRequest = { restoreMessageDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusSuccess)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("রিস্টোর তথ্য (Restore Status)", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(restoreMessageDialog ?: "")
            },
            confirmButton = {
                Button(
                    onClick = { restoreMessageDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("ঠিক আছে (OK)")
                }
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // --- THEME & DISPLAY MODE CARD ---
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("theme_selection_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = BrandOrange.copy(alpha = 0.15f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = BrandOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    "App Appearance (এপের থিম)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    if (isDarkMode) "Night Mode (কমলা ও কালো)" else "Day Mode (কমলা ও সাদা)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.setDarkMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BrandOrange,
                                checkedTrackColor = BrandOrange.copy(alpha = 0.35f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Device N Gear ব্র্যান্ড থিম: নাইট মোডে গভীর কালো ও উজ্জ্বল কমলা, এবং ডে মোডে পরিচ্ছন্ন সাদা ও উজ্জ্বল কমলা। চোখের স্বাচ্ছন্দ্য অনুযায়ী পরিবর্তন করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDarkMode) BrandOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isDarkMode) BrandOrange else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.setDarkMode(true) }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.DarkMode, contentDescription = null, tint = if (isDarkMode) BrandOrange else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("কমলা ও কালো (Night)", fontSize = 12.sp, fontWeight = if (isDarkMode) FontWeight.Bold else FontWeight.Normal, color = if (isDarkMode) BrandOrange else MaterialTheme.colorScheme.onSurface)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (!isDarkMode) BrandOrange.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (!isDarkMode) BrandOrange else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.setDarkMode(false) }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.LightMode, contentDescription = null, tint = if (!isDarkMode) BrandOrange else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("কমলা ও সাদা (Day)", fontSize = 12.sp, fontWeight = if (!isDarkMode) FontWeight.Bold else FontWeight.Normal, color = if (!isDarkMode) BrandOrange else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Shop Information", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Name: ${settings?.shopName ?: "Device N Gear"}", fontWeight = FontWeight.SemiBold)
                    Text("Address: ${settings?.address ?: "Mougachi Bazar, Mohanpur, Rajshahi - 6220"}", style = MaterialTheme.typography.bodySmall)
                    Text("Phone: ${settings?.phone ?: "01650005941"}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = PurplePrimary)
                    Text("Currency: ৳ (Bangladeshi Taka)", style = MaterialTheme.typography.bodySmall)
                    Text("Invoice Prefix: ${settings?.invoicePrefix ?: "DNG-"}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // --- OFFLINE BACKUP & RESTORE CARD ---
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PurpleContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Save, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Offline Database Backup & Restore", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TechNavy)
                            Text("ফোনে সম্পূর্ণ ডাটা ব্যাকাপ ও রিস্টোর", style = MaterialTheme.typography.labelSmall, color = PurplePrimary, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "যেহেতু ক্লাউড ব্যাকাপ নেই, তাই ফোনের স্টোরেজে সব পণ্যের স্টক, আইএমইআই, বিক্রয় রশিদ, কাস্টমার বাকি ও খরচের সম্পূর্ণ ব্যাকাপ ফাইল (.json) সেভ রাখুন। যেকোনো সময় ১ ক্লিকেই সম্পূর্ণ ডাটা রিস্টোর করতে পারবেন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.exportBackup(context) { success, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export Backup (ব্যাকাপ সেভ)", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                restoreFilePicker.launch(arrayOf("*/*", "application/json"))
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Restore Backup (রিস্টোর)", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // --- SECURITY PIN FOR ROLE SWITCH CARD ---
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = NagadOrange.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = NagadOrange, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Role Switch 4-Digit Security PIN", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TechNavy)
                            Text("স্টাফ এক্সেস ও কেনা দামের গোপনীয়তা", style = MaterialTheme.typography.labelSmall, color = NagadOrange, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "স্টাফ যাতে কেনা দাম ও নেট প্রফিট দেখতে না পারে, সেজন্য সেলস স্টাফ থেকে ওনার বা ম্যানেজার রোলে পরিবর্তন করতে ৪ ডিজিটের পিন আবশ্যক।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Require PIN to Switch to Owner/Manager", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                if (settings?.pinProtectionEnabled == true) "PIN Protection is ON (সক্রিয় - ডিফল্ট: 1234)" else "PIN Protection is OFF (নিষ্ক্রিয়)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (settings?.pinProtectionEnabled == true) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings?.pinProtectionEnabled ?: true,
                            onCheckedChange = { viewModel.togglePinProtection(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PurplePrimary)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { viewModel.openDialog(ShopDialog.ChangePin) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Change Security PIN (পিন কোড পরিবর্তন করুন)")
                    }
                }
            }
        }

        // Active Employee Role Card
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Active Employee Role", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TechNavy)
                            Text("Current: ${role.displayName}", style = MaterialTheme.typography.bodySmall, color = Color(role.badgeColor), fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.openDialog(ShopDialog.SwitchRole) },
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Switch Role")
                        }
                    }
                }
            }
        }

        // Data Management: Reset / Clear All Shop Data
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Store Database Management", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TechNavy)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Wipe all products, sales records, customer lists, and expenses to start completely fresh as a brand new shop.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showResetConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear All Data (Zero)")
                        }

                        OutlinedButton(
                            onClick = { viewModel.loadSampleData() },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Load Demo Data")
                        }
                    }
                }
            }
        }

        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Cloud Database Sync (Supabase)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TechNavy)
                            Text(
                                if (settings?.cloudSyncEnabled == true) "Cloud Connected" else "Operating in Local Device Database",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (settings?.cloudSyncEnabled == true) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { viewModel.openDialog(ShopDialog.SupabaseConfig) },
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Cloud Setup")
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Confirm Clean Reset", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to clear all products, customer lists, transactions, and expenses? The app will become completely zero (brand new shop).")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text("Yes, Clear Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
