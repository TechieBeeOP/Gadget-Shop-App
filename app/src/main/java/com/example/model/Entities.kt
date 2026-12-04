package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val sku: String,
    val barcode: String,
    val category: ProductCategory,
    val brand: String,
    val model: String,
    val variant: String = "",
    val costPrice: Double,
    val sellingPrice: Double,
    val wholesalePrice: Double = 0.0,
    val minSellingPrice: Double = 0.0,
    val stockQuantity: Int,
    val lowStockThreshold: Int = 3,
    val warranty: String = "No Warranty",
    val condition: ProductCondition = ProductCondition.NEW,
    val status: ProductStatus = ProductStatus.ACTIVE,
    val isSerialized: Boolean = false,
    val description: String = "",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "serialized_items")
data class SerializedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val imei1: String,
    val imei2: String = "",
    val serialNumber: String = "",
    val specificCost: Double,
    val status: String = "AVAILABLE", // AVAILABLE, SOLD, RETURNED, DEFECTIVE
    val saleInvoiceNo: String? = null,
    val purchaseInvoiceNo: String? = null,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerId: Long? = null,
    val customerName: String = "Walk-in Customer",
    val customerPhone: String = "",
    val subtotal: Double,
    val discount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double = 0.0,
    val paymentMethod: PaymentMethod,
    val splitCash: Double = 0.0,
    val splitBkash: Double = 0.0,
    val splitNagad: Double = 0.0,
    val splitCard: Double = 0.0,
    val notes: String = "",
    val totalCostOfGoods: Double = 0.0,
    val grossProfit: Double = 0.0,
    val soldBy: String = "Admin",
    val timestamp: Long = System.currentTimeMillis(),
    val isReturned: Boolean = false
)

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val unitCost: Double,
    val discount: Double = 0.0,
    val totalPrice: Double,
    val imeiOrSerial: String = "",
    val warranty: String = "No Warranty"
)

@Entity(tableName = "purchases")
data class PurchaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val supplierInvoiceNo: String = "",
    val supplierId: Long,
    val supplierName: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double = 0.0,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isReceived: Boolean = true
)

@Entity(tableName = "purchase_items")
data class PurchaseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitCost: Double,
    val totalCost: Double
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String = "",
    val totalPurchases: Double = 0.0,
    val totalPaid: Double = 0.0,
    val dueBalance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contactPerson: String = "",
    val phone: String,
    val address: String = "",
    val totalPurchases: Double = 0.0,
    val totalPaid: Double = 0.0,
    val payableDue: Double = 0.0
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: ExpenseCategory,
    val title: String,
    val amount: Double,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val recordedBy: String = "Staff"
)

@Entity(tableName = "inventory_movements")
data class InventoryMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val movementType: MovementType,
    val quantityChange: Int,
    val previousStock: Int,
    val resultingStock: Int,
    val referenceNo: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val performedBy: String = "System"
)

@Entity(tableName = "customer_payments")
data class CustomerPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val amount: Double,
    val paymentMethod: PaymentMethod,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "supplier_payments")
data class SupplierPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long,
    val amount: Double,
    val paymentMethod: PaymentMethod,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "shop_settings")
data class ShopSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val shopName: String = "Device N Gear",
    val address: String = "Mougachi Bazar, Mohanpur, Rajshahi - 6220",
    val phone: String = "01650005941",
    val email: String = "support@devicengear.com",
    val invoicePrefix: String = "DNG-",
    val nextInvoiceSeq: Int = 1001,
    val vatPercent: Double = 0.0,
    val currencySymbol: String = "৳",
    val supabaseUrl: String = "",
    val supabaseAnonKey: String = "",
    val cloudSyncEnabled: Boolean = false,
    val lowStockNotificationEnabled: Boolean = true,
    val securityPin: String = "1234",
    val pinProtectionEnabled: Boolean = true
)
