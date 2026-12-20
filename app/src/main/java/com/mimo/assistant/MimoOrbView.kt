package com.mimo.assistant

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.min

class MimoOrbView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var pulse = 1f

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)

        ValueAnimator.ofFloat(0.88f, 1.12f).apply {
            duration = 1400
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()

            addUpdateListener {
                pulse = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.30f * pulse

        paint.shader = RadialGradient(
            cx, cy, radius * 1.8f,
            intArrayOf(
                0xFFB8F4FF.toInt(),
                0xFF477BFF.toInt(),
                0xFF8B35D6.toInt(),
                0x00141623
            ),
            null,
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(cx, cy, radius * 1.8f, paint)
        paint.shader = null
    }
}
