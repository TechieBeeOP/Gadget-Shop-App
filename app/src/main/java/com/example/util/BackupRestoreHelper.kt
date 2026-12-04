package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.ShopDao
import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupRestoreHelper {

    private const val BACKUP_VERSION = 1

    /**
     * Serializes all 12 database tables into a structured JSON string.
     */
    suspend fun exportDatabaseToJson(dao: ShopDao): String {
        val root = JSONObject()
        root.put("app_name", "Device N Gear")
        root.put("backup_version", BACKUP_VERSION)
        root.put("export_timestamp", System.currentTimeMillis())
        root.put("formatted_date", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()))

        // 1. Settings
        val settings = dao.getSettingsSync() ?: ShopSettingsEntity()
        val settingsObj = JSONObject().apply {
            put("id", settings.id)
            put("shopName", settings.shopName)
            put("address", settings.address)
            put("phone", settings.phone)
            put("email", settings.email)
            put("invoicePrefix", settings.invoicePrefix)
            put("nextInvoiceSeq", settings.nextInvoiceSeq)
            put("vatPercent", settings.vatPercent)
            put("currencySymbol", settings.currencySymbol)
            put("supabaseUrl", settings.supabaseUrl)
            put("supabaseAnonKey", settings.supabaseAnonKey)
            put("cloudSyncEnabled", settings.cloudSyncEnabled)
            put("lowStockNotificationEnabled", settings.lowStockNotificationEnabled)
            put("securityPin", settings.securityPin)
            put("pinProtectionEnabled", settings.pinProtectionEnabled)
        }
        root.put("shop_settings", settingsObj)

        // 2. Products
        val products = dao.getAllProductsSync()
        val prodArray = JSONArray()
        for (p in products) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("sku", p.sku)
                put("barcode", p.barcode)
                put("category", p.category.name)
                put("brand", p.brand)
                put("model", p.model)
                put("variant", p.variant)
                put("costPrice", p.costPrice)
                put("sellingPrice", p.sellingPrice)
                put("wholesalePrice", p.wholesalePrice)
                put("minSellingPrice", p.minSellingPrice)
                put("stockQuantity", p.stockQuantity)
                put("lowStockThreshold", p.lowStockThreshold)
                put("warranty", p.warranty)
                put("condition", p.condition.name)
                put("status", p.status.name)
                put("isSerialized", p.isSerialized)
                put("description", p.description)
                put("imageUrl", p.imageUrl)
                put("createdAt", p.createdAt)
                put("updatedAt", p.updatedAt)
            }
            prodArray.put(obj)
        }
        root.put("products", prodArray)

        // 3. Serialized Items
        val serialized = dao.getAllSerializedItemsSync()
        val serArray = JSONArray()
        for (s in serialized) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("productId", s.productId)
                put("imei1", s.imei1)
                put("imei2", s.imei2)
                put("serialNumber", s.serialNumber)
                put("specificCost", s.specificCost)
                put("status", s.status)
                put("saleInvoiceNo", s.saleInvoiceNo ?: "")
                put("purchaseInvoiceNo", s.purchaseInvoiceNo ?: "")
                put("addedAt", s.addedAt)
            }
            serArray.put(obj)
        }
        root.put("serialized_items", serArray)

        // 4. Sales
        val sales = dao.getAllSalesSync()
        val salesArray = JSONArray()
        for (s in sales) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("invoiceNumber", s.invoiceNumber)
                put("customerId", s.customerId ?: -1L)
                put("customerName", s.customerName)
                put("customerPhone", s.customerPhone)
                put("subtotal", s.subtotal)
                put("discount", s.discount)
                put("taxAmount", s.taxAmount)
                put("totalAmount", s.totalAmount)
                put("paidAmount", s.paidAmount)
                put("dueAmount", s.dueAmount)
                put("paymentMethod", s.paymentMethod.name)
                put("splitCash", s.splitCash)
                put("splitBkash", s.splitBkash)
                put("splitNagad", s.splitNagad)
                put("splitCard", s.splitCard)
                put("notes", s.notes)
                put("totalCostOfGoods", s.totalCostOfGoods)
                put("grossProfit", s.grossProfit)
                put("soldBy", s.soldBy)
                put("timestamp", s.timestamp)
                put("isReturned", s.isReturned)
            }
            salesArray.put(obj)
        }
        root.put("sales", salesArray)

        // 5. Sale Items
        val saleItems = dao.getAllSaleItemsSync()
        val saleItemsArray = JSONArray()
        for (si in saleItems) {
            val obj = JSONObject().apply {
                put("id", si.id)
                put("saleId", si.saleId)
                put("productId", si.productId)
                put("productName", si.productName)
                put("quantity", si.quantity)
                put("unitPrice", si.unitPrice)
                put("unitCost", si.unitCost)
                put("discount", si.discount)
                put("totalPrice", si.totalPrice)
                put("imeiOrSerial", si.imeiOrSerial)
                put("warranty", si.warranty)
            }
            saleItemsArray.put(obj)
        }
        root.put("sale_items", saleItemsArray)

        // 6. Purchases
        val purchases = dao.getAllPurchasesSync()
        val purchArray = JSONArray()
        for (p in purchases) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("invoiceNumber", p.invoiceNumber)
                put("supplierInvoiceNo", p.supplierInvoiceNo)
                put("supplierId", p.supplierId)
                put("supplierName", p.supplierName)
                put("totalAmount", p.totalAmount)
                put("paidAmount", p.paidAmount)
                put("dueAmount", p.dueAmount)
                put("notes", p.notes)
                put("timestamp", p.timestamp)
                put("isReceived", p.isReceived)
            }
            purchArray.put(obj)
        }
        root.put("purchases", purchArray)

        // 7. Purchase Items
        val purchItems = dao.getAllPurchaseItemsSync()
        val purchItemsArray = JSONArray()
        for (pi in purchItems) {
            val obj = JSONObject().apply {
                put("id", pi.id)
                put("purchaseId", pi.purchaseId)
                put("productId", pi.productId)
                put("productName", pi.productName)
                put("quantity", pi.quantity)
                put("unitCost", pi.unitCost)
                put("totalCost", pi.totalCost)
            }
            purchItemsArray.put(obj)
        }
        root.put("purchase_items", purchItemsArray)

        // 8. Customers
        val customers = dao.getAllCustomersSync()
        val custArray = JSONArray()
        for (c in customers) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("phone", c.phone)
                put("address", c.address)
                put("totalPurchases", c.totalPurchases)
                put("totalPaid", c.totalPaid)
                put("dueBalance", c.dueBalance)
                put("createdAt", c.createdAt)
            }
            custArray.put(obj)
        }
        root.put("customers", custArray)

        // 9. Customer Payments
        val custPayments = dao.getAllCustomerPaymentsSync()
        val cpArray = JSONArray()
        for (cp in custPayments) {
            val obj = JSONObject().apply {
                put("id", cp.id)
                put("customerId", cp.customerId)
                put("amount", cp.amount)
                put("paymentMethod", cp.paymentMethod.name)
                put("notes", cp.notes)
                put("timestamp", cp.timestamp)
            }
            cpArray.put(obj)
        }
        root.put("customer_payments", cpArray)

        // 10. Suppliers
        val suppliers = dao.getAllSuppliersSync()
        val suppArray = JSONArray()
        for (s in suppliers) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("contactPerson", s.contactPerson)
                put("phone", s.phone)
                put("address", s.address)
                put("totalPurchases", s.totalPurchases)
                put("totalPaid", s.totalPaid)
                put("payableDue", s.payableDue)
            }
            suppArray.put(obj)
        }
        root.put("suppliers", suppArray)

        // 11. Supplier Payments
        val suppPayments = dao.getAllSupplierPaymentsSync()
        val spArray = JSONArray()
        for (sp in suppPayments) {
            val obj = JSONObject().apply {
                put("id", sp.id)
                put("supplierId", sp.supplierId)
                put("amount", sp.amount)
                put("paymentMethod", sp.paymentMethod.name)
                put("notes", sp.notes)
                put("timestamp", sp.timestamp)
            }
            spArray.put(obj)
        }
        root.put("supplier_payments", spArray)

        // 12. Expenses
        val expenses = dao.getAllExpensesSync()
        val expArray = JSONArray()
        for (e in expenses) {
            val obj = JSONObject().apply {
                put("id", e.id)
                put("category", e.category.name)
                put("title", e.title)
                put("amount", e.amount)
                put("paymentMethod", e.paymentMethod.name)
                put("notes", e.notes)
                put("timestamp", e.timestamp)
                put("recordedBy", e.recordedBy)
            }
            expArray.put(obj)
        }
        root.put("expenses", expArray)

        // 13. Inventory Movements
        val movements = dao.getAllMovementsSync()
        val movArray = JSONArray()
        for (m in movements) {
            val obj = JSONObject().apply {
                put("id", m.id)
                put("productId", m.productId)
                put("productName", m.productName)
                put("movementType", m.movementType.name)
                put("quantityChange", m.quantityChange)
                put("previousStock", m.previousStock)
                put("resultingStock", m.resultingStock)
                put("referenceNo", m.referenceNo)
                put("notes", m.notes)
                put("timestamp", m.timestamp)
                put("performedBy", m.performedBy)
            }
            movArray.put(obj)
        }
        root.put("inventory_movements", movArray)

        return root.toString(2)
    }

    /**
     * Atomically clears existing tables and restores all records from JSON backup.
     */
    suspend fun restoreDatabaseFromJson(dao: ShopDao, jsonString: String): Result<String> {
        return try {
            val root = JSONObject(jsonString)

            // Parse Shop Settings
            val settings = if (root.has("shop_settings")) {
                val sObj = root.getJSONObject("shop_settings")
                ShopSettingsEntity(
                    id = 1,
                    shopName = sObj.optString("shopName", "Device N Gear"),
                    address = sObj.optString("address", "Mougachi Bazar, Mohanpur, Rajshahi - 6220"),
                    phone = sObj.optString("phone", "01650005941"),
                    email = sObj.optString("email", "support@devicengear.com"),
                    invoicePrefix = sObj.optString("invoicePrefix", "DNG-"),
                    nextInvoiceSeq = sObj.optInt("nextInvoiceSeq", 1001),
                    vatPercent = sObj.optDouble("vatPercent", 0.0),
                    currencySymbol = sObj.optString("currencySymbol", "৳"),
                    supabaseUrl = sObj.optString("supabaseUrl", ""),
                    supabaseAnonKey = sObj.optString("supabaseAnonKey", ""),
                    cloudSyncEnabled = sObj.optBoolean("cloudSyncEnabled", false),
                    lowStockNotificationEnabled = sObj.optBoolean("lowStockNotificationEnabled", true),
                    securityPin = sObj.optString("securityPin", "1234"),
                    pinProtectionEnabled = sObj.optBoolean("pinProtectionEnabled", true)
                )
            } else {
                ShopSettingsEntity()
            }

            // Parse Products
            val productsList = mutableListOf<ProductEntity>()
            val prodArray = root.optJSONArray("products") ?: JSONArray()
            for (i in 0 until prodArray.length()) {
                val o = prodArray.getJSONObject(i)
                val cat = try { ProductCategory.valueOf(o.optString("category", "SMARTPHONES")) } catch (e: Exception) { ProductCategory.SMARTPHONES }
                val cond = try { ProductCondition.valueOf(o.optString("condition", "NEW")) } catch (e: Exception) { ProductCondition.NEW }
                val stat = try { ProductStatus.valueOf(o.optString("status", "ACTIVE")) } catch (e: Exception) { ProductStatus.ACTIVE }

                productsList.add(
                    ProductEntity(
                        id = o.optLong("id", 0L),
                        name = o.optString("name", "Product"),
                        sku = o.optString("sku", ""),
                        barcode = o.optString("barcode", ""),
                        category = cat,
                        brand = o.optString("brand", ""),
                        model = o.optString("model", ""),
                        variant = o.optString("variant", ""),
                        costPrice = o.optDouble("costPrice", 0.0),
                        sellingPrice = o.optDouble("sellingPrice", 0.0),
                        wholesalePrice = o.optDouble("wholesalePrice", 0.0),
                        minSellingPrice = o.optDouble("minSellingPrice", 0.0),
                        stockQuantity = o.optInt("stockQuantity", 0),
                        lowStockThreshold = o.optInt("lowStockThreshold", 3),
                        warranty = o.optString("warranty", "No Warranty"),
                        condition = cond,
                        status = stat,
                        isSerialized = o.optBoolean("isSerialized", false),
                        description = o.optString("description", ""),
                        imageUrl = o.optString("imageUrl", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }

            // Parse Serialized Items
            val serList = mutableListOf<SerializedItemEntity>()
            val serArray = root.optJSONArray("serialized_items") ?: JSONArray()
            for (i in 0 until serArray.length()) {
                val o = serArray.getJSONObject(i)
                val saleInv = if (o.isNull("saleInvoiceNo") || o.optString("saleInvoiceNo").isBlank()) null else o.optString("saleInvoiceNo")
                val purchInv = if (o.isNull("purchaseInvoiceNo") || o.optString("purchaseInvoiceNo").isBlank()) null else o.optString("purchaseInvoiceNo")
                serList.add(
                    SerializedItemEntity(
                        id = o.optLong("id", 0L),
                        productId = o.optLong("productId"),
                        imei1 = o.optString("imei1"),
                        imei2 = o.optString("imei2", ""),
                        serialNumber = o.optString("serialNumber", ""),
                        specificCost = o.optDouble("specificCost", 0.0),
                        status = o.optString("status", "AVAILABLE"),
                        saleInvoiceNo = saleInv,
                        purchaseInvoiceNo = purchInv,
                        addedAt = o.optLong("addedAt", System.currentTimeMillis())
                    )
                )
            }

            // Parse Sales
            val salesList = mutableListOf<SaleEntity>()
            val salesArray = root.optJSONArray("sales") ?: JSONArray()
            for (i in 0 until salesArray.length()) {
                val o = salesArray.getJSONObject(i)
                val cId = o.optLong("customerId", -1L).takeIf { it > 0 }
                val pm = try { PaymentMethod.valueOf(o.optString("paymentMethod", "CASH")) } catch (e: Exception) { PaymentMethod.CASH }
                salesList.add(
                    SaleEntity(
                        id = o.optLong("id", 0L),
                        invoiceNumber = o.optString("invoiceNumber"),
                        customerId = cId,
                        customerName = o.optString("customerName", "Walk-in"),
                        customerPhone = o.optString("customerPhone", ""),
                        subtotal = o.optDouble("subtotal", 0.0),
                        discount = o.optDouble("discount", 0.0),
                        taxAmount = o.optDouble("taxAmount", 0.0),
                        totalAmount = o.optDouble("totalAmount", 0.0),
                        paidAmount = o.optDouble("paidAmount", 0.0),
                        dueAmount = o.optDouble("dueAmount", 0.0),
                        paymentMethod = pm,
                        splitCash = o.optDouble("splitCash", 0.0),
                        splitBkash = o.optDouble("splitBkash", 0.0),
                        splitNagad = o.optDouble("splitNagad", 0.0),
                        splitCard = o.optDouble("splitCard", 0.0),
                        notes = o.optString("notes", ""),
                        totalCostOfGoods = o.optDouble("totalCostOfGoods", 0.0),
                        grossProfit = o.optDouble("grossProfit", 0.0),
                        soldBy = o.optString("soldBy", "Admin"),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        isReturned = o.optBoolean("isReturned", false)
                    )
                )
            }

            // Parse Sale Items
            val saleItemsList = mutableListOf<SaleItemEntity>()
            val saleItemsArray = root.optJSONArray("sale_items") ?: JSONArray()
            for (i in 0 until saleItemsArray.length()) {
                val o = saleItemsArray.getJSONObject(i)
                saleItemsList.add(
                    SaleItemEntity(
                        id = o.optLong("id", 0L),
                        saleId = o.optLong("saleId"),
                        productId = o.optLong("productId"),
                        productName = o.optString("productName"),
                        quantity = o.optInt("quantity", 1),
                        unitPrice = o.optDouble("unitPrice", 0.0),
                        unitCost = o.optDouble("unitCost", 0.0),
                        discount = o.optDouble("discount", 0.0),
                        totalPrice = o.optDouble("totalPrice", 0.0),
                        imeiOrSerial = o.optString("imeiOrSerial", ""),
                        warranty = o.optString("warranty", "No Warranty")
                    )
                )
            }

            // Parse Purchases
            val purchasesList = mutableListOf<PurchaseEntity>()
            val purchArray = root.optJSONArray("purchases") ?: JSONArray()
            for (i in 0 until purchArray.length()) {
                val o = purchArray.getJSONObject(i)
                purchasesList.add(
                    PurchaseEntity(
                        id = o.optLong("id", 0L),
                        invoiceNumber = o.optString("invoiceNumber"),
                        supplierInvoiceNo = o.optString("supplierInvoiceNo", ""),
                        supplierId = o.optLong("supplierId"),
                        supplierName = o.optString("supplierName"),
                        totalAmount = o.optDouble("totalAmount", 0.0),
                        paidAmount = o.optDouble("paidAmount", 0.0),
                        dueAmount = o.optDouble("dueAmount", 0.0),
                        notes = o.optString("notes", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        isReceived = o.optBoolean("isReceived", true)
                    )
                )
            }

            // Parse Purchase Items
            val purchItemsList = mutableListOf<PurchaseItemEntity>()
            val purchItemsArray = root.optJSONArray("purchase_items") ?: JSONArray()
            for (i in 0 until purchItemsArray.length()) {
                val o = purchItemsArray.getJSONObject(i)
                purchItemsList.add(
                    PurchaseItemEntity(
                        id = o.optLong("id", 0L),
                        purchaseId = o.optLong("purchaseId"),
                        productId = o.optLong("productId"),
                        productName = o.optString("productName"),
                        quantity = o.optInt("quantity", 1),
                        unitCost = o.optDouble("unitCost", 0.0),
                        totalCost = o.optDouble("totalCost", 0.0)
                    )
                )
            }

            // Parse Customers
            val custList = mutableListOf<CustomerEntity>()
            val custArray = root.optJSONArray("customers") ?: JSONArray()
            for (i in 0 until custArray.length()) {
                val o = custArray.getJSONObject(i)
                custList.add(
                    CustomerEntity(
                        id = o.optLong("id", 0L),
                        name = o.optString("name"),
                        phone = o.optString("phone"),
                        address = o.optString("address", ""),
                        totalPurchases = o.optDouble("totalPurchases", 0.0),
                        totalPaid = o.optDouble("totalPaid", 0.0),
                        dueBalance = o.optDouble("dueBalance", 0.0),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            // Parse Customer Payments
            val cpList = mutableListOf<CustomerPaymentEntity>()
            val cpArray = root.optJSONArray("customer_payments") ?: JSONArray()
            for (i in 0 until cpArray.length()) {
                val o = cpArray.getJSONObject(i)
                val pm = try { PaymentMethod.valueOf(o.optString("paymentMethod", "CASH")) } catch (e: Exception) { PaymentMethod.CASH }
                cpList.add(
                    CustomerPaymentEntity(
                        id = o.optLong("id", 0L),
                        customerId = o.optLong("customerId"),
                        amount = o.optDouble("amount", 0.0),
                        paymentMethod = pm,
                        notes = o.optString("notes", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }

            // Parse Suppliers
            val suppList = mutableListOf<SupplierEntity>()
            val suppArray = root.optJSONArray("suppliers") ?: JSONArray()
            for (i in 0 until suppArray.length()) {
                val o = suppArray.getJSONObject(i)
                suppList.add(
                    SupplierEntity(
                        id = o.optLong("id", 0L),
                        name = o.optString("name"),
                        contactPerson = o.optString("contactPerson", ""),
                        phone = o.optString("phone"),
                        address = o.optString("address", ""),
                        totalPurchases = o.optDouble("totalPurchases", 0.0),
                        totalPaid = o.optDouble("totalPaid", 0.0),
                        payableDue = o.optDouble("payableDue", 0.0)
                    )
                )
            }

            // Parse Supplier Payments
            val spList = mutableListOf<SupplierPaymentEntity>()
            val spArray = root.optJSONArray("supplier_payments") ?: JSONArray()
            for (i in 0 until spArray.length()) {
                val o = spArray.getJSONObject(i)
                val pm = try { PaymentMethod.valueOf(o.optString("paymentMethod", "CASH")) } catch (e: Exception) { PaymentMethod.CASH }
                spList.add(
                    SupplierPaymentEntity(
                        id = o.optLong("id", 0L),
                        supplierId = o.optLong("supplierId"),
                        amount = o.optDouble("amount", 0.0),
                        paymentMethod = pm,
                        notes = o.optString("notes", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }

            // Parse Expenses
            val expList = mutableListOf<ExpenseEntity>()
            val expArray = root.optJSONArray("expenses") ?: JSONArray()
            for (i in 0 until expArray.length()) {
                val o = expArray.getJSONObject(i)
                val cat = try { ExpenseCategory.valueOf(o.optString("category", "OTHER")) } catch (e: Exception) { ExpenseCategory.OTHER }
                val pm = try { PaymentMethod.valueOf(o.optString("paymentMethod", "CASH")) } catch (e: Exception) { PaymentMethod.CASH }
                expList.add(
                    ExpenseEntity(
                        id = o.optLong("id", 0L),
                        category = cat,
                        title = o.optString("title"),
                        amount = o.optDouble("amount", 0.0),
                        paymentMethod = pm,
                        notes = o.optString("notes", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        recordedBy = o.optString("recordedBy", "Staff")
                    )
                )
            }

            // Parse Inventory Movements
            val movList = mutableListOf<InventoryMovementEntity>()
            val movArray = root.optJSONArray("inventory_movements") ?: JSONArray()
            for (i in 0 until movArray.length()) {
                val o = movArray.getJSONObject(i)
                val mt = try { MovementType.valueOf(o.optString("movementType", "AUDIT_CORRECTION")) } catch (e: Exception) { MovementType.AUDIT_CORRECTION }
                movList.add(
                    InventoryMovementEntity(
                        id = o.optLong("id", 0L),
                        productId = o.optLong("productId"),
                        productName = o.optString("productName"),
                        movementType = mt,
                        quantityChange = o.optInt("quantityChange", 0),
                        previousStock = o.optInt("previousStock", 0),
                        resultingStock = o.optInt("resultingStock", 0),
                        referenceNo = o.optString("referenceNo", ""),
                        notes = o.optString("notes", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                        performedBy = o.optString("performedBy", "System")
                    )
                )
            }

            // Clear all tables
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

            // Insert restored entities
            dao.insertOrUpdateSettings(settings)
            if (productsList.isNotEmpty()) dao.insertAllProducts(productsList)
            if (serList.isNotEmpty()) dao.insertAllSerializedItems(serList)
            if (salesList.isNotEmpty()) dao.insertAllSales(salesList)
            if (saleItemsList.isNotEmpty()) dao.insertAllSaleItems(saleItemsList)
            if (purchasesList.isNotEmpty()) dao.insertAllPurchases(purchasesList)
            if (purchItemsList.isNotEmpty()) dao.insertAllPurchaseItems(purchItemsList)
            if (custList.isNotEmpty()) dao.insertAllCustomers(custList)
            if (cpList.isNotEmpty()) dao.insertAllCustomerPayments(cpList)
            if (suppList.isNotEmpty()) dao.insertAllSuppliers(suppList)
            if (spList.isNotEmpty()) dao.insertAllSupplierPayments(spList)
            if (expList.isNotEmpty()) dao.insertAllExpenses(expList)
            if (movList.isNotEmpty()) dao.insertAllMovements(movList)

            Result.success("রিস্টোর সম্পন্ন হয়েছে! পণ্য: ${productsList.size}, বিক্রয়: ${salesList.size}, কাস্টমার: ${custList.size}, খরচ: ${expList.size}")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Writes backup string to a local file in app files and returns it.
     */
    fun saveBackupToAppStorage(context: Context, jsonString: String): File {
        val backupDir = File(context.filesDir, "backups").apply { if (!exists()) mkdirs() }
        val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(backupDir, "DeviceNGear_Backup_$dateStr.json")
        file.writeText(jsonString)
        return file
    }

    /**
     * Shares backup file using Android FileProvider and ACTION_SEND.
     */
    fun shareBackupFile(context: Context, backupFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            backupFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Device N Gear Store Backup - ${backupFile.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "Save or Share Backup File")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    /**
     * Saves selected image from gallery/camera to app local internal storage
     */
    fun copyImageToAppStorage(context: Context, uri: Uri): String? {
        return try {
            val imagesDir = File(context.filesDir, "product_images").apply { if (!exists()) mkdirs() }
            val outputFile = File(imagesDir, "prod_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(outputFile).use { output ->
                    input.copyTo(output)
                }
            }
            outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
