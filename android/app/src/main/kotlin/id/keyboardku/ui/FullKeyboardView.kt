package id.keyboardku.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import id.keyboardku.input.InputSink
import id.keyboardku.input.KeyboardState
import id.keyboardku.input.Keys

/** Full touch keyboard. Every key reports down on touch and up on release, including multi-key chords. */
class FullKeyboardView(
    context: Context,
    private val keyboard: KeyboardState,
    private val sink: InputSink,
    private val mouseButton: (Int, Boolean) -> Unit,
) : LinearLayout(context) {
    private val dp = resources.displayMetrics.density
    private val normal = 0xFF20242B.toInt()
    private val pressed = 0xFF1976D2.toInt()

    init {
        orientation = VERTICAL
        setPadding((4 * dp).toInt(), (4 * dp).toInt(), (4 * dp).toInt(), (4 * dp).toInt())
        setBackgroundColor(Color.BLACK)
        isMotionEventSplittingEnabled = true

        val functionScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            addView(LinearLayout(context).apply {
                orientation = HORIZONTAL
                isMotionEventSplittingEnabled = true
                key("Esc", Keys.ESC, 1.1f)
                for (i in 0..11) key("F${i + 1}", Keys.F1 + i)
                key("Prt", Keys.PRTSC)
                key("Ins", Keys.INSERT)
                key("Del", Keys.DELETE)
                key("Home", Keys.HOME)
                key("End", Keys.END)
            })
        }
        addView(functionScroll, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (40 * dp).toInt()))

        row {
            key("`", 0x35, mods = Keys.MOD_LSHIFT)
            for (i in 1..9) key(i.toString(), 0x1E + i - 1)
            key("0", 0x27)
            key("-", 0x2D)
            key("=", 0x2E)
            key("⌫", Keys.BACKSPACE, 1.7f)
        }
        row {
            key("Tab", Keys.TAB, 1.5f)
            "QWERTYUIOP".forEach { key(it.toString(), HidKey(it)) }
            key("[", 0x2F); key("]", 0x30); key("\\", 0x31)
        }
        row {
            key("Caps", Keys.CAPS, 1.8f)
            "ASDFGHJKL".forEach { key(it.toString(), HidKey(it)) }
            key(";", 0x33); key("'", 0x34); key("Enter", Keys.ENTER, 1.8f)
        }
        row {
            modifier("Shift", Keys.MOD_LSHIFT, 1.8f)
            "ZXCVBNM".forEach { key(it.toString(), HidKey(it)) }
            key(",", 0x36); key(".", 0x37); key("/", 0x38)
            modifier("Shift", Keys.MOD_RSHIFT, 1.8f)
        }
        row {
            modifier("Ctrl", Keys.MOD_LCTRL, 1.4f)
            modifier("Win", Keys.MOD_LGUI, 1.25f)
            modifier("Alt", Keys.MOD_LALT, 1.25f)
            key("Space", Keys.SPACE, 4.5f)
            modifier("Alt", Keys.MOD_RALT, 1.25f)
            modifier("Ctrl", Keys.MOD_RCTRL, 1.4f)
            key("←", Keys.LEFT); key("↑", Keys.UP); key("↓", Keys.DOWN); key("→", Keys.RIGHT)
        }

        val clicks = LinearLayout(context).apply { orientation = HORIZONTAL }
        clicks.isMotionEventSplittingEnabled = true
        clicks.addView(touchButton("Left click", { mouseButton(Keys.BTN_LEFT, true) }, { mouseButton(Keys.BTN_LEFT, false) }), weighted(1f))
        clicks.addView(touchButton("Right click", { mouseButton(Keys.BTN_RIGHT, true) }, { mouseButton(Keys.BTN_RIGHT, false) }), weighted(1f))
        addView(clicks, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (48 * dp).toInt()))
    }

    private fun HidKey(char: Char): Int = 0x04 + (char.uppercaseChar() - 'A')

    private fun row(build: LinearLayout.() -> Unit) {
        addView(LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            build()
        }, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    private fun LinearLayout.key(label: String, usage: Int, weight: Float = 1f, mods: Int = 0) {
        addView(touchButton(label, { keyboard.press(usage, mods) }, { keyboard.release(usage) }), weighted(weight))
    }

    private fun LinearLayout.modifier(label: String, mod: Int, weight: Float = 1f) {
        addView(touchButton(label, { keyboard.holdModifier(mod, true) }, { keyboard.holdModifier(mod, false) }), weighted(weight))
    }

    private fun weighted(weight: Float): LayoutParams = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
        val gap = (2 * dp).toInt()
        setMargins(gap, gap, gap, gap)
    }

    private fun touchButton(label: String, down: () -> Unit, up: () -> Unit): TextView {
        val tv = TextView(context).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 13f
            gravity = Gravity.CENTER
            isSingleLine = true
            setPadding((2 * dp).toInt(), 0, (2 * dp).toInt(), 0)
            background = keyBackground(normal)
            isHapticFeedbackEnabled = false
        }
        tv.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { v.background = keyBackground(pressed); down(); true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { v.background = keyBackground(normal); up(); true }
                else -> true
            }
        }
        return tv
    }

    private fun keyBackground(color: Int) = GradientDrawable().apply {
        cornerRadius = 5 * dp
        setColor(color)
        setStroke((1 * dp).toInt(), 0xFF343A43.toInt())
    }
}
