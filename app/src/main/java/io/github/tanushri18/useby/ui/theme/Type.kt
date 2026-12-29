package io.github.tanushri18.useby.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.tanushri18.useby.R

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(weight, FontStyle.Normal),
)

/** Titles, tickets and buttons. */
private val BricolageGrotesque = FontFamily(
    variableFont(R.font.bricolage_grotesque, FontWeight.SemiBold),
    variableFont(R.font.bricolage_grotesque, FontWeight.Bold),
)

/** Everything people read. */
private val InstrumentSans = FontFamily(
    variableFont(R.font.instrument_sans, FontWeight.Normal),
    variableFont(R.font.instrument_sans, FontWeight.Medium),
    variableFont(R.font.instrument_sans, FontWeight.SemiBold),
)

internal val UseByTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.Bold),
        displaySmall = displaySmall.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(
            fontFamily = BricolageGrotesque,
            fontWeight = FontWeight.Bold,
            fontSize = 34.sp,
            letterSpacing = (-0.5).sp,
        ),
        headlineMedium = headlineMedium.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = BricolageGrotesque, fontWeight = FontWeight.SemiBold),
        bodyLarge = bodyLarge.copy(fontFamily = InstrumentSans, letterSpacing = 0.sp),
        bodyMedium = bodyMedium.copy(fontFamily = InstrumentSans, letterSpacing = 0.sp),
        bodySmall = bodySmall.copy(fontFamily = InstrumentSans, letterSpacing = 0.sp),
        labelLarge = labelLarge.copy(
            fontFamily = BricolageGrotesque,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
        ),
        labelMedium = labelMedium.copy(fontFamily = InstrumentSans),
        labelSmall = labelSmall.copy(fontFamily = InstrumentSans),
    )
}
