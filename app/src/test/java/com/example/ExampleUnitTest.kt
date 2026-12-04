package com.example

import com.example.model.UserRole
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun weightedAverageCostCalculation_isCorrect() {
        // Initial inventory: 4 units @ ৳142,000 = ৳568,000
        val currentStock = 4
        val currentCost = 142000.0

        // Receive 6 units @ ৳140,000 = ৳840,000
        val receivedQty = 6
        val receivedUnitCost = 140000.0

        val newStock = currentStock + receivedQty
        val newCost = ((currentStock * currentCost) + (receivedQty * receivedUnitCost)) / newStock

        assertEquals(10, newStock)
        // (568000 + 840000) / 10 = 1408000 / 10 = 140800.0
        assertEquals(140800.0, newCost, 0.01)
    }

    @Test
    fun grossProfitAndDueCalculation_isCorrect() {
        val sellingPrice = 154000.0
        val costPrice = 142000.0
        val quantity = 1
        val discount = 2000.0
        val paidAmount = 140000.0

        val subtotal = sellingPrice * quantity
        val totalAmount = subtotal - discount
        val dueAmount = totalAmount - paidAmount
        val totalCostOfGoods = costPrice * quantity
        val grossProfit = totalAmount - totalCostOfGoods

        assertEquals(154000.0, subtotal, 0.01)
        assertEquals(152000.0, totalAmount, 0.01)
        assertEquals(12000.0, dueAmount, 0.01)
        assertEquals(10000.0, grossProfit, 0.01)
    }

    @Test
    fun userRolePermissions_areStrictlyEnforced() {
        val owner = UserRole.OWNER
        val manager = UserRole.MANAGER
        val salesStaff = UserRole.SALES_STAFF
        val inventoryStaff = UserRole.INVENTORY_STAFF

        // Sales staff must NOT see costs or profits
        assertFalse(salesStaff.canViewCost())
        assertFalse(salesStaff.canViewProfit())
        assertFalse(salesStaff.canManagePurchases())

        // Owner has full visibility
        assertTrue(owner.canViewCost())
        assertTrue(owner.canViewProfit())
        assertTrue(owner.canManageEmployees())

        // Manager can view costs and profits, but cannot manage employees
        assertTrue(manager.canViewCost())
        assertTrue(manager.canViewProfit())
        assertFalse(manager.canManageEmployees())

        // Inventory staff can adjust stock and receive purchases, but cannot view profit
        assertTrue(inventoryStaff.canAdjustStock())
        assertTrue(inventoryStaff.canManagePurchases())
        assertFalse(inventoryStaff.canViewProfit())
    }
}
