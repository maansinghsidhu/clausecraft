package com.northfield.clausecraft.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.northfield.clausecraft.data.ai.AiRedlinePacket
import com.northfield.clausecraft.domain.ContractScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class RedlineMemoPdfExporter(
    private val context: Context,
) {
    suspend fun exportMemoPdf(
        scan: ContractScanResult,
        packet: AiRedlinePacket,
    ): Result<android.net.Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeName = scan.title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "deal" }
            val outFile = File(exportDir, "ClauseCraft_Memo_$safeName.pdf")

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas

            val headerPaint = Paint().apply {
                color = Color.rgb(109, 40, 217)
                textSize = 18f
                isFakeBoldText = true
            }
            val subPaint = Paint().apply {
                color = Color.rgb(24, 20, 38)
                textSize = 11f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(55, 48, 72)
                textSize = 10f
            }

            var y = 48f
            canvas.drawText("ClauseCraft — Client Redline Memo", 40f, y, headerPaint)
            y += 22f
            canvas.drawText(
                "Deal: ${scan.title} | Client: ${scan.clientName} | Score: ${scan.dealSafetyScore}/100",
                40f,
                y,
                subPaint,
            )
            y += 18f
            canvas.drawText(
                "Projected Take-Home: $${scan.simulation.effectiveHourlyRate.toInt()}/hr " +
                    "| Net-${scan.paymentDueDays} | Kill Fee: ${scan.killFeePercent}%",
                40f,
                y,
                bodyPaint,
            )
            y += 24f

            y = drawWrappedParagraph(canvas, "Executive Summary", packet.executiveSummary, y, subPaint, bodyPaint)
            y = drawWrappedParagraph(canvas, "IP Carve-Out Clause", packet.ipCarveOutClause, y, subPaint, bodyPaint)
            y = drawWrappedParagraph(canvas, "Kill-Fee Clause", packet.killFeeClause, y, subPaint, bodyPaint)
            y = drawWrappedParagraph(canvas, "Revision Cap Clause", packet.revisionCapClause, y, subPaint, bodyPaint)
            drawWrappedParagraph(canvas, "Net Payment Addendum", packet.netPaymentAddendum, y, subPaint, bodyPaint)

            document.finishPage(page)
            FileOutputStream(outFile).use { fos -> document.writeTo(fos) }
            document.close()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile,
            )
        }
    }

    private fun drawWrappedParagraph(
        canvas: android.graphics.Canvas,
        heading: String,
        body: String,
        startY: Float,
        headingPaint: Paint,
        bodyPaint: Paint,
    ): Float {
        var y = startY
        if (y > 780f) return y
        canvas.drawText(heading, 40f, y, headingPaint)
        y += 15f
        val words = body.split(' ')
        val line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (bodyPaint.measureText(candidate) > 515f) {
                if (y > 800f) break
                canvas.drawText(line.toString(), 40f, y, bodyPaint)
                y += 13f
                line.clear()
                line.append(word)
            } else {
                line.clear()
                line.append(candidate)
            }
        }
        if (line.isNotEmpty() && y <= 800f) {
            canvas.drawText(line.toString(), 40f, y, bodyPaint)
            y += 20f
        }
        return y
    }
}
