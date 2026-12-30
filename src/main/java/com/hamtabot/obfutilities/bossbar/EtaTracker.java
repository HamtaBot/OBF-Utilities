package com.hamtabot.obfutilities.bossbar;

import java.util.ArrayDeque;
import java.util.Deque;

/** Estimates the time left on one objective from the player's speed over the last seconds. */
final class EtaTracker {

    private static final long WINDOW_MS = 10_000;
    /** Kept whatever their age, so that slow goals, like strong mobs, have a pace too. */
    private static final int MIN_GAINS = 3;
    /**
     * After a pause of a few times the usual gap between two gains, within these limits, the estimate is hidden and
     * the pace is measured afresh.
     */
    private static final long MIN_IDLE_MS = 10_000, MAX_IDLE_MS = 60_000;
    private static final int IDLE_GAPS = 3;
    private static final long MIN_SPAN_MS = 3_000;

    private record Gain(long at, double amount) {}

    private final Deque<Gain> gains = new ArrayDeque<>();
    private double done = Double.NaN, remaining, total;
    private int level;
    private long start, last;

    /** {@code done} only grows as the player progresses; it starts over with a new level. */
    void record(int level, double done, double remaining, long now) {
        double gain = level == this.level ? done - this.done : Double.NaN;
        this.level = level;
        this.done = done;
        this.remaining = remaining;
        // first value, new level or reset: nothing to measure yet (NaN is never > 0)
        if (!(gain > 0)) return;
        if (isIdle(now)) {
            // this gain only starts the clock: the time it took is unknown
            gains.clear();
            total = 0;
            start = now;
        } else {
            gains.add(new Gain(now, gain));
            total += gain;
        }
        last = now;
        while (gains.size() > MIN_GAINS && now - gains.peekFirst().at() > WINDOW_MS) {
            Gain old = gains.removeFirst();
            total -= old.amount();
            start = old.at();
        }
    }

    /** True before the first gain, and once the player has stopped. */
    boolean isIdle(long now) {
        if (last == 0) return true;
        long limit = gains.isEmpty() ? MAX_IDLE_MS : IDLE_GAPS * (last - start) / gains.size();
        return now - last > Math.max(MIN_IDLE_MS, Math.min(MAX_IDLE_MS, limit));
    }

    /** Milliseconds left, or -1 while there is no reliable pace. */
    long etaMs(long now) {
        if (isIdle(now) || last - start < MIN_SPAN_MS || total <= 0 || remaining <= 0) return -1;
        return Math.round(remaining * (last - start) / total);
    }

    static String format(long ms) {
        long sec = Math.max(1, (ms + 999) / 1000);
        if (sec < 60) return "Estimation : " + sec + " s";
        if (sec < 3600) return "Estimation : " + sec / 60 + " min " + String.format("%02d", sec % 60) + " s";
        long h = sec / 3600;
        if (h >= 100) return "Estimation : > 99 h";
        return "Estimation : " + h + " h " + String.format("%02d", sec / 60 % 60) + " min";
    }
}
