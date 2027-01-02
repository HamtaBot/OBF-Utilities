package com.hamtabot.obfutilities.timer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimerEntryTest {

    @Test
    void countdownRunsPausesAndResumes() {
        TimerEntry t = new TimerEntry("Ferme", TimerEntry.Type.COUNTDOWN, 60_000);
        assertEquals(60_000, t.remaining());
        t.toggle();
        t.startedAt -= 20_000;
        assertEquals(40_000, t.remaining(), 1_000);
        t.toggle();
        assertFalse(t.running);
        assertEquals(20_000, t.accumulatedMs, 1_000);
        t.toggle();
        t.startedAt -= 90_000;
        assertEquals(0, t.remaining());
    }

    @Test
    void finishedCountdownStartsOver() {
        TimerEntry t = new TimerEntry("Ferme", TimerEntry.Type.COUNTDOWN, 60_000);
        t.toggle();
        t.finish();
        assertTrue(t.finished);
        assertEquals(0, t.remaining());
        t.toggle();
        assertFalse(t.finished);
        assertTrue(t.running);
        assertEquals(60_000, t.remaining(), 1_000);
    }

    @Test
    void stopwatchCountsUpAndChangingTypeResets() {
        TimerEntry t = new TimerEntry("Chrono", TimerEntry.Type.STOPWATCH, 0);
        t.toggle();
        t.startedAt -= 5_000;
        assertEquals(5_000, t.displayMs(), 1_000);
        t.setType(TimerEntry.Type.COUNTDOWN);
        assertFalse(t.running);
        assertEquals(0, t.elapsed());
    }
}
