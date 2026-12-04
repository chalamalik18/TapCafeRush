package xyz.tapcaferush.jglsrc.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.text.NumberFormat

@Composable
internal fun localizedNumber(value: Number, decimals: Int = 0): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale, decimals) {
        NumberFormat.getNumberInstance(locale).apply {
            isGroupingUsed = false
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
    }
    return format.format(value)
}

@Composable
internal fun localizedPercent(fraction: Double, decimals: Int = 0): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale, decimals) {
        NumberFormat.getPercentInstance(locale).apply {
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
    }
    return format.format(fraction)
}
