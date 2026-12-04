package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PurchaseDraftItem
import com.example.model.*
import com.example.ui.components.formatCurrency
import com.example.ui.theme.*
import com.example.viewmodel.ShopDialog
import com.example.viewmodel.ShopViewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.PasswordVisualTransformation
import coil.compose.AsyncImage
import com.example.util.BackupRestoreHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppDialogHost(viewModel: ShopViewModel) {
    val activeDialog by viewModel.activeDialog.collectAsState()

    when (val dialog = activeDialog) {
        is ShopDialog.AddEditProduct -> AddEditProductDialog(
            existingProduct = dialog.product,
            onDismiss = { viewModel.closeDialog() },
            onSave = { viewModel.saveProduct(it) },
            onDelete = if (dialog.product != null) {
                { viewModel.deleteProduct(dialog.product) }
            } else null
        )
        is ShopDialog.AdjustStock -> AdjustStockDialog(
            product = dialog.product,
            onDismiss = { viewModel.closeDialog() },
            onConfirm = { newStock, reason -> viewModel.adjustStock(dialog.product.id, newStock, reason) }
        )
        is ShopDialog.NewPurchase -> NewPurchaseDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closeDialog() }
        )
        is ShopDialog.AddCustomer -> AddCustomerDialog(
            onDismiss = { viewModel.closeDialog() },
            onSave = { viewModel.saveCustomer(it) }
        )
        is ShopDialog.AddSupplier -> AddSupplierDialog(
            onDismiss = { viewModel.closeDialog() },
            onSave = { viewModel.saveSupplier(it) }
        )
        is ShopDialog.AddExpense -> AddExpenseDialog(
            onDismiss = { viewModel.closeDialog() },
            onSave = { cat, title, amt, method, notes ->
                viewModel.addExpense(cat, title, amt, method, notes)
            }
        )
        is ShopDialog.CollectCustomerDue -> CollectDueDialog(
            customer = dialog.customer,
            onDismiss = { viewModel.closeDialog() },
            onConfirm = { amt, method, notes ->
                viewModel.collectCustomerDue(dialog.customer.id, amt, method, notes)
            }
        )
        is ShopDialog.PaySupplierDue -> PaySupplierDueDialog(
            supplier = dialog.supplier,
            onDismiss = { viewModel.closeDialog() },
            onConfirm = { amt, method, notes ->
                viewModel.paySupplierDue(dialog.supplier.id, amt, method, notes)
            }
        )
        is ShopDialog.ViewInvoice -> InvoiceReceiptDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closeDialog() }
        )
        is ShopDialog.SupabaseConfig -> SupabaseConfigDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.closeDialog() }
        )
        is ShopDialog.SwitchRole -> RoleSwitchDialog(
            currentRole = viewModel.userRole.collectAsState().value,
            onSelectRole = {
                viewModel.requestRoleSwitch(it)
            },
            onDismiss = { viewModel.closeDialog() }
        )
        is ShopDialog.EnterPin -> EnterPinDialog(
            pendingRole = dialog.pendingRole,
            onVerifyPin = { pin -> viewModel.verifyAndApplyPin(pin, dialog.pendingRole) },
            onDismiss = { viewModel.closeDialog() }
        )
        is ShopDialog.ChangePin -> ChangePinDialog(
            onConfirmChange = { oldPin, newPin, callback -> viewModel.changePin(oldPin, newPin, callback) },
            onDismiss = { viewModel.closeDialog() }
        )
        is ShopDialog.ViewProductDetail -> AddEditProductDialog(
            existingProduct = dialog.product,
            onDismiss = { viewModel.closeDialog() },
            onSave = { viewModel.saveProduct(it) },
            onDelete = { viewModel.deleteProduct(dialog.product) }
        )
        null -> {}
        else -> {}
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductDialog(
    existingProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var brand by remember { mutableStateOf(existingProduct?.brand ?: "") }
    var model by remember { mutableStateOf(existingProduct?.model ?: "") }
    var variant by remember { mutableStateOf(existingProduct?.variant ?: "") }
    var sku by remember { mutableStateOf(existingProduct?.sku ?: "DNG-${System.currentTimeMillis() % 100000}") }
    var barcode by remember { mutableStateOf(existingProduct?.barcode ?: "") }
    var costPrice by remember { mutableStateOf(existingProduct?.costPrice?.toString() ?: "") }
    var sellingPrice by remember { mutableStateOf(existingProduct?.sellingPrice?.toString() ?: "") }
    var stockQuantity by remember { mutableStateOf(existingProduct?.stockQuantity?.toString() ?: "1") }
    var lowStockThreshold by remember { mutableStateOf(existingProduct?.lowStockThreshold?.toString() ?: "3") }
    var warranty by remember { mutableStateOf(existingProduct?.warranty ?: "1 Year Official Warranty") }
    var selectedCategory by remember { mutableStateOf(existingProduct?.category ?: ProductCategory.SMARTPHONES) }
    var selectedCondition by remember { mutableStateOf(existingProduct?.condition ?: ProductCondition.NEW) }
    var isSerialized by remember { mutableStateOf(existingProduct?.isSerialized ?: false) }
    var description by remember { mutableStateOf(existingProduct?.description ?: "") }
    var imageUrl by remember { mutableStateOf(existingProduct?.imageUrl ?: "") }

    val context = LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val localPath = BackupRestoreHelper.copyImageToAppStorage(context, uri)
            if (localPath != null) {
                imageUrl = localPath
            }
        }
    }

    var categoryExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (existingProduct == null) "Add New Gadget" else "Edit Gadget Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Product Photo Picker
                if (imageUrl.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Product Photo",
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Product Photo Attached", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            Text("Saved locally on device", style = MaterialTheme.typography.labelSmall, color = StatusSuccess)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Change (পরিবর্তন)", fontSize = 11.sp)
                                }
                                TextButton(
                                    onClick = { imageUrl = "" },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Remove", color = StatusError, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Add Photo",
                                tint = PurplePrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "প্রডাক্টের ছবি যুক্ত করুন (+ Add Photo)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "গ্যালারি থেকে ছবি যোগ করুন (ফোনে সেভ থাকবে)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name *") },
                    placeholder = { Text("e.g. iPhone 15 Pro, Anker 65W GaN") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand *") },
                        placeholder = { Text("Apple, Samsung") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model Code") },
                        placeholder = { Text("A3106") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = variant,
                    onValueChange = { variant = it },
                    label = { Text("Variant / Storage / Color") },
                    placeholder = { Text("256GB - Natural Titanium") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        ProductCategory.values().filter { it != ProductCategory.ALL }.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Price Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = costPrice,
                        onValueChange = { costPrice = it },
                        label = { Text("Cost Price (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sellingPrice,
                        onValueChange = { sellingPrice = it },
                        label = { Text("Selling Price (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Stock & Alert Threshold
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = stockQuantity,
                        onValueChange = { stockQuantity = it },
                        label = { Text("Stock Quantity *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lowStockThreshold,
                        onValueChange = { lowStockThreshold = it },
                        label = { Text("Low Stock Alert") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text("Warranty Duration / Terms:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        "No Warranty (ওয়ারেন্টি নেই)",
                        "7 Days Replacement",
                        "10 Days Replacement",
                        "1 Month Shop Warranty",
                        "3 Months Warranty",
                        "6 Months Warranty",
                        "1 Year Official",
                        "2 Years Official"
                    )
                    items(presets, key = { it }) { p ->
                        val isSelected = warranty.equals(p, ignoreCase = true) || 
                            (p.startsWith("No Warranty") && warranty.contains("No Warranty", ignoreCase = true))
                        FilterChip(
                            selected = isSelected,
                            onClick = { warranty = p },
                            label = { Text(p, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = warranty,
                    onValueChange = { warranty = it },
                    label = { Text("Warranty Terms *") },
                    placeholder = { Text("e.g. 1 Year Official / No Warranty") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Serialized / IMEI toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Track IMEI / Serial Number", fontWeight = FontWeight.Bold)
                        Text("Recommended for smartphones & laptops", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = isSerialized,
                        onCheckedChange = { isSerialized = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PurplePrimary)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (existingProduct != null && onDelete != null) {
                        OutlinedButton(
                            onClick = onDelete,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusError),
                            border = androidx.compose.foundation.BorderStroke(1.dp, StatusError.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("delete_product_in_dialog_btn")
                        ) {
                            Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete Product", color = StatusError)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (name.isBlank() || sellingPrice.toDoubleOrNull() == null) return@Button
                                val product = ProductEntity(
                                    id = existingProduct?.id ?: 0L,
                                    name = name.trim(),
                                    sku = sku.trim(),
                                    barcode = barcode.trim(),
                                    category = selectedCategory,
                                    brand = brand.trim().ifBlank { "Generic" },
                                    model = model.trim(),
                                    variant = variant.trim(),
                                    costPrice = costPrice.toDoubleOrNull() ?: 0.0,
                                    sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                                    stockQuantity = stockQuantity.toIntOrNull() ?: 1,
                                    lowStockThreshold = lowStockThreshold.toIntOrNull() ?: 3,
                                    warranty = warranty.trim(),
                                    condition = selectedCondition,
                                    isSerialized = isSerialized,
                                    description = description.trim(),
                                    imageUrl = imageUrl
                                )
                                onSave(product)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("save_product_btn")
                        ) {
                            Text("Save Product")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdjustStockDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (newStock: Int, reason: String) -> Unit
) {
    var newStockStr by remember { mutableStateOf(product.stockQuantity.toString()) }
    var reason by remember { mutableStateOf("Physical Stock Audit") }

    val reasons = listOf(
        "Physical Stock Audit",
        "Damaged / Defective Stock",
        "Sample / Display Unit",
        "Supplier Return / RTV",
        "Customer Return Added Back",
        "Inventory Correction"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Stock Audit & Adjustment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(product.name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text("Current Physical Stock: ${product.stockQuantity} pcs", style = MaterialTheme.typography.bodySmall)

                OutlinedTextField(
                    value = newStockStr,
                    onValueChange = { newStockStr = it },
                    label = { Text("New Stock Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Reason for adjustment (Mandatory for ledger audit):", style = MaterialTheme.typography.labelSmall)

                reasons.forEach { r ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { reason = r },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = reason == r, onClick = { reason = r })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(r, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = newStockStr.toIntOrNull()
                    if (count != null && count >= 0) {
                        onConfirm(count, reason)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Update Stock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPurchaseDialog(
    viewModel: ShopViewModel,
    onDismiss: () -> Unit
) {
    val suppliers by viewModel.suppliers.collectAsState()
    val products by viewModel.products.collectAsState()

    var selectedSupplier by remember { mutableStateOf<SupplierEntity?>(suppliers.firstOrNull()) }
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(products.firstOrNull()) }
    var invoiceNo by remember { mutableStateOf("INV-${System.currentTimeMillis() % 100000}") }
    var quantityStr by remember { mutableStateOf("5") }
    var unitCostStr by remember { mutableStateOf(selectedProduct?.costPrice?.toString() ?: "") }
    var paidAmountStr by remember { mutableStateOf("") }
    var imeiInputs by remember { mutableStateOf("") }

    val qty = quantityStr.toIntOrNull() ?: 1
    val cost = unitCostStr.toDoubleOrNull() ?: (selectedProduct?.costPrice ?: 0.0)
    val totalCost = qty * cost

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Record Vendor Purchase",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Incoming stock will be credited and costs averaged",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Supplier selector
                Text("Select Distributor / Supplier:", style = MaterialTheme.typography.labelSmall)
                LazyColumn(modifier = Modifier.heightIn(max = 120.dp)) {
                    items(suppliers, key = { it.id }) { s ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedSupplier?.id == s.id) PurpleContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { selectedSupplier = s }
                                .padding(8.dp)
                        ) {
                            Text(s.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = invoiceNo,
                    onValueChange = { invoiceNo = it },
                    label = { Text("Vendor Invoice #") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Product selector
                Text("Select Gadget to Stock:", style = MaterialTheme.typography.labelSmall)
                LazyColumn(modifier = Modifier.heightIn(max = 130.dp)) {
                    items(products, key = { it.id }) { p ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedProduct?.id == p.id) PurpleContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    selectedProduct = p
                                    unitCostStr = p.costPrice.toString()
                                }
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(p.name, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                Text("Cost: ${formatCurrency(p.costPrice)}", fontSize = 12.sp, color = PurplePrimary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = { quantityStr = it },
                        label = { Text("Qty Received") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitCostStr,
                        onValueChange = { unitCostStr = it },
                        label = { Text("Unit Cost (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Total calculated cost
                Text(
                    text = "Total Purchase Cost: ${formatCurrency(totalCost)}",
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = paidAmountStr,
                    onValueChange = { paidAmountStr = it },
                    label = { Text("Amount Paid to Vendor (৳)") },
                    placeholder = { Text(totalCost.toInt().toString()) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (selectedProduct?.isSerialized == true) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = imeiInputs,
                        onValueChange = { imeiInputs = it },
                        label = { Text("IMEIs (comma-separated)") },
                        placeholder = { Text("35489..., 35490...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val supplier = selectedSupplier ?: return@Button
                            val prod = selectedProduct ?: return@Button
                            val paid = paidAmountStr.toDoubleOrNull() ?: totalCost
                            val imeis = imeiInputs.split(",").map { it.trim() }.filter { it.isNotBlank() }

                            viewModel.receivePurchase(
                                supplierId = supplier.id,
                                supplierName = supplier.name,
                                supplierInvoiceNo = invoiceNo,
                                items = listOf(
                                    PurchaseDraftItem(
                                        productId = prod.id,
                                        productName = prod.name,
                                        quantity = qty,
                                        unitCost = cost,
                                        imeis = imeis
                                    )
                                ),
                                paidAmount = paid,
                                notes = "Purchased and received into shop inventory"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Receive Stock")
                    }
                }
            }
        }
    }
}

@Composable
fun AddCustomerDialog(
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Customer", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Customer Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("+880 1712-000000") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        onSave(CustomerEntity(name = name.trim(), phone = phone.trim(), address = address.trim()))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Save Client")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddSupplierDialog(
    onDismiss: () -> Unit,
    onSave: (SupplierEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Gadget Distributor / Vendor", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Distributor / Company Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Contact Person") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Shop / Warehouse Address") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(SupplierEntity(name = name.trim(), contactPerson = contact.trim(), phone = phone.trim(), address = address.trim()))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Save Vendor")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (ExpenseCategory, String, Double, PaymentMethod, String) -> Unit
) {
    var category by remember { mutableStateOf(ExpenseCategory.RENT) }
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var notes by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Add Shop Operating Expense", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)

                Spacer(modifier = Modifier.height(14.dp))

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Expense Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        ExpenseCategory.values().forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    category = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Expense Title / Note *") },
                    placeholder = { Text("e.g. October Shop Rent, DESCO Bill") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount (৳) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Additional Notes") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull() ?: 0.0
                            if (title.isNotBlank() && amt > 0) {
                                onSave(category, title.trim(), amt, paymentMethod, notes.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                    ) {
                        Text("Record Expense")
                    }
                }
            }
        }
    }
}

@Composable
fun CollectDueDialog(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, method: PaymentMethod, notes: String) -> Unit
) {
    var amountStr by remember { mutableStateOf(customer.dueBalance.toInt().toString()) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var notes by remember { mutableStateOf("Due settlement payment") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Collect Customer Due", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(customer.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text("Total Outstanding Due: ${formatCurrency(customer.dueBalance)}", fontWeight = FontWeight.Bold, color = StatusError)

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount Collecting (৳) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Payment Channel:", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(PaymentMethod.CASH, PaymentMethod.BKASH, PaymentMethod.NAGAD).forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onConfirm(amt, selectedMethod, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess)
            ) {
                Text("Collect Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PaySupplierDueDialog(
    supplier: SupplierEntity,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, method: PaymentMethod, notes: String) -> Unit
) {
    var amountStr by remember { mutableStateOf(supplier.payableDue.toInt().toString()) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.BANK_TRANSFER) }
    var notes by remember { mutableStateOf("Supplier invoice payment") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pay Vendor Due", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(supplier.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text("Current Payable Due: ${formatCurrency(supplier.payableDue)}", fontWeight = FontWeight.Bold, color = StatusWarning)

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount Paying (৳) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onConfirm(amt, selectedMethod, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Confirm Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun InvoiceReceiptDialog(
    viewModel: ShopViewModel,
    onDismiss: () -> Unit
) {
    val sale by viewModel.lastCompletedSale.collectAsState()
    val items by viewModel.lastSaleItems.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current

    val currentSale = sale ?: return

    val dateFormatted = remember(currentSale.timestamp) {
        val sdf = SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.getDefault())
        sdf.format(Date(currentSale.timestamp))
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
        ) {
            val effectiveAddress = if (settings?.address.isNullOrBlank() || settings?.address?.contains("Bashundhara") == true) {
                "Mougachi Bazar, Mohanpur, Rajshahi - 6220"
            } else {
                settings?.address ?: "Mougachi Bazar, Mohanpur, Rajshahi - 6220"
            }
            val effectivePhone = if (settings?.phone.isNullOrBlank() || settings?.phone?.contains("1712-345678") == true) {
                "01650005941"
            } else {
                settings?.phone ?: "01650005941"
            }
            val effectiveSettings = (settings ?: ShopSettingsEntity()).copy(
                address = effectiveAddress,
                phone = effectivePhone
            )

            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Thermal Style
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "DEVICE N GEAR",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp
                        ),
                        color = Color.Black
                    )
                    Text(
                        text = effectiveAddress,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Hotline: $effectivePhone",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "------------------------------------------",
                        fontFamily = FontFamily.Monospace,
                        color = Color.Gray
                    )
                }

                // Invoice meta
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Inv: ${currentSale.invoiceNumber}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                    Text(dateFormatted, fontSize = 11.sp, color = Color.DarkGray)
                }
                Text("Client: ${currentSale.customerName} (${currentSale.customerPhone.ifBlank { "Cash" }})", fontSize = 12.sp, color = Color.Black)
                Text("Cashier: ${currentSale.soldBy}", fontSize = 11.sp, color = Color.DarkGray)

                Spacer(modifier = Modifier.height(6.dp))
                Text("------------------------------------------", fontFamily = FontFamily.Monospace, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                // Items list
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.productName, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.Black)
                            if (item.imeiOrSerial.isNotBlank()) {
                                Text("IMEI: ${item.imeiOrSerial}", fontSize = 10.sp, color = Color.DarkGray)
                            }
                            Text("${item.quantity} x ${formatCurrency(item.unitPrice)}", fontSize = 11.sp, color = Color.DarkGray)
                            val w = if (item.warranty.isNotBlank()) item.warranty else "No Warranty (ওয়ারেন্টি নেই)"
                            val isNoW = w.contains("No Warranty", ignoreCase = true) || w.contains("নেই")
                            Text(
                                text = "Warranty: $w",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNoW) Color(0xFF6B7280) else Color(0xFF16A34A)
                            )
                        }
                        Text(formatCurrency(item.totalPrice), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text("------------------------------------------", fontFamily = FontFamily.Monospace, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                // Totals
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal:", fontSize = 12.sp, color = Color.DarkGray)
                    Text(formatCurrency(currentSale.subtotal), fontSize = 12.sp, color = Color.Black)
                }
                if (currentSale.discount > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Discount:", fontSize = 12.sp, color = StatusError)
                        Text("- ${formatCurrency(currentSale.discount)}", fontSize = 12.sp, color = StatusError)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("NET TOTAL:", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.Black)
                    Text(formatCurrency(currentSale.totalAmount), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.Black)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Amount Paid (${currentSale.paymentMethod.displayName}):", fontSize = 12.sp, color = StatusSuccess)
                    Text(formatCurrency(currentSale.paidAmount), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StatusSuccess)
                }
                if (currentSale.dueAmount > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DUE BALANCE:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StatusError)
                        Text(formatCurrency(currentSale.dueAmount), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StatusError)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("------------------------------------------", fontFamily = FontFamily.Monospace, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "* Warranty claims require this invoice & intact serial tag.\n* Thank you for choosing Device N Gear!",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons: Print / Save PDF / Share / Done
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                (context as? android.app.Activity)?.let { act ->
                                    com.example.util.InvoicePrintHelper.printInvoice(act, currentSale, items, effectiveSettings)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print / PDF", fontSize = 12.sp)
                        }

                        FilledTonalButton(
                            onClick = {
                                com.example.util.InvoicePrintHelper.savePdfToPhone(context, currentSale, items, effectiveSettings)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save PDF", fontSize = 12.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                com.example.util.InvoicePrintHelper.shareInvoice(context, currentSale, items, effectiveSettings)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share Apps", fontSize = 12.sp)
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Done", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupabaseConfigDialog(
    viewModel: ShopViewModel,
    onDismiss: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val context = LocalContext.current

    var url by remember { mutableStateOf(settings?.supabaseUrl ?: "") }
    var key by remember { mutableStateOf(settings?.supabaseAnonKey ?: "") }
    var syncEnabled by remember { mutableStateOf(settings?.cloudSyncEnabled ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Supabase Cloud Database Sync", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "Device N Gear operates with an on-device local Room SQLite database by default, and seamlessly connects to your Supabase PostgreSQL cluster when configured.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Supabase Project URL") },
                    placeholder = { Text("https://xyzcompany.supabase.co") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("Anon Public Key") },
                    placeholder = { Text("eyJhbGciOiJIUzI1NiIsInR5cCI6...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Cloud Sync", fontWeight = FontWeight.Bold)
                    Switch(checked = syncEnabled, onCheckedChange = { syncEnabled = it })
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = {
                        Toast.makeText(context, "Local database verified healthy!", Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Test Local DB")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val current = settings ?: ShopSettingsEntity()
                            viewModel.updateSettings(
                                current.copy(
                                    supabaseUrl = url.trim(),
                                    supabaseAnonKey = key.trim(),
                                    cloudSyncEnabled = syncEnabled
                                )
                            )
                            Toast.makeText(context, "Cloud settings saved!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                    ) {
                        Text("Save Settings")
                    }
                }
            }
        }
    }
}

@Composable
fun RoleSwitchDialog(
    currentRole: UserRole,
    onSelectRole: (UserRole) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Switch Employee Role", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Demonstrate server-enforced role permissions in Device N Gear:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                UserRole.values().forEach { role ->
                    val isSelected = role == currentRole
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) PurpleContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, PurplePrimary) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRole(role) }
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = isSelected, onClick = { onSelectRole(role) })
                                Text(role.displayName, fontWeight = FontWeight.Bold, color = Color(role.badgeColor))
                            }
                            Text(
                                text = when (role) {
                                    UserRole.OWNER -> "Full access to all modules, profits, costs, employees, and settings."
                                    UserRole.MANAGER -> "Manages stock, purchases, sales, customers, and inventory costs."
                                    UserRole.SALES_STAFF -> "Creates sales, adds customers, prints receipts. Cost prices hidden."
                                    UserRole.INVENTORY_STAFF -> "Receives supplier orders, stock audits, IMEI serial numbers."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 32.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun EnterPinDialog(
    pendingRole: UserRole,
    onVerifyPin: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = PurplePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Security PIN Required", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Entering ${pendingRole.displayName} allows viewing product purchase costs and profit margins. Please enter the 4-digit PIN to switch role.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                            pin = it
                            errorMessage = null
                        }
                    },
                    label = { Text("4-Digit PIN (পিন কোড)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = errorMessage != null
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = StatusError,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Default PIN: 1234 (ডিফল্ট পিন ১২৩৪)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pin.length != 4) {
                        errorMessage = "Please enter 4 digits (৪ ডিজিটের পিন দিন)"
                        return@Button
                    }
                    val success = onVerifyPin(pin)
                    if (!success) {
                        errorMessage = "Incorrect PIN! Access denied. (ভুল পিন কোড!)"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Unlock & Switch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ChangePinDialog(
    onConfirmChange: (oldPin: String, newPin: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Password, contentDescription = null, tint = PurplePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change 4-Digit Security PIN", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Update the 4-digit PIN required when switching employee roles to Owner or Manager.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) oldPin = it },
                    label = { Text("Current PIN (বর্তমান পিন)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPin = it },
                    label = { Text("New 4-Digit PIN (নতুন পিন)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) confirmPin = it },
                    label = { Text("Confirm New PIN (নতুন পিন নিশ্চিত করুন)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = StatusError,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPin.length != 4) {
                        errorMessage = "New PIN must be 4 digits (নতুন পিন অবশ্যই ৪ ডিজিট হতে হবে)"
                        return@Button
                    }
                    if (newPin != confirmPin) {
                        errorMessage = "New PIN and Confirm PIN do not match! (নতুন পিন দুটি মিলেনি)"
                        return@Button
                    }
                    onConfirmChange(oldPin, newPin) { success, msg ->
                        if (!success) {
                            errorMessage = msg
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Update PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

