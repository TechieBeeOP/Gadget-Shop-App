package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.PurchaseDraftItem
import com.example.data.SaleCartItem
import com.example.data.ShopRepository
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class ShopDialog {
    data class AddEditProduct(val product: ProductEntity? = null) : ShopDialog()
    data class AdjustStock(val product: ProductEntity) : ShopDialog()
    data class ViewProductDetail(val product: ProductEntity) : ShopDialog()
    data object NewPurchase : ShopDialog()
    data object AddCustomer : ShopDialog()
    data object AddSupplier : ShopDialog()
    data object AddExpense : ShopDialog()
    data class CollectCustomerDue(val customer: CustomerEntity) : ShopDialog()
    data class PaySupplierDue(val supplier: SupplierEntity) : ShopDialog()
    data class ViewInvoice(val saleId: Long) : ShopDialog()
    data object SupabaseConfig : ShopDialog()
    data object SwitchRole : ShopDialog()
    data class EnterPin(val pendingRole: UserRole) : ShopDialog()
    data object ChangePin : ShopDialog()
}

data class DashboardMetrics(
    val todaySales: Double = 0.0,
    val todayGrossProfit: Double = 0.0,
    val todayExpenses: Double = 0.0,
    val netProfitEstimate: Double = 0.0,
    val inventoryValueAtCost: Double = 0.0,
    val inventoryValueAtSelling: Double = 0.0,
    val totalInStockUnits: Int = 0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val totalCustomerDues: Double = 0.0,
    val totalSupplierPayables: Double = 0.0,
    val totalSalesCount: Int = 0,
    val allTimeSales: Double = 0.0,
    val allTimeGrossProfit: Double = 0.0
)

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShopRepository

    init {
        val dao = AppDatabase.getInstance(application).shopDao()
        repository = ShopRepository(dao)
        viewModelScope.launch {
            repository.initializeDatabase()
        }
    }

    // Display Theme (Day / Night Mode: Default Night Mode = true matching logo)
    private val themePrefs = application.getSharedPreferences("dng_theme_prefs", android.content.Context.MODE_PRIVATE)
    private val _isDarkMode = MutableStateFlow(themePrefs.getBoolean("is_dark_mode", true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        val next = !_isDarkMode.value
        _isDarkMode.value = next
        themePrefs.edit().putBoolean("is_dark_mode", next).apply()
    }

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        themePrefs.edit().putBoolean("is_dark_mode", enabled).apply()
    }

    // Role state
    private val _userRole = MutableStateFlow(UserRole.OWNER)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    fun switchRole(role: UserRole) {
        _userRole.value = role
    }

    // Live domain data (Eagerly started so data is preloaded immediately and persists in memory)
    val products = repository.allProducts.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val sales = repository.allSales.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val purchases = repository.allPurchases.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val customers = repository.allCustomers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val suppliers = repository.allSuppliers.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val expenses = repository.allExpenses.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val movements = repository.allMovements.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val settings = repository.shopSettings.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        ShopSettingsEntity()
    )

    // Active Dialog
    private val _activeDialog = MutableStateFlow<ShopDialog?>(null)
    val activeDialog: StateFlow<ShopDialog?> = _activeDialog.asStateFlow()

    fun openDialog(dialog: ShopDialog) {
        _activeDialog.value = dialog
    }

    fun closeDialog() {
        _activeDialog.value = null
    }

    // Search and filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    fun selectCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    // POS Cart State
    private val _cartItems = MutableStateFlow<List<SaleCartItem>>(emptyList())
    val cartItems: StateFlow<List<SaleCartItem>> = _cartItems.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<CustomerEntity?>(null)
    val selectedCustomer: StateFlow<CustomerEntity?> = _selectedCustomer.asStateFlow()

    private val _posDiscount = MutableStateFlow(0.0)
    val posDiscount: StateFlow<Double> = _posDiscount.asStateFlow()

    private val _posPaymentMethod = MutableStateFlow(PaymentMethod.CASH)
    val posPaymentMethod: StateFlow<PaymentMethod> = _posPaymentMethod.asStateFlow()

    private val _posPaidAmount = MutableStateFlow(0.0)
    val posPaidAmount: StateFlow<Double> = _posPaidAmount.asStateFlow()

    private val _posSplitCash = MutableStateFlow(0.0)
    val posSplitCash: StateFlow<Double> = _posSplitCash.asStateFlow()

    private val _posSplitBkash = MutableStateFlow(0.0)
    val posSplitBkash: StateFlow<Double> = _posSplitBkash.asStateFlow()

    private val _posSplitNagad = MutableStateFlow(0.0)
    val posSplitNagad: StateFlow<Double> = _posSplitNagad.asStateFlow()

    private val _posSplitCard = MutableStateFlow(0.0)
    val posSplitCard: StateFlow<Double> = _posSplitCard.asStateFlow()

    private val _posNotes = MutableStateFlow("")
    val posNotes: StateFlow<String> = _posNotes.asStateFlow()

    // Invoice Preview state
    private val _lastCompletedSale = MutableStateFlow<SaleEntity?>(null)
    val lastCompletedSale: StateFlow<SaleEntity?> = _lastCompletedSale.asStateFlow()

    private val _lastSaleItems = MutableStateFlow<List<SaleItemEntity>>(emptyList())
    val lastSaleItems: StateFlow<List<SaleItemEntity>> = _lastSaleItems.asStateFlow()

    fun addToCart(product: ProductEntity, selectedImei: String? = null) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id && it.selectedImei == selectedImei }
        if (index != -1) {
            val item = current[index]
            // For serialized phones, quantity should stay 1 per IMEI
            if (!product.isSerialized) {
                current[index] = item.copy(quantity = item.quantity + 1)
            }
        } else {
            current.add(SaleCartItem(product = product, quantity = 1, selectedImei = selectedImei))
        }
        _cartItems.value = current
        recalculatePosPaid()
    }

    fun updateCartQuantity(productId: Long, selectedImei: String?, delta: Int) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId && it.selectedImei == selectedImei }
        if (index != -1) {
            val item = current[index]
            val newQty = item.quantity + delta
            if (newQty <= 0) {
                current.removeAt(index)
            } else {
                current[index] = item.copy(quantity = newQty)
            }
            _cartItems.value = current
            recalculatePosPaid()
        }
    }

    fun removeFromCart(productId: Long, selectedImei: String?) {
        _cartItems.value = _cartItems.value.filterNot { it.product.id == productId && it.selectedImei == selectedImei }
        recalculatePosPaid()
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _posDiscount.value = 0.0
        _selectedCustomer.value = null
        _posPaidAmount.value = 0.0
        _posSplitCash.value = 0.0
        _posSplitBkash.value = 0.0
        _posSplitNagad.value = 0.0
        _posSplitCard.value = 0.0
        _posNotes.value = ""
    }

    fun setPosCustomer(customer: CustomerEntity?) {
        _selectedCustomer.value = customer
    }

    fun setPosDiscount(discount: Double) {
        _posDiscount.value = discount.coerceAtLeast(0.0)
        recalculatePosPaid()
    }

    fun setPosPaymentMethod(method: PaymentMethod) {
        _posPaymentMethod.value = method
        recalculatePosPaid()
    }

    fun setPosPaidAmount(paid: Double) {
        _posPaidAmount.value = paid.coerceAtLeast(0.0)
    }

    fun setPosSplitAmounts(cash: Double, bkash: Double, nagad: Double, card: Double) {
        _posSplitCash.value = cash
        _posSplitBkash.value = bkash
        _posSplitNagad.value = nagad
        _posSplitCard.value = card
        _posPaidAmount.value = cash + bkash + nagad + card
    }

    fun setPosNotes(notes: String) {
        _posNotes.value = notes
    }

    private fun recalculatePosPaid() {
        val subtotal = _cartItems.value.sumOf { it.product.sellingPrice * it.quantity }
        val total = (subtotal - _posDiscount.value).coerceAtLeast(0.0)
        // By default set paid amount to total unless user is doing custom due
        if (_posPaymentMethod.value != PaymentMethod.SPLIT) {
            _posPaidAmount.value = total
        } else {
            val splitTotal = _posSplitCash.value + _posSplitBkash.value + _posSplitNagad.value + _posSplitCard.value
            _posPaidAmount.value = if (splitTotal > 0.0) splitTotal else total
        }
    }

    fun completeSale(onSuccess: (SaleEntity) -> Unit, onError: (String) -> Unit) {
        if (_cartItems.value.isEmpty()) {
            onError("Cart is empty! Please add products.")
            return
        }

        viewModelScope.launch {
            try {
                val customer = _selectedCustomer.value
                val sale = repository.makeSale(
                    customerId = customer?.id,
                    customerName = customer?.name ?: "Walk-in Customer",
                    customerPhone = customer?.phone ?: "",
                    cartItems = _cartItems.value,
                    discount = _posDiscount.value,
                    taxPercent = settings.value?.vatPercent ?: 0.0,
                    paidAmount = _posPaidAmount.value,
                    paymentMethod = _posPaymentMethod.value,
                    splitCash = _posSplitCash.value,
                    splitBkash = _posSplitBkash.value,
                    splitNagad = _posSplitNagad.value,
                    splitCard = _posSplitCard.value,
                    notes = _posNotes.value,
                    soldBy = _userRole.value.displayName
                )
                val (_, items) = repository.getSaleDetails(sale.id)
                _lastCompletedSale.value = sale
                _lastSaleItems.value = items
                clearCart()
                onSuccess(sale)
            } catch (e: Exception) {
                onError("Failed to complete sale: ${e.message}")
            }
        }
    }

    fun viewInvoiceDetails(saleId: Long) {
        viewModelScope.launch {
            val (sale, items) = repository.getSaleDetails(saleId)
            _lastCompletedSale.value = sale
            _lastSaleItems.value = items
            openDialog(ShopDialog.ViewInvoice(saleId))
        }
    }

    // CRUD Product
    fun saveProduct(product: ProductEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveProduct(product)
            closeDialog()
            onDone()
        }
    }

    fun deleteProduct(product: ProductEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            closeDialog()
            onDone()
        }
    }

    fun adjustStock(productId: Long, newStock: Int, reason: String) {
        viewModelScope.launch {
            repository.adjustStock(productId, newStock, reason, _userRole.value.displayName)
            closeDialog()
        }
    }

    // Purchases
    fun receivePurchase(
        supplierId: Long,
        supplierName: String,
        supplierInvoiceNo: String,
        items: List<PurchaseDraftItem>,
        paidAmount: Double,
        notes: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.receivePurchase(supplierId, supplierName, supplierInvoiceNo, items, paidAmount, notes)
            closeDialog()
            onDone()
        }
    }

    // Expenses
    fun addExpense(
        category: ExpenseCategory,
        title: String,
        amount: Double,
        method: PaymentMethod,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addExpense(
                ExpenseEntity(
                    category = category,
                    title = title,
                    amount = amount,
                    paymentMethod = method,
                    notes = notes,
                    recordedBy = _userRole.value.displayName
                )
            )
            closeDialog()
        }
    }

    // Dues
    fun collectCustomerDue(customerId: Long, amount: Double, method: PaymentMethod, notes: String) {
        viewModelScope.launch {
            repository.collectCustomerDue(customerId, amount, method, notes)
            closeDialog()
        }
    }

    fun paySupplierDue(supplierId: Long, amount: Double, method: PaymentMethod, notes: String) {
        viewModelScope.launch {
            repository.paySupplierDue(supplierId, amount, method, notes)
            closeDialog()
        }
    }

    fun saveCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.saveCustomer(customer)
            closeDialog()
        }
    }

    fun saveSupplier(supplier: SupplierEntity) {
        viewModelScope.launch {
            repository.saveSupplier(supplier)
            closeDialog()
        }
    }

    fun updateSettings(settings: ShopSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(settings)
            closeDialog()
        }
    }

    fun requestRoleSwitch(targetRole: UserRole) {
        val currentSettings = settings.value ?: ShopSettingsEntity()
        if ((targetRole == UserRole.OWNER || targetRole == UserRole.MANAGER) && currentSettings.pinProtectionEnabled) {
            openDialog(ShopDialog.EnterPin(targetRole))
        } else {
            switchRole(targetRole)
            closeDialog()
        }
    }

    fun verifyAndApplyPin(enteredPin: String, targetRole: UserRole): Boolean {
        val currentPin = settings.value?.securityPin ?: "1234"
        return if (enteredPin == currentPin) {
            switchRole(targetRole)
            closeDialog()
            true
        } else {
            false
        }
    }

    fun changePin(oldPin: String, newPin: String, onResult: (Boolean, String) -> Unit) {
        val currentPin = settings.value?.securityPin ?: "1234"
        if (oldPin != currentPin) {
            onResult(false, "Current PIN is incorrect! (বর্তমান পিন ভুল)")
            return
        }
        if (newPin.length != 4 || !newPin.all { it.isDigit() }) {
            onResult(false, "PIN must be exactly 4 digits! (পিন অবশ্যই ৪ ডিজিটের হতে হবে)")
            return
        }
        viewModelScope.launch {
            repository.updateSecurityPin(newPin)
            closeDialog()
            onResult(true, "Security PIN updated successfully! (পিন সফলভাবে পরিবর্তন হয়েছে)")
        }
    }

    fun togglePinProtection(enabled: Boolean) {
        viewModelScope.launch {
            repository.setPinProtection(enabled)
        }
    }

    fun exportBackup(context: android.content.Context, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackupJson()
                val file = com.example.util.BackupRestoreHelper.saveBackupToAppStorage(context, json)
                com.example.util.BackupRestoreHelper.shareBackupFile(context, file)
                onResult(true, "Backup saved: ${file.name}")
            } catch (e: Exception) {
                onResult(false, "Backup error: ${e.localizedMessage}")
            }
        }
    }

    fun restoreBackup(context: android.content.Context, uri: android.net.Uri, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val jsonString = context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader().use { it.readText() }
                } ?: throw IllegalArgumentException("Could not open backup file")

                val result = repository.restoreBackupJson(jsonString)
                if (result.isSuccess) {
                    clearCart()
                    onResult(true, result.getOrDefault("Data restored successfully!"))
                } else {
                    onResult(false, result.exceptionOrNull()?.localizedMessage ?: "Invalid backup file format")
                }
            } catch (e: Exception) {
                onResult(false, "Restore error: ${e.localizedMessage}")
            }
        }
    }

    fun resetAllData(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.resetAllData()
            clearCart()
            onDone()
        }
    }

    fun loadSampleData(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.loadSampleData()
            onDone()
        }
    }

    // Calculated Dashboard Metrics on Dispatchers.Default for 120Hz smooth scrolling without UI thread stutter
    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        products,
        sales,
        expenses,
        customers,
        suppliers
    ) { prodList, salesList, expList, custList, suppList ->
        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis

        val todaySalesList = salesList.filter { it.timestamp >= startOfDay }
        val todaySales = todaySalesList.sumOf { it.totalAmount }
        val todayGrossProfit = todaySalesList.sumOf { it.grossProfit }

        val todayExpList = expList.filter { it.timestamp >= startOfDay }
        val todayExpenses = todayExpList.sumOf { it.amount }
        val netProfit = todayGrossProfit - todayExpenses

        val allTimeSales = salesList.sumOf { it.totalAmount }
        val allTimeGrossProfit = salesList.sumOf { it.grossProfit }

        val invCost = prodList.sumOf { it.costPrice * it.stockQuantity }
        val invSelling = prodList.sumOf { it.sellingPrice * it.stockQuantity }
        val totalUnits = prodList.sumOf { it.stockQuantity }
        val lowStock = prodList.count { it.stockQuantity > 0 && it.stockQuantity <= it.lowStockThreshold }
        val outOfStock = prodList.count { it.stockQuantity <= 0 }

        val totalCustDues = custList.sumOf { it.dueBalance }
        val totalSuppPayables = suppList.sumOf { it.payableDue }

        DashboardMetrics(
            todaySales = todaySales,
            todayGrossProfit = todayGrossProfit,
            todayExpenses = todayExpenses,
            netProfitEstimate = netProfit,
            inventoryValueAtCost = invCost,
            inventoryValueAtSelling = invSelling,
            totalInStockUnits = totalUnits,
            lowStockCount = lowStock,
            outOfStockCount = outOfStock,
            totalCustomerDues = totalCustDues,
            totalSupplierPayables = totalSuppPayables,
            totalSalesCount = salesList.size,
            allTimeSales = allTimeSales,
            allTimeGrossProfit = allTimeGrossProfit
        )
    }
    .flowOn(kotlinx.coroutines.Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.Eagerly, DashboardMetrics())
}
