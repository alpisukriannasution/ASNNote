package com.asnproject.asnnote.view

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.view.View
import android.view.ViewGroup
import android.view.animation.PathInterpolator
import androidx.core.content.ContextCompat
import com.asnproject.asnnote.R
import kotlin.math.hypot

/** Menutup layar dengan tampilan splash, lalu membuka isi aplikasi lewat lubang lingkaran yang melebar. */
@SuppressLint("ViewConstructor")
class RevealView(context: Context) : View(context) {

    private val splash = requireNotNull(ContextCompat.getDrawable(context, R.drawable.asn_splash))
    private val bgColor = ContextCompat.getColor(context, R.color.asn_bg)
    private val hole = Path()

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        startDelay = 120
        duration = resources.getInteger(R.integer.asn_motion_reveal).toLong()
        interpolator = PathInterpolator(0.4f, 0f, 0.2f, 1f)
        addUpdateListener {
            val radius = hypot(width / 2f, height / 2f) * it.animatedValue as Float
            hole.rewind()
            hole.addCircle(width / 2f, height / 2f, radius, Path.Direction.CW)
            invalidate()
            if (it.animatedFraction == 1f) post { (parent as? ViewGroup)?.removeView(this@RevealView) }
        }
    }

    init {
        isClickable = true
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.clipOutPath(hole)
        canvas.drawColor(bgColor)
        val half = (120 * resources.displayMetrics.density).toInt()
        splash.setBounds(width / 2 - half, height / 2 - half, width / 2 + half, height / 2 + half)
        splash.draw(canvas)
    }
}
