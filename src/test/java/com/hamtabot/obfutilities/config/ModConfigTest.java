package com.hamtabot.obfutilities.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModConfigTest {

    private static final Path FILE = Path.of("config/obfutilities.json");

    @BeforeEach
    @AfterEach
    void deleteFile() throws IOException {
        Files.deleteIfExists(FILE);
    }

    private static ModConfig load(String json) throws IOException {
        Files.createDirectories(FILE.getParent());
        Files.writeString(FILE, json);
        return ModConfig.load();
    }

    @Test
    void firstLaunchCreatesTheFile() {
        ModConfig cfg = ModConfig.load();
        assertTrue(Files.exists(FILE));
        assertTrue(cfg.waypointsEnabled);
        assertEquals(List.of(""), cfg.adMessages);
    }

    @Test
    void settingsSurviveARestart() {
        ModConfig cfg = ModConfig.load();
        cfg.waypointsEnabled = false;
        cfg.accentColor = 0x123456;
        cfg.adMessages.set(0, "Ma pub [i]");
        cfg.customBlocks.add(new ModConfig.CustomBlockEntry("minecraft:dirt", false));
        cfg.save();

        cfg = ModConfig.load();
        assertFalse(cfg.waypointsEnabled);
        assertEquals(0x123456, cfg.accentColor);
        assertEquals(List.of("Ma pub [i]"), cfg.adMessages);
        assertEquals("minecraft:dirt", cfg.customBlocks.get(0).blockId);
        assertFalse(cfg.customBlocks.get(0).trackPlaced);
    }

    @Test
    void fileOfAnOlderVersionKeepsItsValuesAndGetsTheNewDefaults() throws IOException {
        ModConfig cfg = load("{\"fullBrightEnabled\": true, \"adMessage\": \"Ancienne pub\", \"oldOption\": 3}");
        assertTrue(cfg.fullBrightEnabled);
        assertEquals(List.of("Ancienne pub"), cfg.adMessages);
        assertNull(cfg.adMessage);
        assertTrue(cfg.updateCheckEnabled);
        assertNotNull(cfg.objectiveBarsPos);
    }

    @Test
    void invalidValuesAreRepaired() throws IOException {
        ModConfig cfg = load("""
                {"timers": null, "objectives": [null, {"target": 0, "progress": 50, "name": null}], "customBlocks": [null],
                 "warps": [{"name": " "}, {"name": "Spawn", "key": 71}], "warpKeys": null, "kitHudPos": null,
                 "scaleHud": 50, "glassOpacity": -2, "invHudScale": 9, "adSelected": 12, "kitServer": null}""");
        assertTrue(cfg.timers.isEmpty());
        assertEquals(1, cfg.objectives.size());
        assertEquals("", cfg.objectives.get(0).name);
        assertEquals(1, cfg.objectives.get(0).target);
        assertEquals(1, cfg.objectives.get(0).progress);
        assertTrue(cfg.customBlocks.isEmpty());
        assertEquals(1, cfg.warps.size());
        assertEquals(71, cfg.warpKeys.get("spawn"));
        assertNotNull(cfg.kitHudPos);
        assertEquals(2f, cfg.scaleHud);
        assertEquals(0f, cfg.glassOpacity);
        assertEquals(2f, cfg.invHudScale);
        assertEquals(0, cfg.adSelected);
        assertEquals("ONEBLOCK", cfg.kitServer);
    }

    @Test
    void brokenFileFallsBackToDefaults() throws IOException {
        ModConfig cfg = load("{ cassé");
        assertTrue(cfg.waypointsEnabled);
        assertTrue(Files.exists(Path.of("config/obfutilities.json.broken")));
    }
}
