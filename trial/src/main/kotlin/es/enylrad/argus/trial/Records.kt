package es.enylrad.argus.trial

import java.io.File

/** A table of numbers in a file, written from any thread. No image and no landmark ever enters it. */
class Table(file: File, vararg columns: String) : AutoCloseable {
    private val writer = file.bufferedWriter()

    init {
        row(*columns)
    }

    @Synchronized
    fun row(vararg cells: Any?) {
        writer.appendLine(cells.joinToString(",") { it?.toString().orEmpty() })
    }

    @Synchronized
    fun flush() = writer.flush()

    @Synchronized
    override fun close() = writer.close()
}

/** The tables of one block. Every time is the one since the phone started, in nanoseconds. */
class Records(folder: File) : AutoCloseable {
    init {
        check(folder.mkdirs()) { "$folder already exists" }
    }

    /** One row per analyzed image. */
    val images = Table(
        File(folder, "images.csv"),
        "setup", "pass", "cue", "taken", "arrived", "copied", "found", "face", "closedLeft", "closedRight",
        "ratioLeft", "ratioRight", "jawOpen", "yaw", "pitch", "roll", "distance",
    )

    /** One row per image the camera took, analyzed or not. */
    val captures = Table(File(folder, "captures.csv"), "setup", "pass", "cue", "taken", "exposure", "iso")

    /** One row per time the screen was drawn: the times of the image and of the lines on it. */
    val frames = Table(File(folder, "frames.csv"), "setup", "pass", "cue", "drawn", "image", "lines")

    /** The phone, once a second. */
    val phone = Table(
        File(folder, "phone.csv"),
        "setup", "pass", "cue", "time", "microamperes", "microamperehours", "millivolts", "batteryTenths", "plugged",
        "thermalStatus", "headroom", "lux", "cpuMillis", "sentBytes",
    )

    /** What was sent to the computer, and when it answered. */
    val sent = Table(
        File(folder, "sent.csv"),
        "setup", "pass", "cue", "taken", "compressing", "compressed", "bytes", "answered",
    )

    /** What happened, in words. */
    val notes = Table(File(folder, "notes.csv"), "time", "note")

    private val tables = listOf(images, captures, frames, phone, sent, notes)

    fun flush() = tables.forEach(Table::flush)

    override fun close() = tables.forEach(Table::close)
}
