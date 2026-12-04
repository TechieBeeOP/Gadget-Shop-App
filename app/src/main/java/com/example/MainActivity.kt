package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DeviceNGearHeader
import com.example.ui.components.FloatingLiquidGlassNavBar
import com.example.ui.dialogs.AppDialogHost
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.ShopDialog
import com.example.viewmodel.ShopViewModel

enum class MainTab(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    PRODUCTS("Products", Icons.Default.Inventory2),
    POS("POS", Icons.Default.PointOfSale),
    REPORTS("Reports", Icons.Default.BarChart),
    MORE("More", Icons.Default.GridView),
    PURCHASES("Purchases", Icons.Default.Storefront),
    EXPENSES("Expenses", Icons.Default.ReceiptLong)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ShopViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsState()
            MyApplicationTheme(darkTheme = isDarkMode) {
                MainAppScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppScreen(viewModel: ShopViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    val userRole by viewModel.userRole.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    // Handle back button to return to HOME if on sub-screens
    if (selectedTab != MainTab.HOME) {
        BackHandler {
            selectedTab = MainTab.HOME
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            DeviceNGearHeader(
                currentRole = userRole,
                onRoleClick = { viewModel.openDialog(ShopDialog.SwitchRole) },
                isDarkMode = isDarkMode,
                onToggleDarkMode = { viewModel.toggleDarkMode() }
            )
        },
        bottomBar = {
            FloatingLiquidGlassNavBar(
                selectedTab = selectedTab,
                onTabSelect = { selectedTab = it },
                onCenterPosClick = { selectedTab = MainTab.POS }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = 0.dp // Allow scrollable content to dynamically flow and blur behind the liquid glass bar
                )
        ) {
            when (selectedTab) {
                MainTab.HOME -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToPos = { selectedTab = MainTab.POS },
                    onNavigateToProducts = { selectedTab = MainTab.PRODUCTS },
                    onNavigateToPurchases = { selectedTab = MainTab.PURCHASES },
                    onNavigateToExpenses = { selectedTab = MainTab.EXPENSES },
                    onNavigateToReports = { selectedTab = MainTab.REPORTS }
                )
                MainTab.PURCHASES -> MoreMenuScreen(
                    viewModel = viewModel,
                    initialSection = MoreSubSection.PURCHASES
                )
                MainTab.POS -> PosScreen(
                    viewModel = viewModel,
                    onSaleCompleted = { saleId ->
                        viewModel.viewInvoiceDetails(saleId)
                    }
                )
                MainTab.EXPENSES -> MoreMenuScreen(
                    viewModel = viewModel,
                    initialSection = MoreSubSection.EXPENSES
                )
                MainTab.PRODUCTS -> ProductsScreen(
                    viewModel = viewModel,
                    onNavigateToPos = { selectedTab = MainTab.POS }
                )
                MainTab.REPORTS -> ReportsScreen(
                    viewModel = viewModel
                )
                MainTab.MORE -> MoreMenuScreen(
                    viewModel = viewModel,
                    initialSection = MoreSubSection.SETTINGS
                )
            }

            // Global Dialog Host (renders on top of screens when active)
            AppDialogHost(viewModel = viewModel)
        }
    }
}

/**
 * Floating Liquid Glass Navigation Bar.
 */
@Composable
fun DeviceNGearBottomBar(
    selectedTab: MainTab,
    onTabSelect: (MainTab) -> Unit,
    onCenterPosClick: () -> Unit
) {
    FloatingLiquidGlassNavBar(
        selectedTab = selectedTab,
        onTabSelect = onTabSelect,
        onCenterPosClick = onCenterPosClick
    )
}

