package com.northfield.clausecraft.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

data class ImportedDocument(
    val displayTitle: String,
    val extractedText: String,
    val pdfBytes: ByteArray? = null,
    val previewBitmap: Bitmap? = null,
)

class ContractDocumentImporter(
    private val context: Context,
) {
    suspend fun importPdf(uri: Uri): Result<ImportedDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                readBoundedBytes(stream, MAX_PDF_BYTES, "PDF exceeds 10 MB limit")
            } ?: error("Unable to open PDF")

            val extracted = extractReadablePdfStrings(bytes)
            val pageBitmap = renderFirstPdfPage(uri)
            val title = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                ?.ifBlank { "Imported PDF Contract" }
                ?: "Imported PDF Contract"

            ImportedDocument(
                displayTitle = title,
                extractedText = extracted.ifBlank {
                    "PDF imported (${bytes.size / 1024} KB). Ready for Gemini 2.5 Flash multimodal PDF scan."
                },
                pdfBytes = bytes,
                previewBitmap = pageBitmap,
            )
        }
    }

    suspend fun importImage(uri: Uri): Result<ImportedDocument> = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > 1600 || bounds.outHeight / sampleSize > 1600) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: error("Unable to decode selected image")

            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)

            ImportedDocument(
                displayTitle = "Contract Screenshot",
                extractedText = "Contract screenshot attached (${bitmap.width}x${bitmap.height}). " +
                    "Run Pro Gemini 2.5 Flash Multimodal Analysis or paste key clauses below.",
                previewBitmap = bitmap,
            )
        }
    }

    suspend fun importPlainTextFile(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                readBoundedBytes(stream, MAX_TEXT_BYTES, "Import exceeds 2 MB limit")
            } ?: error("Unable to read file")
            bytes.toString(Charsets.UTF_8)
        }
    }

    private fun readBoundedBytes(
        stream: java.io.InputStream,
        maxBytes: Int,
        limitMessage: String,
    ): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read <= 0) break
            total += read
            require(total <= maxBytes) { limitMessage }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun renderFirstPdfPage(uri: Uri): Bitmap? {
        return runCatching {
            val pfd: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
                ?: return null
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    if (renderer.pageCount <= 0) return null
                    renderer.openPage(0).use { page ->
                        val width = page.width.coerceIn(400, 1200)
                        val height = (page.height.toFloat() / page.width.coerceAtLeast(1) * width)
                            .toInt().coerceIn(400, 1600)
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }
            }
        }.getOrNull()
    }

    private fun extractReadablePdfStrings(pdfBytes: ByteArray): String {
        val raw = pdfBytes.toString(Charsets.ISO_8859_1)
        val matches = Regex("""\(([^()\\]{4,180})\)""").findAll(raw)
        val lines = matches
            .map { it.groupValues[1].trim() }
            .filter { token ->
                val letters = token.count { it.isLetter() }
                letters >= token.length / 2
            }
            .take(120)
            .toList()
        return lines.joinToString(" ").take(24_000)
    }

    companion object {
        private const val MAX_PDF_BYTES = 10 * 1024 * 1024
        private const val MAX_TEXT_BYTES = 2 * 1024 * 1024
    }
}
