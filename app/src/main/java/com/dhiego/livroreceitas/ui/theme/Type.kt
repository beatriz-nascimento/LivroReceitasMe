package com.dhiego.livroreceitas.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

/**
 * Titles/headers use Poppins (PoppinsFamily); body and labels keep the default
 * system sans for maximum readability.
 */
private val base = Typography()

val Typography = Typography(
    headlineLarge = base.headlineLarge.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
    headlineMedium = base.headlineMedium.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
    headlineSmall = base.headlineSmall.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.Medium),
    titleSmall = base.titleSmall.copy(fontFamily = PoppinsFamily, fontWeight = FontWeight.Medium)
)
