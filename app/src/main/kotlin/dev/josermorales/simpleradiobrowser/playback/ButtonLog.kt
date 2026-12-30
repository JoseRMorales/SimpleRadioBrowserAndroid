package dev.josermorales.simpleradiobrowser.playback

import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val KEPT = 5

/**
 * A physical button that reached the app.
 *
 * @property name Android's name for it, such as `MEDIA_NEXT`.
 * @property sender app that delivered it to the player, or `null` when the window received it.
 * @property time when it arrived, in milliseconds since 1970.
 */
data class ReceivedButton(val name: String, val sender: String?, val time: Long)

/**
 * Remembers the last buttons received, to find out what a device does with them. Nothing is saved or sent.
 *
 * @param now current time in milliseconds since 1970.
 */
class ButtonLog(private val now: () -> Long = System::currentTimeMillis) {
    private val received = MutableStateFlow(emptyList<ReceivedButton>())

    /** The last ones, newest first. */
    val buttons: StateFlow<List<ReceivedButton>> = received.asStateFlow()

    /** Notes a button that has just arrived. */
    fun note(name: String, sender: String?) {
        val button = ReceivedButton(name, sender, now())
        received.update { (listOf(button) + it).take(KEPT) }
    }
}

/** Notes a key once per press. Written characters are left out. */
fun ButtonLog.note(event: KeyEvent, sender: String?) {
    if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount > 0 || event.isPrintingKey) return
    note(KeyEvent.keyCodeToString(event.keyCode).removePrefix("KEYCODE_"), sender)
}
