package com.shilapi.xcertplay.airplay

import java.io.Closeable
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Wamda Link: keeps the Wi-Fi link between the car and the iPhone awake while the CarPlay screen is still.
 *
 * When nothing on the screen moves, the iPhone sends almost no video, and both Wi-Fi radios drop into power
 * save. The first frames after the driver touches the screen then wait for the radios to wake, which feels like
 * lag. A tiny datagram every [INTERVAL_MS] keeps traffic flowing both ways (about 2 kB/s), so the link stays
 * awake. It goes to the discard port, which the iPhone ignores.
 */
internal class LinkWarmer(private val peer: InetAddress) : Closeable {
    private val closed = AtomicBoolean(false)
    private val socket = DatagramSocket()
    private var thread: Thread? = null

    fun start() {
        thread = Thread({ run() }, "wamda-link-warmer").apply { isDaemon = true; start() }
    }

    private fun run() {
        val packet = DatagramPacket(ByteArray(1), 1, peer, DISCARD_PORT)
        while (!closed.get()) {
            runCatching { socket.send(packet) }
            try {
                Thread.sleep(INTERVAL_MS)
            } catch (_: InterruptedException) {
                return
            }
        }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        thread?.interrupt()
        runCatching { socket.close() }
    }

    companion object {
        const val INTERVAL_MS = 20L
        private const val DISCARD_PORT = 9
    }
}
