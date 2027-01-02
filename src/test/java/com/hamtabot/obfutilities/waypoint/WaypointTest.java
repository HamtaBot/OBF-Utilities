package com.hamtabot.obfutilities.waypoint;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class WaypointTest {

    @Test
    void sharingKeepsEverything() {
        Waypoint wp = Waypoint.fromShareString(new Waypoint("Ferme à blé", -120, 64, 3500, "minecraft:the_nether", 0xFFFF5252).toShareString());
        assertNotNull(wp);
        assertEquals("Ferme à blé", wp.name);
        assertEquals(-120, wp.x);
        assertEquals(64, wp.y);
        assertEquals(3500, wp.z);
        assertEquals("minecraft:the_nether", wp.dimension);
        assertEquals(0xFFFF5252, wp.color);
        assertTrue(wp.enabled);
    }

    @ParameterizedTest
    @ValueSource(strings = { "a|b", "Ferme ; mine", "[Base] nord", "|;]", "100%", "%|", "%7C", "%25", "%257C", "50%25;]", "$1 \\ é" })
    void sharingKeepsAnyName(String name) {
        String shared = new Waypoint(name, 1, 2, 3, "minecraft:overworld", 0xFFFFFFFF).toShareString();
        // the chat link ends at the first "]" and ";" separates two waypoints
        assertFalse(shared.contains("]") || shared.contains(";"), shared);
        Waypoint wp = Waypoint.fromShareString(shared);
        assertNotNull(wp);
        assertEquals(name, wp.name);
        assertEquals(1, wp.x);
    }

    @Test
    void ordinaryNamesAreSharedAsBefore() {
        assertEquals("Mine 100%|1|2|3|overworld|ffffffff",
                new Waypoint("Mine 100%", 1, 2, 3, "minecraft:overworld", 0xFFFFFFFF).toShareString());
    }

    @Test
    void sharingKeepsACustomDimension() {
        Waypoint wp = Waypoint.fromShareString(new Waypoint("Ile", 0, 100, 0, "obf:island", 0xFFFFFFFF).toShareString());
        assertNotNull(wp);
        assertEquals("obf:island", wp.dimension);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "", "nom", "nom|1|2|3|overworld", "nom|a|2|3|overworld|ffffffff", "nom|1|5000|3|overworld|ffffffff",
            "nom|1|2|3|overworld|zzz", "nom|1|2|3|overworld|ffffffffff" })
    void invalidDataIsRefused(String data) {
        assertNull(Waypoint.fromShareString(data));
    }

    @Test
    void oversizedDataIsRefusedAndLongNamesAreCut() {
        assertNull(Waypoint.fromShareString("x".repeat(600) + "|1|2|3|overworld|ffffffff"));
        Waypoint wp = Waypoint.fromShareString("x".repeat(100) + "|1|2|3|overworld|ffffffff");
        assertNotNull(wp);
        assertEquals(64, wp.name.length());
    }
}
