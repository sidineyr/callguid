package com.sidineyr.callguide

import android.graphics.BitmapFactory
import android.net.Uri
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class PlayPreparationTest {
    @Test fun signedProofRejectsPendingForgedWrongPackageAndWrongProductReceipts() {
        val pair=KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val publicKey=Base64.getEncoder().encodeToString(pair.public.encoded)
        fun proof(state:Int=0,product:String=PurchaseProof.PRODUCT_ID,pkg:String="com.sidineyr.callguide"):String =
            JSONObject().put("packageName",pkg).put("productId",product)
                .put("purchaseState",state).put("purchaseToken","test-token").toString()
        fun signed(data:String)=Signature.getInstance("SHA1withRSA").run {
            initSign(pair.private); update(data.toByteArray(Charsets.UTF_8))
            Base64.getEncoder().encodeToString(sign())
        }
        val valid=proof()
        assertTrue(PurchaseProof.validKey(publicKey))
        assertTrue(PurchaseProof.verify(valid,signed(valid),publicKey,"com.sidineyr.callguide"))
        for(invalid in listOf(proof(4),proof(product="unrelated"),proof(pkg="another.app"))) {
            assertFalse(PurchaseProof.verify(invalid,signed(invalid),publicKey,"com.sidineyr.callguide"))
        }
        assertFalse(PurchaseProof.verify(valid.replace("test-token","tampered"),signed(valid),publicKey,"com.sidineyr.callguide"))
        assertFalse(PurchaseProof.verify(valid,"broken signature",publicKey,"com.sidineyr.callguide"))
        assertFalse(PurchaseProof.validKey(""))
    }

    @Test fun pngExportSavesToChosenDestinationAndCancellationDeletesTemporaryFile() {
        val context=RuntimeEnvironment.getApplication()
        val trace=TraceView(context).apply { layout(0,0,900,400); setTemplate("Joy!") }
        val png=PracticeExport.prepare(context,trace,"Joy!",false)
        val image=BitmapFactory.decodeFile(png.absolutePath)
        assertEquals(900,image.width); assertEquals(400,image.height); image.recycle()
        val destination=File(context.cacheDir,"saved-practice-test.png")
        try {
            assertTrue(PracticeExport.save(context,png.name,Uri.fromFile(destination)))
            assertTrue(destination.length()>100)
            assertFalse(png.exists())
            val cancelled=PracticeExport.prepare(context,trace,"Joy!",false)
            assertFalse(PracticeExport.save(context,cancelled.name,null))
            assertFalse(cancelled.exists())
            assertNull(PracticeExport.pending(context,"../../outside.pdf"))
        } finally { destination.delete() }
    }

    @Test fun localDailyPhraseIsDeterministicAcrossNewYearAndLeapDay() {
        for(date in listOf(Triple(2026,12,31),Triple(2027,1,1),Triple(2028,2,29))) {
            val phrase=PracticeLibrary.forDate(date.first,date.second,date.third)
            assertTrue(phrase in PracticeLibrary.phrases)
            assertEquals(phrase,PracticeLibrary.forDate(date.first,date.second,date.third))
        }
        assertNotEquals(PracticeLibrary.forDate(2026,12,31),PracticeLibrary.forDate(2027,1,1))
    }
}
