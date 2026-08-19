package com.autonomy.launcher.ui

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup

class CellLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr) {

    companion object {
        const val COLUMN_COUNT = 4
        const val CELL_HEIGHT_DP = 80
        private const val INITIAL_ROWS = 20
    }

    private var occupiedRows = INITIAL_ROWS
    private var occupied = Array(occupiedRows) { IntArray(COLUMN_COUNT) { -1 } }

    val cellWidthPx: Int
        get() {
            val available = measuredWidth - paddingLeft - paddingRight
            return if (available > 0) available / COLUMN_COUNT else 0
        }

    val cellHeightPx: Int
        get() = (CELL_HEIGHT_DP * resources.displayMetrics.density).toInt()

    private fun ensureRows(requiredRows: Int) {
        if (requiredRows > occupiedRows) {
            val newRowCount = maxOf(requiredRows + 10, occupiedRows * 2)
            val newOccupied = Array(newRowCount) { IntArray(COLUMN_COUNT) { -1 } }
            for (r in 0 until occupiedRows) {
                for (c in 0 until COLUMN_COUNT) {
                    newOccupied[r][c] = occupied[r][c]
                }
            }
            occupied = newOccupied
            occupiedRows = newRowCount
        }
    }

    fun markOccupied(cellX: Int, cellY: Int, spanX: Int, spanY: Int, widgetId: Int) {
        ensureRows(cellY + spanY)
        for (r in cellY until (cellY + spanY)) {
            for (c in cellX until (cellX + spanX)) {
                if (r >= 0 && c in 0 until COLUMN_COUNT) {
                    occupied[r][c] = widgetId
                }
            }
        }
    }

    fun clearOccupied(cellX: Int, cellY: Int, spanX: Int, spanY: Int) {
        ensureRows(cellY + spanY)
        for (r in cellY until (cellY + spanY)) {
            for (c in cellX until (cellX + spanX)) {
                if (r in 0 until occupiedRows && c in 0 until COLUMN_COUNT) {
                    occupied[r][c] = -1
                }
            }
        }
    }

    fun clearAllOccupied() {
        for (r in 0 until occupiedRows) {
            for (c in 0 until COLUMN_COUNT) {
                occupied[r][c] = -1
            }
        }
    }

    fun canPlace(cellX: Int, cellY: Int, spanX: Int, spanY: Int, excludeWidgetId: Int = -1): Boolean {
        if (cellX < 0 || cellY < 0 || spanX <= 0 || spanY <= 0) return false
        if (cellX + spanX > COLUMN_COUNT) return false
        ensureRows(cellY + spanY)
        for (r in cellY until (cellY + spanY)) {
            for (c in cellX until (cellX + spanX)) {
                val owner = occupied[r][c]
                if (owner != -1 && owner != excludeWidgetId) {
                    return false
                }
            }
        }
        return true
    }

    fun findFirstAvailable(spanX: Int, spanY: Int): Pair<Int, Int> {
        val clampedSpanX = spanX.coerceIn(1, COLUMN_COUNT)
        val clampedSpanY = maxOf(1, spanY)
        var row = 0
        while (true) {
            ensureRows(row + clampedSpanY)
            for (col in 0..(COLUMN_COUNT - clampedSpanX)) {
                if (canPlace(col, row, clampedSpanX, clampedSpanY)) {
                    return Pair(col, row)
                }
            }
            row++
            if (row > 200) {
                return Pair(0, row)
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val availableWidth = width - paddingLeft - paddingRight
        val cellWidth = if (availableWidth > 0) availableWidth / COLUMN_COUNT else 0
        val cellHeight = cellHeightPx

        var maxOccupiedRow = 0

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue

            val lp = child.layoutParams
            if (lp is CellLayoutParams) {
                val childWidth = lp.spanX * cellWidth
                val childHeight = lp.spanY * cellHeight
                child.measure(
                    MeasureSpec.makeMeasureSpec(childWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(childHeight, MeasureSpec.EXACTLY)
                )
                val bottomRow = lp.cellY + lp.spanY
                if (bottomRow > maxOccupiedRow) {
                    maxOccupiedRow = bottomRow
                }
            }
        }

        val calculatedHeight = maxOccupiedRow * cellHeight + paddingTop + paddingBottom
        val finalHeight = maxOf(calculatedHeight, suggestedMinimumHeight)

        // Measure any non-CellLayoutParams overlay child (like ResizeFrame) to cover the full width and height
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue
            val lp = child.layoutParams
            if (lp !is CellLayoutParams) {
                child.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(finalHeight, MeasureSpec.EXACTLY)
                )
            }
        }

        setMeasuredDimension(
            resolveSize(width, widthMeasureSpec),
            resolveSize(finalHeight, heightMeasureSpec)
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val totalWidth = r - l
        val totalHeight = b - t
        val availableWidth = totalWidth - paddingLeft - paddingRight
        val cellWidth = if (availableWidth > 0) availableWidth / COLUMN_COUNT else 0
        val cellHeight = cellHeightPx
        val padLeft = paddingLeft
        val padTop = paddingTop

        for (i in 0 until childCount) {
            val child = getChildAt(i)
            if (child.visibility == View.GONE) continue

            val lp = child.layoutParams
            if (lp is CellLayoutParams) {
                val left = padLeft + lp.cellX * cellWidth
                val top = padTop + lp.cellY * cellHeight
                val right = left + lp.spanX * cellWidth
                val bottom = top + lp.spanY * cellHeight
                child.layout(left, top, right, bottom)
            } else {
                child.layout(0, 0, totalWidth, totalHeight)
            }
        }
    }

    override fun generateDefaultLayoutParams(): ViewGroup.LayoutParams {
        return LayoutParams(0, 0, COLUMN_COUNT, 2)
    }

    override fun generateLayoutParams(attrs: AttributeSet?): ViewGroup.LayoutParams {
        return LayoutParams(context, attrs)
    }

    override fun generateLayoutParams(p: ViewGroup.LayoutParams?): ViewGroup.LayoutParams {
        return when (p) {
            is CellLayoutParams -> LayoutParams(p)
            null -> LayoutParams(0, 0, COLUMN_COUNT, 2)
            else -> p
        }
    }

    override fun checkLayoutParams(p: ViewGroup.LayoutParams?): Boolean {
        return p != null
    }

    class LayoutParams : CellLayoutParams {
        constructor(cellX: Int, cellY: Int, spanX: Int, spanY: Int, widgetId: Int = -1) :
                super(cellX, cellY, spanX, spanY, widgetId)

        constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
        constructor(width: Int, height: Int) : super(width, height)
        constructor(source: ViewGroup.LayoutParams) : super(source)
    }
}
