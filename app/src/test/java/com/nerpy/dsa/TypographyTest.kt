package com.nerpy.dsa

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.nerpy.dsa.ui.theme.JetBrainsMonoFontFamily
import com.nerpy.dsa.ui.theme.NerpyTypography
import com.nerpy.dsa.ui.theme.NerpyUiFontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TypographyTest {

    @Test
    fun uiTypographyUsesBundledInterAcrossAllRoles() {
        assertNotEquals(FontFamily.SansSerif, NerpyUiFontFamily)
        assertNotEquals(FontFamily.Default, NerpyUiFontFamily)

        val roles = listOf(
            NerpyTypography.displayLarge,
            NerpyTypography.displayMedium,
            NerpyTypography.displaySmall,
            NerpyTypography.headlineLarge,
            NerpyTypography.headlineMedium,
            NerpyTypography.headlineSmall,
            NerpyTypography.titleLarge,
            NerpyTypography.titleMedium,
            NerpyTypography.titleSmall,
            NerpyTypography.bodyLarge,
            NerpyTypography.bodyMedium,
            NerpyTypography.bodySmall,
            NerpyTypography.labelLarge,
            NerpyTypography.labelMedium,
            NerpyTypography.labelSmall
        )
        roles.forEach { style ->
            assertEquals(NerpyUiFontFamily, style.fontFamily)
        }
    }

    @Test
    fun uiTypographyFollowsRequestedWeightHierarchy() {
        assertEquals(FontWeight.Bold, NerpyTypography.displayLarge.fontWeight)
        assertEquals(FontWeight.Bold, NerpyTypography.headlineLarge.fontWeight)
        assertEquals(FontWeight.SemiBold, NerpyTypography.titleLarge.fontWeight)
        assertEquals(FontWeight.SemiBold, NerpyTypography.titleMedium.fontWeight)
        assertEquals(FontWeight.Medium, NerpyTypography.labelLarge.fontWeight)
        assertEquals(FontWeight.Medium, NerpyTypography.labelMedium.fontWeight)
        assertEquals(FontWeight.Medium, NerpyTypography.labelSmall.fontWeight)
        assertEquals(FontWeight.Normal, NerpyTypography.bodyLarge.fontWeight)
        assertEquals(FontWeight.Normal, NerpyTypography.bodyMedium.fontWeight)
        assertEquals(FontWeight.Normal, NerpyTypography.bodySmall.fontWeight)
    }

    @Test
    fun codeFontFamilyIsDistinctFromUiFontFamily() {
        assertNotEquals(NerpyUiFontFamily, JetBrainsMonoFontFamily)
    }
}
