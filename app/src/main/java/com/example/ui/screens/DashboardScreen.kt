package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.formatCurrency
import com.example.ui.theme.*
import com.example.viewmodel.ShopDialog
import com.example.viewmodel.ShopViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: ShopViewModel,
    onNavigateToPos: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToPurchases: () -> Unit,
    onNavigateToExpenses: () -> Unit,
    onNavigateToReports: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val metrics by viewModel.dashboardMetrics.collectAsState()
    val sales by viewModel.sales.collectAsState()

    // Generate 7-day sales data dynamically
    val weeklySales = remember(sales) {
        val list = mutableListOf<Triple<String, Double, Boolean>>()
        val now = System.currentTimeMillis()
        val dayFormat = SimpleDateFormat("EEE", Locale.ENGLISH)
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = now - (i * 86400000L)
            }
            val dayLabel = if (i == 0) "Today" else dayFormat.format(cal.time)
            val dayStart = Calendar.getInstance().apply {
                timeInMillis = cal.timeInMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val dayEnd = dayStart + 86400000L

            val dayTotal = sales
                .filter { it.timestamp in dayStart until dayEnd }
                .sumOf { it.totalAmount }

            list.add(Triple(dayLabel, dayTotal, i == 0))
        }
        list
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. TODAY'S TURNOVER Hero Gradient Card (Matching Reference Screenshot)
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_turnover_hero_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFFF5722), // Vibrant deep orange
                                        Color(0xFFFF7A00),
                                        Color(0xFFFF9100)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            // Top Row: "TODAY'S TURNOVER" + "New Sale" Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TODAY'S TURNOVER",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.90f)
                                )

                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color.White,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(24.dp))
                                        .clickable { onNavigateToPos() }
                                        .testTag("hero_new_sale_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = null,
                                            tint = Color(0xFFFF6A00),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "New Sale",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            ),
                                            color = Color(0xFFFF6A00)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Large Turnover Balance
                            Text(
                                text = formatCurrency(metrics.todaySales),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 34.sp
                                ),
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            // Total Shop Revenue Subtitle
                            Text(
                                text = "Total Shop Revenue: ${formatCurrency(metrics.allTimeSales)}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = Color.White.copy(alpha = 0.88f)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Bottom Sub-metrics Row (Est. Net Profit | Today's Expenses | Inventory Units)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Est. Net Profit",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCurrency(metrics.netProfitEstimate),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = Color.White
                                    )
                                }

                                Column {
                                    Text(
                                        text = "Today's Expenses",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCurrency(metrics.todayExpenses),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = Color.White
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Inventory Units",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${metrics.totalInStockUnits} items",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. 2x2 KPI Cards (Sales Turnover, Gross Profit, Customer Dues, Stock Value)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Row 1: Sales Turnover & Gross Profit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardMetricCard(
                            title = "Sales Turnover",
                            amount = formatCurrency(metrics.allTimeSales),
                            subtitle = "All-time (${metrics.totalSalesCount} sales)",
                            icon = Icons.Default.PointOfSale,
                            iconBgColor = Color(0xFFFFEDD5), // Soft peach
                            iconColor = Color(0xFFEA580C),
                            modifier = Modifier.weight(1f),
                            testTag = "kpi_card_turnover"
                        )

                        DashboardMetricCard(
                            title = "Gross Profit",
                            amount = formatCurrency(metrics.allTimeGrossProfit),
                            subtitle = "All-time profit",
                            icon = Icons.Default.TrendingUp,
                            iconBgColor = Color(0xFFDCFCE7), // Soft mint green
                            iconColor = Color(0xFF16A34A),
                            modifier = Modifier.weight(1f),
                            testTag = "kpi_card_gross_profit"
                        )
                    }

                    // Row 2: Customer Dues & Stock Value
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardMetricCard(
                            title = "Customer Dues",
                            amount = formatCurrency(metrics.totalCustomerDues),
                            subtitle = "Receivable balances",
                            icon = Icons.Default.AccountBalanceWallet,
                            iconBgColor = Color(0xFFFEF3C7), // Soft amber
                            iconColor = Color(0xFFD97706),
                            modifier = Modifier.weight(1f),
                            testTag = "kpi_card_dues"
                        )

                        DashboardMetricCard(
                            title = "Stock Value",
                            amount = formatCurrency(metrics.inventoryValueAtCost),
                            subtitle = "At purchase cost",
                            icon = Icons.Default.Storefront,
                            iconBgColor = Color(0xFFE0F2FE), // Soft light cyan
                            iconColor = Color(0xFF0284C7),
                            modifier = Modifier.weight(1f),
                            testTag = "kpi_card_stock_value"
                        )
                    }
                }
            }

            // 3. Quick Actions
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickActionButton(
                            title = "POS Sale",
                            icon = Icons.Default.PointOfSale,
                            iconBgColor = Color(0xFFFFEDD5),
                            iconColor = Color(0xFFEA580C),
                            onClick = onNavigateToPos,
                            testTag = "quick_action_pos",
                            modifier = Modifier.weight(1f)
                        )

                        QuickActionButton(
                            title = "+ Product",
                            icon = Icons.Default.AddBox,
                            iconBgColor = Color(0xFFDCFCE7),
                            iconColor = Color(0xFF16A34A),
                            onClick = { viewModel.openDialog(ShopDialog.AddEditProduct()) },
                            testTag = "quick_action_product",
                            modifier = Modifier.weight(1f)
                        )

                        QuickActionButton(
                            title = "Purchase",
                            icon = Icons.Default.LocalShipping,
                            iconBgColor = Color(0xFFE0F2FE),
                            iconColor = Color(0xFF0284C7),
                            onClick = { viewModel.openDialog(ShopDialog.NewPurchase) },
                            testTag = "quick_action_purchase",
                            modifier = Modifier.weight(1f)
                        )

                        QuickActionButton(
                            title = "+ Expense",
                            icon = Icons.Default.Receipt,
                            iconBgColor = Color(0xFFFEF3C7),
                            iconColor = Color(0xFFD97706),
                            onClick = { viewModel.openDialog(ShopDialog.AddExpense) },
                            testTag = "quick_action_expense",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. Sales Trend (Last 7 Days) Card
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dashboard_sales_trend_card")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Sales Trend (Last 7 Days)",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Daily POS revenue performance",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "Trend",
                                tint = BrandOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Bar Chart Visualization
                        val maxDailySales = (weeklySales.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(100.0)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weeklySales.forEach { (label, amount, isToday) ->
                                val targetFraction = (amount / maxDailySales).toFloat().coerceIn(0.06f, 1f)
                                val animatedHeight by animateFloatAsState(
                                    targetValue = targetFraction,
                                    animationSpec = tween(durationMillis = 600),
                                    label = "bar_height"
                                )

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(horizontal = 4.dp)
                                ) {
                                    if (amount > 0) {
                                        Text(
                                            text = "৳${amount.toInt()}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isToday) BrandOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(animatedHeight)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(
                                                if (isToday) {
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFFFF9E59), BrandOrange)
                                                    )
                                                } else {
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            BrandOrange.copy(alpha = 0.50f),
                                                            BrandOrange.copy(alpha = 0.25f)
                                                        )
                                                    )
                                                }
                                            )
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (isToday) BrandOrange else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Metric Card for the 2x2 Grid (Sales Turnover, Gross Profit, etc.)
 */
@Composable
private fun DashboardMetricCard(
    title: String,
    amount: String,
    subtitle: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    testTag: String
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Title & Light Rounded Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Large Bold Amount
            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Subtitle
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Quick Action Rounded Button with soft background circle.
 */
@Composable
private fun QuickActionButton(
    title: String,
    icon: ImageVector,
    iconBgColor: Color,
    iconColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = modifier
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}
