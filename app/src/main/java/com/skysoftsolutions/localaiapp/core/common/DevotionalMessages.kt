package com.skysoftsolutions.localaiapp.core.common

import java.time.LocalDate

data class DevotionalMessage(
    val hindi: String,
    val english: String,
    val subtitleHindi: String = "राधा नाम साधना",
    val subtitleEnglish: String = "Radha Naam Sadhana"
)

object DevotionalMessages {
    /**
     * Unattributed devotional messages inspired by Vrindavan Radha Bhakti.
     */
    val messages: List<DevotionalMessage> = listOf(
        DevotionalMessage(
            hindi = "राधा नाम का जप ही जीवन की सबसे पावन साधना है।",
            english = "Chanting Radha Naam is the most sacred spiritual practice of life."
        ),
        DevotionalMessage(
            hindi = "प्रत्येक श्वास के साथ राधे राधे का स्मरण हृदय को शांति से भर देता है।",
            english = "Remembering Radhe Radhe with every breath fills the heart with peace."
        ),
        DevotionalMessage(
            hindi = "प्रेम, धैर्य और नित्य नाम जप से मन में वृंदावन बसता है।",
            english = "With love, patience, and daily Naam Jaap, Vrindavan blossoms within."
        ),
        DevotionalMessage(
            hindi = "संकल्प के साथ किया गया एक माला जप भी जीवन को दिव्य दिशा देता है।",
            english = "Even a single mala chanted with devotion brings divine direction to life."
        ),
        DevotionalMessage(
            hindi = "राधे राधे नाम में अपार करुणा, आनंद और भक्ति का वास है।",
            english = "In the sacred name Radhe Radhe resides boundless grace, joy, and devotion."
        )
    )

    fun dailyMessage(date: LocalDate = LocalDate.now()): DevotionalMessage {
        val index = (date.toEpochDay() % messages.size).toInt().let {
            if (it < 0) it + messages.size else it
        }
        return messages[index]
    }
}
