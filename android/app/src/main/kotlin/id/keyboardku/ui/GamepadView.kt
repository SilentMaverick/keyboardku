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
import id.keyboardku.input.InputSink
import id.keyboardku.input.KeyboardState
import id.keyboardku.input.Keys

/** Game layout keeps movement and action keys on the left, with camera and mouse buttons on the right. */
class GamepadView(
    context: Context,
    private val keyboard: KeyboardState,
    private val sink: InputSink,
    private val mouseButton: (Int, Boolean) -> Unit,
) : LinearLayout(context) {
    private val dp = resources.displayMetrics.density

    init {
        orientation = VERTICAL
        setPadding((6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt(), (6 * dp).toInt())
        setBackgroundColor(Color.BLACK)
        isMotionEventSplittingEnabled = true

        val controls = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
        }
        val leftControls = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xFF0B0D10.toInt())
            isMotionEventSplittingEnabled = true
        }
        val movement = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
        }
        movement.addView(label("MOVE"), LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, (26 * dp).toInt()))
        movement.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            addView(key("W", HidKeymap.usageFor('W')), keyParams())
        })
        movement.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            addView(key("A", HidKeymap.usageFor('A')), keyParams())
            addView(key("S", HidKeymap.usageFor('S')), keyParams())
            addView(key("D", HidKeymap.usageFor('D')), keyParams())
        })
        leftControls.addView(movement, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        leftControls.addView(LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            addView(key("E", HidKeymap.usageFor('E')), actionParams())
            addView(key("Q", HidKeymap.usageFor('Q')), actionParams())
        }, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (54 * dp).toInt()))
        leftControls.addView(LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            addView(modifier("Shift", Keys.MOD_LSHIFT), actionParams())
            addView(key("Space", Keys.SPACE), actionParams(1.6f))
        }, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (58 * dp).toInt()))
        controls.addView(leftControls, LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))

        val rightControls = LinearLayout(context).apply {
            orientation = VERTICAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
        }
        val camera = CameraStickView(context, sink)
        rightControls.addView(camera, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        rightControls.addView(LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            isMotionEventSplittingEnabled = true
            addView(mouse("L Click", Keys.BTN_LEFT), actionParams())
            addView(mouse("R Click", Keys.BTN_RIGHT), actionParams())
        }, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (58 * dp).toInt()))
        controls.addView(rightControls, LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.35f).apply {
            leftMargin = (8 * dp).toInt()
        })
        addView(controls, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
    }

    private fun label(text: String) = TextView(context).apply {
        this.text = text
        textSize = 12f
        setTextColor(0xFF90A4AE.toInt())
        gravity = Gravity.CENTER
    }

    private fun key(label: String, usage: Int): TextView = touchButton(label, { keyboard.press(usage) }, { keyboard.release(usage) })

    private fun modifier(label: String, mod: Int): TextView = touchButton(label, { keyboard.holdModifier(mod, true) }, { keyboard.holdModifier(mod, false) })

    private fun mouse(label: String, button: Int): TextView = touchButton(label, { mouseButton(button, true) }, { mouseButton(button, false) })

    private fun touchButton(label: String, down: () -> Unit, up: () -> Unit): TextView {
        val tv = TextView(context).apply {
            textSize = 17f
            text = label
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = background(0xFF20242B.toInt())
            isHapticFeedbackEnabled = false
        }
        tv.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> { v.background = background(0xFF1976D2.toInt()); down(); true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { v.background = background(0xFF20242B.toInt()); up(); true }
                else -> true
            }
        }
        return tv
    }

    private fun background(color: Int) = GradientDrawable().apply {
        cornerRadius = 12 * dp
        setColor(color)
        setStroke((1 * dp).toInt(), 0xFF3A424D.toInt())
    }

    private fun keyParams() = LayoutParams((54 * dp).toInt(), (54 * dp).toInt()).apply {
        val gap = (3 * dp).toInt()
        setMargins(gap, gap, gap, gap)
    }

    private fun actionParams(weight: Float = 1f) = LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight).apply {
        val gap = (3 * dp).toInt()
        setMargins(gap, gap, gap, gap)
    }
}
