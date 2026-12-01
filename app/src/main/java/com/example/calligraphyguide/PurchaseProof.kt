package com.sidineyr.callguide

import org.json.JSONObject
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import android.util.Base64

/** Signed local proof for a non-consumable; no editable Boolean grants Pro. */
object PurchaseProof {
    const val PRODUCT_ID = "callguide_pro_lifetime"
    fun validKey(key: String): Boolean = runCatching {
        KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(Base64.decode(key, Base64.DEFAULT)))
        true
    }.getOrDefault(false)

    fun verify(data: String, signature: String, publicKey: String, packageName: String): Boolean = runCatching {
        val key = KeyFactory.getInstance("RSA").generatePublic(
            X509EncodedKeySpec(Base64.decode(publicKey, Base64.DEFAULT)))
        val verifier = Signature.getInstance("SHA1withRSA")
        verifier.initVerify(key)
        verifier.update(data.toByteArray(Charsets.UTF_8))
        if (!verifier.verify(Base64.decode(signature, Base64.DEFAULT))) return false
        val receipt = JSONObject(data)
        val products = receipt.optJSONArray("productIds")
        val productMatches = receipt.optString("productId") == PRODUCT_ID ||
            (products != null && (0 until products.length()).any { products.optString(it) == PRODUCT_ID })
        // The signed Play JSON uses 0 for a purchased item, 4 for a pending item.
        receipt.optString("packageName") == packageName && productMatches &&
            receipt.optInt("purchaseState", -1) == 0 && receipt.optString("purchaseToken").isNotBlank()
    }.getOrDefault(false)
}
