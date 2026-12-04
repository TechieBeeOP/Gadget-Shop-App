package com.example.data

import com.example.model.*

object SampleData {

    val sampleSuppliers = listOf(
        SupplierEntity(
            id = 1,
            name = "Apple Distribution BD Ltd",
            contactPerson = "Md. Tareq Hasan",
            phone = "+880 1711-224466",
            address = "Bashundhara City Complex, Level 5, Dhaka",
            totalPurchases = 485000.0,
            totalPaid = 430000.0,
            payableDue = 55000.0
        ),
        SupplierEntity(
            id = 2,
            name = "Smart Technologies BD (Samsung & Anker)",
            contactPerson = "Shafiqur Rahman",
            phone = "+880 1819-335577",
            address = "BCS Computer City, IDB Bhaban, Agargaon, Dhaka",
            totalPurchases = 320000.0,
            totalPaid = 320000.0,
            payableDue = 0.0
        ),
        SupplierEntity(
            id = 3,
            name = "Baseus Official Distributor BD",
            contactPerson = "Farhan Kabir",
            phone = "+880 1912-446688",
            address = "Jamuna Future Park, Level 4, Baridhara, Dhaka",
            totalPurchases = 145000.0,
            totalPaid = 120000.0,
            payableDue = 25000.0
        ),
        SupplierEntity(
            id = 4,
            name = "Global Gadget Importers",
            contactPerson = "Kamrul Islam",
            phone = "+880 1611-998877",
            address = "Elephant Road Multiplan Center, Dhaka",
            totalPurchases = 180000.0,
            totalPaid = 150000.0,
            payableDue = 30000.0
        )
    )

    val sampleCustomers = listOf(
        CustomerEntity(
            id = 1,
            name = "Tanvir Ahmed",
            phone = "+880 1711-332211",
            address = "House 24, Road 7, Dhanmondi, Dhaka",
            totalPurchases = 142000.0,
            totalPaid = 130000.0,
            dueBalance = 12000.0
        ),
        CustomerEntity(
            id = 2,
            name = "Nusrat Jahan",
            phone = "+880 1819-887766",
            address = "Avenue 3, Sector 4, Uttara, Dhaka",
            totalPurchases = 48500.0,
            totalPaid = 48500.0,
            dueBalance = 0.0
        ),
        CustomerEntity(
            id = 3,
            name = "Mahmudur Rahman",
            phone = "+880 1914-554433",
            address = "Road 11, Banani, Dhaka",
            totalPurchases = 89000.0,
            totalPaid = 80000.0,
            dueBalance = 9000.0
        ),
        CustomerEntity(
            id = 4,
            name = "Walk-in Customer",
            phone = "+880 1700-000000",
            address = "Dhaka",
            totalPurchases = 25000.0,
            totalPaid = 25000.0,
            dueBalance = 0.0
        )
    )

