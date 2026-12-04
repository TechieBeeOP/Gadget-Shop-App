package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.model.ProductCategory
import com.example.model.ProductCondition
import com.example.model.ProductEntity
import com.example.model.ProductStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Device N Gear", appName)
    }

    @Test
    fun `shop product insertion and retrieval`() = runBlocking {
        val product = ProductEntity(
            name = "iPhone 15 Pro Max",
            sku = "DNG-IP15PM",
            barcode = "195949012345",
            category = ProductCategory.SMARTPHONES,
            brand = "Apple",
            model = "A3106",
            costPrice = 142000.0,
            sellingPrice = 154000.0,
            stockQuantity = 4,
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE
        )

        val id = db.shopDao().insertProduct(product)
        val retrieved = db.shopDao().getProductById(id)

        assertNotNull(retrieved)
        assertEquals("iPhone 15 Pro Max", retrieved?.name)
        assertEquals(4, retrieved?.stockQuantity)
    }
}
