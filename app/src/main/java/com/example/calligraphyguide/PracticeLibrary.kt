package com.sidineyr.callguide

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

/** Offline prompts. The date and chosen prompt never leave the device. */
object PracticeLibrary {
    val phrases = listOf(
        "Joy!", "O seu traço", "Escrever com calma", "Hoje eu começo",
        "Cada letra, um gesto", "Meu nome, minha história", "Aprender é criar",
        "Uma palavra de cada vez", "Meu traço tem valor", "Que bom escrever!"
    )
    fun forDate(year: Int, month: Int, day: Int): String {
        val calendar = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            clear(); set(year, month - 1, day, 12, 0, 0)
        }
        val epochDay = Math.floorDiv(calendar.timeInMillis, 86_400_000L)
        return phrases[Math.floorMod(epochDay, phrases.size.toLong()).toInt()]
    }
    fun today(): String = Calendar.getInstance().let {
        forDate(it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1, it.get(Calendar.DAY_OF_MONTH))
    }
}
