package com.sidineyr.callguide

import androidx.appcompat.app.AppCompatActivity

/** Direct-distribution builds never contact a shop or include Play Billing. */
class StoreController(activity: AppCompatActivity, onChanged: () -> Unit) {
    val available = false
    val hasPro = false
    val offer: StoreOffer? = null
    val message = ""
    fun resume() = Unit
    fun purchase() = Unit
    fun restore() = Unit
    fun close() = Unit
}
