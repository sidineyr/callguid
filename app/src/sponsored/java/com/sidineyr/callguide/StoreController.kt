package com.sidineyr.callguide

import androidx.appcompat.app.AppCompatActivity

/** The historical advertising test distribution has no Pro purchases. */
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
