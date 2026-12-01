package com.sidineyr.callguide

import androidx.appcompat.app.AppCompatActivity
import com.android.billingclient.api.*

/** Play-only one-time purchase. No advertising, own account, subscription or backend. */
class StoreController(private val activity: AppCompatActivity, private val onChanged: () -> Unit) {
    private val preferences = activity.getSharedPreferences("play_purchase", 0)
    val available = PurchaseProof.validKey(BuildConfig.PLAY_PUBLIC_KEY)
    var hasPro = available && PurchaseProof.verify(
        preferences.getString("data", "").orEmpty(), preferences.getString("signature", "").orEmpty(),
        BuildConfig.PLAY_PUBLIC_KEY, activity.packageName)
        private set
    var offer: StoreOffer? = null
        private set
    var message = "Conecte-se à internet para consultar a compra única."
        private set
    private var details: ProductDetails? = null
    private var connecting = false
    private var closed = false
    private val acknowledging = mutableSetOf<String>()
    private val client = BillingClient.newBuilder(activity)
        .setListener { result, purchases ->
            when (result.responseCode) {
                BillingClient.BillingResponseCode.OK -> purchases.orEmpty().forEach(::process)
                BillingClient.BillingResponseCode.USER_CANCELED -> update("Compra cancelada. Você pode continuar usando a versão gratuita.")
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> restore()
                else -> update("Não foi possível concluir a compra. Tente novamente quando houver conexão.")
            }
        }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    private fun update(value: String) {
        if (closed) return
        message = value
        activity.runOnUiThread { if (!closed) onChanged() }
    }

    fun resume() {
        if (!available || closed) return
        if (client.isReady) { queryOffer(); queryOwned(); return }
        if (connecting) return
        connecting = true
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                connecting = false
                if (closed) return
                if (result.responseCode == BillingClient.BillingResponseCode.OK) { queryOffer(); queryOwned() }
                else update("A loja está indisponível. O conteúdo gratuito e as compras já restauradas continuam disponíveis offline.")
            }
            override fun onBillingServiceDisconnected() { connecting = false }
        })
    }

    private fun queryOffer() {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(PurchaseProof.PRODUCT_ID).setProductType(BillingClient.ProductType.INAPP).build()
        client.queryProductDetailsAsync(QueryProductDetailsParams.newBuilder().setProductList(listOf(product)).build()) { result, response ->
            if (closed) return@queryProductDetailsAsync
            details = if (result.responseCode == BillingClient.BillingResponseCode.OK)
                response.productDetailsList.firstOrNull { it.productId == PurchaseProof.PRODUCT_ID } else null
            val price = details?.oneTimePurchaseOfferDetails?.formattedPrice
            offer = price?.let(::StoreOffer)
            update(if (offer == null) "A compra ainda não está disponível nesta conta da loja. Continue com os recursos gratuitos."
                else if (hasPro) "CallGuide Pro ativo. Compra única, sem renovação."
                else "Compra única, sem assinatura. O preço final aparece na confirmação do Google Play.")
        }
    }

    fun restore() {
        if (!available || closed) return
        if (client.isReady) queryOwned() else resume()
    }

    private fun queryOwned() {
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { result, purchases ->
            if (closed) return@queryPurchasesAsync
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                update("Não foi possível restaurar agora. Use a mesma conta Google da compra e tente novamente com internet.")
                return@queryPurchasesAsync // A connection failure never removes a cached entitlement.
            }
            val relevant = purchases.filter { PurchaseProof.PRODUCT_ID in it.products }
            val purchased = relevant.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED && verified(it) }
            if (purchased.isEmpty()) {
                hasPro = false
                preferences.edit().clear().apply()
                update(if (relevant.any { it.purchaseState == Purchase.PurchaseState.PENDING })
                    "Pagamento pendente. O Pro será liberado após a confirmação do Google Play."
                    else "Nenhuma compra Pro confirmada nesta conta. Os recursos gratuitos continuam disponíveis.")
            }
            purchased.forEach(::process)
        }
    }

    private fun verified(purchase: Purchase): Boolean = PurchaseProof.verify(
        purchase.originalJson, purchase.signature, BuildConfig.PLAY_PUBLIC_KEY, activity.packageName)

    private fun process(purchase: Purchase) {
        if (closed || PurchaseProof.PRODUCT_ID !in purchase.products) return
        if (purchase.purchaseState == Purchase.PurchaseState.PENDING) {
            update("Pagamento pendente. O Pro será liberado após a confirmação do Google Play.")
            return
        }
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED || !verified(purchase)) {
            update("Não foi possível confirmar esta compra. Use Restaurar compras ou entre em contato com o suporte.")
            return
        }
        if (purchase.isAcknowledged) grant(purchase)
        else if (acknowledging.add(purchase.purchaseToken)) {
            client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()) { result ->
                acknowledging.remove(purchase.purchaseToken)
                if (closed) return@acknowledgePurchase
                if (result.responseCode == BillingClient.BillingResponseCode.OK) grant(purchase)
                else update("A confirmação da compra ainda está sendo processada. Toque em Restaurar compras com conexão.")
            }
        }
    }

    private fun grant(purchase: Purchase) {
        if (closed) return
        preferences.edit().putString("data", purchase.originalJson).putString("signature", purchase.signature).apply()
        hasPro = true
        update("CallGuide Pro ativo. Compra única, sem renovação.")
    }

    fun purchase() {
        val product = details
        if (!available || !client.isReady || product == null || offer == null) {
            update("Conecte-se à loja para consultar a disponibilidade antes de comprar.")
            resume(); return
        }
        val item = BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(product).build()
        val result = client.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(item)).build())
        if (result.responseCode != BillingClient.BillingResponseCode.OK)
            update("A tela de compra não abriu. Verifique a conexão e tente novamente.")
    }

    fun close() { closed = true; client.endConnection() }
}
