package com.sidineyr.callguide

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** PdfDocument has no implementation in the pinned Robolectric shadows; verify on real Android. */
@RunWith(AndroidJUnit4::class)
class PdfExportInstrumentedTest {
    @Test fun exportedPdfReopensAsOneA4Page() {
        val instrumentation=InstrumentationRegistry.getInstrumentation()
        val context=instrumentation.targetContext
        var exported:File?=null
        instrumentation.runOnMainSync {
            val trace=TraceView(context).apply { layout(0,0,900,400); setTemplate("Joy!") }
            exported=PracticeExport.prepare(context,trace,"Joy!",true)
        }
        val file=requireNotNull(exported)
        try {
            val prefix=ByteArray(4)
            file.inputStream().use { assertEquals(4,it.read(prefix)) }
            assertEquals("%PDF",String(prefix,Charsets.US_ASCII))
            ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    assertEquals(1,renderer.pageCount)
                    renderer.openPage(0).use { page -> assertEquals(595,page.width); assertEquals(842,page.height) }
                }
            }
        } finally { file.delete() }
    }
}
