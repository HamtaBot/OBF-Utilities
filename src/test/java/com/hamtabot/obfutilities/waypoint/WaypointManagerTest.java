package com.hamtabot.obfutilities.waypoint;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WaypointManagerTest {

    @BeforeEach
    void clear() {
        WaypointManager.getAll().clear();
        WaypointManager.save();
    }

    private static Waypoint add(String name, String dimension, boolean enabled) {
        Waypoint wp = new Waypoint(name, 1, 2, 3, dimension, 0xFFFFFFFF);
        wp.enabled = enabled;
        WaypointManager.add(wp);
        return wp;
    }

    /** Forgets what is in memory and reads the file again, like a restart of the game. */
    private static void restart() {
        WaypointManager.getAll().clear();
        WaypointManager.load();
    }

    @Test
    void allWaypointsAreSwitchedInEveryDimensionAndSaved() {
        add("a", "minecraft:overworld", true);
        add("b", "minecraft:the_nether", false);
        assertTrue(WaypointManager.anyEnabled());

        WaypointManager.setAllEnabled(false);
        restart();
        assertEquals(2, WaypointManager.getAll().size());
        assertFalse(WaypointManager.anyEnabled());

        WaypointManager.setAllEnabled(true);
        restart();
        assertEquals(2, WaypointManager.getAll().size());
        assertTrue(WaypointManager.getAll().stream().allMatch(w -> w.enabled));
    }

    @Test
    void switchingAnEmptyListDoesNothing() {
        WaypointManager.setAllEnabled(true);
        assertFalse(WaypointManager.anyEnabled());
    }

    @Test
    void removedWaypointStaysRemoved() {
        Waypoint a = add("a", "minecraft:overworld", true);
        add("b", "minecraft:overworld", true);
        WaypointManager.remove(a);
        restart();
        assertEquals(1, WaypointManager.getAll().size());
        assertEquals("b", WaypointManager.getAll().get(0).name);
    }

    @Test
    void importsOneOrSeveralWaypointsAndSkipsInvalidOnes() {
        WaypointManager.importShareData("OBF-WP:a|1|2|3|overworld|ffffffff");
        WaypointManager.importShareData("OBF-WPS:b|1|2|3|overworld|ffffffff;cassé;c|1|2|3|the_end|ffffffff");
        WaypointManager.importShareData("d|1|2|3|overworld|ffffffff");
        assertEquals(java.util.List.of("a", "b", "c"), WaypointManager.getAll().stream().map(w -> w.name).toList());
    }
}
