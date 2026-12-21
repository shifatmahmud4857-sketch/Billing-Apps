package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.DateUtils
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in points
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN = 32f

    fun generateReportPdf(
        context: Context,
        title: String,
        subtitle: String,
        bills: List<BillEntity>,
        outputFileName: String
    ): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, outputFileName)

        val pdfDocument = PdfDocument()
        val totalCollection = bills.sumOf { it.currentBillAmount }
        val handedOverTotal = bills.filter { it.officeHandover }.sumOf { it.currentBillAmount }
        val outstandingTotal = totalCollection - handedOverTotal

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B2545") }
        val lightBlueBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8F1FD") }
        val rowAltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F8FC") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BAE6FD")
            textSize = 10f
        }
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2545")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 8.5f
        }
        val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B2545")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val tdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 8f
        }
        val greenText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#059669")
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val amberText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D97706")
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8f
        }

        // Column X positions inside width 595 - 64 = 531
        val colX = floatArrayOf(MARGIN + 4, MARGIN + 56, MARGIN + 150, MARGIN + 258, MARGIN + 312, MARGIN + 368, MARGIN + 440)
        val colHeaders = arrayOf("ID", "Customer Name", "Address", "Amount", "Prev Pay", "Date", "Handover")

        var pageNumber = 1
        val rowsPerFirstPage = 24
        val rowsPerNextPage = 34
        var billIdx = 0

        do {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            var y = MARGIN

            if (pageNumber == 1) {
                // Header Banner
                val bannerRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 76f)
                canvas.drawRoundRect(bannerRect, 10f, 10f, navyPaint)
                canvas.drawText(AppConstants.APP_NAME, MARGIN + 16f, y + 28f, titlePaint)
                canvas.drawText(title, MARGIN + 16f, y + 46f, headerSubPaint)
                canvas.drawText(subtitle, MARGIN + 16f, y + 60f, headerSubPaint)

                // Right-aligned Developer Info
                val devText = "Shifat Mahmud"
                val devLoc = "Banskhali, Chittagong"
                val devPhone = AppConstants.DEVELOPER_PHONE
                val rightX = PAGE_WIDTH - MARGIN - 16f
                headerSubPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText(devText, rightX, y + 28f, headerSubPaint)
                canvas.drawText(devLoc, rightX, y + 44f, headerSubPaint)
                canvas.drawText("Mob: $devPhone", rightX, y + 60f, headerSubPaint)
                headerSubPaint.textAlign = Paint.Align.LEFT

                y += 92f

                // Summary KPI Boxes (4 cards across)
                val gap = 8f
                val cardW = (PAGE_WIDTH - 2 * MARGIN - 3 * gap) / 4f
                val cardH = 48f
                val kpis = listOf(
                    "Total Collection" to "$totalCollection Tk",
                    "Total Bills" to "${bills.size}",
                    "Office Handover" to "$handedOverTotal Tk",
                    "Outstanding" to "$outstandingTotal Tk"
                )
                kpis.forEachIndexed { idx, (label, value) ->
                    val left = MARGIN + idx * (cardW + gap)
                    val rect = RectF(left, y, left + cardW, y + cardH)
                    canvas.drawRoundRect(rect, 8f, 8f, lightBlueBg)
                    canvas.drawRoundRect(rect, 8f, 8f, borderPaint)
                    canvas.drawText(label, left + 8f, y + 17f, kpiLabelPaint)
                    canvas.drawText(value, left + 8f, y + 36f, kpiValuePaint)
                }

                y += cardH + 18f
                canvas.drawText("Bill Collection Details", MARGIN, y, sectionTitlePaint)
                y += 10f
            } else {
                canvas.drawText("${AppConstants.APP_NAME} — $title (Cont.)", MARGIN, y + 12f, sectionTitlePaint)
                y += 22f
            }

            // Table Header
            val tableHeaderRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 22f)
            canvas.drawRect(tableHeaderRect, navyPaint)
            for (c in colHeaders.indices) {
                canvas.drawText(colHeaders[c], colX[c], y + 14f, thPaint)
            }
            y += 22f

            val maxRows = if (pageNumber == 1) rowsPerFirstPage else rowsPerNextPage
            var drawnRows = 0
            while (billIdx < bills.size && drawnRows < maxRows) {
                val bill = bills[billIdx]
                val rowH = 20f
                if (drawnRows % 2 == 1) {
                    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, rowAltPaint)
                }
                canvas.drawLine(MARGIN, y + rowH, PAGE_WIDTH - MARGIN, y + rowH, borderPaint)

                canvas.drawText(bill.customerId.take(10), colX[0], y + 13f, tdPaint)
                canvas.drawText(bill.customerName.take(18), colX[1], y + 13f, tdPaint)
                canvas.drawText(bill.customerAddress.take(20), colX[2], y + 13f, tdPaint)
                canvas.drawText("${bill.currentBillAmount} Tk", colX[3], y + 13f, tdPaint)
                val prevPayText = if (bill.previousPaymentPaid) "Paid" else "Unpaid"
                canvas.drawText(prevPayText, colX[4], y + 13f, if (bill.previousPaymentPaid) greenText else amberText)
                canvas.drawText(bill.collectionDate, colX[5], y + 13f, tdPaint)
                val handoverText = if (bill.officeHandover) "Handed Over" else "Pending"
                canvas.drawText(handoverText, colX[6], y + 13f, if (bill.officeHandover) greenText else amberText)

                y += rowH
                billIdx++
                drawnRows++
            }

            if (bills.isEmpty() && pageNumber == 1) {
                canvas.drawText("No records found for this period.", MARGIN + 12f, y + 24f, tdPaint)
            }

            // Footer
            val footerY = PAGE_HEIGHT - 22f
            canvas.drawLine(MARGIN, footerY - 12f, PAGE_WIDTH - MARGIN, footerY - 12f, borderPaint)
            canvas.drawText(
                "${AppConstants.DEVELOPER_LINE_1} | ${AppConstants.DEVELOPER_LINE_2} | ${AppConstants.DEVELOPER_CONTACT}",
                MARGIN,
                footerY,
                footerPaint
            )
            footerPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(
                "Generated: ${DateUtils.todayIso()} ${DateUtils.nowTimeFormatted()}  •  Page $pageNumber",
                PAGE_WIDTH - MARGIN,
                footerY,
                footerPaint
            )
            footerPaint.textAlign = Paint.Align.LEFT

            pdfDocument.finishPage(page)
            pageNumber++
        } while (billIdx < bills.size)

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return file
    }

    fun copyFileToUri(context: Context, sourceFile: File, destUri: Uri) {
        context.contentResolver.openOutputStream(destUri)?.use { out ->
            sourceFile.inputStream().use { input ->
                input.copyTo(out)
            }
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
