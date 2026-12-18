package com.shilapi.xcertplay

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.View
import com.shilapi.xcertplay.host.R
import android.view.animation.LinearInterpolator

/**
 * Wamda's home picture: the app icon's car screen, phone and flash, drawn live so it shows the connection
 * state. READY dims the car screen, CONNECTING pulses the flash, CONNECTED lights the screen, PROBLEM adds a
 * red badge. Drawn in the icon's own 1024-unit space and scaled to fit.
 */
internal class WamdaStatusScene(context: Context, private val night: Boolean) : View(context) {
    enum class State { READY, CONNECTING, CONNECTED, PROBLEM }

    var state: State = State.READY
        set(value) {
            if (field == value) return
            field = value
            updateAnimation()
            invalidate()
        }

    private var pulse = 1f
    private var animator: ValueAnimator? = null
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val display = Path().apply {
        moveTo(262f, 352f); quadTo(262f, 300f, 314f, 300f); lineTo(710f, 300f)
        quadTo(762f, 300f, 762f, 352f); lineTo(762f, 516f); quadTo(762f, 560f, 718f, 566f)
        quadTo(512f, 604f, 306f, 566f); quadTo(262f, 560f, 262f, 516f); close()
    }
    private val bolt = Path().apply {
        moveTo(494f, 372f); lineTo(412f, 486f); lineTo(466f, 486f); lineTo(440f, 570f)
        lineTo(530f, 446f); lineTo(476f, 446f); lineTo(506f, 372f); close()
    }
    private val gap = if (night) Color.rgb(13, 18, 34) else Color.rgb(238, 240, 247)
    private val amber = Color.rgb(255, 181, 71)

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    private fun updateAnimation() {
        animator?.cancel(); animator = null; pulse = 1f
        if (state != State.PROBLEM && isAttachedToWindow && animatorsEnabled()) {
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                // A calm breath while waiting or connected, a quick flash while connecting.
                duration = if (state == State.CONNECTING) 1100 else 3600
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    val t = it.animatedValue as Float
                    pulse = 0.35f + 0.65f * (0.5f + 0.5f * kotlin.math.cos(t * 2 * Math.PI).toFloat())
                    invalidate()
                }
                start()
            }
        }
    }

    // Stop the breathing glow whenever the home screen is hidden (for example while CarPlay is showing),
    // so it never takes GPU time from the video.
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) updateAnimation() else { animator?.cancel(); animator = null }
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); updateAnimation() }
    override fun onDetachedFromWindow() { animator?.cancel(); animator = null; super.onDetachedFromWindow() }

    private val picture = android.graphics.BitmapFactory.decodeResource(resources, R.drawable.wamda_scene)
    private val clip = Path()

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        val side = minOf(w, h)
        val left = (w - side) / 2f; val top = (h - side) / 2f
        val cx = w / 2f; val cy = h / 2f
        // Breathing brand glows behind the icon: violet from the top right, amber from the bottom left.
        val breathe = when (state) { State.CONNECTING -> pulse; State.CONNECTED -> 0.8f + 0.2f * pulse; State.READY -> 0.35f + 0.4f * pulse; State.PROBLEM -> 0.3f }
        val k = if (night) 1f else 0.5f
        paint.shader = RadialGradient(cx + side * 0.36f, cy - side * 0.34f, side * 0.62f,
            Color.argb((150 * breathe * k).toInt(), 123, 108, 240), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = RadialGradient(cx - side * 0.36f, cy + side * 0.36f, side * 0.6f,
            Color.argb((140 * breathe * k).toInt(), 255, 168, 69), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, paint)
        paint.shader = null

        // The icon itself. In light mode only its tile shows, so its dark backdrop never draws a box.
        val dst = RectF(left, top, left + side, top + side)
        canvas.save()
        if (!night) {
            val inset = side * 0.115f
            clip.reset()
            clip.addRoundRect(RectF(dst.left + inset, dst.top + inset, dst.right - inset, dst.bottom - inset),
                side * 0.18f, side * 0.18f, Path.Direction.CW)
            canvas.clipPath(clip)
        }
        paint.isFilterBitmap = true
        paint.alpha = when (state) { State.READY -> 235; State.PROBLEM -> 150; else -> 255 }
        canvas.drawBitmap(picture, null, dst, paint)
        paint.alpha = 255
        canvas.restore()

        // The spark flares while connecting and stays lit once connected.
        val sx = left + side * 0.583f; val sy = top + side * 0.496f
        val flare = when (state) { State.CONNECTING -> pulse; State.CONNECTED -> 0.7f; else -> 0f }
        if (flare > 0f) {
            paint.shader = RadialGradient(sx, sy, side * 0.16f, Color.argb((210 * flare).toInt(), 255, 190, 90),
                Color.TRANSPARENT, Shader.TileMode.CLAMP)
            canvas.drawCircle(sx, sy, side * 0.16f, paint)
            paint.shader = null
        }

        if (state == State.PROBLEM) {
            val bx = left + side * 0.76f; val by = top + side * 0.25f; val r = side * 0.07f
            paint.color = gap; canvas.drawCircle(bx, by, r * 1.2f, paint)
            paint.color = Color.rgb(214, 64, 76); canvas.drawCircle(bx, by, r, paint)
            paint.style = Paint.Style.STROKE; paint.strokeWidth = r * 0.24f; paint.strokeCap = Paint.Cap.ROUND
            paint.color = Color.WHITE
            val d = r * 0.38f
            canvas.drawLine(bx - d, by - d, bx + d, by + d, paint); canvas.drawLine(bx + d, by - d, bx - d, by + d, paint)
            paint.style = Paint.Style.FILL
        }
    }
}

private fun animatorsEnabled(): Boolean =
    if (android.os.Build.VERSION.SDK_INT >= 26) ValueAnimator.areAnimatorsEnabled() else true
