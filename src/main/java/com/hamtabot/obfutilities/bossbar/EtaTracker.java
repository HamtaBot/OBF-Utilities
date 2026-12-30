package com.hamtabot.obfutilities.bossbar;

import java.util.ArrayDeque;
import java.util.Deque;

/** Estimates the time left on one objective from the player's speed over the last seconds. */
final class EtaTracker {

    private static final long WINDOW_MS = 10_000;
    /** After this long without progress the estimate is hidden, and the pace is measured afresh. */
    private static final long IDLE_MS = 10_000;
    private static final long MIN_SPAN_MS = 3_000;

    private record Gain(long at, double amount) {}

    private final Deque<Gain> gains = new ArrayDeque<>();
    private double done = Double.NaN, remaining, total;
    private long start, last;
    /** The text is only rebuilt when the second it shows changes, not on every frame. */
    private long textSecond = -1;
    private String text = "";

    /** {@code done} only grows as the player progresses. */
    void record(double done, double remaining, long now) {
        double gain = done - this.done;
        this.done = done;
        this.remaining = remaining;
        // first value or reset: nothing to measure yet (NaN is never > 0)
        if (!(gain > 0)) return;
        if (last == 0 || now - last > IDLE_MS) {
            // this gain only starts the clock: the time it took is unknown
            gains.clear();
            total = 0;
            start = now;
        } else {
            gains.add(new Gain(now, gain));
            total += gain;
        }
        last = now;
        while (!gains.isEmpty() && now - gains.peekFirst().at() > WINDOW_MS) {
            Gain old = gains.removeFirst();
            total -= old.amount();
            start = old.at();
        }
    }

    /** Milliseconds left, or -1 while there is no reliable pace. */
    long etaMs(long now) {
        if (last == 0 || now - last > IDLE_MS || last - start < MIN_SPAN_MS || total <= 0 || remaining <= 0) return -1;
        return Math.round(remaining * (last - start) / total);
    }

    /** The estimate ready to draw, or empty while there is none. */
    String text(long now) {
        long ms = etaMs(now);
        if (ms < 0) return "";
        long second = (ms + 999) / 1000;
        if (second != textSecond) {
            textSecond = second;
            text = format(ms);
        }
        return text;
    }

    private static String format(long ms) {
        long sec = Math.max(1, (ms + 999) / 1000);
        if (sec < 60) return "Estimation : " + sec + " s";
        if (sec < 3600) return "Estimation : " + sec / 60 + " min " + String.format("%02d", sec % 60) + " s";
        long h = sec / 3600;
        if (h >= 100) return "Estimation : > 99 h";
        return "Estimation : " + h + " h " + String.format("%02d", sec / 60 % 60) + " min";
    }
}
