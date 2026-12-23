package es.enylrad.argus.core.feature

import androidx.compose.runtime.Composable
import es.enylrad.argus.core.feature.resources.Res
import es.enylrad.argus.core.feature.resources.decimal_point
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

private const val DECIMAL_BASE = 10.0

/** The sign of a number, longer than a hyphen, and what is written instead of a number that cannot be said. */
private const val MINUS = "−"
private const val UNKNOWN = "–"

/** The International System leaves a space between a number and its unit, except in the degrees of an angle. */
private const val DEGREES = "°"

/** In what a measure is counted: its [symbol], empty when it has none, and how many [decimals] are worth reading. */
class MeasureUnit(val symbol: String, val decimals: Int) {
    /**
     * A [number] as it is read, such as `42 cm` or `0.93`, or a dash when it is null.
     *
     * The decimal point is the one of the language. A composable gets it from [decimalPoint], also for what it draws.
     */
    fun textOf(number: Float?, decimalPoint: String): String {
        if (number == null) return UNKNOWN
        val rounded = (number * DECIMAL_BASE.pow(decimals)).roundToLong()
        val digits = abs(rounded).toString().padStart(decimals + 1, '0')
        return buildString {
            if (rounded < 0) append(MINUS)
            append(digits.dropLast(decimals))
            if (decimals > 0) append(decimalPoint).append(digits.takeLast(decimals))
            if (symbol.isNotEmpty() && symbol != DEGREES) append(' ')
            append(symbol)
        }
    }
}

/** What separates the decimals of a number in the language of the texts: a point in English, a comma in Spanish. */
@Composable
fun decimalPoint(): String = stringResource(Res.string.decimal_point)
