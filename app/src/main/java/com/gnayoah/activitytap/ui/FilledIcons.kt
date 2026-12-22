package com.gnayoah.activitytap.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * 底栏用的实心图标：整块实心图形 + 镂空细节。
 * miuix 的符号图标库里没有"应用""设置"的实心版本，所以在这里手绘。
 */
object FilledIcons {

    /** 首页：一张实心卡片（左下镂空横条），后面叠一层浅色卡片边。 */
    val Apps: ImageVector by lazy {
        ImageVector.Builder("FilledApps", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black.copy(alpha = 0.45f))) {
                roundRect(4.5f, 4.5f, 15f, 2.4f, 1.2f)
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                roundRect(2f, 8f, 20f, 12f, 3f)
                roundRect(4.8f, 15.5f, 7.4f, 2.4f, 1.2f)
            }
        }.build()
    }

    /** 设置：上下两个胶囊开关，镂空圆点一右一左。 */
    val Settings: ImageVector by lazy {
        ImageVector.Builder("FilledSettings", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                roundRect(2f, 3.2f, 20f, 8.2f, 4.1f)
                circle(17.1f, 7.3f, 2.3f)
                roundRect(2f, 12.6f, 20f, 8.2f, 4.1f)
                circle(6.9f, 16.7f, 2.3f)
            }
        }.build()
    }
}

private fun PathBuilder.roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) {
    moveTo(x + r, y)
    lineTo(x + w - r, y)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + w, y1 = y + r)
    lineTo(x + w, y + h - r)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + w - r, y1 = y + h)
    lineTo(x + r, y + h)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x, y1 = y + h - r)
    lineTo(x, y + r)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x + r, y1 = y)
    close()
}

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx + r, cy)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = cx - r, y1 = cy)
    arcTo(r, r, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = cx + r, y1 = cy)
    close()
}
