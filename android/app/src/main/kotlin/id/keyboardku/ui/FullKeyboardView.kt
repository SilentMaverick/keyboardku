package id.keyboardku.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import id.keyboardku.input.HidKeymap
import id.keyboardku.input.KeyboardState
import id.keyboardku.input.Keys

/** Compact landscape game keyboard with simultaneous touch-key support. */
class FullKeyboardView(context: Context, private val keyboard: KeyboardState) : LinearLayout(context) {
    private val dp = resources.displayMetrics.density

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding((12 * dp).toInt(), (8 * dp).toInt(), (12 * dp).toInt(), (8 * dp).toInt())
        setBackgroundColor(Color.BLACK)
        isMotionEventSplittingEnabled = true

        row {
            for (letter in "QWER") key(letter.toString(), HidKeymap.usageFor(letter))
        }
        row {
            for (letter in "ASDF") key(letter.toString(), HidKeymap.usageFor(letter))
        }
        row {
            key("Esc", Keys.ESC)
            key("Tab", Keys.TAB)
            modifier("Ctrl", Keys.MOD_LCTRL)
            modifier("Shift", Keys.MOD_LSHIFT)
            key("Space", Keys.SPACE, 2.8f)
        }
    }

    private fun row(build: LinearLayout.() -> Unit) {
        addView(LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            build()
        }, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    private fun LinearLayout.key(label: String, usage: Int, weight: Float = 1f) {
        addView(touchKey(label, { keyboard.press(usage) }, { keyboard.release(usage) }), weighted(weight))
    }

    private fun LinearLayout.modifier(label: String, mod: Int) {
        addView(touchKey(label, { keyboard.holdModifier(mod, true) }, { keyboard.holdModifier(mod, false) }), weighted())
    }

    private fun weighted(weight: Float = 1f) = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
        val gap = (5 * dp).toInt()
        setMargins(gap, gap, gap, gap)
    }

    private fun touchKey(label: String, down: () -> Unit, up: () -> Unit): TextView {
        val tv = TextView(context).apply {
            text = label
            textSize = 19f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = keyBackground(0xFF20242B.toInt())
            isHapticFeedbackEnabled = false
        }
        tv.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { v.background = keyBackground(0xFF1976D2.toInt()); down(); true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { v.background = keyBackground(0xFF20242B.toInt()); up(); true }
                else -> true
            }
        }
        return tv
    }

    private fun keyBackground(color: Int) = GradientDrawable().apply {
        cornerRadius = 12 * dp
        setColor(color)
        setStroke((1 * dp).toInt(), 0xFF3A424D.toInt())
    }
}