    val sampleProducts = listOf(
        ProductEntity(
            id = 1,
            name = "iPhone 15 Pro Max",
            sku = "DNG-IP15PM-256",
            barcode = "195949012345",
            category = ProductCategory.SMARTPHONES,
            brand = "Apple",
            model = "A3106",
            variant = "256GB - Natural Titanium",
            costPrice = 142000.0,
            sellingPrice = 154000.0,
            wholesalePrice = 150000.0,
            minSellingPrice = 148000.0,
            stockQuantity = 4,
            lowStockThreshold = 2,
            warranty = "1 Year Official BTRC Approved",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "Super Retina XDR OLED, A17 Pro Bionic, 5x Telephoto optical zoom, USB-C 3.0"
        ),
        ProductEntity(
            id = 2,
            name = "Samsung Galaxy S24 Ultra",
            sku = "DNG-SGS24U-512",
            barcode = "880609512345",
            category = ProductCategory.SMARTPHONES,
            brand = "Samsung",
            model = "SM-S928B",
            variant = "12GB RAM / 512GB - Titanium Gray",
            costPrice = 135000.0,
            sellingPrice = 148000.0,
            wholesalePrice = 144000.0,
            minSellingPrice = 142000.0,
            stockQuantity = 3,
            lowStockThreshold = 2,
            warranty = "1 Year Samsung Bangladesh Official",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "Galaxy AI, S-Pen included, 200MP Quad Camera, Snapdragon 8 Gen 3 for Galaxy"
        ),
        ProductEntity(
            id = 3,
            name = "Google Pixel 8 Pro",
            sku = "DNG-PX8P-128",
            barcode = "840244701234",
            category = ProductCategory.SMARTPHONES,
            brand = "Google",
            model = "GC3VE",
            variant = "12GB / 128GB - Obsidian Black",
            costPrice = 88000.0,
            sellingPrice = 96000.0,
            wholesalePrice = 93000.0,
            minSellingPrice = 92000.0,
            stockQuantity = 2,
            lowStockThreshold = 2,
            warranty = "1 Year International (7 Days Replacement)",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "Google Tensor G3, Best-in-class computational photography, 7 years OS updates"
        ),
        ProductEntity(
            id = 4,
            name = "iPhone 13 (Pre-owned)",
            sku = "DNG-USED-IP13-128",
            barcode = "194252701234",
            category = ProductCategory.USED_PHONES,
            brand = "Apple",
            model = "A2633",
            variant = "128GB - Midnight (Battery 89%)",
            costPrice = 48000.0,
            sellingPrice = 55000.0,
            wholesalePrice = 52000.0,
            minSellingPrice = 51000.0,
            stockQuantity = 1,
            lowStockThreshold = 1,
            warranty = "1 Month Shop Warranty, 10 Days Replacement",
            condition = ProductCondition.USED,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "Mint condition, scratch-free, genuine screen and battery, original box included"
        ),
        ProductEntity(
            id = 5,
            name = "Anker Prime 65W GaN Charger",
            sku = "DNG-ANK-65WGAN",
            barcode = "194644123456",
            category = ProductCategory.CHARGERS_POWER,
            brand = "Anker",
            model = "A2668",
            variant = "3-Port Fast Charger (2x USB-C, 1x USB-A)",
            costPrice = 3800.0,
            sellingPrice = 4800.0,
            wholesalePrice = 4400.0,
            minSellingPrice = 4200.0,
            stockQuantity = 14,
            lowStockThreshold = 4,
            warranty = "18 Months Replacement Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = false,
            description = "GaNPrime tech, ActiveShield 2.0 safety, PowerIQ 4.0 ultra-compact folding plug"
        ),
        ProductEntity(
            id = 6,
            name = "Baseus Blade 100W Power Bank 20000mAh",
            sku = "DNG-BAS-BLADE100",
            barcode = "693217212345",
            category = ProductCategory.CHARGERS_POWER,
            brand = "Baseus",
            model = "PPDGL-01",
            variant = "20000mAh Ultra-Slim (18mm)",
            costPrice = 5200.0,
            sellingPrice = 6500.0,
            wholesalePrice = 6000.0,
            minSellingPrice = 5800.0,
            stockQuantity = 8,
            lowStockThreshold = 3,
            warranty = "6 Months Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = false,
            description = "High-power 100W PD charging for laptops (MacBook Pro/Air) and smartphones"
        ),
        ProductEntity(
            id = 7,
            name = "Apple AirPods Pro (2nd Gen, USB-C)",
            sku = "DNG-APP2-USBC",
            barcode = "195949112233",
            category = ProductCategory.AUDIO,
            brand = "Apple",
            model = "MTJV3",
            variant = "White with MagSafe Case (USB-C)",
            costPrice = 24500.0,
            sellingPrice = 27500.0,
            wholesalePrice = 26500.0,
            minSellingPrice = 26000.0,
            stockQuantity = 5,
            lowStockThreshold = 2,
            warranty = "1 Year Official Apple Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "H2 chip, Up to 2x more Active Noise Cancellation, Adaptive Audio, Lossless audio support"
        ),
        ProductEntity(
            id = 8,
            name = "Sony WH-1000XM5 ANC Headphones",
            sku = "DNG-SNY-XM5-BLK",
            barcode = "027242923456",
            category = ProductCategory.AUDIO,
            brand = "Sony",
            model = "WH-1000XM5",
            variant = "Black Over-Ear",
            costPrice = 33000.0,
            sellingPrice = 38500.0,
            wholesalePrice = 36500.0,
            minSellingPrice = 36000.0,
            stockQuantity = 3,
            lowStockThreshold = 2,
            warranty = "1 Year Official Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "Industry-leading noise cancellation with 2 processors and 8 microphones, 30h battery"
        ),
        ProductEntity(
            id = 9,
            name = "Apple Watch Series 9 GPS",
            sku = "DNG-AWS9-45MM",
            barcode = "195949223344",
            category = ProductCategory.SMARTWATCHES,
            brand = "Apple",
            model = "MR9A3",
            variant = "45mm Midnight Aluminum Sport Band",
            costPrice = 42000.0,
            sellingPrice = 47500.0,
            wholesalePrice = 45500.0,
            minSellingPrice = 45000.0,
            stockQuantity = 3,
            lowStockThreshold = 2,
            warranty = "1 Year Apple Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "S9 SiP with Double Tap gesture, 2000 nits brighter display, ECG, Blood Oxygen"
        ),
        ProductEntity(
            id = 10,
            name = "Samsung Galaxy Watch 6 Classic",
            sku = "DNG-SGW6C-47MM",
            barcode = "880609623456",
            category = ProductCategory.SMARTWATCHES,
            brand = "Samsung",
            model = "SM-R960",
            variant = "47mm Bluetooth - Black Rotating Bezel",
            costPrice = 31000.0,
            sellingPrice = 36000.0,
            wholesalePrice = 34500.0,
            minSellingPrice = 34000.0,
            stockQuantity = 2,
            lowStockThreshold = 2,
            warranty = "1 Year Samsung Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = true,
            description = "Physical rotating bezel, Sapphire crystal glass, BioActive sensor, Wear OS 4"
        ),
        ProductEntity(
            id = 11,
            name = "Joyroom Magnetic Shockproof Case (15 Pro)",
            sku = "DNG-JR-MAG-15P",
            barcode = "695611612345",
            category = ProductCategory.CASES_COVERS,
            brand = "Joyroom",
            model = "JR-15P-MAG",
            variant = "Matte Frosted Black / MagSafe Ring",
            costPrice = 750.0,
            sellingPrice = 1450.0,
            wholesalePrice = 1100.0,
            minSellingPrice = 1000.0,
            stockQuantity = 25,
            lowStockThreshold = 5,
            warranty = "7 Days Replacement",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = false,
            description = "Military grade drop protection with N52 strong magnets for MagSafe accessories"
        ),
        ProductEntity(
            id = 12,
            name = "Ugreen 100W Braided Type-C to Type-C Cable",
            sku = "DNG-UG-100WC2C",
            barcode = "695730312345",
            category = ProductCategory.CHARGERS_POWER,
            brand = "Ugreen",
            model = "US316",
            variant = "2 Meter / 5A PD Fast Charge / Gray",
            costPrice = 450.0,
            sellingPrice = 950.0,
            wholesalePrice = 750.0,
            minSellingPrice = 700.0,
            stockQuantity = 32,
            lowStockThreshold = 8,
            warranty = "1 Year Warranty",
            condition = ProductCondition.NEW,
            status = ProductStatus.ACTIVE,
            isSerialized = false,
            description = "High-density nylon braid with E-marker smart chip for 100W PD charging"
        )
    )

