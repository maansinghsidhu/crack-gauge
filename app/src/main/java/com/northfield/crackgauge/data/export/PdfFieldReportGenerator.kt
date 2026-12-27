package com.northfield.crackgauge.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.crackgauge.domain.DefectRecord
import com.northfield.crackgauge.domain.PropertyRecord
import com.northfield.crackgauge.domain.TriageTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfFieldReportGenerator(
    private val context: Context,
) {
    suspend fun generateReport(
        property: PropertyRecord,
        defects: List<DefectRecord>,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = property.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "property" }
            val outFile = File(exportDir, "crackgauge_${safeName}_report.pdf")

            val document = PdfDocument()
            try {
                writeReportPages(document, property, defects)
                FileOutputStream(outFile).use { stream ->
                    document.writeTo(stream)
                }
            } finally {
                document.close()
            }
            outFile
        }
    }

    private fun writeReportPages(
        document: PdfDocument,
        property: PropertyRecord,
        defects: List<DefectRecord>,
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 40f

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = drawHeader(canvas, property, defects, pageWidth, margin)

        if (defects.isEmpty()) {
            val emptyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 12f
            }
            canvas.drawText("No room defects logged for this property yet.", margin, y + 20f, emptyPaint)
            drawFooter(canvas, pageWidth, pageHeight, margin, pageNumber)
            document.finishPage(page)
            return
        }

        defects.forEachIndexed { index, defect ->
            val cardHeight = if (defect.photoPath != null) 148f else 108f
            if (y + cardHeight > pageHeight - 60f) {
                drawFooter(canvas, pageWidth, pageHeight, margin, pageNumber)
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 44f
            }
            y = drawDefectCard(canvas, index + 1, defect, pageWidth, margin, y)
        }

        drawFooter(canvas, pageWidth, pageHeight, margin, pageNumber)
        document.finishPage(page)
    }

    private fun drawHeader(
        canvas: android.graphics.Canvas,
        property: PropertyRecord,
        defects: List<DefectRecord>,
        pageWidth: Int,
        margin: Float,
    ): Float {
        val bannerPaint = Paint().apply { color = Color.rgb(18, 22, 26) }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 88f, bannerPaint)

        val titlePaint = Paint().apply {
            color = Color.rgb(246, 247, 244)
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CRACKGAUGE FIELD DEFECT REPORT", margin, 36f, titlePaint)

        val subPaint = Paint().apply {
            color = Color.rgb(244, 133, 84)
            textSize = 11f
            typeface = Typeface.MONOSPACE
        }
        val dateText = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("PROPERTY: ${property.name.take(40)}  |  DATE: $dateText", margin, 60f, subPaint)

        val summaryPaint = Paint().apply {
            color = Color.rgb(31, 94, 120)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val highCount = defects.count {
            it.tier == TriageTier.SPECIALIST_REVIEW || it.tier == TriageTier.URGENT_ENGINEER
        }
        canvas.drawText(
            "Total Logged: ${defects.size}   |   Specialist / PE Referrals: $highCount   |   " +
                "Ref: ${property.addressNote.ifBlank { "Walkthrough" }.take(38)}",
            margin,
            110f,
            summaryPaint,
        )

        val rulePaint = Paint().apply {
            color = Color.rgb(210, 214, 208)
            strokeWidth = 1f
        }
        canvas.drawLine(margin, 122f, pageWidth - margin, 122f, rulePaint)
        return 136f
    }

    private fun drawDefectCard(
        canvas: android.graphics.Canvas,
        index: Int,
        defect: DefectRecord,
        pageWidth: Int,
        margin: Float,
        startY: Float,
    ): Float {
        val hasThumb = defect.photoPath?.let { File(it).exists() } == true
        val cardHeight = if (hasThumb) 136f else 98f
        val boxPaint = Paint().apply {
            color = Color.rgb(246, 247, 244)
            style = Paint.Style.FILL
        }
        val borderPaint = Paint().apply {
            color = Color.rgb(198, 204, 198)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRect(margin, startY, pageWidth - margin, startY + cardHeight, boxPaint)
        canvas.drawRect(margin, startY, pageWidth - margin, startY + cardHeight, borderPaint)

        val badgeColor = when (defect.tier) {
            TriageTier.URGENT_ENGINEER -> Color.rgb(179, 38, 30)
            TriageTier.SPECIALIST_REVIEW -> Color.rgb(181, 69, 19)
            TriageTier.ACTIVE_MONITOR -> Color.rgb(138, 82, 0)
            TriageTier.PREVENTIVE_SEAL -> Color.rgb(31, 94, 120)
            TriageTier.COSMETIC_MONITOR -> Color.rgb(67, 77, 84)
        }
        val badgePaint = Paint().apply { color = badgeColor }
        canvas.drawRect(margin, startY, margin + 6f, startY + cardHeight, badgePaint)

        val textRight = if (hasThumb) pageWidth - margin - 104f else pageWidth - margin - 12f
        drawDefectDetails(canvas, index, defect, margin, startY, textRight)
        if (hasThumb && defect.photoPath != null) {
            drawDefectThumb(canvas, defect.photoPath, pageWidth, margin, startY)
        }
        return startY + cardHeight + 10f
    }

    private fun drawDefectDetails(
        canvas: android.graphics.Canvas,
        index: Int,
        defect: DefectRecord,
        margin: Float,
        startY: Float,
        textRight: Float,
    ) {
        val headerPaint = Paint().apply {
            color = Color.rgb(20, 25, 29)
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(
            "$index. ${defect.roomName.take(36)} — ${defect.tier.badgeTitle}",
            margin + 14f,
            startY + 20f,
            headerPaint,
        )

        val monoPaint = Paint().apply {
            color = Color.rgb(31, 94, 120)
            textSize = 10.5f
            typeface = Typeface.MONOSPACE
        }
        canvas.drawText(
            "WIDTH: ${defect.widthMm} mm | ANGLE: ${defect.shearAngleDeg} deg | " +
                "OFFSET: ${defect.differentialOffsetMm} mm | SCORE: ${defect.riskScore}/100",
            margin + 14f,
            startY + 38f,
            monoPaint,
        )

        val bodyPaint = Paint().apply {
            color = Color.rgb(55, 65, 72)
            textSize = 10f
        }
        canvas.drawText(
            "${defect.orientation.label} on ${defect.substrate.label} | Stain: ${defect.stainSignature.label}",
            margin + 14f,
            startY + 55f,
            bodyPaint,
        )

        val noteLine = (defect.aiSummary ?: defect.notes).ifBlank { "No field note recorded." }
            .take(((textRight - margin) / 5.2f).toInt().coerceIn(40, 88))
        canvas.drawText("Note: $noteLine", margin + 14f, startY + 73f, bodyPaint)
    }

    private fun drawDefectThumb(
        canvas: android.graphics.Canvas,
        photoPath: String,
        pageWidth: Int,
        margin: Float,
        startY: Float,
    ) {
        decodeThumbnail(photoPath)?.let { bmp ->
            val dest = Rect(
                (pageWidth - margin - 92f).toInt(),
                (startY + 12f).toInt(),
                (pageWidth - margin - 10f).toInt(),
                (startY + 114f).toInt(),
            )
            canvas.drawBitmap(bmp, null, dest, null)
            bmp.recycle()
        }
    }

    private fun decodeThumbnail(path: String): Bitmap? {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }

    private fun drawFooter(
        canvas: android.graphics.Canvas,
        pageWidth: Int,
        pageHeight: Int,
        margin: Float,
        pageNumber: Int,
    ) {
        val footerPaint = Paint().apply {
            color = Color.GRAY
            textSize = 9f
        }
        canvas.drawText(
            "Informational visual triage aligned with ASHI/ACI 224R guidelines; not a licensed PE seal.",
            margin,
            pageHeight - 24f,
            footerPaint,
        )
        canvas.drawText("Page $pageNumber", pageWidth - margin - 42f, pageHeight - 24f, footerPaint)
    }
}
