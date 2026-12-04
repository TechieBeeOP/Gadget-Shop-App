package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.model.CustomerEntity
import com.example.model.CustomerPaymentEntity
import com.example.model.ExpenseEntity
import com.example.model.InventoryMovementEntity
import com.example.model.ProductEntity
import com.example.model.PurchaseEntity
import com.example.model.PurchaseItemEntity
import com.example.model.SaleEntity
import com.example.model.SaleItemEntity
import com.example.model.SerializedItemEntity
import com.example.model.ShopSettingsEntity
import com.example.model.SupplierEntity
import com.example.model.SupplierPaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {

    // --- PRODUCTS ---
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE barcode = :barcode OR sku = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Long)

    @Query("DELETE FROM serialized_items WHERE productId = :productId")
    suspend fun deleteSerializedItemsForProduct(productId: Long)

    @Query("UPDATE products SET stockQuantity = :newStock, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun updateStockQuantity(productId: Long, newStock: Int, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE products SET costPrice = :newCost, stockQuantity = :newStock, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun updateProductCostAndStock(productId: Long, newCost: Double, newStock: Int, updatedAt: Long = System.currentTimeMillis())

    // --- SERIALIZED ITEMS (IMEI / SERIAL) ---
    @Query("SELECT * FROM serialized_items WHERE productId = :productId ORDER BY id DESC")
    fun getSerializedItemsForProduct(productId: Long): Flow<List<SerializedItemEntity>>

    @Query("SELECT * FROM serialized_items WHERE productId = :productId AND status = 'AVAILABLE'")
    suspend fun getAvailableSerializedItems(productId: Long): List<SerializedItemEntity>

    @Query("SELECT * FROM serialized_items WHERE imei1 = :query OR imei2 = :query OR serialNumber = :query LIMIT 1")
    suspend fun findSerializedItem(query: String): SerializedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSerializedItem(item: SerializedItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSerializedItems(items: List<SerializedItemEntity>)

    @Query("UPDATE serialized_items SET status = :status, saleInvoiceNo = :saleInvoiceNo WHERE imei1 = :imei OR serialNumber = :imei")
    suspend fun updateSerializedItemStatus(imei: String, status: String, saleInvoiceNo: String?)

    // --- SALES ---
    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :id LIMIT 1")
    suspend fun getSaleById(id: Long): SaleEntity?

    @Query("SELECT * FROM sales WHERE invoiceNumber = :invoiceNumber LIMIT 1")
    suspend fun getSaleByInvoice(invoiceNumber: String): SaleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity): Long

    @Update
    suspend fun updateSale(sale: SaleEntity)

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    suspend fun getSaleItems(saleId: Long): List<SaleItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    // --- PURCHASES ---
    @Query("SELECT * FROM purchases ORDER BY timestamp DESC")
    fun getAllPurchases(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    suspend fun getPurchaseById(id: Long): PurchaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity): Long

    @Query("SELECT * FROM purchase_items WHERE purchaseId = :purchaseId")
    suspend fun getPurchaseItems(purchaseId: Long): List<PurchaseItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseItems(items: List<PurchaseItemEntity>)

    // --- CUSTOMERS ---
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: Long): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCustomers(customers: List<CustomerEntity>)

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerPayment(payment: CustomerPaymentEntity): Long

    @Query("SELECT * FROM customer_payments WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getCustomerPayments(customerId: Long): Flow<List<CustomerPaymentEntity>>

    // --- SUPPLIERS ---
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun getAllSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers WHERE id = :id LIMIT 1")
    suspend fun getSupplierById(id: Long): SupplierEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSuppliers(suppliers: List<SupplierEntity>)

    @Update
    suspend fun updateSupplier(supplier: SupplierEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplierPayment(payment: SupplierPaymentEntity): Long

    @Query("SELECT * FROM supplier_payments WHERE supplierId = :supplierId ORDER BY timestamp DESC")
    fun getSupplierPayments(supplierId: Long): Flow<List<SupplierPaymentEntity>>

    // --- EXPENSES ---
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExpenses(expenses: List<ExpenseEntity>)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    // --- INVENTORY MOVEMENTS ---
    @Query("SELECT * FROM inventory_movements ORDER BY timestamp DESC")
    fun getAllMovements(): Flow<List<InventoryMovementEntity>>

    @Query("SELECT * FROM inventory_movements WHERE productId = :productId ORDER BY timestamp DESC")
    fun getMovementsForProduct(productId: Long): Flow<List<InventoryMovementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovement(movement: InventoryMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMovements(movements: List<InventoryMovementEntity>)

    // --- SETTINGS ---
    @Query("SELECT * FROM shop_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<ShopSettingsEntity?>

    @Query("SELECT * FROM shop_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsSync(): ShopSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: ShopSettingsEntity)

    // --- CLEAR / RESET ALL TABLES ---
    @Query("DELETE FROM products")
    suspend fun clearAllProducts()

    @Query("DELETE FROM serialized_items")
    suspend fun clearAllSerializedItems()

    @Query("DELETE FROM sales")
    suspend fun clearAllSales()

    @Query("DELETE FROM sale_items")
    suspend fun clearAllSaleItems()

    @Query("DELETE FROM purchases")
    suspend fun clearAllPurchases()

    @Query("DELETE FROM purchase_items")
    suspend fun clearAllPurchaseItems()

    @Query("DELETE FROM customers")
    suspend fun clearAllCustomers()

    @Query("DELETE FROM suppliers")
    suspend fun clearAllSuppliers()

    @Query("DELETE FROM expenses")
    suspend fun clearAllExpenses()

    @Query("DELETE FROM inventory_movements")
    suspend fun clearAllMovements()

    @Query("DELETE FROM customer_payments")
    suspend fun clearAllCustomerPayments()

    @Query("DELETE FROM supplier_payments")
    suspend fun clearAllSupplierPayments()

    // --- BULK INSERTS FOR RESTORE ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSales(sales: List<SaleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSaleItems(items: List<SaleItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPurchases(purchases: List<PurchaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPurchaseItems(items: List<PurchaseItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCustomerPayments(payments: List<CustomerPaymentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSupplierPayments(payments: List<SupplierPaymentEntity>)

    // --- FULL DUMP QUERIES FOR BACKUP ---
    @Query("SELECT * FROM products")
    suspend fun getAllProductsSync(): List<ProductEntity>

    @Query("SELECT * FROM serialized_items")
    suspend fun getAllSerializedItemsSync(): List<SerializedItemEntity>

    @Query("SELECT * FROM sales")
    suspend fun getAllSalesSync(): List<SaleEntity>

    @Query("SELECT * FROM sale_items")
    suspend fun getAllSaleItemsSync(): List<SaleItemEntity>

    @Query("SELECT * FROM purchases")
    suspend fun getAllPurchasesSync(): List<PurchaseEntity>

    @Query("SELECT * FROM purchase_items")
    suspend fun getAllPurchaseItemsSync(): List<PurchaseItemEntity>

    @Query("SELECT * FROM customers")
    suspend fun getAllCustomersSync(): List<CustomerEntity>

    @Query("SELECT * FROM customer_payments")
    suspend fun getAllCustomerPaymentsSync(): List<CustomerPaymentEntity>

    @Query("SELECT * FROM suppliers")
    suspend fun getAllSuppliersSync(): List<SupplierEntity>

    @Query("SELECT * FROM supplier_payments")
    suspend fun getAllSupplierPaymentsSync(): List<SupplierPaymentEntity>

    @Query("SELECT * FROM expenses")
    suspend fun getAllExpensesSync(): List<ExpenseEntity>

    @Query("SELECT * FROM inventory_movements")
    suspend fun getAllMovementsSync(): List<InventoryMovementEntity>
}
