package com.npfs.stars.kinetictorch

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test

class TorchHapticPatternsTest {
    @Test fun activationIsTwoPulsesWithPauseAndNoLeadingDelay() {
        assertArrayEquals(longArrayOf(0L, 240L, 90L, 240L), TorchHapticPatterns.activationTimingsMs())
    }

    @Test fun deactivationIsExactlyOneStrong220msWaveformPulse() {
        assertEquals(220L, TorchHapticPatterns.DEACTIVATION_PULSE_MS)
        assertArrayEquals(longArrayOf(0L, 220L), TorchHapticPatterns.deactivationTimingsMs())
        assertArrayEquals(intArrayOf(0, 255), TorchHapticPatterns.deactivationAmplitudes())
        assertEquals(140L, TorchHapticPatterns.CONFIRMED_OFF_HAPTIC_DELAY_MS)
    }

    @Test fun confirmedOffHapticRejectsStaleOrReactivatedLight() {
        for (ledState in listOf<Boolean?>(null, true, false)) {
            for (torchActive in listOf(false, true)) {
                for (requestId in listOf(4L, 5L, 6L)) {
                    val expected = ledState == false && !torchActive && requestId == 5L
                    assertEquals(
                        "LED=$ledState active=$torchActive request=$requestId",
                        expected,
                        TorchHapticPatterns.shouldDeliverConfirmedOff(ledState, torchActive, requestId, 5L)
                    )
                }
            }
        }
    }

    @Test fun activationPatternReturnsIndependentArrays() {
        val timings = TorchHapticPatterns.activationTimingsMs()
        timings[1] = 0L
        assertArrayEquals(longArrayOf(0L, 240L, 90L, 240L), TorchHapticPatterns.activationTimingsMs())
        assertTrue(TorchHapticPatterns.ACTIVATION_GAP_MS > 0L)
    }
}
