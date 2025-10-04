package com.ardakazanci.hearthprogress

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.min

class ProgressShape(private val thickness: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path().apply {
            val minSide = min(size.width, size.height)
            val outerRadius = minSide / 2f
            val innerRadius = (outerRadius - with(density) { thickness.toPx() }).coerceAtLeast(0f)
            addOval(Rect(center = Offset(size.width / 2, size.height / 2), radius = outerRadius))
            addOval(Rect(center = Offset(size.width / 2, size.height / 2), radius = innerRadius))
            fillType = PathFillType.Companion.EvenOdd
        }
        return Outline.Generic(path)
    }
}