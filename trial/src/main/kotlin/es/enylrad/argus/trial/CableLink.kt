package es.enylrad.argus.trial

import android.graphics.Bitmap
import android.os.SystemClock
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.ArrayBlockingQueue
import kotlin.concurrent.thread

private const val COMPUTER = "127.0.0.1"
const val COMPUTER_PORT = 47811
private const val CONNECT_TIMEOUT_MILLIS = 3_000
private const val JPEG_QUALITY = 70

/** A connection to `receiver.ts`: each message is its length, a time and its bytes, and the answer is that time. */
private class Connection : AutoCloseable {
    private val socket = Socket().apply {
        tcpNoDelay = true
        soTimeout = CONNECT_TIMEOUT_MILLIS
        connect(InetSocketAddress(COMPUTER, COMPUTER_PORT), CONNECT_TIMEOUT_MILLIS)
    }
    private val output = DataOutputStream(socket.getOutputStream().buffered())
    private val input = DataInputStream(socket.getInputStream())

    fun sendAndWait(time: Long, message: ByteArray) {
        output.writeInt(message.size)
        output.writeLong(time)
        output.write(message)
        output.flush()
        check(input.readLong() == time) { "The computer answered another message" }
    }

    override fun close() = socket.close()
}

/** Tries to reach [host] and says what Android answered. */
fun tryToReach(host: String, port: Int): String = runCatching {
    Socket().use { it.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MILLIS) }
}.fold(onSuccess = { "connected" }, onFailure = { "${it::class.simpleName}: ${it.message}; cause: ${it.cause}" })

/** Milliseconds of each round trip to the computer with messages of [bytes] zeros. */
fun roundTrips(times: Int, bytes: Int): List<Double> = Connection().use { computer ->
    List(times) {
        val started = SystemClock.elapsedRealtimeNanos()
        computer.sendAndWait(started, ByteArray(bytes))
        (SystemClock.elapsedRealtimeNanos() - started).toDouble() / NANOS_PER_MILLI
    }
}

/** Compresses and sends images on a thread of its own. While one is being sent, the ones that arrive are dropped. */
class VideoSender(
    private val onSent: (List<Any?>) -> Unit,
    private val onFailure: (Throwable) -> Unit,
) : AutoCloseable {
    private class Image(val pixels: Bitmap, val taken: Long)

    private val next = ArrayBlockingQueue<Image>(1)
    private val sender = thread(name = "video") {
        try {
            Connection().use { computer -> while (true) send(computer, next.take()) }
        } catch (_: InterruptedException) {
            // Closed.
        } catch (e: IOException) {
            onFailure(e)
        }
    }

    fun offer(pixels: Bitmap, taken: Long) {
        next.offer(Image(pixels, taken))
    }

    override fun close() = sender.interrupt()

    private fun send(computer: Connection, image: Image) {
        val compressing = SystemClock.elapsedRealtimeNanos()
        val jpeg = ByteArrayOutputStream()
            .also { image.pixels.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            .toByteArray()
        val compressed = SystemClock.elapsedRealtimeNanos()
        computer.sendAndWait(image.taken, jpeg)
        onSent(listOf(image.taken, compressing, compressed, jpeg.size, SystemClock.elapsedRealtimeNanos()))
    }
}
