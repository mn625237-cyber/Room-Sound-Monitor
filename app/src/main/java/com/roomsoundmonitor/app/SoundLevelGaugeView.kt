package com.roomsoundmonitor.app

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.content.res.Configuration
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class SoundLevelGaugeView(context: Context) : View(context) {
    private val density = resources.displayMetrics.density
    private val blue = Color.rgb(29, 86, 230)
    private val activeGreen = Color.rgb(34, 197, 94)
    private val muted = Color.rgb(125, 125, 125)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = android.graphics.Typeface.DEFAULT_BOLD }
    private val secondaryPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val idlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val hubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val buttonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val arcRect = RectF()
    private val buttonRect = RectF()
    private var active = false
    private var level = 0f
    private var morph = 0f
    private var animator: ValueAnimator? = null
    private var morphAnimator: ValueAnimator? = null

    init {
        isClickable = true
        isFocusable = true
        minimumHeight = dp(250)
        contentDescription = "بدء المراقبة"
    }

    fun setMonitoringActive(value: Boolean) {
        if (active == value) return
        active = value
        morphAnimator?.cancel()
        morphAnimator = ValueAnimator.ofFloat(morph, if (value) 1f else 0f).apply {
            duration = 360L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                morph = it.animatedValue as Float
                contentDescription = if (active) "إيقاف المراقبة، مستوى الصوت الرقمي ${level.toInt()} بالمئة" else "بدء المراقبة"
                invalidate()
            }
            start()
        }
        announceForAccessibility(if (value) "بدأت المراقبة" else "توقفت المراقبة")
        invalidate()
    }

    fun setLevel(value: Int) {
        val target = value.coerceIn(0, 100) / 100f
        animator?.cancel()
        animator = ValueAnimator.ofFloat(level, target).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                level = it.animatedValue as Float
                if (active) invalidate()
            }
            start()
        }
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        info.className = "android.widget.Button"
        info.isClickable = true
        info.contentDescription = contentDescription
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val centerX = width / 2f
        val centerY = height * 0.43f
        val radius = min(width, height) * 0.31f
        val stroke = dp(12).toFloat()

        if (morph < 0.99f) {
            val idleRadius = radius * (1f - 0.10f * morph)
            idlePaint.color = Color.rgb(232, 240, 255)
            canvas.drawCircle(centerX, centerY, idleRadius + dp(8), idlePaint)
            idlePaint.color = blue
            canvas.drawCircle(centerX, centerY, idleRadius, idlePaint)
            textPaint.color = Color.WHITE
            textPaint.textSize = dp(18).toFloat()
            drawCentered(canvas, "بدء المراقبة", centerX, centerY + dp(6).toFloat(), textPaint)
        }

        if (morph > 0.01f) {
            arcRect.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
            arcPaint.strokeWidth = stroke
            arcPaint.color = Color.rgb(220, 228, 240)
            canvas.drawArc(arcRect, 135f, 270f * morph, false, arcPaint)
            arcPaint.color = blue
            canvas.drawArc(arcRect, 135f, 270f * morph * level, false, arcPaint)

            val angle = Math.toRadians((135f + 270f * level).toDouble())
            val needleLength = radius - dp(8)
            val endX = centerX + cos(angle).toFloat() * needleLength
            val endY = centerY + sin(angle).toFloat() * needleLength
            needlePaint.strokeWidth = dp(4).toFloat()
            needlePaint.color = blue
            canvas.drawLine(centerX, centerY, endX, endY, needlePaint)
            hubPaint.color = blue
            canvas.drawCircle(centerX, centerY, dp(9).toFloat(), hubPaint)

            textPaint.color = if (isDarkTheme()) Color.WHITE else Color.rgb(17, 17, 17)
            textPaint.textSize = dp(28).toFloat()
            drawCentered(canvas, "${(level * 100).toInt()}%", centerX, centerY + dp(92).toFloat(), textPaint)
            secondaryPaint.color = muted
            secondaryPaint.textSize = dp(13).toFloat()
            drawCentered(canvas, "مستوى الصوت الرقمي", centerX, centerY + dp(116).toFloat(), secondaryPaint)
        }

        if (active) {
            buttonRect.set(
                centerX - dp(82),
                height - dp(50).toFloat(),
                centerX + dp(82),
                height - dp(10).toFloat()
            )
            buttonPaint.color = blue
            canvas.drawRoundRect(buttonRect, dp(14).toFloat(), dp(14).toFloat(), buttonPaint)
            secondaryPaint.color = Color.WHITE
            secondaryPaint.textSize = dp(14).toFloat()
            drawCentered(canvas, "إيقاف المراقبة", centerX, height - dp(24).toFloat(), secondaryPaint)
        }
    }

    private fun drawCentered(canvas: Canvas, text: String, x: Float, baseline: Float, paint: Paint) {
        canvas.drawText(text, x - paint.measureText(text) / 2f, baseline, paint)
    }

    private fun dp(value: Int): Int = (value * density).toInt()

    private fun isDarkTheme(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    override fun onDetachedFromWindow() {
        animator?.cancel()
        morphAnimator?.cancel()
        super.onDetachedFromWindow()
    }
}
