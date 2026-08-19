package com.autonomy.launcher.ui

import android.appwidget.AppWidgetHostView
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import kotlin.math.abs
import kotlin.math.hypot

class ResizeFrame @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private enum class Handle {
        NONE, LEFT, TOP, RIGHT, BOTTOM, REMOVE
    }

    var onResizeCommitted: ((widgetId: Int, newCellX: Int, newCellY: Int, newSpanX: Int, newSpanY: Int) -> Unit)? = null
    var onRemoveRequested: ((widgetId: Int, widgetView: View) -> Unit)? = null
    var onDismiss: (() -> Unit)? = null

    var widgetId: Int = -1
        private set
    var widgetView: View? = null
        private set
    private var cellLayout: CellLayout? = null

    private var currentCellX = 0
    private var currentCellY = 0
    private var currentSpanX = 4
    private var currentSpanY = 2

    private var minSpanX = 1
    private var minSpanY = 1

    private var activeHandle = Handle.NONE

    private val density = resources.displayMetrics.density

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        color = 0xFF2196F3.toInt()
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x142196F3.toInt()
    }

    private val handleFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFFFFFFF.toInt()
    }

    private val handleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        color = 0xFF1976D2.toInt()
    }

    // Primary green background for remove button
    private val removeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF47583A.toInt()
    }

    private val removeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f * density
        color = 0xFF5F7151.toInt()
    }

    // Secondary beige/cream color for the simple cross icon
    private val removeIconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f * density
        color = 0xFFEED5C8.toInt()
        strokeCap = Paint.Cap.ROUND
    }

    private val frameRect = RectF()
    private val removeButtonCenter = floatArrayOf(0f, 0f)
    private val removeButtonRadius = 12f * density
    private val handleTouchRadius = 36f * density
    private val pillRadius = 4.5f * density

    fun attachTo(
        parentLayout: CellLayout,
        targetView: View,
        targetWidgetId: Int,
        cellX: Int,
        cellY: Int,
        spanX: Int,
        spanY: Int,
        minSpanX: Int = 1,
        minSpanY: Int = 1
    ) {
        if (parent != null) {
            (parent as? ViewGroup)?.removeView(this)
        }

        val targetLp = targetView.layoutParams as? CellLayoutParams
        val actualCellX = targetLp?.cellX ?: cellX
        val actualCellY = targetLp?.cellY ?: cellY
        val actualSpanX = targetLp?.spanX ?: spanX
        val actualSpanY = targetLp?.spanY ?: spanY

        this.cellLayout = parentLayout
        this.widgetView = targetView
        this.widgetId = targetWidgetId
        this.currentCellX = actualCellX
        this.currentCellY = actualCellY
        this.currentSpanX = actualSpanX
        this.currentSpanY = actualSpanY
        this.minSpanX = maxOf(1, minSpanX)
        this.minSpanY = maxOf(1, minSpanY)

        val lp = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        parentLayout.addView(this, lp)
        bringToFront()
        invalidate()
    }

    fun detach() {
        cellLayout?.removeView(this)
        cellLayout = null
        widgetView = null
        widgetId = -1
    }

    private fun computeFrameRect(cellX: Int, cellY: Int, spanX: Int, spanY: Int, outRect: RectF) {
        val layout = cellLayout ?: return
        val padLeft = layout.paddingLeft.toFloat()
        val padTop = layout.paddingTop.toFloat()
        val cellWidth = layout.cellWidthPx.toFloat()
        val cellHeight = layout.cellHeightPx.toFloat()

        outRect.left = padLeft + cellX * cellWidth
        outRect.top = padTop + cellY * cellHeight
        outRect.right = outRect.left + spanX * cellWidth
        outRect.bottom = outRect.top + spanY * cellHeight
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val layout = cellLayout ?: return

        computeFrameRect(currentCellX, currentCellY, currentSpanX, currentSpanY, frameRect)

        val cornerRadius = 16f * density
        // Draw selection frame tint & border
        canvas.drawRoundRect(frameRect, cornerRadius, cornerRadius, fillPaint)
        canvas.drawRoundRect(frameRect, cornerRadius, cornerRadius, borderPaint)

        val centerX = frameRect.centerX()
        val centerY = frameRect.centerY()

        // Left handle (vertical pill)
        val leftHandleRect = RectF(
            frameRect.left - pillRadius,
            centerY - 14f * density,
            frameRect.left + pillRadius,
            centerY + 14f * density
        )
        canvas.drawRoundRect(leftHandleRect, pillRadius, pillRadius, handleFillPaint)
        canvas.drawRoundRect(leftHandleRect, pillRadius, pillRadius, handleStrokePaint)

        // Right handle (vertical pill)
        val rightHandleRect = RectF(
            frameRect.right - pillRadius,
            centerY - 14f * density,
            frameRect.right + pillRadius,
            centerY + 14f * density
        )
        canvas.drawRoundRect(rightHandleRect, pillRadius, pillRadius, handleFillPaint)
        canvas.drawRoundRect(rightHandleRect, pillRadius, pillRadius, handleStrokePaint)

        // Top handle (horizontal pill)
        val topHandleRect = RectF(
            centerX - 14f * density,
            frameRect.top - pillRadius,
            centerX + 14f * density,
            frameRect.top + pillRadius
        )
        canvas.drawRoundRect(topHandleRect, pillRadius, pillRadius, handleFillPaint)
        canvas.drawRoundRect(topHandleRect, pillRadius, pillRadius, handleStrokePaint)

        // Bottom handle (horizontal pill)
        val bottomHandleRect = RectF(
            centerX - 14f * density,
            frameRect.bottom - pillRadius,
            centerX + 14f * density,
            frameRect.bottom + pillRadius
        )
        canvas.drawRoundRect(bottomHandleRect, pillRadius, pillRadius, handleFillPaint)
        canvas.drawRoundRect(bottomHandleRect, pillRadius, pillRadius, handleStrokePaint)

        // Remove button at top-right inset so it is completely visible and never cut out
        val removeX = frameRect.right - removeButtonRadius - 4f * density
        val removeY = frameRect.top + removeButtonRadius + 4f * density
        removeButtonCenter[0] = removeX
        removeButtonCenter[1] = removeY

        canvas.drawCircle(removeX, removeY, removeButtonRadius, removeBgPaint)
        canvas.drawCircle(removeX, removeY, removeButtonRadius, removeStrokePaint)

        // Small, simple clean cross icon
        val iconSize = 3.5f * density
        canvas.drawLine(removeX - iconSize, removeY - iconSize, removeX + iconSize, removeY + iconSize, removeIconPaint)
        canvas.drawLine(removeX + iconSize, removeY - iconSize, removeX - iconSize, removeY + iconSize, removeIconPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val layout = cellLayout ?: return super.onTouchEvent(event)
        val x = event.x
        val y = event.y

        computeFrameRect(currentCellX, currentCellY, currentSpanX, currentSpanY, frameRect)
        val centerX = frameRect.centerX()
        val centerY = frameRect.centerY()

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                // Check remove button
                val distRemove = hypot((x - removeButtonCenter[0]).toDouble(), (y - removeButtonCenter[1]).toDouble())
                if (distRemove <= removeButtonRadius * 1.8f) {
                    activeHandle = Handle.REMOVE
                    return true
                }

                // Check handles
                if (abs(x - frameRect.right) <= handleTouchRadius && abs(y - centerY) <= handleTouchRadius * 1.5f) {
                    activeHandle = Handle.RIGHT
                } else if (abs(x - frameRect.left) <= handleTouchRadius && abs(y - centerY) <= handleTouchRadius * 1.5f) {
                    activeHandle = Handle.LEFT
                } else if (abs(y - frameRect.bottom) <= handleTouchRadius && abs(x - centerX) <= handleTouchRadius * 1.5f) {
                    activeHandle = Handle.BOTTOM
                } else if (abs(y - frameRect.top) <= handleTouchRadius && abs(x - centerX) <= handleTouchRadius * 1.5f) {
                    activeHandle = Handle.TOP
                } else if (frameRect.contains(x, y)) {
                    activeHandle = Handle.NONE
                } else {
                    activeHandle = Handle.NONE
                }

                if (activeHandle != Handle.NONE) {
                    parent?.requestDisallowInterceptTouchEvent(true)
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (activeHandle == Handle.NONE || activeHandle == Handle.REMOVE) {
                    return true
                }

                val padLeft = layout.paddingLeft.toFloat()
                val padTop = layout.paddingTop.toFloat()
                val cellWidth = layout.cellWidthPx.toFloat()
                val cellHeight = layout.cellHeightPx.toFloat()

                if (cellWidth <= 0f || cellHeight <= 0f) return true

                var hasChanged = false

                when (activeHandle) {
                    Handle.RIGHT -> {
                        val deltaX = x - (padLeft + currentCellX * cellWidth)
                        val rawSpanX = (deltaX / cellWidth + 0.5f).toInt()
                        val maxSpanX = CellLayout.COLUMN_COUNT - currentCellX
                        val candidateSpanX = rawSpanX.coerceIn(minSpanX, maxSpanX)
                        if (candidateSpanX != currentSpanX && layout.canPlace(currentCellX, currentCellY, candidateSpanX, currentSpanY, widgetId)) {
                            layout.clearOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY)
                            currentSpanX = candidateSpanX
                            layout.markOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY, widgetId)
                            hasChanged = true
                        }
                    }
                    Handle.LEFT -> {
                        val fixedRightCol = currentCellX + currentSpanX
                        val rawCellX = (((x - padLeft) / cellWidth) + 0.5f).toInt()
                        val maxCellX = fixedRightCol - minSpanX
                        val candidateCellX = rawCellX.coerceIn(0, maxCellX)
                        val candidateSpanX = fixedRightCol - candidateCellX
                        if ((candidateCellX != currentCellX || candidateSpanX != currentSpanX) &&
                            layout.canPlace(candidateCellX, currentCellY, candidateSpanX, currentSpanY, widgetId)
                        ) {
                            layout.clearOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY)
                            currentCellX = candidateCellX
                            currentSpanX = candidateSpanX
                            layout.markOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY, widgetId)
                            hasChanged = true
                        }
                    }
                    Handle.BOTTOM -> {
                        val deltaY = y - (padTop + currentCellY * cellHeight)
                        val rawSpanY = (deltaY / cellHeight + 0.5f).toInt()
                        val candidateSpanY = maxOf(minSpanY, rawSpanY)
                        if (candidateSpanY != currentSpanY && layout.canPlace(currentCellX, currentCellY, currentSpanX, candidateSpanY, widgetId)) {
                            layout.clearOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY)
                            currentSpanY = candidateSpanY
                            layout.markOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY, widgetId)
                            hasChanged = true
                        }
                    }
                    Handle.TOP -> {
                        val fixedBottomRow = currentCellY + currentSpanY
                        val rawCellY = (((y - padTop) / cellHeight) + 0.5f).toInt()
                        val maxCellY = fixedBottomRow - minSpanY
                        val candidateCellY = rawCellY.coerceIn(0, maxCellY)
                        val candidateSpanY = fixedBottomRow - candidateCellY
                        if ((candidateCellY != currentCellY || candidateSpanY != currentSpanY) &&
                            layout.canPlace(currentCellX, candidateCellY, currentSpanX, candidateSpanY, widgetId)
                        ) {
                            layout.clearOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY)
                            currentCellY = candidateCellY
                            currentSpanY = candidateSpanY
                            layout.markOccupied(currentCellX, currentCellY, currentSpanX, currentSpanY, widgetId)
                            hasChanged = true
                        }
                    }
                    else -> Unit
                }

                if (hasChanged) {
                    val target = widgetView
                    if (target != null) {
                        val lp = target.layoutParams as? CellLayoutParams
                        if (lp != null) {
                            lp.cellX = currentCellX
                            lp.cellY = currentCellY
                            lp.spanX = currentSpanX
                            lp.spanY = currentSpanY
                            layout.requestLayout()
                            if (target is AppWidgetHostView) {
                                WidgetGridHelper.updateWidgetSize(
                                    context,
                                    widgetId,
                                    target,
                                    currentSpanX,
                                    currentSpanY,
                                    layout.cellWidthPx,
                                    layout.cellHeightPx,
                                    density
                                )
                            }
                        }
                    }
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                if (activeHandle == Handle.REMOVE) {
                    val distRemove = hypot((x - removeButtonCenter[0]).toDouble(), (y - removeButtonCenter[1]).toDouble())
                    if (distRemove <= removeButtonRadius * 2.0f) {
                        widgetView?.let { view ->
                            onRemoveRequested?.invoke(widgetId, view)
                        }
                    }
                } else if (activeHandle != Handle.NONE) {
                    onResizeCommitted?.invoke(widgetId, currentCellX, currentCellY, currentSpanX, currentSpanY)
                } else {
                    if (!frameRect.contains(x, y)) {
                        onDismiss?.invoke()
                        detach()
                    }
                }
                activeHandle = Handle.NONE
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                activeHandle = Handle.NONE
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
