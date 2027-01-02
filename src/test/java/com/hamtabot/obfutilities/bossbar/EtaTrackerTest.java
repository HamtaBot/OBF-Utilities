package com.hamtabot.obfutilities.bossbar;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EtaTrackerTest {

    private static final long START = 1_000_000;

    /** One block per second towards 1000, for {@code seconds} seconds. */
    private static EtaTracker mining(int seconds) {
        EtaTracker eta = new EtaTracker();
        for (int i = 0; i <= seconds; i++) eta.record(0, i, 1000 - i, START + i * 1000L);
        return eta;
    }

    @Test
    void steadyPace() {
        assertEquals(980_000, mining(20).etaMs(START + 20_000), 1_000);
    }

    @Test
    void nothingBeforeAReliablePace() {
        assertEquals(-1, new EtaTracker().etaMs(START));
        assertEquals(-1, mining(2).etaMs(START + 2_000));
    }

    @Test
    void hiddenOnceThePlayerStops() {
        EtaTracker eta = mining(20);
        assertFalse(eta.isIdle(START + 25_000));
        assertTrue(eta.isIdle(START + 31_000));
        assertEquals(-1, eta.etaMs(START + 31_000));
    }

    @Test
    void labels() {
        assertEquals("Estimation : 1 s", EtaTracker.format(0));
        assertEquals("Estimation : 59 s", EtaTracker.format(59_000));
        assertEquals("Estimation : 1 min 05 s", EtaTracker.format(65_000));
        assertEquals("Estimation : 2 h 03 min", EtaTracker.format(7_380_000));
        assertEquals("Estimation : > 99 h", EtaTracker.format(400_000_000));
    }
}
