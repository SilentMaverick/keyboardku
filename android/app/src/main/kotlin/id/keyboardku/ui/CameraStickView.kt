package id.keyboardku.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import id.keyboardku.input.InputSink
import kotlin.math.hypot

/** Virtual analog stick that continuously turns the host camera while held off-center. */
class CameraStickView(context: Context, private val sink: InputSink) : View(context) {
    private val dp = resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())
    private var active = false
    private var offsetX = 0f
    private var offsetY = 0f
    private var activePointer = -1
    var onTouch: (() -> Unit)? = null

    private val turnLoop = object : Runnable {
        override fun run() {
            if (!active) return
            if (hypot(offsetX, offsetY) > 0.04f) sink.move(offsetX * 10f, offsetY * 10f)
            handler.postDelayed(this, 16L)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        onTouch?.invoke()
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                active = true
                activePointer = event.getPointerId(0)
                updateStick(event.x, event.y)
                handler.removeCallbacks(turnLoop)
                handler.post(turnLoop)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val index = event.findPointerIndex(activePointer)
                if (index >= 0) updateStick(event.getX(index), event.getY(index))
                return true
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (event.getPointerId(event.actionIndex) == activePointer) stop()
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { stop(); return true }
        }
        return true
    }

    private fun updateStick(x: Float, y: Float) {
        val radius = (minOf(width, height) * 0.34f).coerceAtLeast(1f)
        var dx = (x - width / 2f) / radius
        var dy = (y - height / 2f) / radius
        val length = hypot(dx, dy)
        if (length > 1f) { dx /= length; dy /= length }
        offsetX = dx
        offsetY = dy
        invalidate()
    }

    private fun stop() {
        active = false
        activePointer = -1
        offsetX = 0f
        offsetY = 0f
        handler.removeCallbacks(turnLoop)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) * 0.38f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2 * dp
        paint.color = 0xFF515B68.toInt()
        canvas.drawCircle(cx, cy, radius, paint)
        paint.style = Paint.Style.FILL
        paint.color = 0xFF171B20.toInt()
        canvas.drawCircle(cx, cy, radius * 0.70f, paint)
        canvas.drawCircle(cx + offsetX * radius * 0.65f, cy + offsetY * radius * 0.65f, radius * 0.26f, paint.apply { color = if (active) 0xFF42A5F5.toInt() else 0xFF39424D.toInt() })
        paint.color = Color.WHITE
        paint.textSize = 13 * resources.displayMetrics.scaledDensity
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("CAMERA", cx, cy + radius + 24 * dp, paint)
    }
}
