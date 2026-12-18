package com.shilapi.xcertplay

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.Drawable
import kotlin.math.max

/** Page background from the icon: indigo night, a violet glow top-right and an amber one bottom-left. */
internal class WamdaGlowBackground(
    private val base: Int,
    private val violet: Int,
    private val amber: Int,
    private val light: Boolean,
) : Drawable() {
    private val violetPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val amberPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onBoundsChange(bounds: Rect) {
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        if (w <= 0f || h <= 0f) return
        val r = max(w, h)
        violetPaint.shader = RadialGradient(bounds.left + w * .92f, bounds.top + h * .02f, r * .62f,
            intArrayOf(alpha(violet, if (light) .16f else .30f), alpha(violet, 0f)), null, Shader.TileMode.CLAMP)
        amberPaint.shader = RadialGradient(bounds.left + w * .04f, bounds.top + h * 1.02f, r * .5f,
            intArrayOf(alpha(amber, if (light) .14f else .16f), alpha(amber, 0f)), null, Shader.TileMode.CLAMP)
    }

    override fun draw(canvas: Canvas) {
        canvas.drawColor(base)
        canvas.drawRect(bounds, violetPaint)
        canvas.drawRect(bounds, amberPaint)
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) = Unit
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE

    private fun alpha(color: Int, a: Float) = Color.argb((a * 255).toInt(), Color.red(color), Color.green(color), Color.blue(color))
}
