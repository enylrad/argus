package es.enylrad.argus.core.feature

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

private val Openness = MeasureUnit(symbol = "", decimals = 2)
private val Seconds = MeasureUnit("s", decimals = 1)
private val Centimeters = MeasureUnit("cm", decimals = 0)
private val Degrees = MeasureUnit("°", decimals = 0)

/** The texts are those of the approved sketch, `docs/design/live.html`. */
class MeasureUnitTest {
    @Test
    fun aNumberHasTheDecimalsOfItsUnit() {
        assertEquals("0.93", Openness.inEnglish(0.934f))
        assertEquals("0.4 s", Seconds.inEnglish(0.36f))
        assertEquals("42 cm", Centimeters.inEnglish(41.6f))
        assertEquals("6400 cm", Centimeters.inEnglish(6400f))
    }

    @Test
    fun itsZerosAreWritten() {
        assertEquals("0.05", Openness.inEnglish(0.05f))
        assertEquals("1.00", Openness.inEnglish(0.999f))
        assertEquals("0.0 s", Seconds.inEnglish(0f))
    }

    @Test
    fun belowZeroItHasASignUnlessItIsReadAsZero() {
        assertEquals("−3°", Degrees.inEnglish(-3.4f))
        assertEquals("−0.05", Openness.inEnglish(-0.05f))
        assertEquals("0°", Degrees.inEnglish(-0.4f))
    }

    @Test
    fun onlyTheDegreesGoNextToTheirNumber() {
        assertEquals("12°", Degrees.inEnglish(12f))
        assertEquals("7 °/s", MeasureUnit("°/s", decimals = 0).inEnglish(7f))
        assertEquals("4 %", MeasureUnit("%", decimals = 0).inEnglish(4f))
        assertEquals("16 /min", MeasureUnit("/min", decimals = 0).inEnglish(16f))
    }

    @Test
    fun whatCannotBeSaidIsADashWithoutAUnit() = assertEquals("–", Centimeters.inEnglish(null))

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun theDecimalPointIsTheOneOfTheLanguage() {
        // An app speaks the language of its computer, so this changes it for a moment.
        val usual = Locale.getDefault()
        try {
            for ((language, text) in mapOf("en" to "0.93", "es" to "0,93")) {
                Locale.setDefault(Locale.forLanguageTag(language))
                runComposeUiTest {
                    setContent { BasicText(Openness.textOf(0.93f, decimalPoint())) }

                    onNodeWithText(text).assertIsDisplayed()
                }
            }
        } finally {
            Locale.setDefault(usual)
        }
    }

    private fun MeasureUnit.inEnglish(number: Float?) = textOf(number, decimalPoint = ".")
}
