package com.hamtabot.obfutilities.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatTest {

    @Test
    void numbersAreGrouped() {
        assertEquals("0", Format.number(0));
        assertEquals("999", Format.number(999));
        assertEquals("1.234.567", Format.number(1_234_567));
    }

    @Test
    void durations() {
        assertEquals("0m05s", Format.duration(5_000));
        assertEquals("1h02m03s", Format.duration(3_723_000));
        assertEquals("02:03", Format.clock(123_000));
        assertEquals("1:02:03", Format.clock(3_723_000));
        assertEquals("15m 00s", Format.countdown(900_000));
    }

    @Test
    void blockNames() {
        assertEquals("Oak Log", Format.blockName("minecraft:oak_log"));
        assertEquals("Stone", Format.blockName("stone"));
        assertEquals("Unknown", Format.blockName(""));
        assertEquals("Unknown", Format.blockName(null));
    }
}
