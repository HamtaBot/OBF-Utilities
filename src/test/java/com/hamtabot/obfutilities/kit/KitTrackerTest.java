package com.hamtabot.obfutilities.kit;

import com.hamtabot.obfutilities.grade.GradeTracker;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class KitTrackerTest {

    private static final long MIN = 60_000, HOUR = 60 * MIN, DAY = 24 * HOUR;

    @Test
    void durationsOfTheMenus() {
        assertArrayEquals(new long[]{ 2 * DAY + 3 * HOUR, HOUR }, KitTracker.parseDuration(" 2j 3h"));
        assertArrayEquals(new long[]{ 5 * MIN + 10_000, 1000 }, KitTracker.parseDuration("5 minutes 10 secondes"));
        assertArrayEquals(new long[]{ 7 * DAY + DAY, DAY }, KitTracker.parseDuration("1 semaine 1 jour"));
        assertArrayEquals(new long[]{ HOUR + 2 * MIN + 3000, 1000 }, KitTracker.parseDuration("1:02:03"));
        assertArrayEquals(new long[]{ 2 * MIN + 3000, 1000 }, KitTracker.parseDuration("02:03"));
        assertNull(KitTracker.parseDuration("maintenant"));
    }

    @Test
    void cooldownLabels() {
        assertEquals("5s", KitTracker.format(5_000));
        assertEquals("2m 05s", KitTracker.format(125_000));
        assertEquals("3h 04m", KitTracker.format(3 * HOUR + 4 * MIN));
        assertEquals("2j 03h", KitTracker.format(2 * DAY + 3 * HOUR));
    }

    /** Keys name the saved data, so two kits or grades sharing one would overwrite each other. */
    @Test
    void keysAndSlotsAreUnique() {
        Set<String> keys = new HashSet<>(), slots = new HashSet<>();
        for (KitTracker.Kit k : KitTracker.KITS) {
            assertTrue(keys.add(k.key()), k.key());
            assertTrue(slots.add(k.server() + " " + k.slot()), k.key());
        }
        keys.clear();
        slots.clear();
        for (GradeTracker.Grade g : GradeTracker.GRADES) {
            assertTrue(keys.add(g.key()), g.key());
            assertTrue(slots.add(g.server() + " " + g.slot()), g.key());
        }
    }
}
