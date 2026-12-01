package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.Bill
import com.example.data.model.LabOrder
import com.example.data.model.LabProfile
import com.example.data.model.ReportFormat
import com.example.data.model.ReportStatus
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object LabPdfGenerator {

    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842
    private const val MARGIN_X = 34f

    fun generateReportPdfFile(context: Context, profile: LabProfile, order: LabOrder): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = order.patientRegNo.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "Report_${safeName}_${order.testCode}.pdf")
        val doc = PdfDocument()
        renderReportPages(context, doc, profile, order)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun generateBillPdfFile(context: Context, profile: LabProfile, bill: Bill): File {
        val dir = File(context.cacheDir, "bills").apply { mkdirs() }
        val safeNo = bill.billNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "Bill_${safeNo}.pdf")
        val doc = PdfDocument()
        renderBillPage(context, doc, profile, bill)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun printReportA4(context: Context, profile: LabProfile, order: LabOrder) {
        val file = generateReportPdfFile(context, profile, order)
        printPdfFile(context, file, "${profile.labName} - ${order.patientName} - ${order.testName}")
    }

    fun printBillA4(context: Context, profile: LabProfile, bill: Bill) {
        val file = generateBillPdfFile(context, profile, bill)
        printPdfFile(context, file, "${profile.labName} - Bill ${bill.billNumber}")
    }

    private fun printPdfFile(context: Context, file: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    fun getShareUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun sharePdfFile(context: Context, file: File, subject: String, body: String, preferWhatsApp: Boolean = false) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (preferWhatsApp) {
                setPackage("com.whatsapp")
            }
        }
        try {
            if (preferWhatsApp) {
                context.startActivity(intent)
            } else {
                context.startActivity(Intent.createChooser(intent, subject))
            }
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(fallback, subject))
        }
    }

    private fun renderReportPages(context: Context, doc: PdfDocument, profile: LabProfile, order: LabOrder) {
        val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas
        var y = drawLabHeader(context, canvas, profile)

        y = drawPatientBanner(canvas, order, y)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A2E5C")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(order.testName.uppercase(), A4_WIDTH / 2f, y + 16f, titlePaint)
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0E9F6E")
            textSize = 8.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Sample: ${order.sampleType}  |  Method: ${order.method}", A4_WIDTH / 2f, y + 29f, subPaint)
        y += 40f

        val format = ReportFormat.fromRaw(order.reportFormat)
        if (format == ReportFormat.DESCRIPTIVE) {
            y = drawDescriptiveBody(canvas, order, y)
        } else {
            y = drawTabularResultsHeader(canvas, format, y)
            var currentSection = ""
            var pageNum = 1
            for (item in order.results) {
                if (y > A4_HEIGHT - 165f) {
                    drawReportFooter(canvas, profile, order)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = drawLabHeader(context, canvas, profile)
                    y = drawTabularResultsHeader(canvas, format, y)
                    currentSection = ""
                }
                if (item.section.isNotBlank() && item.section != currentSection) {
                    currentSection = item.section
                    val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#0B5ED7")
                        textSize = 9.5f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val bgPaint = Paint().apply { color = Color.parseColor("#EEF4FA") }
                    canvas.drawRect(MARGIN_X, y, A4_WIDTH - MARGIN_X, y + 17f, bgPaint)
                    canvas.drawText(currentSection.uppercase(), MARGIN_X + 6f, y + 12f, secPaint)
                    y += 19f
                }
                y = drawTabularRow(canvas, format, item, y)
            }
        }

        if (order.remarks.isNotBlank()) {
            y += 10f
            val remTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0A2E5C")
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val remBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1F2937")
                textSize = 9f
            }
            canvas.drawText("Remarks / Clinical Interpretation:", MARGIN_X, y + 10f, remTitle)
            y += 22f
            y = drawWrappedText(canvas, order.remarks, MARGIN_X, y, A4_WIDTH - 2 * MARGIN_X, 12f, remBody)
        }

        if (order.reportStatus != ReportStatus.APPROVED.name) {
            val draftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(42, 217, 45, 32)
                textSize = 38f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.save()
            canvas.rotate(-25f, A4_WIDTH / 2f, A4_HEIGHT / 2f)
            canvas.drawText("DRAFT - PENDING APPROVAL", A4_WIDTH / 2f, A4_HEIGHT / 2f, draftPaint)
            canvas.restore()
        }

        drawReportFooter(canvas, profile, order)
        doc.finishPage(page)
    }

    private fun drawLabHeader(context: Context, canvas: Canvas, profile: LabProfile): Float {
        val topBg = Paint().apply { color = Color.parseColor("#0B5ED7") }
        canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), 10f, topBg)
        val greenBar = Paint().apply { color = Color.parseColor("#0E9F6E") }
        canvas.drawRect(0f, 10f, A4_WIDTH.toFloat(), 14f, greenBar)

        val logoBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.img_lab_logo)
        if (logoBitmap != null) {
            val dest = RectF(MARGIN_X, 24f, MARGIN_X + 54f, 78f)
            canvas.drawBitmap(logoBitmap, Rect(0, 0, logoBitmap.width, logoBitmap.height), dest, null)
        }

        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A2E5C")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0E9F6E")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#374151")
            textSize = 8.5f
        }

        val textX = MARGIN_X + 64f
        canvas.drawText(profile.labName.uppercase(), textX, 40f, namePaint)
        canvas.drawText(profile.tagline, textX, 53f, tagPaint)
        canvas.drawText("${profile.address}  |  Ph: ${profile.phone}", textX, 66f, infoPaint)
        canvas.drawText("Email: ${profile.email}  |  Reg No: ${profile.regNo}", textX, 77f, infoPaint)

        val linePaint = Paint().apply {
            color = Color.parseColor("#0B5ED7")
            strokeWidth = 1.5f
        }
        canvas.drawLine(MARGIN_X, 86f, A4_WIDTH - MARGIN_X, 86f, linePaint)
        return 94f
    }

    private fun drawPatientBanner(canvas: Canvas, order: LabOrder, startY: Float): Float {
        val boxPaint = Paint().apply {
            color = Color.parseColor("#F6FAFD")
            style = Paint.Style.FILL
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val rect = RectF(MARGIN_X, startY, A4_WIDTH - MARGIN_X, startY + 74f)
        canvas.drawRoundRect(rect, 6f, 6f, boxPaint)
        canvas.drawRoundRect(rect, 6f, 6f, borderPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5E78")
            textSize = 8.5f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1E33")
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val col1 = MARGIN_X + 10f
        val col1Val = col1 + 80f
        val col2 = A4_WIDTH / 2f + 10f
        val col2Val = col2 + 88f

        var y = startY + 16f
        canvas.drawText("Patient Name:", col1, y, labelPaint)
        canvas.drawText(order.patientName, col1Val, y, valuePaint)
        canvas.drawText("Patient ID:", col2, y, labelPaint)
        canvas.drawText(order.patientRegNo, col2Val, y, valuePaint)

        y += 16f
        canvas.drawText("Age / Gender:", col1, y, labelPaint)
        canvas.drawText("${order.patientAge} ${order.patientAgeUnit} / ${order.patientGender}", col1Val, y, valuePaint)
        canvas.drawText("Sample Date:", col2, y, labelPaint)
        canvas.drawText(order.sampleCollectionDate, col2Val, y, valuePaint)

        y += 16f
        canvas.drawText("Referred By:", col1, y, labelPaint)
        canvas.drawText(order.referredBy, col1Val, y, valuePaint)
        canvas.drawText("Report Date:", col2, y, labelPaint)
        canvas.drawText(order.reportDate.ifBlank { "Pending" }, col2Val, y, valuePaint)

        y += 16f
        canvas.drawText("Mobile:", col1, y, labelPaint)
        canvas.drawText(order.patientMobile, col1Val, y, valuePaint)
        canvas.drawText("Status:", col2, y, labelPaint)
        canvas.drawText(order.reportStatus, col2Val, y, valuePaint)

        return startY + 82f
    }

    private fun drawTabularResultsHeader(canvas: Canvas, format: ReportFormat, startY: Float): Float {
        val headerBg = Paint().apply { color = Color.parseColor("#0A2E5C") }
        canvas.drawRect(MARGIN_X, startY, A4_WIDTH - MARGIN_X, startY + 22f, headerBg)
        val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val y = startY + 14.5f
        canvas.drawText("INVESTIGATION / TEST", MARGIN_X + 6f, y, hp)
        canvas.drawText("OBSERVED VALUE", MARGIN_X + 195f, y, hp)
        if (format == ReportFormat.CBC_DIFFERENTIAL || format == ReportFormat.TABULAR || format == ReportFormat.SEMEN_PANEL) {
            canvas.drawText("UNIT", MARGIN_X + 290f, y, hp)
            canvas.drawText("BIOLOGICAL REF. RANGE", MARGIN_X + 355f, y, hp)
        } else {
            canvas.drawText("REFERENCE / INTERPRETATION", MARGIN_X + 315f, y, hp)
        }
        return startY + 24f
    }

    private fun drawTabularRow(canvas: Canvas, format: ReportFormat, item: com.example.data.model.ReportResultEntry, startY: Float): Float {
        val rowHeight = 20f
        val linePaint = Paint().apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 0.7f
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1E33")
            textSize = 9f
        }
        val isAbnormal = item.flag == "HIGH" || item.flag == "LOW" || item.flag == "POSITIVE"
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when (item.flag) {
                "HIGH", "POSITIVE" -> Color.parseColor("#D92D20")
                "LOW" -> Color.parseColor("#D97706")
                else -> Color.parseColor("#0F1E33")
            }
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, if (isAbnormal) Typeface.BOLD else Typeface.NORMAL)
        }
        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5E78")
            textSize = 8.5f
        }

        val textY = startY + 13.5f
        canvas.drawText(item.name.take(34), MARGIN_X + 6f, textY, namePaint)
        val displayVal = if (item.value.isBlank()) "-" else {
            val tag = when (item.flag) {
                "HIGH" -> " (H)"
                "LOW" -> " (L)"
                else -> ""
            }
            "${item.value}$tag"
        }
        canvas.drawText(displayVal.take(20), MARGIN_X + 195f, textY, valPaint)

        if (format == ReportFormat.CBC_DIFFERENTIAL || format == ReportFormat.TABULAR || format == ReportFormat.SEMEN_PANEL) {
            canvas.drawText(item.unit.take(12), MARGIN_X + 290f, textY, refPaint)
            canvas.drawText(item.refRange.take(30), MARGIN_X + 355f, textY, refPaint)
        } else {
            canvas.drawText(item.refRange.take(34), MARGIN_X + 315f, textY, refPaint)
        }

        canvas.drawLine(MARGIN_X, startY + rowHeight, A4_WIDTH - MARGIN_X, startY + rowHeight, linePaint)
        return startY + rowHeight
    }

    private fun drawDescriptiveBody(canvas: Canvas, order: LabOrder, startY: Float): Float {
        var y = startY
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B5ED7")
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1E33")
            textSize = 9.5f
        }
        for (item in order.results) {
            canvas.drawText("${item.name}:", MARGIN_X, y + 12f, titlePaint)
            y += 22f
            y = drawWrappedText(canvas, item.value.ifBlank { "Pending entry" }, MARGIN_X + 8f, y, A4_WIDTH - 2 * MARGIN_X - 8f, 13f, bodyPaint)
            y += 8f
        }
        return y
    }

    private fun drawReportFooter(canvas: Canvas, profile: LabProfile, order: LabOrder) {
        val sigY = A4_HEIGHT - 110f
        val linePaint = Paint().apply {
            color = Color.parseColor("#94A3B8")
            strokeWidth = 0.8f
        }
        val sigTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A2E5C")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sigSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5E78")
            textSize = 8f
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0E9F6E")
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        // Left: Medical Technologist
        canvas.drawLine(MARGIN_X, sigY, MARGIN_X + 170f, sigY, linePaint)
        canvas.drawText(order.enteredBy.ifBlank { profile.technologistName }, MARGIN_X, sigY + 13f, sigTitle)
        canvas.drawText(profile.technologistQualification, MARGIN_X, sigY + 24f, sigSub)
        canvas.drawText("Medical Technologist", MARGIN_X, sigY + 34f, sigSub)

        // Right: Pathologist
        val rightX = A4_WIDTH - MARGIN_X - 180f
        canvas.drawLine(rightX, sigY, A4_WIDTH - MARGIN_X, sigY, linePaint)
        if (order.reportStatus == ReportStatus.APPROVED.name) {
            canvas.drawText("DIGITALLY APPROVED", rightX, sigY - 6f, badgePaint)
            canvas.drawText(order.approvedBy.ifBlank { profile.pathologistName }, rightX, sigY + 13f, sigTitle)
            canvas.drawText(profile.pathologistQualification, rightX, sigY + 24f, sigSub)
            canvas.drawText("Consultant Pathologist (${order.approvedAt})", rightX, sigY + 34f, sigSub)
        } else {
            canvas.drawText(profile.pathologistName, rightX, sigY + 13f, sigTitle)
            canvas.drawText(profile.pathologistQualification, rightX, sigY + 24f, sigSub)
            canvas.drawText("Awaiting Pathologist Approval", rightX, sigY + 34f, sigSub)
        }

        val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 7.2f
        }
        canvas.drawLine(MARGIN_X, A4_HEIGHT - 56f, A4_WIDTH - MARGIN_X, A4_HEIGHT - 56f, linePaint)
        drawWrappedText(canvas, "DISCLAIMER: ${profile.disclaimer}", MARGIN_X, A4_HEIGHT - 45f, A4_WIDTH - 2 * MARGIN_X, 9.5f, discPaint)
    }

    private fun renderBillPage(context: Context, doc: PdfDocument, profile: LabProfile, bill: Bill) {
        val page = doc.startPage(PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create())
        val canvas = page.canvas
        var y = drawLabHeader(context, canvas, profile)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A2E5C")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("DIAGNOSTIC BILL / PAYMENT RECEIPT", A4_WIDTH / 2f, y + 18f, titlePaint)
        y += 32f

        val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1E33")
            textSize = 9.5f
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F1E33")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Bill No: ${bill.billNumber}", MARGIN_X, y, boldPaint)
        canvas.drawText("Date: ${bill.billDate}", A4_WIDTH - MARGIN_X - 130f, y, boldPaint)
        y += 16f
        canvas.drawText("Patient: ${bill.patientName} (${bill.patientRegNo})", MARGIN_X, y, infoPaint)
        canvas.drawText("Mobile: ${bill.patientMobile}", A4_WIDTH - MARGIN_X - 130f, y, infoPaint)
        y += 16f
        canvas.drawText("Referred By: ${bill.referredBy}", MARGIN_X, y, infoPaint)
        canvas.drawText("Mode: ${bill.paymentMode} (${bill.paymentStatus})", A4_WIDTH - MARGIN_X - 130f, y, boldPaint)
        y += 22f

        val headerBg = Paint().apply { color = Color.parseColor("#0B5ED7") }
        canvas.drawRect(MARGIN_X, y, A4_WIDTH - MARGIN_X, y + 22f, headerBg)
        val hp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("#", MARGIN_X + 8f, y + 15f, hp)
        canvas.drawText("INVESTIGATION / TEST NAME", MARGIN_X + 34f, y + 15f, hp)
        canvas.drawText("AMOUNT (INR)", A4_WIDTH - MARGIN_X - 82f, y + 15f, hp)
        y += 26f

        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 0.8f
        }
        bill.items.forEachIndexed { idx, item ->
            canvas.drawText("${idx + 1}.", MARGIN_X + 8f, y + 12f, infoPaint)
            canvas.drawText(item.testName, MARGIN_X + 34f, y + 12f, infoPaint)
            canvas.drawText("Rs. ${"%.2f".format(item.price)}", A4_WIDTH - MARGIN_X - 82f, y + 12f, infoPaint)
            y += 20f
            canvas.drawLine(MARGIN_X, y, A4_WIDTH - MARGIN_X, y, linePaint)
        }

        y += 18f
        val summaryX = A4_WIDTH - MARGIN_X - 190f
        val valX = A4_WIDTH - MARGIN_X - 75f
        canvas.drawText("Subtotal:", summaryX, y, infoPaint)
        canvas.drawText("Rs. ${"%.2f".format(bill.subtotal)}", valX, y, infoPaint)
        y += 16f
        canvas.drawText("Discount:", summaryX, y, infoPaint)
        canvas.drawText("Rs. ${"%.2f".format(bill.discount)}", valX, y, infoPaint)
        y += 16f
        canvas.drawText("Total Payable:", summaryX, y, boldPaint)
        canvas.drawText("Rs. ${"%.2f".format(bill.totalAmount)}", valX, y, boldPaint)
        y += 16f
        canvas.drawText("Paid Amount:", summaryX, y, infoPaint)
        canvas.drawText("Rs. ${"%.2f".format(bill.paidAmount)}", valX, y, infoPaint)
        y += 16f
        val duePaint = Paint(boldPaint).apply {
            color = if (bill.dueAmount > 0.0) Color.parseColor("#D92D20") else Color.parseColor("#0E9F6E")
        }
        canvas.drawText("Balance Due:", summaryX, y, duePaint)
        canvas.drawText("Rs. ${"%.2f".format(bill.dueAmount)}", valX, y, duePaint)

        canvas.drawText("Thank you for choosing ${profile.labName}. Get well soon!", MARGIN_X, A4_HEIGHT - 60f, infoPaint)
        canvas.drawText("Authorized Signatory", A4_WIDTH - MARGIN_X - 110f, A4_HEIGHT - 60f, boldPaint)
        doc.finishPage(page)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        paint: Paint
    ): Float {
        var y = startY
        for (paragraph in text.split("\n")) {
            val words = paragraph.split(" ")
            var line = StringBuilder()
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "${line} $word"
                if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                    canvas.drawText(line.toString(), x, y, paint)
                    y += lineHeight
                    line = StringBuilder(word)
                } else {
                    line = StringBuilder(candidate)
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
            }
        }
        return y
    }
}
