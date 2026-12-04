package com.example.data

import com.example.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class ShopRepository(private val dao: ShopDao) {

    val allProducts: Flow<List<ProductEntity>> = dao.getAllProducts()
    val allSales: Flow<List<SaleEntity>> = dao.getAllSales()
    val allPurchases: Flow<List<PurchaseEntity>> = dao.getAllPurchases()
    val allCustomers: Flow<List<CustomerEntity>> = dao.getAllCustomers()
    val allSuppliers: Flow<List<SupplierEntity>> = dao.getAllSuppliers()
    val allExpenses: Flow<List<ExpenseEntity>> = dao.getAllExpenses()
    val allMovements: Flow<List<InventoryMovementEntity>> = dao.getAllMovements()
    val shopSettings: Flow<ShopSettingsEntity?> = dao.getSettings()

    suspend fun initializeDatabase() = withContext(Dispatchers.IO) {
        val existingSettings = dao.getSettingsSync()
        if (existingSettings == null) {
            dao.insertOrUpdateSettings(
                ShopSettingsEntity(
                    id = 1,
                    shopName = "Device N Gear",
                    address = "Mougachi Bazar, Mohanpur, Rajshahi - 6220",
                    phone = "01650005941",
                    email = "support@devicengear.com",
                    invoicePrefix = "DNG-",
                    nextInvoiceSeq = 1001,
                    vatPercent = 0.0,
                    currencySymbol = "৳",
                    securityPin = "1234",
                    pinProtectionEnabled = true
                )
            )
        }
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        dao.clearAllProducts()
        dao.clearAllSerializedItems()
        dao.clearAllSales()
        dao.clearAllSaleItems()
        dao.clearAllPurchases()
        dao.clearAllPurchaseItems()
        dao.clearAllCustomers()
        dao.clearAllSuppliers()
        dao.clearAllExpenses()
        dao.clearAllMovements()
        dao.clearAllCustomerPayments()
        dao.clearAllSupplierPayments()
        dao.insertOrUpdateSettings(
            ShopSettingsEntity(
                id = 1,
                shopName = "Device N Gear",
                address = "Mougachi Bazar, Mohanpur, Rajshahi - 6220",
                phone = "01650005941",
                email = "support@devicengear.com",
                invoicePrefix = "DNG-",
                nextInvoiceSeq = 1001,
                vatPercent = 0.0,
                currencySymbol = "৳",
                securityPin = "1234",
                pinProtectionEnabled = true
            )
        )
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        com.example.util.BackupRestoreHelper.exportDatabaseToJson(dao)
    }

    suspend fun restoreBackupJson(json: String): Result<String> = withContext(Dispatchers.IO) {
        com.example.util.BackupRestoreHelper.restoreDatabaseFromJson(dao, json)
    }

    suspend fun updateSecurityPin(newPin: String): Boolean = withContext(Dispatchers.IO) {
        val current = dao.getSettingsSync() ?: ShopSettingsEntity()
        dao.insertOrUpdateSettings(current.copy(securityPin = newPin))
        true
    }

    suspend fun setPinProtection(enabled: Boolean): Boolean = withContext(Dispatchers.IO) {
        val current = dao.getSettingsSync() ?: ShopSettingsEntity()
        dao.insertOrUpdateSettings(current.copy(pinProtectionEnabled = enabled))
        true
    }

    suspend fun loadSampleData() = withContext(Dispatchers.IO) {
        dao.insertAllSuppliers(SampleData.sampleSuppliers)
        dao.insertAllCustomers(SampleData.sampleCustomers)
        dao.insertAllProducts(SampleData.sampleProducts)
        dao.insertAllSerializedItems(SampleData.sampleSerializedItems)
        dao.insertAllExpenses(SampleData.sampleExpenses)
    }

    suspend fun getProductById(id: Long): ProductEntity? = withContext(Dispatchers.IO) {
        dao.getProductById(id)
    }

    suspend fun saveProduct(product: ProductEntity): Long = withContext(Dispatchers.IO) {
        if (product.id == 0L) {
            val id = dao.insertProduct(product)
            dao.insertMovement(
                InventoryMovementEntity(
                    productId = id,
                    productName = product.name,
                    movementType = MovementType.AUDIT_CORRECTION,
                    quantityChange = product.stockQuantity,
                    previousStock = 0,
                    resultingStock = product.stockQuantity,
                    referenceNo = "NEW-PROD",
                    notes = "New product created in catalog",
                    performedBy = "Inventory Staff"
                )
            )
            id
        } else {
            dao.updateProduct(product)
            product.id
        }
    }

    suspend fun deleteProduct(product: ProductEntity) = withContext(Dispatchers.IO) {
        dao.deleteProduct(product)
        dao.deleteSerializedItemsForProduct(product.id)
        dao.insertMovement(
            InventoryMovementEntity(
                productId = product.id,
                productName = product.name,
                movementType = MovementType.AUDIT_CORRECTION,
                quantityChange = -product.stockQuantity,
                previousStock = product.stockQuantity,
                resultingStock = 0,
                referenceNo = "DELETED",
                notes = "Product deleted from inventory: ${product.name}",
                performedBy = "Inventory Staff"
            )
        )
    }

    suspend fun getAvailableSerializedItems(productId: Long): List<SerializedItemEntity> =
        withContext(Dispatchers.IO) {
            dao.getAvailableSerializedItems(productId)
        }

    suspend fun addSerializedItem(item: SerializedItemEntity): Long = withContext(Dispatchers.IO) {
        dao.insertSerializedItem(item)
    }

    // --- POS & SALES TRANSACTION ---
    suspend fun makeSale(
        customerId: Long?,
        customerName: String,
        customerPhone: String,
        cartItems: List<SaleCartItem>,
        discount: Double,
        taxPercent: Double,
        paidAmount: Double,
        paymentMethod: PaymentMethod,
        splitCash: Double,
        splitBkash: Double,
        splitNagad: Double,
        splitCard: Double,
        notes: String,
        soldBy: String
    ): SaleEntity = withContext(Dispatchers.IO) {
        val settings = dao.getSettingsSync() ?: ShopSettingsEntity()
        val invoiceNo = "${settings.invoicePrefix}${settings.nextInvoiceSeq}"

        val subtotal = cartItems.sumOf { it.product.sellingPrice * it.quantity }
        val taxAmount = (subtotal - discount) * (taxPercent / 100.0).coerceAtLeast(0.0)
        val totalAmount = (subtotal - discount + taxAmount).coerceAtLeast(0.0)
        val dueAmount = (totalAmount - paidAmount).coerceAtLeast(0.0)
        val totalCostOfGoods = cartItems.sumOf { it.product.costPrice * it.quantity }
        val grossProfit = totalAmount - totalCostOfGoods

        val sale = SaleEntity(
            invoiceNumber = invoiceNo,
            customerId = customerId,
            customerName = if (customerName.isBlank()) "Walk-in Customer" else customerName,
            customerPhone = customerPhone,
            subtotal = subtotal,
            discount = discount,
            taxAmount = taxAmount,
            totalAmount = totalAmount,
            paidAmount = paidAmount,
            dueAmount = dueAmount,
            paymentMethod = paymentMethod,
            splitCash = splitCash,
            splitBkash = splitBkash,
            splitNagad = splitNagad,
            splitCard = splitCard,
            notes = notes,
            totalCostOfGoods = totalCostOfGoods,
            grossProfit = grossProfit,
            soldBy = soldBy,
            timestamp = System.currentTimeMillis()
        )

        val saleId = dao.insertSale(sale)

        // Insert sale items and deduct stock
        val saleItems = cartItems.map { cartItem ->
            val product = dao.getProductById(cartItem.product.id) ?: cartItem.product
            val currentStock = product.stockQuantity
            val newStock = (currentStock - cartItem.quantity).coerceAtLeast(0)

            // Deduct stock
            dao.updateStockQuantity(product.id, newStock)

            // If item has selected IMEI, mark it sold
            if (!cartItem.selectedImei.isNullOrBlank()) {
                dao.updateSerializedItemStatus(cartItem.selectedImei, "SOLD", invoiceNo)
            }

            // Record movement
            dao.insertMovement(
                InventoryMovementEntity(
                    productId = product.id,
                    productName = product.name,
                    movementType = MovementType.SALE,
                    quantityChange = -cartItem.quantity,
                    previousStock = currentStock,
                    resultingStock = newStock,
                    referenceNo = invoiceNo,
                    notes = if (!cartItem.selectedImei.isNullOrBlank()) "Sold with IMEI: ${cartItem.selectedImei}" else "Sold at POS",
                    performedBy = soldBy
                )
            )

            SaleItemEntity(
                saleId = saleId,
                productId = product.id,
                productName = product.name,
                quantity = cartItem.quantity,
                unitPrice = product.sellingPrice,
                unitCost = product.costPrice,
                totalPrice = product.sellingPrice * cartItem.quantity,
                imeiOrSerial = cartItem.selectedImei ?: "",
                warranty = product.warranty.ifBlank { "No Warranty" }
            )
        }

        dao.insertSaleItems(saleItems)

        // Update customer balance if registered and has due
        if (customerId != null) {
            val customer = dao.getCustomerById(customerId)
            if (customer != null) {
                dao.updateCustomer(
                    customer.copy(
                        totalPurchases = customer.totalPurchases + totalAmount,
                        totalPaid = customer.totalPaid + paidAmount,
                        dueBalance = customer.dueBalance + dueAmount
                    )
                )
            }
        }

        // Increment invoice sequence
        dao.insertOrUpdateSettings(settings.copy(nextInvoiceSeq = settings.nextInvoiceSeq + 1))

        sale.copy(id = saleId)
    }

    suspend fun getSaleDetails(saleId: Long): Pair<SaleEntity?, List<SaleItemEntity>> =
        withContext(Dispatchers.IO) {
            val sale = dao.getSaleById(saleId)
            val items = dao.getSaleItems(saleId)
            Pair(sale, items)
        }

    // --- PURCHASES & RECEIVING ---
    suspend fun receivePurchase(
        supplierId: Long,
        supplierName: String,
        supplierInvoiceNo: String,
        items: List<PurchaseDraftItem>,
        paidAmount: Double,
        notes: String
    ): Long = withContext(Dispatchers.IO) {
        val totalAmount = items.sumOf { it.unitCost * it.quantity }
        val dueAmount = (totalAmount - paidAmount).coerceAtLeast(0.0)
        val purchaseInvoiceNo = "PO-${System.currentTimeMillis() % 1000000}"

        val purchase = PurchaseEntity(
            invoiceNumber = purchaseInvoiceNo,
            supplierInvoiceNo = supplierInvoiceNo,
            supplierId = supplierId,
            supplierName = supplierName,
            totalAmount = totalAmount,
            paidAmount = paidAmount,
            dueAmount = dueAmount,
            notes = notes,
            timestamp = System.currentTimeMillis(),
            isReceived = true
        )

        val purchaseId = dao.insertPurchase(purchase)

        items.forEach { item ->
            val product = dao.getProductById(item.productId)
            if (product != null) {
                val currentStock = product.stockQuantity
                val newStock = currentStock + item.quantity

                // Calculate weighted-average cost:
                val newCost = if (newStock > 0) {
                    ((currentStock * product.costPrice) + (item.quantity * item.unitCost)) / newStock
                } else {
                    item.unitCost
                }

                dao.updateProductCostAndStock(product.id, newCost, newStock)

                // Add serialized items if provided
                item.imeis.forEach { imei ->
                    if (imei.isNotBlank()) {
                        dao.insertSerializedItem(
                            SerializedItemEntity(
                                productId = product.id,
                                imei1 = imei.trim(),
                                specificCost = item.unitCost,
                                status = "AVAILABLE",
                                purchaseInvoiceNo = supplierInvoiceNo.ifBlank { purchaseInvoiceNo }
                            )
                        )
                    }
                }

                // Log movement
                dao.insertMovement(
                    InventoryMovementEntity(
                        productId = product.id,
                        productName = product.name,
                        movementType = MovementType.PURCHASE_RECEIVE,
                        quantityChange = item.quantity,
                        previousStock = currentStock,
                        resultingStock = newStock,
                        referenceNo = supplierInvoiceNo.ifBlank { purchaseInvoiceNo },
                        notes = "Received from $supplierName @ ৳${String.format("%.2f", item.unitCost)}",
                        performedBy = "Inventory Staff"
                    )
                )
            }

            dao.insertPurchaseItems(
                listOf(
                    PurchaseItemEntity(
                        purchaseId = purchaseId,
                        productId = item.productId,
                        productName = item.productName,
                        quantity = item.quantity,
                        unitCost = item.unitCost,
                        totalCost = item.unitCost * item.quantity
                    )
                )
            )
        }

        // Update supplier balance
        val supplier = dao.getSupplierById(supplierId)
        if (supplier != null) {
            dao.updateSupplier(
                supplier.copy(
                    totalPurchases = supplier.totalPurchases + totalAmount,
                    totalPaid = supplier.totalPaid + paidAmount,
                    payableDue = supplier.payableDue + dueAmount
                )
            )
        }

        purchaseId
    }

    // --- STOCK ADJUSTMENT ---
    suspend fun adjustStock(
        productId: Long,
        newQuantity: Int,
        reason: String,
        performedBy: String
    ) = withContext(Dispatchers.IO) {
        val product = dao.getProductById(productId) ?: return@withContext
        val oldStock = product.stockQuantity
        val diff = newQuantity - oldStock
        val movementType = if (diff >= 0) MovementType.AUDIT_CORRECTION else MovementType.DAMAGE_LOSS

        dao.updateStockQuantity(productId, newQuantity)
        dao.insertMovement(
            InventoryMovementEntity(
                productId = productId,
                productName = product.name,
                movementType = movementType,
                quantityChange = diff,
                previousStock = oldStock,
                resultingStock = newQuantity,
                referenceNo = "MANUAL-ADJ",
                notes = reason,
                performedBy = performedBy
            )
        )
    }

    // --- EXPENSES ---
    suspend fun addExpense(expense: ExpenseEntity): Long = withContext(Dispatchers.IO) {
        dao.insertExpense(expense)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) = withContext(Dispatchers.IO) {
        dao.deleteExpense(expense)
    }

    // --- CUSTOMER & SUPPLIER DUE COLLECTIONS ---
    suspend fun collectCustomerDue(
        customerId: Long,
        amount: Double,
        method: PaymentMethod,
        notes: String
    ) = withContext(Dispatchers.IO) {
        val customer = dao.getCustomerById(customerId) ?: return@withContext
        val newDue = (customer.dueBalance - amount).coerceAtLeast(0.0)
        dao.updateCustomer(
            customer.copy(
                totalPaid = customer.totalPaid + amount,
                dueBalance = newDue
            )
        )
        dao.insertCustomerPayment(
            CustomerPaymentEntity(
                customerId = customerId,
                amount = amount,
                paymentMethod = method,
                notes = notes
            )
        )
    }

    suspend fun paySupplierDue(
        supplierId: Long,
        amount: Double,
        method: PaymentMethod,
        notes: String
    ) = withContext(Dispatchers.IO) {
        val supplier = dao.getSupplierById(supplierId) ?: return@withContext
        val newPayable = (supplier.payableDue - amount).coerceAtLeast(0.0)
        dao.updateSupplier(
            supplier.copy(
                totalPaid = supplier.totalPaid + amount,
                payableDue = newPayable
            )
        )
        dao.insertSupplierPayment(
            SupplierPaymentEntity(
                supplierId = supplierId,
                amount = amount,
                paymentMethod = method,
                notes = notes
            )
        )
    }

    suspend fun saveCustomer(customer: CustomerEntity): Long = withContext(Dispatchers.IO) {
        if (customer.id == 0L) dao.insertCustomer(customer) else {
            dao.updateCustomer(customer)
            customer.id
        }
    }

    suspend fun saveSupplier(supplier: SupplierEntity): Long = withContext(Dispatchers.IO) {
        if (supplier.id == 0L) dao.insertSupplier(supplier) else {
            dao.updateSupplier(supplier)
            supplier.id
        }
    }

    suspend fun updateSettings(settings: ShopSettingsEntity) = withContext(Dispatchers.IO) {
        dao.insertOrUpdateSettings(settings)
    }
}

data class SaleCartItem(
    val product: ProductEntity,
    val quantity: Int = 1,
    val selectedImei: String? = null
)

data class PurchaseDraftItem(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitCost: Double,
    val imeis: List<String> = emptyList()
)
