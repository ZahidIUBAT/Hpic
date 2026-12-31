package cc.hotpic.browser

import android.content.Context
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.widget.ImageView
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Minimal, dependency-free pinch/double-tap zoom for full-size photos.
 * Single taps are reported back so the viewer can navigate.
 */
class ZoomImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ImageView(context, attrs, defStyleAttr) {

    var onTap: ((Float) -> Unit)? = null

    /** Swipe down on an unzoomed picture asks the viewer to close. */
    var onDismiss: (() -> Unit)? = null

    /**
     * A straight up-or-down drag on the picture, for the viewer's volume and brightness.
     *
     * The delta is a fraction of the view's height and is positive for an upward drag,
     * which is the same convention the video surface uses, so the viewer applies both the
     * same way. [finished] marks the end of one gesture. While a picture is zoomed all
     * drags pan it and none of this fires.
     *
     * When this is set, a vertical drag is volume/brightness rather than "swipe down to
     * close": the picture is one surface and a single gesture cannot mean both. Closing
     * stays on the back gesture and the close button.
     */
    var onVerticalSwipe: ((deltaPercent: Float, x: Float, finished: Boolean) -> Unit)? = null

    /** True while the current gesture is a volume/brightness drag. */
    private var swiping = false

    /** When true the picture fills the view (crop) instead of fitting inside it. */
    var fill: Boolean = false
        set(value) {
            field = value
            resetToFit()
        }

    private val matrix = Matrix()
    private var scale = 1f
    private var baseScale = 1f
    private var translateX = 0f
    private var translateY = 0f
    private var laidOut = false
    private var dragY = 0f
    private var dismissing = false

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val factor = detector.scaleFactor
                if (factor.isNaN() || factor == 0f) return false
                val next = (scale * factor).coerceIn(1f, 8f)
                val ratio = next / scale
                if (ratio == 1f) return true
                translateX = (translateX - (detector.focusX - width / 2f)) * ratio + (detector.focusX - width / 2f)
                translateY = (translateY - (detector.focusY - height / 2f)) * ratio + (detector.focusY - height / 2f)
                scale = next
                applyTransform()
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onDoubleTap(event: MotionEvent): Boolean {
                scale = if (scale > 1.2f) 1f else 3f
                if (scale == 1f) {
                    translateX = 0f
                    translateY = 0f
                }
                applyTransform()
                return true
            }

            override fun onScroll(
                first: MotionEvent?,
                current: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                if (scale <= 1.02f) {
                    // Not zoomed: let sideways swipes page, take vertical swipes.
                    if (abs(distanceY) <= abs(distanceX)) return false
                    val swipe = onVerticalSwipe
                    if (swipe != null) {
                        // The listener wants the drag, so this is not a dismissal.
                        swiping = true
                        swipe(distanceY / height.coerceAtLeast(1), current.x, false)
                        return true
                    }
                    dragY -= distanceY
                    dismissing = true
                    translationY = dragY
                    alpha = (1f - abs(dragY) / (height.coerceAtLeast(1) * 1.6f)).coerceIn(0.35f, 1f)
                    return true
                }
                translateX -= distanceX
                translateY -= distanceY
                applyTransform()
                return true
            }

            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                onTap?.invoke(event.x)
                return true
            }

            override fun onFling(
                first: MotionEvent?,
                current: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean = false
        }
    )

    init {
        scaleType = ImageView.ScaleType.MATRIX
        isClickable = true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (scale > 1.02f) {
            // While zoomed the picture keeps the gesture; the pager must stand down.
            parent?.requestDisallowInterceptTouchEvent(true)
        }
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            if (swiping) {
                swiping = false
                onVerticalSwipe?.invoke(0f, event.x, true)
            }
            if (dismissing) settleDrag()
            performClick()
        }
        return true
    }

    private fun settleDrag() {
        dismissing = false
        val threshold = height * 0.22f
        if (abs(dragY) > threshold) {
            onDismiss?.invoke()
            // Leave the picture where it is; the viewer is closing anyway.
        } else {
            animate().translationY(0f).alpha(1f).setDuration(180).start()
            dragY = 0f
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        laidOut = true
        resetToFit()
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        if (laidOut) {
            resetToFit()
        } else {
            post { resetToFit() }
        }
    }

    fun resetToFit() {
        val picture = drawable ?: return
        val pictureWidth = picture.intrinsicWidth.toFloat()
        val pictureHeight = picture.intrinsicHeight.toFloat()
        if (pictureWidth <= 0f || pictureHeight <= 0f || width == 0 || height == 0) return
        baseScale = if (fill) {
            max(width / pictureWidth, height / pictureHeight)
        } else {
            min(width / pictureWidth, height / pictureHeight)
        }
        scale = 1f
        translateX = 0f
        translateY = 0f
        applyTransform()
    }

    private fun applyTransform() {
        val picture = drawable ?: return
        val pictureWidth = picture.intrinsicWidth.toFloat()
        val pictureHeight = picture.intrinsicHeight.toFloat()
        if (pictureWidth <= 0f || pictureHeight <= 0f) return

        val targetScale = baseScale * scale
        val contentWidth = pictureWidth * targetScale
        val contentHeight = pictureHeight * targetScale
        val maxX = max(0f, (contentWidth - width) / 2f)
        val maxY = max(0f, (contentHeight - height) / 2f)
        translateX = translateX.coerceIn(-maxX, maxX)
        translateY = translateY.coerceIn(-maxY, maxY)

        matrix.reset()
        matrix.postScale(targetScale, targetScale)
        matrix.postTranslate(
            (width - contentWidth) / 2f + translateX,
            (height - contentHeight) / 2f + translateY
        )
        imageMatrix = matrix
    }
}
