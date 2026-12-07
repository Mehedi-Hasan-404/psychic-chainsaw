package com.shorts.liquidglasskeyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View

class KeyboardView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    interface Listener {
        fun onChar(ch: String)
        fun onBackspace()
        fun onSpace()
        fun onEnter()
        fun onSymbolsToggle()
        fun onEmoji()
    }

    var listener: Listener? = null
    private var showingSymbols = false
    private var shiftOn = false
    private var capsLock = false

    private var rows: List<List<KeyDef>> = KeyboardLayout.lettersRows

    private data class Hit(val key: KeyDef, val rect: RectF)
    private var hitRects: List<Hit> = emptyList()
    private var pressedIndex = -1

    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val legPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f }

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
    }

    fun refreshLayout(symbols: Boolean) {
        showingSymbols = symbols
        rows = if (symbols) KeyboardLayout.symbolsRows else KeyboardLayout.lettersRows
        if (width > 0 && height > 0) layoutKeys(width.toFloat(), height.toFloat())
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val rowHeight = (width / 8.2f).toInt()
        val height = rowHeight * rows.size + 16
        setMeasuredDimension(width, height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        layoutKeys(w.toFloat(), h.toFloat())
    }

    private fun layoutKeys(w: Float, h: Float) {
        val hits = mutableListOf<Hit>()
        val rowHeight = h / rows.size
        rows.forEachIndexed { r, row ->
            val totalFlex = row.sumOf { it.flex.toDouble() }.toFloat()
            var x = 0f
            val y = r * rowHeight
            row.forEach { key ->
                val keyWidth = (key.flex / totalFlex) * w
                val rect = RectF(x + 4, y + 4, x + keyWidth - 4, y + rowHeight - 4)
                hits.add(Hit(key, rect))
                x += keyWidth
            }
        }
        hitRects = hits
    }

    private fun theme() = ThemeManager.colorsFor(context)
    private fun isTypewriter() = ThemeManager.getTheme(context) == KeyboardTheme.TYPEWRITER
    private fun isGlass() = ThemeManager.getTheme(context) == KeyboardTheme.LIQUID_GLASS

    override fun onDraw(canvas: Canvas) {
        val colors = theme()
        bgPaint.color = colors.background
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        hitRects.forEachIndexed { index, hit ->
            drawKey(canvas, hit, index == pressedIndex, colors)
        }
    }

    private fun drawKey(canvas: Canvas, hit: Hit, pressed: Boolean, colors: ThemeColors) {
        val r = hit.rect
        val label = labelFor(hit.key.action)

        if (isTypewriter()) {
            val cx = r.centerX(); val cy = r.centerY()
            val radius = minOf(r.width(), r.height()) / 2.2f
            keyPaint.shader = null
            keyPaint.color = if (pressed) colors.keyPressed else colors.keyFill
            canvas.drawCircle(cx, cy, radius, keyPaint)
            strokePaint.color = colors.keyStroke
            canvas.drawCircle(cx, cy, radius, strokePaint)
            legPaint.color = colors.keyStroke
            for (i in -1..1) {
                canvas.drawLine(cx, cy - radius, cx + i * radius * 0.6f, cy - radius * 2.1f, legPaint)
            }
            textPaint.color = if (isAccentKey(hit.key.action)) colors.accent else colors.text
            textPaint.textSize = radius * 0.95f
            textPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            canvas.drawText(label, cx, cy + radius * 0.35f, textPaint)
        } else {
            val radius = if (isGlass()) 28f else 14f
            if (isGlass()) {
                keyPaint.shader = LinearGradient(
                    r.left, r.top, r.left, r.bottom,
                    withAlpha(colors.keyFill, if (pressed) 0xEE else 0x77),
                    withAlpha(colors.keyFill, if (pressed) 0xBB else 0x33),
                    Shader.TileMode.CLAMP
                )
            } else {
                keyPaint.shader = null
                keyPaint.color = if (pressed) colors.keyPressed else colors.keyFill
            }
            canvas.drawRoundRect(r, radius, radius, keyPaint)
            keyPaint.shader = null

            if (isGlass()) {
                strokePaint.color = withAlpha(Color.WHITE, 0x66)
                canvas.drawLine(r.left + radius, r.top + 2, r.right - radius, r.top + 2, strokePaint)
            }
            strokePaint.color = colors.keyStroke
            canvas.drawRoundRect(r, radius, radius, strokePaint)

            textPaint.color = if (isAccentKey(hit.key.action)) colors.accent else colors.text
            textPaint.textSize = r.height() * 0.38f
            textPaint.typeface = Typeface.DEFAULT
            canvas.drawText(label, r.centerX(), r.centerY() + textPaint.textSize * 0.32f, textPaint)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or (alpha shl 24)

    private fun isAccentKey(action: KeyAction) = action is KeyAction.Enter || action is KeyAction.Backspace

    private fun labelFor(action: KeyAction): String = when (action) {
        is KeyAction.Char -> if (shiftOn || capsLock) action.upper else action.lower
        is KeyAction.Shift -> if (capsLock) "\u21EA" else "\u21E7"
        is KeyAction.Backspace -> "\u232B"
        is KeyAction.Space -> " "
        is KeyAction.Enter -> "\u23CE"
        is KeyAction.SymbolsToggle -> if (showingSymbols) "ABC" else "?123"
        is KeyAction.Emoji -> "\u263A"
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                pressedIndex = hitRects.indexOfFirst { it.rect.contains(event.x, event.y) }
                invalidate()
            }
            MotionEvent.ACTION_UP -> {
                val index = hitRects.indexOfFirst { it.rect.contains(event.x, event.y) }
                if (index >= 0) handleKey(hitRects[index].key.action)
                pressedIndex = -1
                invalidate()
            }
            MotionEvent.ACTION_CANCEL -> {
                pressedIndex = -1
                invalidate()
            }
        }
        return true
    }

    private fun handleKey(action: KeyAction) {
        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        when (action) {
            is KeyAction.Char -> {
                listener?.onChar(if (shiftOn || capsLock) action.upper else action.lower)
                if (shiftOn && !capsLock) {
                    shiftOn = false
                    invalidate()
                }
            }
            is KeyAction.Shift -> {
                if (shiftOn) {
                    capsLock = true
                    shiftOn = false
                } else if (capsLock) {
                    capsLock = false
                } else {
                    shiftOn = true
                }
                invalidate()
            }
            is KeyAction.Backspace -> listener?.onBackspace()
            is KeyAction.Space -> listener?.onSpace()
            is KeyAction.Enter -> listener?.onEnter()
            is KeyAction.SymbolsToggle -> {
                refreshLayout(!showingSymbols)
                listener?.onSymbolsToggle()
            }
            is KeyAction.Emoji -> listener?.onEmoji()
        }
    }

    fun resetShift() {
        if (!capsLock) shiftOn = false
        invalidate()
    }
}
