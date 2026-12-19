package es.enylrad.argus.trial

import androidx.annotation.StringRes
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** Something the voice asks for, and how long the person has to do it. */
class Step(val name: String, @param:StringRes val order: Int, val time: Duration)

/** One way of being in front of the phone. The person gets ready, touches the screen and follows the script. */
class Situation(
    val name: String,
    @param:StringRes val preparation: Int,
    val script: List<Step>,
    val resolution: Resolution = Resolution.Low,
)

private val OpenCloseBlink = listOf(
    Step("open", R.string.eyes_open, 8.seconds),
    Step("closed", R.string.eyes_close, 6.seconds),
    Step("reopened", R.string.eyes_reopen, 4.seconds),
    Step("blinks", R.string.eyes_blink, 9.seconds),
    Step("closedBriefly", R.string.eyes_close, 2.seconds),
    Step("end", R.string.eyes_reopen, 3.seconds),
)

private val OpenClose = listOf(
    Step("open", R.string.eyes_stay, 5.seconds),
    Step("closed", R.string.eyes_close, 5.seconds),
    Step("end", R.string.eyes_reopen, 3.seconds),
)

private val SlowTurns = listOf(
    Step("left", R.string.turn_left, 10.seconds),
    Step("right", R.string.turn_right, 10.seconds),
)

val Situations = listOf(
    Situation("plain", R.string.be_plain, OpenCloseBlink),
    Situation("clearGlasses", R.string.be_with_glasses, OpenCloseBlink),
    Situation("sunglasses", R.string.be_with_sunglasses, OpenCloseBlink),
    Situation("turnedLeft", R.string.be_turned_left, OpenClose),
    Situation("turnedRight", R.string.be_turned_right, OpenClose),
    Situation("lookingUp", R.string.be_looking_up, OpenClose),
    Situation("lookingDown", R.string.be_looking_down, OpenClose),
    Situation("slowTurns", R.string.be_plain, SlowTurns),
    Situation("far", R.string.be_far, OpenCloseBlink),
    Situation("farMedium", R.string.stay_far, OpenCloseBlink, Resolution.Medium),
    Situation("dark", R.string.be_dark, OpenCloseBlink),
    Situation("darkGlasses", R.string.be_dark_with_glasses, OpenCloseBlink),
)
