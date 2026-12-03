package com.huaman.bible_hymns_choruses.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.huaman.bible_hymns_choruses.R

val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val googleSansFlexFont = GoogleFont("Google Sans Flex")
val newsreaderSerifFont = GoogleFont("Newsreader")

// Familia principal de interfaz (Google Sans Flex vía Google Fonts; Android aplica FontFamily.SansSerif como fallback offline)
val GoogleSansFlexFontFamily = FontFamily(
    Font(
        googleFont = googleSansFlexFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Normal
    ),
    Font(
        googleFont = googleSansFlexFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Medium
    ),
    Font(
        googleFont = googleSansFlexFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.SemiBold
    ),
    Font(
        googleFont = googleSansFlexFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Bold
    ),
    Font(
        googleFont = googleSansFlexFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.ExtraBold
    ),
    Font(
        googleFont = googleSansFlexFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Black
    )
)

/**
 * Familia Serif preparada para lectura bíblica prolongada (Newsreader vía Google Fonts con fallback Serif).
 * Opcional para el lector bíblico sin imponerse sobre la interfaz general.
 */
val ReadingSerifFontFamily = FontFamily(
    Font(
        googleFont = newsreaderSerifFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Normal
    ),
    Font(
        googleFont = newsreaderSerifFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Medium
    ),
    Font(
        googleFont = newsreaderSerifFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.SemiBold
    ),
    Font(
        googleFont = newsreaderSerifFont,
        fontProvider = googleFontProvider,
        weight = FontWeight.Bold
    )
)

/**
 * Dynamic reader [TextStyle] for Bible verses and hymn/chorus stanzas, responding live to
 * user-selected font size (`14..30 sp`), weight (`400..700`), grade (`-50..150`), and optional serif face.
 */
fun readerBodyTextStyle(
    fontSizeSp: Float = 18f,
    fontWeightValue: Int = 400,
    fontGradeValue: Int = 0,
    useSerif: Boolean = false
): TextStyle {
    val safeSize = fontSizeSp.coerceIn(14f, 30f)
    val effectiveWeight = (fontWeightValue + (fontGradeValue / 2)).coerceIn(400, 700)
    return TextStyle(
        fontFamily = if (useSerif) ReadingSerifFontFamily else GoogleSansFlexFontFamily,
        fontWeight = FontWeight(effectiveWeight),
        fontSize = safeSize.sp,
        lineHeight = (safeSize * 1.58f).sp,
        letterSpacing = if (fontGradeValue > 50) 0.15.sp else 0.2.sp,
        fontFeatureSettings = "tnum"
    )
}

/**
 * Dynamic section heading [TextStyle] for Bible passage subtitles (`heading`), scaling live
 * with the user's [fontSizeSp] preference (`14..30 sp`) and always maintaining heavier stroke weight than body text.
 */
fun readerHeadingTextStyle(
    fontSizeSp: Float = 18f,
    bodyFontWeightValue: Int = 400,
    useSerif: Boolean = false
): TextStyle {
    val headingSize = (fontSizeSp * 1.25f).coerceIn(17.5f, 37.5f)
    val headingWeight = (bodyFontWeightValue + 400).coerceIn(800, 900)
    return TextStyle(
        fontFamily = if (useSerif) ReadingSerifFontFamily else GoogleSansFlexFontFamily,
        fontWeight = FontWeight(headingWeight),
        fontSize = headingSize.sp,
        lineHeight = (headingSize * 1.22f).sp,
        letterSpacing = (-0.1).sp
    )
}

/**
 * Dynamic psalm/note label [TextStyle] (`label`), scaling live with the user's [fontSizeSp] preference.
 */
fun readerLabelTextStyle(
    fontSizeSp: Float = 18f,
    useSerif: Boolean = false
): TextStyle {
    val labelSize = (fontSizeSp * 0.95f).coerceIn(13.5f, 28.5f)
    return TextStyle(
        fontFamily = if (useSerif) ReadingSerifFontFamily else GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
        fontSize = labelSize.sp,
        lineHeight = (labelSize * 1.45f).sp,
        letterSpacing = 0.15.sp
    )
}

// From M3 (references/tokens.md): 15 baseline + 15 emphasized type scale styles
// Baseline and emphasized are used together; emphasized matches baseline size/lineHeight and adjusts weight and tracking.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val Typography = Typography(
    // Baseline scale (15 styles)
    displayLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.2).sp
    ),
    displayMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.1).sp
    ),
    titleLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp
    ),
    bodySmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),

    // Emphasized scale — M3 Expressive (15 styles: md.sys.typescale.emphasized.*)
    displayLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = 0.sp
    ),
    displayMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLargeEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMediumEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmallEmphasized = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)