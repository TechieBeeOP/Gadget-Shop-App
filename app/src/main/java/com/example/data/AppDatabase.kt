package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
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

@Database(
    entities = [
        ProductEntity::class,
        SerializedItemEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        PurchaseEntity::class,
        PurchaseItemEntity::class,
        CustomerEntity::class,
        SupplierEntity::class,
        ExpenseEntity::class,
        InventoryMovementEntity::class,
        CustomerPaymentEntity::class,
        SupplierPaymentEntity::class,
        ShopSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                fun addColumnIfNotExists(table: String, column: String, type: String) {
                    try {
                        val cursor = db.query("PRAGMA table_info($table)")
                        var exists = false
                        while (cursor.moveToNext()) {
                            val nameIndex = cursor.getColumnIndex("name")
                            if (nameIndex != -1 && cursor.getString(nameIndex).equals(column, ignoreCase = true)) {
                                exists = true
                                break
                            }
                        }
                        cursor.close()
                        if (!exists) {
                            db.execSQL("ALTER TABLE $table ADD COLUMN $column $type")
                        }
                    } catch (_: Exception) {}
                }

                addColumnIfNotExists("products", "warranty", "TEXT NOT NULL DEFAULT 'No Warranty'")
                addColumnIfNotExists("products", "imageUrl", "TEXT NOT NULL DEFAULT ''")
                addColumnIfNotExists("sale_items", "warranty", "TEXT NOT NULL DEFAULT 'No Warranty'")
                addColumnIfNotExists("shop_settings", "securityPin", "TEXT NOT NULL DEFAULT '1234'")
                addColumnIfNotExists("shop_settings", "pinProtectionEnabled", "INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "device_n_gear.db"
                )
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
