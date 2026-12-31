package cc.hotpic.browser

import android.content.Context
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.FrameLayout
import kotlin.math.abs
import kotlin.math.hypot

/**
 * The invisible glass on top of the video surface.
 *
 * A tap toggles the controls, a double tap jumps 10 seconds, a sideways drag
 * seeks and a vertical drag changes brightness (left half) or volume (right
 * half) — the gestures people already expect from a video player.
 */
class GestureOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    interface Listener {
        fun onTap()
        fun onDoubleTap(x: Float)
        fun onSeek(totalMs: Long, finished: Boolean)
        fun onVolume(deltaPercent: Float, finished: Boolean)
        fun onBrightness(deltaPercent: Float, finished: Boolean)
    }

    var listener: Listener? = null

    /**
     * A pinch, reported as the cumulative factor of that one gesture (1 = unchanged).
     *
     * The video surface is zoomed with it: a clip that was shot with the interesting part
     * in a corner can be pulled closer without leaving the player. Reported gesture-wide
     * rather than as increments, so the viewer can clamp it to its own limits and the
     * picture cannot drift.
     */
    var onPinch: ((Float) -> Unit)? = null

    private var pinchSpan = 0f
    private var pinchTotal = 1f

    private val slop: Float = 18f * resources.displayMetrics.density
    private val detector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                listener?.onTap()
                return true
            }

            override fun onDoubleTap(event: MotionEvent): Boolean {
                listener?.onDoubleTap(event.x)
                return true
            }
        }
    )

    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var lastY = 0f
    private var mode = MODE_NONE
    private var seekTotal = 0L
    private var volumeTotal = 0f
    private var brightnessTotal = 0f

    init {
        isClickable = true
        setWillNotDraw(true)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        detector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                lastX = event.x
                lastY = event.y
                mode = MODE_NONE
                seekTotal = 0
                volumeTotal = 0f
                brightnessTotal = 0f
                pinchSpan = 0f
                pinchTotal = 1f
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2 && onPinch != null) {
                    mode = MODE_PINCH
                    pinchSpan = span(event)
                    pinchTotal = 1f
                }
            }

            MotionEvent.ACTION_MOVE -> {
                if (mode == MODE_PINCH) {
                    if (event.pointerCount >= 2) {
                        val current = span(event)
                        if (pinchSpan > 1f && current > 1f) {
                            pinchTotal *= current / pinchSpan
                            onPinch?.invoke(pinchTotal)
                        }
                        pinchSpan = current
                    }
                    return true
                }
                if (mode == MODE_IGNORE) return true
                if (mode == MODE_NONE) {
                    val dx = event.x - downX
                    val dy = event.y - downY
                    if (hypot(dx, dy) > slop) {
                        mode = if (abs(dx) > abs(dy)) {
                            MODE_SEEK
                        } else if (downX < width / 2f) {
                            MODE_BRIGHTNESS
                        } else {
                            MODE_VOLUME
                        }
                        parent?.requestDisallowInterceptTouchEvent(true)
                    }
                }
                when (mode) {
                    MODE_SEEK -> {
                        val span = width.coerceAtLeast(1)
                        val delta = ((event.x - lastX) / span) * SEEK_WINDOW_MS
                        seekTotal += delta.toLong()
                        lastX = event.x
                        listener?.onSeek(seekTotal, false)
                    }

                    MODE_VOLUME -> {
                        val delta = (lastY - event.y) / height.coerceAtLeast(1)
                        volumeTotal += delta
                        lastY = event.y
                        listener?.onVolume(volumeTotal, false)
                    }

                    MODE_BRIGHTNESS -> {
                        val delta = (lastY - event.y) / height.coerceAtLeast(1)
                        brightnessTotal += delta
                        lastY = event.y
                        listener?.onBrightness(brightnessTotal, false)
                    }
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {
                // One finger left on the glass after a pinch is not a new drag: it would
                // jump volume from wherever the pinch left the thumb.
                if (mode == MODE_PINCH) mode = MODE_IGNORE
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                when (mode) {
                    MODE_SEEK -> listener?.onSeek(seekTotal, true)
                    MODE_VOLUME -> listener?.onVolume(volumeTotal, true)
                    MODE_BRIGHTNESS -> listener?.onBrightness(brightnessTotal, true)
                }
                mode = MODE_NONE
            }
        }
        return true
    }

    private fun span(event: MotionEvent): Float {
        if (event.pointerCount < 2) return 0f
        return hypot(event.getX(0) - event.getX(1), event.getY(0) - event.getY(1))
    }

    companion object {
        private const val MODE_NONE = 0
        private const val MODE_SEEK = 1
        private const val MODE_VOLUME = 2
        private const val MODE_BRIGHTNESS = 3
        private const val MODE_PINCH = 4
        private const val MODE_IGNORE = 5
        private const val SEEK_WINDOW_MS = 90000f
    }
}
