package com.autonomy.launcher.ui

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup

open class CellLayoutParams : ViewGroup.MarginLayoutParams {
    var cellX: Int = 0
    var cellY: Int = 0
    var spanX: Int = 4
    var spanY: Int = 2
    var widgetId: Int = -1

    constructor(
        cellX: Int = 0,
        cellY: Int = 0,
        spanX: Int = 4,
        spanY: Int = 2,
        widgetId: Int = -1
    ) : super(WRAP_CONTENT, WRAP_CONTENT) {
        this.cellX = cellX
        this.cellY = cellY
        this.spanX = spanX
        this.spanY = spanY
        this.widgetId = widgetId
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(width: Int, height: Int) : super(width, height)
    constructor(source: ViewGroup.LayoutParams) : super(source) {
        if (source is CellLayoutParams) {
            this.cellX = source.cellX
            this.cellY = source.cellY
            this.spanX = source.spanX
            this.spanY = source.spanY
            this.widgetId = source.widgetId
        }
    }
}
