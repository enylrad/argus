package es.enylrad.argus.core.vision

/** How much each part of a color counts in its brightness, and the brightness of white. */
private const val RED = 0.299f
private const val GREEN = 0.587f
private const val BLUE = 0.114f
private const val WHITE = 255

/** The Laplacian of a point needs the four beside it, so it needs three rows. */
private const val POINTS_BESIDE = 4
private const val ROWS_KEPT = 3

/** The variance of the Laplacian that gives half of the sharpness. */
private const val HALF_SHARP = 100

/**
 * How bright each point of an image is, from 0 to 255. The image is upright: x counts from its left and y from its top.
 *
 * Each point is asked for where it is, so no image is copied.
 */
fun interface Brightness {
    fun at(x: Int, y: Int): Float
}

/** How bright a color is, from 0 to 255, as its parts are. */
fun brightnessOf(red: Int, green: Int, blue: Int): Float = RED * red + GREEN * green + BLUE * blue

/** How clear an image is, from 0 to 1: its mean brightness, and a [sharpness] that only serves to compare images. */
class Clarity(val light: Float, val sharpness: Float)

/**
 * The clarity of an image in the box of the [face] or, without one, in a box in its middle, half as wide and as high.
 *
 * The points at the edge of the box have no Laplacian, because they lack one beside them. This is done with every
 * image, so each point is asked for only once.
 */
fun clarityOf(face: Face?, imageWidth: Int, imageHeight: Int, brightness: Brightness): Clarity {
    val columns = face?.landmarks?.points?.placesOf(imageWidth) { it.x } ?: middleHalfOf(imageWidth)
    val rows = face?.landmarks?.points?.placesOf(imageHeight) { it.y } ?: middleHalfOf(imageHeight)
    val light = Spread()
    val laplacians = Spread()
    // 1 fault nobody could notice: with four rows in the place of three, each one is still found in its own.
    val kept = List(ROWS_KEPT) { FloatArray(columns.count()) }
    for (y in rows) {
        val below = kept[y % ROWS_KEPT]
        for (i in below.indices) below[i] = brightness.at(columns.first + i, y).also(light::add)
        if (y - 2 < rows.first) continue
        val row = kept[(y - 1) % ROWS_KEPT]
        val above = kept[(y - 2) % ROWS_KEPT]
        for (i in 1 until row.lastIndex) {
            laplacians.add(POINTS_BESIDE * row[i] - row[i - 1] - row[i + 1] - above[i] - below[i])
        }
    }
    val variance = laplacians.variance
    return Clarity(light = (light.mean / WHITE).toFloat(), sharpness = (variance / (variance + HALF_SHARP)).toFloat())
}

/** From the first landmark to the last one, without what is out of the image. */
private inline fun List<Landmark>.placesOf(size: Int, coordinate: (Landmark) -> Float): IntRange {
    val first = (minOf(coordinate) * size).toInt().coerceAtLeast(0)
    val last = (maxOf(coordinate) * size).toInt().coerceAtMost(size - 1)
    return first..last
}

private fun middleHalfOf(size: Int): IntRange {
    val half = size / 2
    val first = (size - half) / 2
    return first until first + half
}

/** The mean and the variance of some numbers, or 0 without any. They are so many that Float would lose precision. */
private class Spread {
    private var count = 0
    private var sum = 0.0
    private var sumOfSquares = 0.0

    val mean: Double get() = meanOf(sum)
    val variance: Double get() = meanOf(sumOfSquares) - mean * mean

    fun add(number: Float) {
        count++
        sum += number
        sumOfSquares += number.toDouble() * number
    }

    private fun meanOf(total: Double): Double = if (count == 0) 0.0 else total / count
}
