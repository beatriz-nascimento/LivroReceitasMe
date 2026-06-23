package com.dhiego.livroreceitas.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.dhiego.livroreceitas.R

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val poppins = GoogleFont("Poppins")

val PoppinsFamily = FontFamily(
    Font(googleFont = poppins, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = poppins, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = poppins, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = poppins, fontProvider = googleFontProvider, weight = FontWeight.Bold)
)
