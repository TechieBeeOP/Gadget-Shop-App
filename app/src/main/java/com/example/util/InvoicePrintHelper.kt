package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.model.SaleEntity
import com.example.model.SaleItemEntity
import com.example.model.ShopSettingsEntity
import com.example.ui.components.formatCurrency
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoicePrintHelper {

    /**
     * Native Android Print & Save as PDF.
     * Opens Android System Print Dialog where user can choose "Save as PDF" or print to any printer.
     */
    fun printInvoice(
        activity: Activity,
        sale: SaleEntity,
        items: List<SaleItemEntity>,
        settings: ShopSettingsEntity
    ) {
        val htmlContent = generateInvoiceHtml(sale, items, settings)

        activity.runOnUiThread {
            val webView = WebView(activity)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    if (printManager != null) {
                        val printAdapter = webView.createPrintDocumentAdapter("DeviceNGear_${sale.invoiceNumber}")
                        val printAttributes = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A5)
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                        printManager.print("DeviceNGear_${sale.invoiceNumber}", printAdapter, printAttributes)
                    } else {
                        Toast.makeText(activity, "Printing service unavailable on this device", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        }
    }

    /**
     * Directly generates a PDF file and saves it to the phone's Documents/Downloads directory,
     * then opens it using the default PDF reader.
     */
    fun savePdfToPhone(
        context: Context,
        sale: SaleEntity,
        items: List<SaleItemEntity>,
        settings: ShopSettingsEntity
    ) {
        try {
            val pdfDocument = PdfDocument()
            val pageWidth = 400
            val pageHeight = 650 + (items.size * 45)
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint().apply {
                isAntiAlias = true
                color = Color.BLACK
            }

            var y = 35f

            // Header Wordmark
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 18f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(settings.shopName.ifBlank { "DEVICE N GEAR" }, pageWidth / 2f, y, paint)

            y += 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            val address = settings.address.ifBlank { "Mougachi Bazar, Mohanpur, Rajshahi - 6220" }
            canvas.drawText(address, pageWidth / 2f, y, paint)

            y += 15f
            val phone = settings.phone.ifBlank { "01650005941" }
            canvas.drawText("Mobile / Hotline: $phone", pageWidth / 2f, y, paint)

            y += 15f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            // Invoice Details
            y += 20f
            paint.color = Color.BLACK
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Invoice: ${sale.invoiceNumber}", 20f, y, paint)

            val sdf = SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.getDefault())
            val dateStr = sdf.format(Date(sale.timestamp))
            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            canvas.drawText(dateStr, (pageWidth - 20).toFloat(), y, paint)

            y += 16f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Customer: ${sale.customerName} (${sale.customerPhone.ifBlank { "Cash" }})", 20f, y, paint)

            y += 15f
            canvas.drawText("Served By: ${sale.soldBy}", 20f, y, paint)

            y += 12f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            // Table Header
            y += 18f
            paint.color = Color.BLACK
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 11f
            canvas.drawText("Item / Description", 20f, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("Amount", (pageWidth - 20).toFloat(), y, paint)

            y += 6f
            paint.color = Color.LTGRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            // Items List
            items.forEach { item ->
                y += 18f
                paint.color = Color.BLACK
                paint.textAlign = Paint.Align.LEFT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 11f
                canvas.drawText(item.productName, 20f, y, paint)

                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(formatCurrency(item.totalPrice), (pageWidth - 20).toFloat(), y, paint)

                y += 14f
                paint.textAlign = Paint.Align.LEFT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9f
                paint.color = Color.DKGRAY

                var subDetails = "${item.quantity} x ${formatCurrency(item.unitPrice)}"
                if (item.imeiOrSerial.isNotBlank()) {
                    subDetails += " | IMEI: ${item.imeiOrSerial}"
                }
                val itemWarranty = if (item.warranty.isNotBlank()) item.warranty else "No Warranty"
                subDetails += " | Warranty: $itemWarranty"
                canvas.drawText(subDetails, 20f, y, paint)
            }

            y += 12f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            // Totals
            y += 20f
            paint.color = Color.BLACK
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = 11f
            canvas.drawText("Subtotal:", 140f, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatCurrency(sale.subtotal), (pageWidth - 20).toFloat(), y, paint)

            if (sale.discount > 0) {
                y += 16f
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText("Discount:", 140f, y, paint)
                paint.textAlign = Paint.Align.RIGHT
                paint.color = Color.RED
                canvas.drawText("- ${formatCurrency(sale.discount)}", (pageWidth - 20).toFloat(), y, paint)
                paint.color = Color.BLACK
            }

            y += 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 13f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("NET TOTAL:", 140f, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatCurrency(sale.totalAmount), (pageWidth - 20).toFloat(), y, paint)

            y += 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 11f
            paint.textAlign = Paint.Align.LEFT
            paint.color = 0xFF16A34A.toInt() // green
            canvas.drawText("Paid (${sale.paymentMethod.displayName}):", 140f, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatCurrency(sale.paidAmount), (pageWidth - 20).toFloat(), y, paint)

            if (sale.dueAmount > 0) {
                y += 18f
                paint.color = Color.RED
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText("DUE BALANCE:", 140f, y, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(formatCurrency(sale.dueAmount), (pageWidth - 20).toFloat(), y, paint)
            }

            // Footer Warranty Notice
            y += 30f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            y += 18f
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 9f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.DKGRAY
            canvas.drawText("* Warranty claims require this invoice and intact serial sticker.", pageWidth / 2f, y, paint)

            y += 14f
            canvas.drawText("* Thank you for choosing Device N Gear!", pageWidth / 2f, y, paint)

            pdfDocument.finishPage(page)

            // Save PDF file to cache / external files
            val fileName = "DeviceNGear_${sale.invoiceNumber}.pdf"
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val file = File(dir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            // Open intent with PDF Viewer
            val uri = FileProvider.getUriForFile(
                context,
                "com.aistudio.devicengear.dngapp.fileprovider",
                file
            )
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(viewIntent, "Open Invoice PDF"))
            Toast.makeText(context, "Invoice PDF saved: ${file.name}", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error saving PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Shares invoice PDF + text receipt across apps (WhatsApp, Messenger, Bluetooth Printer, Email).
     */
    fun shareInvoice(
        context: Context,
        sale: SaleEntity,
        items: List<SaleItemEntity>,
        settings: ShopSettingsEntity
    ) {
        try {
            // Generate PDF first
            val pdfDocument = PdfDocument()
            val pageWidth = 400
            val pageHeight = 650 + (items.size * 45)
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = Paint().apply {
                isAntiAlias = true
                color = Color.BLACK
            }

            var y = 35f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 18f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(settings.shopName.ifBlank { "DEVICE N GEAR" }, pageWidth / 2f, y, paint)

            y += 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            canvas.drawText(settings.address.ifBlank { "Mougachi Bazar, Mohanpur, Rajshahi - 6220" }, pageWidth / 2f, y, paint)

            y += 15f
            canvas.drawText("Mobile / Hotline: ${settings.phone.ifBlank { "01650005941" }}", pageWidth / 2f, y, paint)

            y += 15f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            y += 20f
            paint.color = Color.BLACK
            paint.textAlign = Paint.Align.LEFT
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Invoice: ${sale.invoiceNumber}", 20f, y, paint)

            val sdf = SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.getDefault())
            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 10f
            canvas.drawText(sdf.format(Date(sale.timestamp)), (pageWidth - 20).toFloat(), y, paint)

            y += 16f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Customer: ${sale.customerName}", 20f, y, paint)

            y += 14f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            items.forEach { item ->
                y += 18f
                paint.color = Color.BLACK
                paint.textAlign = Paint.Align.LEFT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 11f
                canvas.drawText(item.productName, 20f, y, paint)

                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(formatCurrency(item.totalPrice), (pageWidth - 20).toFloat(), y, paint)

                y += 14f
                paint.textAlign = Paint.Align.LEFT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9f
                paint.color = Color.DKGRAY
                var sub = "${item.quantity} x ${formatCurrency(item.unitPrice)}"
                if (item.imeiOrSerial.isNotBlank()) sub += " | IMEI: ${item.imeiOrSerial}"
                val itemWarranty = if (item.warranty.isNotBlank()) item.warranty else "No Warranty"
                sub += " | Warranty: $itemWarranty"
                canvas.drawText(sub, 20f, y, paint)
            }

            y += 14f
            paint.color = Color.GRAY
            canvas.drawLine(20f, y, (pageWidth - 20).toFloat(), y, paint)

            y += 18f
            paint.color = Color.BLACK
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 13f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("NET TOTAL:", 140f, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatCurrency(sale.totalAmount), (pageWidth - 20).toFloat(), y, paint)

            y += 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 11f
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("Paid (${sale.paymentMethod.displayName}):", 140f, y, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatCurrency(sale.paidAmount), (pageWidth - 20).toFloat(), y, paint)

            if (sale.dueAmount > 0) {
                y += 18f
                paint.color = Color.RED
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textAlign = Paint.Align.LEFT
                canvas.drawText("DUE:", 140f, y, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(formatCurrency(sale.dueAmount), (pageWidth - 20).toFloat(), y, paint)
            }

            pdfDocument.finishPage(page)

            val fileName = "Invoice_${sale.invoiceNumber}.pdf"
            val file = File(context.cacheDir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            outputStream.flush()
            outputStream.close()
            pdfDocument.close()

            val uri = FileProvider.getUriForFile(
                context,
                "com.aistudio.devicengear.dngapp.fileprovider",
                file
            )

            val shareSummary = buildString {
                appendLine("📄 INVOICE: ${sale.invoiceNumber}")
                appendLine("🏪 ${settings.shopName.ifBlank { "DEVICE N GEAR" }}")
                appendLine("📍 ${settings.address.ifBlank { "Mougachi Bazar, Mohanpur, Rajshahi - 6220" }}")
                appendLine("📞 ${settings.phone.ifBlank { "01650005941" }}")
                appendLine("--------------------------")
                appendLine("Customer: ${sale.customerName}")
                items.forEach {
                    val w = if (it.warranty.isNotBlank()) it.warranty else "No Warranty"
                    appendLine("• ${it.productName} (${it.quantity}x) - ${formatCurrency(it.totalPrice)} [Warranty: $w]")
                }
                appendLine("--------------------------")
                appendLine("TOTAL: ${formatCurrency(sale.totalAmount)}")
                appendLine("PAID: ${formatCurrency(sale.paidAmount)}")
                if (sale.dueAmount > 0) {
                    appendLine("DUE: ${formatCurrency(sale.dueAmount)}")
                }
            }

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Invoice ${sale.invoiceNumber} - Device N Gear")
                putExtra(Intent.EXTRA_TEXT, shareSummary)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Invoice via..."))

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error sharing invoice: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateInvoiceHtml(
        sale: SaleEntity,
        items: List<SaleItemEntity>,
        settings: ShopSettingsEntity
    ): String {
        val sdf = SimpleDateFormat("dd-MMM-yyyy hh:mm a", Locale.getDefault())
        val dateStr = sdf.format(Date(sale.timestamp))
        val address = settings.address.ifBlank { "Mougachi Bazar, Mohanpur, Rajshahi - 6220" }
        val phone = settings.phone.ifBlank { "01650005941" }
        val shopName = settings.shopName.ifBlank { "DEVICE N GEAR" }

        val itemsHtml = items.joinToString("\n") { item ->
            val imeiHtml = if (item.imeiOrSerial.isNotBlank()) "<div class='sub'>IMEI: ${item.imeiOrSerial}</div>" else ""
            val warrantyHtml = "<div class='warranty'>Warranty: ${item.warranty.ifBlank { "No Warranty" }}</div>"
            """
            <tr>
                <td style="text-align: left; padding: 6px 0;">
                    <strong>${item.productName}</strong>
                    <div class='sub'>${item.quantity} x ${formatCurrency(item.unitPrice)}</div>
                    $imeiHtml
                    $warrantyHtml
                </td>
                <td style="text-align: right; vertical-align: top; padding: 6px 0;">
                    <strong>${formatCurrency(item.totalPrice)}</strong>
                </td>
            </tr>
            """.trimIndent()
        }

        val discountHtml = if (sale.discount > 0) {
            """
            <tr>
                <td style="text-align: left; color: #dc2626;">Discount:</td>
                <td style="text-align: right; color: #dc2626;">- ${formatCurrency(sale.discount)}</td>
            </tr>
            """.trimIndent()
        } else ""

        val dueHtml = if (sale.dueAmount > 0) {
            """
            <tr style="color: #dc2626; font-weight: bold;">
                <td style="text-align: left;">DUE BALANCE:</td>
                <td style="text-align: right;">${formatCurrency(sale.dueAmount)}</td>
            </tr>
            """.trimIndent()
        } else ""

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <style>
                body {
                    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                    margin: 0;
                    padding: 16px;
                    color: #111827;
                    font-size: 13px;
                    max-width: 480px;
                    margin: 0 auto;
                }
                .header { text-align: center; margin-bottom: 12px; }
                .title { font-size: 20px; font-weight: 800; letter-spacing: 1px; color: #6D28D9; margin-bottom: 4px; }
                .meta { font-size: 11px; color: #4B5563; line-height: 1.4; }
                .divider { border-top: 1px dashed #9CA3AF; margin: 10px 0; }
                .info-row { display: flex; justify-content: space-between; font-size: 12px; margin-bottom: 4px; }
                table { width: 100%; border-collapse: collapse; margin: 8px 0; }
                .sub { font-size: 11px; color: #6B7280; }
                .warranty { font-size: 10px; color: #059669; font-weight: 600; }
                .totals-table td { padding: 3px 0; font-size: 12px; }
                .net-total td { font-size: 16px; font-weight: 800; padding: 6px 0; border-top: 1px solid #111; border-bottom: 1px solid #111; }
                .footer { text-align: center; font-size: 11px; color: #6B7280; margin-top: 16px; line-height: 1.5; }
            </style>
        </head>
        <body>
            <div class="header">
                <div class="title">$shopName</div>
                <div class="meta">$address</div>
                <div class="meta">Hotline: $phone</div>
            </div>
            <div class="divider"></div>
            <div class="info-row">
                <span><strong>Invoice:</strong> ${sale.invoiceNumber}</span>
                <span>$dateStr</span>
            </div>
            <div class="info-row">
                <span><strong>Customer:</strong> ${sale.customerName}</span>
                <span>${sale.customerPhone}</span>
            </div>
            <div class="info-row">
                <span><strong>Cashier:</strong> ${sale.soldBy}</span>
            </div>
            <div class="divider"></div>
            <table>
                $itemsHtml
            </table>
            <div class="divider"></div>
            <table class="totals-table">
                <tr>
                    <td style="text-align: left;">Subtotal:</td>
                    <td style="text-align: right;">${formatCurrency(sale.subtotal)}</td>
                </tr>
                $discountHtml
                <tr class="net-total">
                    <td style="text-align: left;">NET TOTAL:</td>
                    <td style="text-align: right;">${formatCurrency(sale.totalAmount)}</td>
                </tr>
                <tr style="color: #16a34a; font-weight: 600;">
                    <td style="text-align: left;">Paid (${sale.paymentMethod.displayName}):</td>
                    <td style="text-align: right;">${formatCurrency(sale.paidAmount)}</td>
                </tr>
                $dueHtml
            </table>
            <div class="divider"></div>
            <div class="footer">
                <div>* Warranty claims require this invoice and intact serial tag.</div>
                <div>* Thank you for choosing Device N Gear!</div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }
}
