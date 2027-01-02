package com.hamtabot.obfutilities.objective;

import com.hamtabot.obfutilities.OBFUtilities;
import com.hamtabot.obfutilities.config.ModConfig;
import com.hamtabot.obfutilities.objective.ObjectiveEntry.Action;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObjectivesTest {

    @BeforeAll
    static void registries() {
        SharedConstants.createGameVersion();
        Bootstrap.initialize();
    }

    @BeforeEach
    void emptyConfig() { OBFUtilities.config = new ModConfig(); }

    private static ObjectiveEntry add(Action action, String blockId, boolean countdown) {
        ObjectiveEntry o = new ObjectiveEntry("", action, blockId, 1000, countdown);
        Objectives.all().add(o);
        return o;
    }

    @Test
    void onlyMatchingObjectivesAdvance() {
        ObjectiveEntry anyMined = add(Action.MINE, "", false), stone = add(Action.MINE, "minecraft:stone", false);
        ObjectiveEntry placed = add(Action.PLACE, "minecraft:redstone", false), kills = add(Action.KILL, "", false);
        Objectives.onBlockMined("minecraft:stone");
        Objectives.onBlockMined("minecraft:dirt");
        // placed blocks also match by their item: redstone is placed as redstone_wire
        Objectives.onBlockPlaced("minecraft:redstone_wire", "minecraft:redstone");
        Objectives.onMobKilled(25);
        assertEquals(2, anyMined.progress);
        assertEquals(1, stone.progress);
        assertEquals(1, placed.progress);
        assertEquals(25, kills.progress);
    }

    @Test
    void cardsFollowTheProgress() {
        ObjectiveEntry up = add(Action.MINE, "minecraft:stone", false), down = add(Action.MINE, "minecraft:stone", true);
        assertEquals(2, Objectives.bars().size());
        for (int i = 0; i < 250; i++) Objectives.onBlockMined("minecraft:stone");
        assertEquals("250 / 1.000 blocs", Objectives.card(up).progressText);
        assertEquals(0.25f, Objectives.card(up).target(), 1e-4);
        assertEquals("750 / 1.000 blocs restants", Objectives.card(down).progressText);
        assertEquals(0.75f, Objectives.card(down).target(), 1e-4);
    }

    @Test
    void reachedObjectiveLeavesTheScreenUntilRestarted() {
        ObjectiveEntry o = add(Action.KILL, "", false);
        o.progress = 1000;
        assertTrue(o.isDone());
        assertTrue(Objectives.bars().isEmpty());
        Objectives.restart(o);
        assertEquals(0, o.progress);
        assertEquals(1, Objectives.bars().size());
    }

    @Test
    void names() {
        assertEquals("Casser 1.000 blocs", new ObjectiveEntry("", Action.MINE, "", 1000, false).displayName());
        assertEquals("Poser 1.000 Oak Log", new ObjectiveEntry("", Action.PLACE, "minecraft:oak_log", 1000, false).displayName());
        assertEquals("Ma mine", new ObjectiveEntry("Ma mine", Action.MINE, "", 1000, false).displayName());
    }
}
