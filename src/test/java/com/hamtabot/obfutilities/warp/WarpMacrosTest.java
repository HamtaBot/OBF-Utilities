package com.hamtabot.obfutilities.warp;

import com.hamtabot.obfutilities.OBFUtilities;
import com.hamtabot.obfutilities.config.ModConfig;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WarpMacrosTest {

    @Test
    void oneKeyBelongsToOneWarp() {
        ModConfig cfg = OBFUtilities.config = new ModConfig();
        ModConfig.WarpBind spawn = new ModConfig.WarpBind("Spawn"), mine = new ModConfig.WarpBind("Mine");
        cfg.warps.add(spawn);
        cfg.warps.add(mine);

        WarpMacros.setKey(spawn, 71);
        WarpMacros.setKey(mine, 71);
        assertEquals(-1, spawn.key);
        assertEquals(71, mine.key);
        assertEquals(Map.of("mine", 71), cfg.warpKeys);

        WarpMacros.setKey(mine, -1);
        assertEquals(Map.of(), cfg.warpKeys);
    }
}
