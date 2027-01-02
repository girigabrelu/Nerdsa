package com.nerpy.dsa.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nerpy.dsa.avatar.NerdsaAvatars
import com.nerpy.dsa.data.AvatarStorage
import com.nerpy.dsa.data.ProfileStatsCalculator
import com.nerpy.dsa.ui.theme.NerpyBorder
import com.nerpy.dsa.ui.theme.NerpySurface

/**
 * Renders the exact provided built-in NerdsaAvatars Drawable to a crisp square ImageBitmap.
 */
@Composable
fun rememberBuiltinAvatarBitmap(avatarId: String?, sizePx: Int = 256): ImageBitmap {
    return remember(avatarId, sizePx) {
        val safeSize = sizePx.coerceAtLeast(64)
        val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val drawable = NerdsaAvatars.drawable(avatarId)
        drawable.setBounds(0, 0, safeSize, safeSize)
        drawable.draw(canvas)
        bitmap.asImageBitmap()
    }
}

/**
 * Reusable circular avatar component supporting both:
 * - Option A: Exact built-in NerdsaAvatars vector drawable
 * - Option B: Saved custom profile image from app-private storage (with graceful fallback)
 */
@Composable
fun ProfileAvatar(
    avatarType: String,
    avatarId: String?,
    customAvatarPath: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    previewBitmap: Bitmap? = null,
    borderColor: Color = NerpyBorder,
    borderWidth: Dp = 1.5.dp
) {
    val sizePx = with(LocalDensity.current) { size.roundToPx().coerceAtLeast(96) * 2 }
    val customBitmap: ImageBitmap? = remember(avatarType, customAvatarPath, previewBitmap) {
        when {
            previewBitmap != null -> previewBitmap.asImageBitmap()
            avatarType == ProfileStatsCalculator.AVATAR_TYPE_CUSTOM ->
                AvatarStorage.loadSavedBitmap(customAvatarPath)?.asImageBitmap()
            else -> null
        }
    }
    val builtinBitmap = rememberBuiltinAvatarBitmap(avatarId = avatarId, sizePx = sizePx)
    val displayBitmap = customBitmap ?: builtinBitmap

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(NerpySurface)
            .border(borderWidth, borderColor, CircleShape)
    ) {
        Image(
            bitmap = displayBitmap,
            contentDescription = "Profile avatar",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
