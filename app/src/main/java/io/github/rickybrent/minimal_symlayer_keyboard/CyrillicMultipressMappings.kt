package io.github.rickybrent.minimal_symlayer_keyboard

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent

object CyrillicMultipressMappings {
    private var lastMultipressTime = 0L
    private var lastMultipressChar = 0
    private var multipressIndex = 0
    private var completeMultiInput: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())

    fun isEnabled() = true

    fun inMultipress(event: KeyEvent): Boolean =
        lastMultipressChar != 0 && event.eventTime - lastMultipressTime <= 750; // TODO: read value from the MultipressController.multipressThreshold

    fun hasCyrillicMapping(event: KeyEvent): Boolean =
        multipressMap.containsKey(event.keyCode)

    fun getCyrillicChar(event: KeyEvent, shifted: Boolean, completeMultiInput: Runnable): String? {
        val res = getCyrillicChar(completeMultiInput, event)
        if (res != null) {
            return if (shifted) res.uppercase() else res.lowercase()
        }
        return null
    }

    private fun getCyrillicChar(
        completeMultiInput: Runnable,
        event: KeyEvent
    ): String? {
        this.completeMultiInput = completeMultiInput
        val list = multipressMap[event.keyCode] ?: return null
        if (lastMultipressChar == event.keyCode && inMultipress(event)) {
            lastMultipressChar = event.keyCode
            lastMultipressTime = event.eventTime
            multipressIndex++
            handler.removeCallbacksAndMessages(null)
            handler.postDelayed(
                { resetMultipress() },
                750
            )// TODO: use value from the MultipressController.multipressDelay
            return list[multipressIndex % list.size].toString()
        }
        if (list.size > 1) {
            if (lastMultipressChar != 0) {
                resetMultipress()
            }
            lastMultipressChar = event.keyCode
            lastMultipressTime = event.eventTime
            multipressIndex = 0
            handler.removeCallbacksAndMessages(null)
            handler.postDelayed(
                { resetMultipress() },
                750
            )// TODO: use value from the MultipressController.multipressDelay
        }
        return list[0].toString()
    }

    fun hasNextMultipress(event: KeyEvent): Boolean {
        val list = multipressMap[event.keyCode] ?: return false
        return list.size > 1
    }

    fun resetMultipress() {
        val wasInMultipress = lastMultipressChar != 0
        lastMultipressChar = 0
        lastMultipressTime = 0
        multipressIndex = 0
        if (wasInMultipress) {
            completeMultiInput?.run()
        }
        handler.removeCallbacksAndMessages(null)
    }

    val multipressMap: HashMap<Int, Array<Char>> = hashMapOf(
        KeyEvent.KEYCODE_Q to arrayOf('й', 'ё'),
        KeyEvent.KEYCODE_W to arrayOf('ц'),
        KeyEvent.KEYCODE_E to arrayOf('у'),
        KeyEvent.KEYCODE_R to arrayOf('к'),
        KeyEvent.KEYCODE_T to arrayOf('е'),
        KeyEvent.KEYCODE_Y to arrayOf('н'),
        KeyEvent.KEYCODE_U to arrayOf('г'),
        KeyEvent.KEYCODE_I to arrayOf('ш'),
        KeyEvent.KEYCODE_O to arrayOf('з', 'щ'),
        KeyEvent.KEYCODE_P to arrayOf('х', 'э' ),
        KeyEvent.KEYCODE_A to arrayOf('ф'),
        KeyEvent.KEYCODE_S to arrayOf('ы', 'ь'),
        KeyEvent.KEYCODE_D to arrayOf('в'),
        KeyEvent.KEYCODE_F to arrayOf('а'),
        KeyEvent.KEYCODE_G to arrayOf('п'),
        KeyEvent.KEYCODE_H to arrayOf('р'),
        KeyEvent.KEYCODE_J to arrayOf('о', 'ю'),
        KeyEvent.KEYCODE_K to arrayOf('л'),
        KeyEvent.KEYCODE_L to arrayOf('д', 'ж'),
        KeyEvent.KEYCODE_Z to arrayOf('я'),
        KeyEvent.KEYCODE_X to arrayOf('ч'),
        KeyEvent.KEYCODE_C to arrayOf('с'),
        KeyEvent.KEYCODE_V to arrayOf('м'),
        KeyEvent.KEYCODE_B to arrayOf('и'),
        KeyEvent.KEYCODE_N to arrayOf('т'),
        KeyEvent.KEYCODE_M to arrayOf('ь','ъ'),
        MP01_KEYCODE_DICTATE /* . */ to arrayOf('б', 'ю'),
    )
}