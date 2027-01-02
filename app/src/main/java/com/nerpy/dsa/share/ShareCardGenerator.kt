package com.nerpy.dsa.share

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.nerpy.dsa.R
import com.nerpy.dsa.avatar.NerdsaAvatars
import com.nerpy.dsa.data.AvatarStorage
import com.nerpy.dsa.data.ProfileStats
import com.nerpy.dsa.data.ProfileStatsCalculator
import com.nerpy.dsa.data.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class GeneratedShareCard(
    val file: File,
    val bitmap: Bitmap
)

/**
 * Generates a high-resolution (1080x1350 PNG) portfolio-style Share My Work showcase card
 * entirely offline using local profile info, bundled Inter fonts, and real Room statistics.
 */
object ShareCardGenerator {
    private const val CARD_WIDTH = 1080
    private const val CARD_HEIGHT = 1560
    private const val SHARE_DIR = "shared"
    private const val SHARE_FILENAME = "nerdsa_work_showcase.png"

    // Palette matching Nerdsa light design system
    private val COL_BG = Color.parseColor("#F5F7FA")
    private val COL_SURFACE = Color.parseColor("#FFFFFF")
    private val COL_SURFACE_ALT = Color.parseColor("#F1F4F8")
    private val COL_BORDER = Color.parseColor("#E2E8F0")
    private val COL_PRIMARY = Color.parseColor("#4F7CAC")
    private val COL_PRIMARY_SOFT = Color.parseColor("#EAF1F8")
    private val COL_LAVENDER = Color.parseColor("#8B7EC8")
    private val COL_MINT = Color.parseColor("#3E9C7B")
    private val COL_MINT_SOFT = Color.parseColor("#EBF6F1")
    private val COL_AMBER = Color.parseColor("#C88A3B")
    private val COL_AMBER_SOFT = Color.parseColor("#FDF5E8")
    private val COL_TEXT_PRIMARY = Color.parseColor("#1F2937")
    private val COL_TEXT_SECONDARY = Color.parseColor("#64748B")

    suspend fun generate(
        context: Context,
        prefs: UserPreferences,
        stats: ProfileStats
    ): Result<GeneratedShareCard> = withContext(Dispatchers.IO) {
        runCatching {
            val regular = ResourcesCompat.getFont(context, R.font.inter_regular) ?: Typeface.SANS_SERIF
            val medium = ResourcesCompat.getFont(context, R.font.inter_medium) ?: regular
            val semiBold = ResourcesCompat.getFont(context, R.font.inter_semibold) ?: medium
            val bold = ResourcesCompat.getFont(context, R.font.inter_bold) ?: semiBold

            val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)

            // Outer calm background
            canvas.drawColor(COL_BG)

            // Main rounded showcase sheet
            val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val cardRect = RectF(52f, 52f, CARD_WIDTH - 52f, CARD_HEIGHT - 52f)
            outerPaint.color = COL_SURFACE
            canvas.drawRoundRect(cardRect, 40f, 40f, outerPaint)

            outerPaint.style = Paint.Style.STROKE
            outerPaint.strokeWidth = 2.5f
            outerPaint.color = COL_BORDER
            canvas.drawRoundRect(cardRect, 40f, 40f, outerPaint)
            outerPaint.style = Paint.Style.FILL

            // Subtle top accent bar
            canvas.save()
            val clipPath = android.graphics.Path().apply {
                addRoundRect(cardRect, 40f, 40f, android.graphics.Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
            outerPaint.color = COL_PRIMARY
            canvas.drawRect(cardRect.left, cardRect.top, cardRect.right, cardRect.top + 12f, outerPaint)
            canvas.restore()

            val left = 112f
            val right = CARD_WIDTH - 112f
            val contentW = right - left
            var y = 128f

            // Subtle top label
            val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = semiBold
                textSize = 24f
                color = COL_PRIMARY
                letterSpacing = 0.12f
            }
            canvas.drawText("MY WORK SHOWCASE", left, y + 24f, labelPaint)

            val joinedText = ProfileStatsCalculator.formatJoinedDate(prefs.joinedDateIso)
            if (prefs.joinedDateIso.isNotBlank()) {
                val joinedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = medium
                    textSize = 23f
                    color = COL_TEXT_SECONDARY
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText(joinedText, right, y + 24f, joinedPaint)
            }

            y += 72f

            // A. Profile Header (Avatar + Name + Bio)
            val avatarSize = 156f
            drawCircularAvatar(canvas, prefs, left, y, avatarSize)

            val textX = left + avatarSize + 36f
            val textMaxW = (right - textX).toInt().coerceAtLeast(100)

            val nameText = prefs.userName.trim().ifBlank { "Nerdsa Learner" }
            val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = bold
                textSize = 48f
                color = COL_TEXT_PRIMARY
            }
            val nameLayout = StaticLayout.Builder.obtain(nameText, 0, nameText.length, namePaint, textMaxW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setMaxLines(2)
                .setLineSpacing(4f, 1.0f)
                .build()
            canvas.save()
            canvas.translate(textX, y + 10f)
            nameLayout.draw(canvas)
            canvas.restore()

            val bioText = prefs.userBio.trim()
            if (bioText.isNotBlank()) {
                val bioPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = regular
                    textSize = 27f
                    color = COL_TEXT_SECONDARY
                }
                val bioLayout = StaticLayout.Builder.obtain(bioText, 0, bioText.length, bioPaint, textMaxW)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setMaxLines(3)
                    .setLineSpacing(6f, 1.0f)
                    .build()
                canvas.save()
                canvas.translate(textX, y + 24f + nameLayout.height)
                bioLayout.draw(canvas)
                canvas.restore()
            } else {
                val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = regular
                    textSize = 26f
                    color = COL_TEXT_SECONDARY
                }
                canvas.drawText("Practicing DSA offline in Python", textX, y + 58f + nameLayout.height, subPaint)
            }

