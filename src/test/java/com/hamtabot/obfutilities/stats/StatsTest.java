package com.hamtabot.obfutilities.stats;

import com.hamtabot.obfutilities.OBFUtilities;
import com.hamtabot.obfutilities.config.ModConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatsTest {

    private ModConfig cfg;

    @BeforeEach
    void emptySession() {
        OBFUtilities.config = cfg = new ModConfig();
        SessionStats.reset();
    }

    @Test
    void sessionCounters() {
        ModConfig.CustomBlockEntry placed = new ModConfig.CustomBlockEntry("minecraft:stone", true);
        ModConfig.CustomBlockEntry mined = new ModConfig.CustomBlockEntry("minecraft:stone", false);
        cfg.customBlocks.add(placed);
        cfg.customBlocks.add(mined);
        SessionStats.onBlockPlaced("minecraft:stone", "minecraft:stone");
        SessionStats.onBlockMined("minecraft:stone");
        SessionStats.onBlockMined("minecraft:stone");
        SessionStats.onBlockMined("minecraft:dirt");
        SessionStats.onMobKilled(12);
        assertEquals(1, SessionStats.PLACED.getSession());
        assertEquals(3, SessionStats.MINED.getSession());
        assertEquals(12, SessionStats.KILLS.getSession());
        assertEquals(1, SessionStats.custom(placed).getSession());
        assertEquals(2, SessionStats.custom(mined).getSession());
    }

    @Test
    void keptSessionComesBackAfterARestart() {
        cfg.keepSession = true;
        ModConfig.CustomBlockEntry mined = new ModConfig.CustomBlockEntry("minecraft:stone", false);
        cfg.customBlocks.add(mined);
        SessionStats.onBlockMined("minecraft:stone");
        SessionStats.onMobKilled(4);
        SessionStore.save();

        // emptied without saving, as when the game closes
        cfg.keepSession = false;
        SessionStats.reset();
        assertEquals(0, SessionStats.MINED.getSession());

        cfg.keepSession = true;
        SessionStore.load();
        assertEquals(1, SessionStats.MINED.getSession());
        assertEquals(4, SessionStats.KILLS.getSession());
        assertEquals(1, SessionStats.custom(mined).getSession());
    }

    @Test
    void rateIsPerSecondAndDropsWhenIdle() {
        StatCounter c = new StatCounter();
        c.add(15);
        c.closeRateWindow(3);
        assertEquals(5f, c.getRate());
        c.decayIfIdle(System.currentTimeMillis() + 10_000);
        assertEquals(0f, c.getRate());
        assertEquals(15, c.getSession());
    }

    @Test
    void serverTotalsAreReadFromTheChat() {
        assertTrue(ServerStats.handleServerMessage("Blocs minés : 1,234,567"));
        assertTrue(ServerStats.handleServerMessage("Blocs posés: 89.012"));
        assertTrue(ServerStats.handleServerMessage("Mobs tués : 42"));
        assertFalse(ServerStats.handleServerMessage("Bonjour à tous"));
        assertEquals(1_234_567, cfg.serverTotalMined);
        assertEquals(89_012, cfg.serverTotalPlaced);
        assertEquals(42, cfg.serverTotalKills);
    }

    @Test
    void onlyAnAdStartsItsCooldown() {
        AdTimer.onChatSent("salut");
        assertTrue(AdTimer.isAvailable());
        AdTimer.onChatSent("Je vends [Item] au /shop");
        assertFalse(AdTimer.isAvailable());
        assertTrue(AdTimer.getRemainingMs() > cfg.adCooldownMs - 5_000);
    }
}
