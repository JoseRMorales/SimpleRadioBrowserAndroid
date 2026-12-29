package dev.josermorales.simpleradiobrowser.playback

import android.os.Bundle

private const val OUTAGE_KEY = "outage"

/** Why the chosen station is silent although the driver wants to hear it. */
enum class Outage {
    /** There is no connection; it comes back by itself. */
    OFFLINE,

    /** The station fails and is being tried again. */
    RETRYING,

    /** The station has failed too many times and waits for the driver. */
    GAVE_UP
}

/** Packs the outage to send it from the service to the screen. */
fun Outage?.toBundle(): Bundle = Bundle().apply { putString(OUTAGE_KEY, this@toBundle?.name) }

/** Reads what [toBundle] packed, or returns `null` when there is no outage. */
fun Bundle.toOutage(): Outage? = getString(OUTAGE_KEY)?.let { name -> Outage.entries.find { it.name == name } }
