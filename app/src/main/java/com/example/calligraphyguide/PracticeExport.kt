package com.sidineyr.callguide

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlin.math.min

/** A user-selected document is the only destination; no storage permission or automatic upload. */
object PracticeExport {
    private val filename = Regex("callguide-export-[a-f0-9-]+\\.(png|pdf)")

    fun prepare(context: Context, trace: TraceView, title: String, pdf: Boolean): File {
        require(trace.width > 0 && trace.height > 0) { "Aguarde o papel aparecer para exportar." }
        val folder = File(context.cacheDir, "practice-exports").apply { mkdirs() }
        // Clean abandoned picker results without touching saved documents.
        folder.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 86_400_000L }?.forEach { it.delete() }
        val file = File(folder, "callguide-export-${UUID.randomUUID()}.${if (pdf) "pdf" else "png"}")
        val scale = min(1f, 2048f / maxOf(trace.width, trace.height))
        val bitmap = Bitmap.createBitmap((trace.width * scale).toInt().coerceAtLeast(1),
            (trace.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE); canvas.scale(scale, scale); trace.draw(canvas)
            if (pdf) {
                val document = PdfDocument()
                try {
                    val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
                    val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(27, 73, 61); textSize = 18f }
                    page.canvas.drawColor(Color.WHITE)
                    page.canvas.drawText("CallGuide · Meu traço", 36f, 54f, ink)
                    ink.textSize = 12f; page.canvas.drawText(title.take(32), 36f, 80f, ink)
                    val ratio = min(523f / bitmap.width, 670f / bitmap.height)
                    page.canvas.drawBitmap(bitmap, null, android.graphics.RectF(36f, 108f,
                        36f + bitmap.width * ratio, 108f + bitmap.height * ratio), ink)
                    document.finishPage(page)
                    file.outputStream().use(document::writeTo)
                } finally { document.close() }
            } else file.outputStream().use {
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG export failed")
            }
            return file
        } catch (failure: Exception) {
            file.delete(); throw failure
        } finally { bitmap.recycle() }
    }

    fun pending(context: Context, name: String?): File? {
        if (name == null || !filename.matches(name)) return null
        return File(File(context.cacheDir, "practice-exports"), name).takeIf { it.isFile }
    }

    fun save(context: Context, name: String?, destination: Uri?): Boolean {
        val file = pending(context, name) ?: return false
        try {
            if (destination == null) return false
            val output = context.contentResolver.openOutputStream(destination, "wt") ?: return false
            output.use { stream -> file.inputStream().use { it.copyTo(stream) } }
            return true
        } finally { file.delete() }
    }
}
