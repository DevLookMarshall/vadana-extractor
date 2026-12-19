package ir.vadana.extractor.desktop.core

import ir.vadana.extractor.core.FfmpegResult
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopFfmpegCancelTest {

    @Test
    fun cancelAllForciblyTerminatesActiveChildProcess() {
        val isWin = System.getProperty("os.name").orEmpty().lowercase().contains("win")
        DesktopFfmpegRunner.resetCancellation()
        DesktopFfmpegRunner.ffmpegBinaryOverride = if (isWin) "ping" else "sleep"
        val args = if (isWin) listOf("-n", "30", "127.0.0.1") else listOf("30")

        val resultRef = AtomicReference<FfmpegResult?>(null)
        val doneLatch = CountDownLatch(1)
        try {
            val worker = thread {
                try {
                    resultRef.set(DesktopFfmpegRunner.run(args))
                } finally {
                    doneLatch.countDown()
                }
            }

            // Wait until the real OS child process is registered as active
            val deadline = System.currentTimeMillis() + 3000L
            while (DesktopFfmpegRunner.activeProcessCount == 0 && System.currentTimeMillis() < deadline) {
                Thread.sleep(25)
            }
            assertTrue(DesktopFfmpegRunner.activeProcessCount >= 1, "Child process should be tracked while running")

            val cancelStart = System.currentTimeMillis()
            DesktopFfmpegRunner.cancelAll()

            assertTrue(doneLatch.await(3, TimeUnit.SECONDS), "Running child process must exit promptly after cancelAll()")
            worker.join(2000)
            val elapsedMs = System.currentTimeMillis() - cancelStart
            assertTrue(elapsedMs < 3000L, "Process termination took too long: ${elapsedMs}ms")
            assertFalse(resultRef.get()?.success ?: true, "Cancelled process must return success=false")
            assertEquals(0, DesktopFfmpegRunner.activeProcessCount, "No leaked processes should remain tracked")
        } finally {
            DesktopFfmpegRunner.ffmpegBinaryOverride = null
            DesktopFfmpegRunner.resetCancellation()
        }
    }
}
