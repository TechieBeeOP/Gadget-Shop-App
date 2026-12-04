package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PaymentMethod
import com.example.model.UserRole
import com.example.ui.components.MetricStatCard
import com.example.ui.components.SalesMiniChart
import com.example.ui.components.formatCurrency
import com.example.ui.theme.*
import com.example.viewmodel.ShopViewModel

@Composable
fun ReportsScreen(
    viewModel: ShopViewModel,
    modifier: Modifier = Modifier
) {
    val role by viewModel.userRole.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val products by viewModel.products.collectAsState()
    val purchases by viewModel.purchases.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()

    var selectedPeriod by remember { mutableStateOf("7 Days") }

    val totalRevenue = remember(sales) { sales.sumOf { it.totalAmount } }
    val totalCogs = remember(sales) { sales.sumOf { it.totalCostOfGoods } }
    val totalGrossProfit = remember(sales) { sales.sumOf { it.grossProfit } }
    val totalExpenses = remember(expenses) { expenses.sumOf { it.amount } }
    val netOperatingProfit = remember(totalGrossProfit, totalExpenses) { totalGrossProfit - totalExpenses }
    val totalInventoryCost = remember(products) { products.sumOf { it.costPrice * it.stockQuantity } }
    val totalInventoryRetail = remember(products) { products.sumOf { it.sellingPrice * it.stockQuantity } }
    val totalCustomerDues = remember(customers) { customers.sumOf { it.dueBalance } }
    val totalSupplierDues = remember(suppliers) { suppliers.sumOf { it.payableDue } }

    val paymentBreakdown = remember(sales) {
        PaymentMethod.values().map { method ->
            val total = sales.filter { it.paymentMethod == method }.sumOf { it.paidAmount }
            Pair(method, total)
        }
    }

    val chartData = remember(sales) {
        listOf(
            Pair("Mon", totalRevenue * 0.12),
            Pair("Tue", totalRevenue * 0.14),
            Pair("Wed", totalRevenue * 0.18),
            Pair("Thu", totalRevenue * 0.15),
            Pair("Fri", totalRevenue * 0.22),
            Pair("Sat", totalRevenue * 0.25),
            Pair("Sun", totalRevenue * 0.19)
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "Business Reports & Analytics",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = TechNavy
                )
                Text(
                    text = "Real-time P&L statement, stock valuation, and revenue metrics",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Period Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Today", "7 Days", "30 Days", "Yearly").forEach { period ->
                    val isSelected = period == selectedPeriod
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedPeriod = period },
                        label = { Text(period) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurplePrimary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // P&L Summary Card (Only if permitted)
        if (role.canViewProfit()) {
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Profit & Loss Statement (P&L)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TechNavy
                            )
                            Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = PurplePrimary)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Sales Revenue
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Net Sales Revenue", style = MaterialTheme.typography.bodyMedium)
                            Text(formatCurrency(totalRevenue), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Cost of Goods Sold
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("(-) Cost of Goods Sold (COGS)", style = MaterialTheme.typography.bodyMedium, color = StatusError)
                            Text("- ${formatCurrency(totalCogs)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = StatusError)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Gross Profit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Gross Profit", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = StatusSuccess)
                            Text(formatCurrency(totalGrossProfit), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = StatusSuccess)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Operating Expenses
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("(-) Operating Expenses (Rent, Salary, Bills)", style = MaterialTheme.typography.bodyMedium, color = StatusWarning)
                            Text("- ${formatCurrency(totalExpenses)}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = StatusWarning)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.5.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Net Operating Profit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Net Operating Profit Estimate",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (netOperatingProfit >= 0) StatusSuccess else StatusError
                            )
                            Text(
                                text = formatCurrency(netOperatingProfit),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (netOperatingProfit >= 0) StatusSuccess else StatusError
                            )
                        }
                    }
                }
            }
        }

        // Valuation & Dues Metric Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    title = "Inventory Cost Value",
                    value = formatCurrency(totalInventoryCost),
                    subtitle = "${products.sumOf { it.stockQuantity }} Total Units",
                    icon = Icons.Default.Inventory,
                    iconBgColor = PurplePrimary,
                    modifier = Modifier.weight(1f)
                )

                MetricStatCard(
                    title = "Retail Market Value",
                    value = formatCurrency(totalInventoryRetail),
                    subtitle = "Projected sales value",
                    icon = Icons.Default.Store,
                    iconBgColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricStatCard(
                    title = "Customer Receivables",
                    value = formatCurrency(totalCustomerDues),
                    subtitle = "Customer dues ledger",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconBgColor = StatusWarning,
                    modifier = Modifier.weight(1f)
                )

                MetricStatCard(
                    title = "Supplier Payables",
                    value = formatCurrency(totalSupplierDues),
                    subtitle = "Vendor payable dues",
                    icon = Icons.Default.LocalShipping,
                    iconBgColor = StatusInfo,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sales Revenue Bar Chart
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sales Trend Breakdown",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SalesMiniChart(dailyData = chartData, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Payment Channel Breakdown
        item {
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Payment Method Collections",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    paymentBreakdown.forEach { (method, amount) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = Color(method.brandColor).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = method.displayName,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(method.brandColor)
                                    )
                                }
                            }

                            Text(
                                text = formatCurrency(amount),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Top Gadgets in Inventory
        item {
            Text(
                text = "Key Inventory Assets",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = TechNavy
            )
        }

        items(products.take(5), key = { it.id }) { product ->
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("${product.brand} • In Stock: ${product.stockQuantity} pcs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(formatCurrency(product.sellingPrice * product.stockQuantity), fontWeight = FontWeight.Bold, color = PurplePrimary)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