    val sampleSerializedItems = listOf(
        SerializedItemEntity(
            productId = 1,
            imei1 = "354892019482711",
            imei2 = "354892019482712",
            serialNumber = "H82KXPQ19M",
            specificCost = 142000.0,
            status = "AVAILABLE"
        ),
        SerializedItemEntity(
            productId = 1,
            imei1 = "354892019482725",
            imei2 = "354892019482726",
            serialNumber = "H82KXPQ19N",
            specificCost = 142000.0,
            status = "AVAILABLE"
        ),
        SerializedItemEntity(
            productId = 2,
            imei1 = "359871028374619",
            imei2 = "359871028374620",
            serialNumber = "R58N129381X",
            specificCost = 135000.0,
            status = "AVAILABLE"
        ),
        SerializedItemEntity(
            productId = 3,
            imei1 = "352981048291024",
            imei2 = "352981048291025",
            serialNumber = "PX8P-99210",
            specificCost = 88000.0,
            status = "AVAILABLE"
        ),
        SerializedItemEntity(
            productId = 4,
            imei1 = "356781038491029",
            imei2 = "",
            serialNumber = "DX3KP0029M",
            specificCost = 48000.0,
            status = "AVAILABLE"
        )
    )

    val sampleExpenses = listOf(
        ExpenseEntity(
            category = ExpenseCategory.RENT,
            title = "Bashundhara City Level 4 Shop Rent",
            amount = 45000.0,
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            notes = "Monthly shop floor rent for October",
            timestamp = System.currentTimeMillis() - 86400000L * 5
        ),
        ExpenseEntity(
            category = ExpenseCategory.ELECTRICITY,
            title = "DESCO Commercial Electricity Bill",
            amount = 6800.0,
            paymentMethod = PaymentMethod.BKASH,
            notes = "Air Conditioning & Lighting units",
            timestamp = System.currentTimeMillis() - 86400000L * 3
        ),
        ExpenseEntity(
            category = ExpenseCategory.INTERNET,
            title = "High Speed Fiber Internet + Cloud",
            amount = 2200.0,
            paymentMethod = PaymentMethod.BKASH,
            notes = "Dot Internet 50Mbps corporate link",
            timestamp = System.currentTimeMillis() - 86400000L * 2
        ),
        ExpenseEntity(
            category = ExpenseCategory.PACKAGING,
            title = "Custom Device N Gear Matte Shopping Bags",
            amount = 3500.0,
            paymentMethod = PaymentMethod.CASH,
            notes = "500 pcs premium matte finish bags",
            timestamp = System.currentTimeMillis() - 86400000L * 1
        )
    )
}
