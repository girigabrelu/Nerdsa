// Mee app package name ki marchandi
package com.nerpy.dsa.avatar

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import androidx.core.graphics.PathParser

data class Avatar(val id: String, val bg: String, val layers: List<Pair<String, String>>)

object NerdsaAvatars {
    val all: List<Avatar> = listOf(
        Avatar("cat", "#FFE082", listOf("#F28C38" to "M24 50L24 18L48 32ZM76 50L76 18L52 32Z", "#F28C38" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#E75480" to "M45 62a5 3.5 0 1 0 10 0a5 3.5 0 1 0 -10 0Z", "#22313F" to "M42 67Q50 76 58 67Z")),
        Avatar("dog", "#90CAF9", listOf("#D9A066" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#8D5A3B" to "M13 52a9 20 0 1 0 18 0a9 20 0 1 0 -18 0ZM69 52a9 20 0 1 0 18 0a9 20 0 1 0 -18 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#22313F" to "M45 63a5 3.5 0 1 0 10 0a5 3.5 0 1 0 -10 0Z", "#22313F" to "M42 70Q50 79 58 70Z")),
        Avatar("panda", "#A5D6A7", listOf("#22313F" to "M16 32a12 12 0 1 0 24 0a12 12 0 1 0 -24 0ZM60 32a12 12 0 1 0 24 0a12 12 0 1 0 -24 0Z", "#FFFFFF" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#22313F" to "M31 52a8 10 0 1 0 16 0a8 10 0 1 0 -16 0ZM53 52a8 10 0 1 0 16 0a8 10 0 1 0 -16 0Z", "#FFFFFF" to "M36 52a3 3 0 1 0 6 0a3 3 0 1 0 -6 0ZM58 52a3 3 0 1 0 6 0a3 3 0 1 0 -6 0Z", "#22313F" to "M45 65a5 3.5 0 1 0 10 0a5 3.5 0 1 0 -10 0Z", "#22313F" to "M42 70Q50 79 58 70Z")),
        Avatar("fox", "#B39DDB", listOf("#E8622C" to "M24 50L24 18L48 32ZM76 50L76 18L52 32Z", "#E8622C" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#FFFFFF" to "M23 60Q40 62 50 74Q60 62 77 60Q70 84 50 84Q30 84 23 60Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#22313F" to "M45 70a5 3.5 0 1 0 10 0a5 3.5 0 1 0 -10 0Z")),
        Avatar("robot", "#546E7A", listOf("#CFD8DC" to "M48 16h4v14h-4ZM22 30h56v50h-56Z", "#FF5252" to "M45 16a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z", "#22313F" to "M29 40h42v18h-42Z", "#64FFDA" to "M35 49a5 5 0 1 0 10 0a5 5 0 1 0 -10 0ZM55 49a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z", "#22313F" to "M36 66h28v6h-28Z")),
        Avatar("alien", "#311B92", listOf("#8BE28B" to "M50 20C82 20 84 50 66 72Q50 92 34 72C16 50 18 20 50 20Z", "#22313F" to "M29 50a8 13 0 1 0 16 0a8 13 0 1 0 -16 0ZM55 50a8 13 0 1 0 16 0a8 13 0 1 0 -16 0Z", "#FFFFFF" to "M34.5 46a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0ZM60.5 46a2.5 2.5 0 1 0 5.0 0a2.5 2.5 0 1 0 -5.0 0Z", "#22313F" to "M42 70Q50 79 58 70Z")),
        Avatar("frog", "#81D4FA", listOf("#66BB6A" to "M19 36a13 13 0 1 0 26 0a13 13 0 1 0 -26 0ZM55 36a13 13 0 1 0 26 0a13 13 0 1 0 -26 0Z", "#66BB6A" to "M16 62a34 23 0 1 0 68 0a34 23 0 1 0 -68 0Z", "#FFFFFF" to "M24 36a8 8 0 1 0 16 0a8 8 0 1 0 -16 0ZM60 36a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "#22313F" to "M28 36a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM64 36a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#22313F" to "M42 64Q50 73 58 64Z")),
        Avatar("owl", "#37474F", listOf("#8D6E63" to "M24 50L24 18L48 32ZM76 50L76 18L52 32Z", "#8D6E63" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#FFFFFF" to "M26 50a12 12 0 1 0 24 0a12 12 0 1 0 -24 0ZM50 50a12 12 0 1 0 24 0a12 12 0 1 0 -24 0Z", "#22313F" to "M33 50a5 5 0 1 0 10 0a5 5 0 1 0 -10 0ZM57 50a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z", "#FFB300" to "M44 62h12L50 74Z")),
        Avatar("ghost", "#7E57C2", listOf("#FFFFFF" to "M24 84V48C24 12 76 12 76 48V84L66 76L58 84L50 76L42 84L34 76Z", "#22313F" to "M35 46a5 5 0 1 0 10 0a5 5 0 1 0 -10 0ZM55 46a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z", "#22313F" to "M45 61a5 7 0 1 0 10 0a5 7 0 1 0 -10 0Z")),
        Avatar("penguin", "#B3E5FC", listOf("#263238" to "M20 54a30 30 0 1 0 60 0a30 30 0 1 0 -60 0Z", "#FFFFFF" to "M28 54a12 16 0 1 0 24 0a12 16 0 1 0 -24 0ZM48 54a12 16 0 1 0 24 0a12 16 0 1 0 -24 0ZM30 68a20 14 0 1 0 40 0a20 14 0 1 0 -40 0Z", "#22313F" to "M36 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM56 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#FF9800" to "M42 60h16L50 70Z")),
        Avatar("rabbit", "#F8BBD0", listOf("#FFFFFF" to "M29 30a8 22 0 1 0 16 0a8 22 0 1 0 -16 0ZM55 30a8 22 0 1 0 16 0a8 22 0 1 0 -16 0Z", "#F48FB1" to "M33.5 30a3.5 15 0 1 0 7.0 0a3.5 15 0 1 0 -7.0 0ZM59.5 30a3.5 15 0 1 0 7.0 0a3.5 15 0 1 0 -7.0 0Z", "#FFFFFF" to "M24 62a26 26 0 1 0 52 0a26 26 0 1 0 -52 0Z", "#22313F" to "M35 58a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 58a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#E75480" to "M45 68a5 3.5 0 1 0 10 0a5 3.5 0 1 0 -10 0Z", "#22313F" to "M42 72Q50 81 58 72Z")),
        Avatar("lion", "#FFF3C4", listOf("#B45F24" to "M10 52a40 40 0 1 0 80 0a40 40 0 1 0 -80 0Z", "#FFCA55" to "M24 34a8 8 0 1 0 16 0a8 8 0 1 0 -16 0ZM60 34a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "#FFCA55" to "M24 55a26 26 0 1 0 52 0a26 26 0 1 0 -52 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#22313F" to "M45 63a5 3.5 0 1 0 10 0a5 3.5 0 1 0 -10 0Z", "#22313F" to "M42 68Q50 77 58 68Z")),
        Avatar("monkey", "#C5E1A5", listOf("#8D5A3B" to "M9 54a11 11 0 1 0 22 0a11 11 0 1 0 -22 0ZM69 54a11 11 0 1 0 22 0a11 11 0 1 0 -22 0Z", "#F2C7A0" to "M14 54a6 6 0 1 0 12 0a6 6 0 1 0 -12 0ZM74 54a6 6 0 1 0 12 0a6 6 0 1 0 -12 0Z", "#8D5A3B" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#F2C7A0" to "M30 52a11 11 0 1 0 22 0a11 11 0 1 0 -22 0ZM48 52a11 11 0 1 0 22 0a11 11 0 1 0 -22 0ZM31 68a19 13 0 1 0 38 0a19 13 0 1 0 -38 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#22313F" to "M42 68Q50 77 58 68Z")),
        Avatar("koala", "#FFCCBC", listOf("#90A4AE" to "M7 40a15 15 0 1 0 30 0a15 15 0 1 0 -30 0ZM63 40a15 15 0 1 0 30 0a15 15 0 1 0 -30 0Z", "#F8BBD0" to "M14 40a8 8 0 1 0 16 0a8 8 0 1 0 -16 0ZM70 40a8 8 0 1 0 16 0a8 8 0 1 0 -16 0Z", "#90A4AE" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#22313F" to "M43 62a7 10 0 1 0 14 0a7 10 0 1 0 -14 0Z")),
        Avatar("pig", "#C8E6C9", listOf("#F48FB1" to "M24 50L24 18L48 32ZM76 50L76 18L52 32Z", "#F8A5BF" to "M22 56a28 28 0 1 0 56 0a28 28 0 1 0 -56 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#E77A9B" to "M37 66a13 9 0 1 0 26 0a13 9 0 1 0 -26 0Z", "#22313F" to "M42.5 66a2.5 3.5 0 1 0 5.0 0a2.5 3.5 0 1 0 -5.0 0ZM52.5 66a2.5 3.5 0 1 0 5.0 0a2.5 3.5 0 1 0 -5.0 0Z")),
        Avatar("ninja", "#EF5350", listOf("#263238" to "M18 52a32 32 0 1 0 64 0a32 32 0 1 0 -64 0Z", "#FFD7B0" to "M25 42h50v18h-50Z", "#EF5350" to "M19 31h62v8h-62Z", "#22313F" to "M35 51a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 51a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z")),
        Avatar("astronaut", "#1A237E", listOf("#FFFFFF" to "M10 12h3v3h-3ZM84 20h3v3h-3Z", "#FFFFFF" to "M16 52a34 34 0 1 0 68 0a34 34 0 1 0 -68 0Z", "#37474F" to "M25 52a25 21 0 1 0 50 0a25 21 0 1 0 -50 0Z", "#64B5F6" to "M33 43a7 4 0 1 0 14 0a7 4 0 1 0 -14 0Z", "#FFFFFF" to "M37.5 54a3.5 3.5 0 1 0 7.0 0a3.5 3.5 0 1 0 -7.0 0ZM55.5 54a3.5 3.5 0 1 0 7.0 0a3.5 3.5 0 1 0 -7.0 0Z", "#FFFFFF" to "M42 62Q50 71 58 62Z")),
        Avatar("pumpkin", "#4A148C", listOf("#558B2F" to "M46 16h9v16h-9Z", "#FB8C00" to "M16 58a34 28 0 1 0 68 0a34 28 0 1 0 -68 0Z", "#22313F" to "M31 52l8-12l8 12ZM53 52l8-12l8 12ZM30 63l10 5l5-5l5 6l5-6l5 5l10-5Q50 90 30 63Z")),
        Avatar("octopus", "#B2EBF2", listOf("#EC6A8C" to "M22 56C22 12 78 12 78 56L86 80Q74 86 70 70Q68 90 57 80L50 70L43 80Q32 90 30 70Q26 86 14 80Z", "#22313F" to "M34 46a5 5 0 1 0 10 0a5 5 0 1 0 -10 0ZM56 46a5 5 0 1 0 10 0a5 5 0 1 0 -10 0Z", "#22313F" to "M42 58Q50 67 58 58Z")),
        Avatar("chick", "#80CBC4", listOf("#FFD54F" to "M50 14q12 6 2 18h-4q-8-10 2-18Z", "#FFD54F" to "M20 58a30 30 0 1 0 60 0a30 30 0 1 0 -60 0Z", "#22313F" to "M35 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0ZM57 52a4 4 0 1 0 8 0a4 4 0 1 0 -8 0Z", "#FF7043" to "M40 62h20L50 74Z"))
    )

    fun drawable(id: String?): Drawable =
        AvatarDrawable(all.firstOrNull { it.id == id } ?: all.first())
}

class AvatarDrawable(private val avatar: Avatar) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val paths = avatar.layers.map { (color, data) ->
        Color.parseColor(color) to PathParser.createPathFromPathData(data)
    }

    override fun draw(canvas: Canvas) {
        val size = minOf(bounds.width(), bounds.height()).toFloat()
        canvas.save()
        canvas.translate(bounds.exactCenterX() - size / 2, bounds.exactCenterY() - size / 2)
        canvas.scale(size / 100f, size / 100f)
        paint.color = Color.parseColor(avatar.bg)
        canvas.drawCircle(50f, 50f, 50f, paint)
        for ((color, path) in paths) {
            paint.color = color
            canvas.drawPath(path, paint)
        }
        canvas.restore()
    }

    override fun setAlpha(alpha: Int) = Unit
    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
