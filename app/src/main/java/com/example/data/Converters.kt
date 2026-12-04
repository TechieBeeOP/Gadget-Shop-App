package com.example.data

import androidx.room.TypeConverter
import com.example.model.ExpenseCategory
import com.example.model.MovementType
import com.example.model.PaymentMethod
import com.example.model.ProductCategory
import com.example.model.ProductCondition
import com.example.model.ProductStatus

class Converters {
    @TypeConverter
    fun fromProductCategory(value: ProductCategory): String = value.name

    @TypeConverter
    fun toProductCategory(value: String): ProductCategory = try {
        ProductCategory.valueOf(value)
    } catch (_: Exception) {
        ProductCategory.ALL
    }

    @TypeConverter
    fun fromProductCondition(value: ProductCondition): String = value.name

    @TypeConverter
    fun toProductCondition(value: String): ProductCondition = try {
        ProductCondition.valueOf(value)
    } catch (_: Exception) {
        ProductCondition.NEW
    }

    @TypeConverter
    fun fromProductStatus(value: ProductStatus): String = value.name

    @TypeConverter
    fun toProductStatus(value: String): ProductStatus = try {
        ProductStatus.valueOf(value)
    } catch (_: Exception) {
        ProductStatus.ACTIVE
    }

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod): String = value.name

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod = try {
        PaymentMethod.valueOf(value)
    } catch (_: Exception) {
        PaymentMethod.CASH
    }

    @TypeConverter
    fun fromExpenseCategory(value: ExpenseCategory): String = value.name

    @TypeConverter
    fun toExpenseCategory(value: String): ExpenseCategory = try {
        ExpenseCategory.valueOf(value)
    } catch (_: Exception) {
        ExpenseCategory.OTHER
    }

    @TypeConverter
    fun fromMovementType(value: MovementType): String = value.name

    @TypeConverter
    fun toMovementType(value: String): MovementType = try {
        MovementType.valueOf(value)
    } catch (_: Exception) {
        MovementType.SALE
    }
}
