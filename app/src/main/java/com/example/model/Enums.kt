package com.example.model

/**
 * User roles in Device N Gear shop
 */
enum class UserRole(val displayName: String, val badgeColor: Long) {
    OWNER("Owner / Super Admin", 0xFF6D28D9),
    MANAGER("Shop Manager", 0xFF0284C7),
    SALES_STAFF("Sales Staff", 0xFF16A34A),
    INVENTORY_STAFF("Inventory Staff", 0xFFD97706);

    fun canViewCost(): Boolean = this == OWNER || this == MANAGER
    fun canViewProfit(): Boolean = this == OWNER || this == MANAGER
    fun canChangeSellingPrice(): Boolean = this == OWNER || this == MANAGER
    fun canManageEmployees(): Boolean = this == OWNER
    fun canManagePurchases(): Boolean = this == OWNER || this == MANAGER || this == INVENTORY_STAFF
    fun canAdjustStock(): Boolean = this == OWNER || this == MANAGER || this == INVENTORY_STAFF
    fun canManageExpenses(): Boolean = this == OWNER || this == MANAGER
    fun canProcessReturns(): Boolean = this == OWNER || this == MANAGER
}

/**
 * Product Categories commonly sold in Bangladesh Gadget Shops
 */
enum class ProductCategory(val displayName: String, val iconName: String) {
    ALL("All Products", "apps"),
    SMARTPHONES("Smartphones", "phone_android"),
    CHARGERS_POWER("Power & Chargers", "battery_charging_full"),
    AUDIO("Audio & Sound", "headphones"),
    SMARTWATCHES("Smartwatches", "watch"),
    CASES_COVERS("Cases & Covers", "shield"),
    COMPUTER_GADGETS("Computer & Gear", "devices_other"),
    USED_PHONES("Used & Pre-owned", "phonelink_setup")
}

enum class ProductCondition(val displayName: String) {
    NEW("Brand New (Intact)"),
    USED("Pre-owned / Used"),
    REFURBISHED("Certified Refurbished")
}

enum class ProductStatus {
    ACTIVE,
    INACTIVE,
    DISCONTINUED
}

enum class PaymentMethod(val displayName: String, val brandColor: Long) {
    CASH("Cash", 0xFF10B981),
    BKASH("bKash", 0xFFE2136E),
    NAGAD("Nagad", 0xFFF7931E),
    CARD("Debit / Credit Card", 0xFF2563EB),
    BANK_TRANSFER("Bank Transfer", 0xFF0F766E),
    SPLIT("Split Payment", 0xFF7C3AED)
}

enum class ExpenseCategory(val displayName: String) {
    RENT("Shop Rent"),
    ELECTRICITY("Electricity / Utility"),
    SALARY("Staff Salaries"),
    INTERNET("Internet & Software"),
    DELIVERY("Delivery & Courier"),
    PACKAGING("Packaging & Bags"),
    MARKETING("Marketing & Ads"),
    REPAIRS("Shop Maintenance"),
    TEA_SNACKS("Entertainment / Snacks"),
    OTHER("Other Miscellaneous")
}

enum class MovementType(val displayName: String, val isAddition: Boolean) {
    SALE("Sale to Customer", false),
    PURCHASE_RECEIVE("Purchase Received", true),
    CUSTOMER_RETURN("Customer Return (Sellable)", true),
    CUSTOMER_RETURN_DEFECTIVE("Customer Return (Defective)", false),
    SUPPLIER_RETURN("Supplier Return", false),
    AUDIT_CORRECTION("Physical Stock Audit", true),
    DAMAGE_LOSS("Damaged / Lost Stock", false)
}