            y += avatarSize + 48f

            // Hairline divider
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COL_BORDER
                strokeWidth = 2f
            }
            canvas.drawLine(left, y, right, y, linePaint)
            y += 44f

            if (!stats.hasAnyProgress) {
                // Clean introductory card when no local progress exists yet (zero fake stats)
                val introRect = RectF(left, y, right, y + 480f)
                outerPaint.color = COL_PRIMARY_SOFT
                canvas.drawRoundRect(introRect, 28f, 28f, outerPaint)

                val introTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = bold
                    textSize = 42f
                    color = COL_TEXT_PRIMARY
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("Starting my DSA journey", CARD_WIDTH / 2f, y + 190f, introTitle)

                val introBody = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = regular
                    textSize = 29f
                    color = COL_TEXT_SECONDARY
                }
                val msg = "Solving ${stats.totalPatterns} DSA patterns (${stats.totalProblems} problems) in offline Python."
                val introLayout = StaticLayout.Builder.obtain(msg, 0, msg.length, introBody, (contentW - 100f).toInt())
                    .setAlignment(Layout.Alignment.ALIGN_CENTER)
                    .setLineSpacing(10f, 1.0f)
                    .build()
                canvas.save()
                canvas.translate(left + 50f, y + 230f)
                introLayout.draw(canvas)
                canvas.restore()
            } else {
                // B. My Work — Real Stats 2x2 Grid
                val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = semiBold
                    textSize = 24f
                    color = COL_TEXT_SECONDARY
                    letterSpacing = 0.08f
                }
                canvas.drawText("PROGRESS SNAPSHOT", left, y + 20f, sectionPaint)
                y += 44f

                val gap = 24f
                val tileW = (contentW - gap) / 2f
                val tileH = 148f

                drawStatTile(
                    canvas, left, y, tileW, tileH,
                    label = "PROBLEMS SOLVED",
                    value = "${stats.solvedCount} / ${stats.totalProblems}",
                    accent = COL_PRIMARY,
                    softBg = COL_PRIMARY_SOFT,
                    medium = medium, bold = bold
                )
                drawStatTile(
                    canvas, left + tileW + gap, y, tileW, tileH,
                    label = "CURRENT STREAK",
                    value = "${stats.currentStreak} ${if (stats.currentStreak == 1) "day" else "days"}",
                    accent = COL_AMBER,
                    softBg = COL_AMBER_SOFT,
                    medium = medium, bold = bold
                )
                y += tileH + gap

                drawStatTile(
                    canvas, left, y, tileW, tileH,
                    label = "LONGEST STREAK",
                    value = "${stats.longestStreak} ${if (stats.longestStreak == 1) "day" else "days"}",
                    accent = COL_MINT,
                    softBg = COL_MINT_SOFT,
                    medium = medium, bold = bold
                )
                drawStatTile(
                    canvas, left + tileW + gap, y, tileW, tileH,
                    label = "PRACTICE DAYS",
                    value = "${stats.practiceDays} ${if (stats.practiceDays == 1) "day" else "days"}",
                    accent = COL_LAVENDER,
                    softBg = Color.parseColor("#F2EFFA"),
                    medium = medium, bold = bold
                )
                y += tileH + 44f

                // Overall Learning Progress Bar
                val progressTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = semiBold
                    textSize = 28f
                    color = COL_TEXT_PRIMARY
                }
                canvas.drawText("Overall Progress", left, y + 28f, progressTitlePaint)

                val pctPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = bold
                    textSize = 28f
                    color = COL_PRIMARY
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText("${stats.progressPercent}%", right, y + 28f, pctPaint)
                y += 48f

                val barRect = RectF(left, y, right, y + 24f)
                outerPaint.color = COL_SURFACE_ALT
                canvas.drawRoundRect(barRect, 12f, 12f, outerPaint)

                val fillFraction = (stats.progressPercent / 100f).coerceIn(0f, 1f)
                if (fillFraction > 0f) {
                    val fillW = (contentW * fillFraction).coerceAtLeast(24f)
                    outerPaint.color = COL_PRIMARY
                    canvas.drawRoundRect(RectF(left, y, left + fillW, y + 24f), 12f, 12f, outerPaint)
                }
                y += 48f

                val patternsSub = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = medium
                    textSize = 24f
                    color = COL_TEXT_SECONDARY
                }
                canvas.drawText(
                    "${stats.completedPatterns} of ${stats.totalPatterns} DSA patterns completed",
                    left,
                    y + 18f,
                    patternsSub
                )
                y += 56f

                // Reserved footer zone so content can never overlap "By Nerdsa"
                val contentMaxBottomY = CARD_HEIGHT - 166f

                // Topic-wise completion (up to 4 real categories)
                val visibleTopics = stats.topicProgress.take(4)
                if (visibleTopics.isNotEmpty() && y + 38f < contentMaxBottomY) {
                    canvas.drawText("TOPIC COMPLETION", left, y + 18f, sectionPaint)
                    y += 38f

                    val barColors = listOf(COL_PRIMARY, COL_LAVENDER, COL_MINT, COL_AMBER)
                    visibleTopics.forEachIndexed { idx, topic ->
                        if (y + 66f > contentMaxBottomY) return@forEachIndexed
                        val topicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                            typeface = medium
                            textSize = 24f
                            color = COL_TEXT_PRIMARY
                        }
                        val countPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                            typeface = medium
                            textSize = 23f
                            color = COL_TEXT_SECONDARY
                            textAlign = Paint.Align.RIGHT
                        }
                        canvas.drawText(topic.category, left, y + 24f, topicPaint)
                        canvas.drawText("${topic.solved}/${topic.total}", right, y + 24f, countPaint)
                        y += 36f

                        outerPaint.color = COL_SURFACE_ALT
                        canvas.drawRoundRect(RectF(left, y, right, y + 14f), 7f, 7f, outerPaint)
                        if (topic.fraction > 0f) {
                            outerPaint.color = barColors[idx % barColors.size]
                            val w = (contentW * topic.fraction).coerceAtLeast(14f)
                            canvas.drawRoundRect(RectF(left, y, left + w, y + 14f), 7f, 7f, outerPaint)
                        }
                        y += 32f
                    }
                }

                // Real earned achievements (only shown if actually unlocked and fits cleanly above footer)
                val visibleBadges = stats.achievements.take(3)
                if (visibleBadges.isNotEmpty() && y + 64f <= contentMaxBottomY) {
                    y += 16f
                    var badgeX = left
                    val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        typeface = semiBold
                        textSize = 22f
                        color = COL_MINT
                    }
                    visibleBadges.forEach { badge ->
                        val textW = badgePaint.measureText(badge.title)
                        val pillW = textW + 40f
                        if (badgeX + pillW <= right) {
                            outerPaint.color = COL_MINT_SOFT
                            val pill = RectF(badgeX, y, badgeX + pillW, y + 48f)
                            canvas.drawRoundRect(pill, 24f, 24f, outerPaint)
                            canvas.drawText(badge.title, badgeX + 20f, y + 32f, badgePaint)
                            badgeX += pillW + 14f
                        }
                    }
                }
            }

            // D. Subtle bottom branding — exact text "By Nerdsa" with generous clearance
            val footerLineY = CARD_HEIGHT - 130f
            canvas.drawLine(left, footerLineY, right, footerLineY, linePaint)

            val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = semiBold
                textSize = 30f
                color = COL_TEXT_PRIMARY.let { Color.argb(190, Color.red(it), Color.green(it), Color.blue(it)) }
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.04f
            }
            val footerBaselineY = footerLineY + 56f
            canvas.drawText("By Nerdsa", CARD_WIDTH / 2f, footerBaselineY, footerPaint)

            // Save to cacheDir/shared/ for FileProvider sharing
            val outDir = File(context.applicationContext.cacheDir, SHARE_DIR)
            if (!outDir.exists()) outDir.mkdirs()
            val outFile = File(outDir, SHARE_FILENAME)
            FileOutputStream(outFile).use { fos ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                    error("Failed to write share card image.")
                }
            }
            GeneratedShareCard(file = outFile, bitmap = bitmap)
        }
    }

    /**
     * Saves the generated PNG showcase image to Pictures/Nerdsa using MediaStore on Android 10+,
     * or app-accessible external Pictures directory on older versions. Reuses a content-hashed
     * filename so repeated taps do not create cluttering duplicate files.
     */
    suspend fun saveToGallery(
        context: Context,
        bitmap: Bitmap,
        contentFingerprint: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val hash = contentFingerprint.hashCode().toUInt().toString(16)
            val displayName = "Nerdsa_Work_Showcase_$hash.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.applicationContext.contentResolver
                val relativePath = "${Environment.DIRECTORY_PICTURES}/Nerdsa"

                // Check if an identical card already exists to avoid duplicates
                val existingUri = resolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    arrayOf(MediaStore.Images.Media._ID),
                    "${MediaStore.Images.Media.DISPLAY_NAME} = ? AND ${MediaStore.Images.Media.RELATIVE_PATH} = ?",
                    arrayOf(displayName, "$relativePath/"),
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(0)
                        android.content.ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            id
                        )
                    } else null
                }

                if (existingUri != null) {
                    return@runCatching "Already saved in Pictures/Nerdsa"
                }

                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, relativePath)
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create image in Pictures.")
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            error("Failed to encode PNG image.")
                        }
                    } ?: error("Could not open output stream.")
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                } catch (t: Throwable) {
                    resolver.delete(uri, null, null)
                    throw t
                }
                "Saved to Pictures/Nerdsa"
            } else {
                val dir = File(
                    context.applicationContext.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    "Nerdsa"
                )
                if (!dir.exists()) dir.mkdirs()
                val outFile = File(dir, displayName)
                if (!outFile.exists()) {
                    FileOutputStream(outFile).use { fos ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                            error("Failed to encode PNG image.")
                        }
                    }
                }
                "Saved to Pictures/Nerdsa"
            }
        }
    }

    /**
     * Launches Android's native Sharesheet for the generated PNG using FileProvider.
     */
    fun launchSharesheet(context: Context, file: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, "Nerdsa Work Showcase", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, "Share My Work").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    private fun drawCircularAvatar(
        canvas: Canvas,
        prefs: UserPreferences,
        left: Float,
        top: Float,
        size: Float
    ) {
        val cx = left + size / 2f
        val cy = top + size / 2f
        val radius = size / 2f

        val customBmp = if (prefs.avatarType == ProfileStatsCalculator.AVATAR_TYPE_CUSTOM) {
            AvatarStorage.loadSavedBitmap(prefs.customAvatarPath)
        } else {
            null
        }

        if (customBmp != null) {
            val scaled = Bitmap.createScaledBitmap(customBmp, size.toInt(), size.toInt(), true)
            val shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader }
            canvas.save()
            canvas.translate(left, top)
            canvas.drawCircle(radius, radius, radius, paint)
            canvas.restore()
            if (scaled != customBmp) scaled.recycle()
        } else {
            val drawable = NerdsaAvatars.drawable(prefs.avatarId)
            drawable.setBounds(left.toInt(), top.toInt(), (left + size).toInt(), (top + size).toInt())
            drawable.draw(canvas)
        }

        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = COL_BORDER
        }
        canvas.drawCircle(cx, cy, radius, ring)
    }

    private fun drawStatTile(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        label: String,
        value: String,
        accent: Int,
        softBg: Int,
        medium: Typeface,
        bold: Typeface
    ) {
        val rect = RectF(left, top, left + width, top + height)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = softBg }
        canvas.drawRoundRect(rect, 24f, 24f, bgPaint)

        val lblPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = medium
            textSize = 21f
            color = COL_TEXT_SECONDARY
            letterSpacing = 0.05f
        }
        canvas.drawText(label, left + 28f, top + 52f, lblPaint)

        val valPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = 44f
            color = accent
        }
        canvas.drawText(value, left + 28f, top + 108f, valPaint)
    }
}
