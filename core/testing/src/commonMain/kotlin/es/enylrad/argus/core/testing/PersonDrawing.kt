package es.enylrad.argus.core.testing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sqrt

private val Room = Color(0xFF3E4650)
private val Shirt = Color(0xFF5A6B7D)
private val Hair = Color(0xFF2E241F)
private val Skin = Color(0xFFD9A88A)
private val Lips = Color(0xFFA8574F)
private val InsideOfMouth = Color(0xFF3A1512)
private val WhiteOfEye = Color(0xFFEDE8E1)
private val Iris = Color(0xFF4A3A2E)
private val Pupil = Color(0xFF120D0A)

// Where each thing is and how big, in centimeters. They are those of `docs/design/drawn-face.js`.
private val Head = Place(0f, 1.2f, -3f)
private val HeadRadius = Size(9.2f, 11.4f)
private val Chin = Place(0f, -8f, -2f)
private val Nostrils = listOf(Place(-0.75f, -1.72f, 5.9f), Place(0.75f, -1.72f, 5.9f))
private val NostrilRadius = Size(0.3f, 0.14f)
private const val LASHES_WIDTH = 0.14f

/** It is the only one that does not turn with the head. */
private val Chest = Place(0f, -27f, -6f)
private val ShoulderRadius = Size(22f, 13f)

/** From the chin and from the chest to the corners of the neck at their left. */
private val NeckFromChin = Offset(5f, -3f)
private val NeckFromChest = Offset(6.5f, -10f)

private const val PUPIL_IN_IRIS = 0.45f
private const val HALF_TURN_DEGREES = 180f

/** The light of what faces away from the lamp, and what the lamp adds to what faces it. */
private const val LIGHT_IN_SHADE = 0.62f
private const val LIGHT_OF_LAMP = 0.42f
private val TowardsLamp = Place(-0.35f, 0.45f, 0.82f)
private const val LIGHT_ON_NECK = 0.72f
private const val LIGHT_IN_NOSTRILS = 0.42f

/** In pixels. Each triangle of the skin has an edge of its color, or what is behind would be seen between them. */
private const val SEAM_WIDTH = 0.6f

private val SeenPoint.offset get() = Offset(x, y)

private fun DrawnFace.seenOnHead(place: Place): Offset = seen(place.turnedBy(pose)).offset

private fun DrawnFace.outlineOf(landmarks: List<Int>): Path = outlineOf(landmarks.map { points[it].offset })

private fun outlineOf(corners: List<Offset>) = Path().apply {
    moveTo(corners.first().x, corners.first().y)
    corners.drop(1).forEach { lineTo(it.x, it.y) }
    close()
}

/** Draws the image as the lens sees it, without a mirror and in its pixels. */
internal fun DrawScope.drawPerson(face: DrawnFace) {
    drawRect(Room, size = Size(IMAGE_WIDTH.toFloat(), IMAGE_HEIGHT.toFloat()))
    drawBody(face)
    drawSkin(face)
    drawMouth(face)
    for (nostril in Nostrils) {
        drawOvalAt(face.seenOnHead(nostril), NostrilRadius * face.scale, skinWith(LIGHT_IN_NOSTRILS))
    }
    drawEye(FaceParts.rightEye, face)
    drawEye(FaceParts.leftEye, face)
    for (brow in FaceParts.brows) drawPath(face.outlineOf(brow), Hair)
}

private fun DrawScope.drawOvalAt(center: Offset, radius: Size, color: Color) =
    drawOval(color, topLeft = center - Offset(radius.width, radius.height), size = radius * 2f)

private fun DrawScope.drawBody(face: DrawnFace) {
    val chest = face.seen(Chest).offset
    val shoulders = ShoulderRadius * face.scale
    val shirt = Path().apply {
        val around = Rect(chest - Offset(shoulders.width, shoulders.height), shoulders * 2f)
        arcTo(around, startAngleDegrees = HALF_TURN_DEGREES, sweepAngleDegrees = HALF_TURN_DEGREES, forceMoveTo = true)
        lineTo(around.right, IMAGE_HEIGHT.toFloat())
        lineTo(around.left, IMAGE_HEIGHT.toFloat())
    }
    val chin = face.seenOnHead(Chin)
    val (fromChin, fromChest) = NeckFromChin * face.scale to NeckFromChest * face.scale
    val neck = listOf(chin + fromChin.flipped(), chin + fromChin, chest + fromChest, chest + fromChest.flipped())
    val head = face.seenOnHead(Head)
    drawPath(shirt, Shirt)
    drawPath(outlineOf(neck), skinWith(LIGHT_ON_NECK))
    // 1 fault nobody could notice: Compose puts back the size of the drawing, which has not changed.
    rotate(face.pose.lean, pivot = head) { drawOvalAt(head, HeadRadius * face.scale, Hair) }
}

private fun Offset.flipped() = copy(x = -x)

/** The triangles that face the lens, from the furthest to the nearest, each with the light that falls on it. */
private fun DrawScope.drawSkin(face: DrawnFace) = AverageSkin.triangles
    .map { corners -> corners.map(face.points::get) }
    // 1 fault nobody could notice: whether a triangle seen exactly from its side is drawn.
    .filter { (a, b, c) -> (b.x - a.x) * (c.y - a.y) < (b.y - a.y) * (c.x - a.x) }
    .sortedBy { (a, b, c) -> a.place.z + b.place.z + c.place.z }
    .forEach { corners ->
        val (a, b, c) = corners.map(SeenPoint::place)
        val front = (b - a) cross (c - a)
        val facesLamp = (front dot TowardsLamp) / sqrt(front dot front)
        val color = skinWith(LIGHT_IN_SHADE + LIGHT_OF_LAMP * facesLamp.coerceAtLeast(0f))
        val triangle = outlineOf(corners.map { it.offset })
        drawPath(triangle, color)
        drawPath(triangle, color, style = Stroke(SEAM_WIDTH))
    }

private fun skinWith(light: Float) = Color(Skin.red * light, Skin.green * light, Skin.blue * light)

private fun DrawScope.drawMouth(face: DrawnFace) {
    val inside = face.outlineOf(FaceParts.upperLipInside + FaceParts.lowerLipInside.reversed())
    val lips = Path().apply {
        fillType = PathFillType.EvenOdd
        addPath(face.outlineOf(FaceParts.upperLip + FaceParts.lowerLip.reversed()))
        addPath(inside)
    }
    drawPath(inside, InsideOfMouth)
    drawPath(lips, Lips)
}

private fun DrawScope.drawEye(eye: FaceParts.Eye, face: DrawnFace) {
    val upperLid = listOf(eye.outer) + eye.upper + eye.inner
    val edge = face.outlineOf(upperLid + eye.lower.reversed())
    val center = face.points[eye.iris.from].offset
    val radius = (face.points[eye.iris.to].offset - center).getDistance()
    drawPath(edge, WhiteOfEye)
    // 1 fault nobody could notice: Compose puts back the size of the drawing, which has not changed.
    clipPath(edge) {
        drawCircle(Iris, radius, center)
        drawCircle(Pupil, PUPIL_IN_IRIS * radius, center)
    }
    val lashes = upperLid.map { face.points[it].offset }
    drawPoints(lashes, PointMode.Polygon, Hair, LASHES_WIDTH * face.scale, StrokeCap.Round)
}
