package com.hamtabot.obfutilities.bossbar;

import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProgressBarTest {

    @BeforeAll
    static void registries() {
        SharedConstants.createGameVersion();
        Bootstrap.initialize();
    }

    @Test
    void previewsOfEveryType() {
        for (ProgressBar.Type type : ProgressBar.Type.values()) {
            ProgressBar bar = ProgressBar.preview(type);
            assertFalse(bar.icon.isEmpty(), type + " has no icon");
            assertTrue(bar.target() > 0 && bar.target() < 1, type + " is at " + bar.target());
        }
    }

    @Test
    void jobTexts() {
        ProgressBar bar = new ProgressBar(ProgressBar.Type.JOB, "Chasseur");
        bar.update(12, 1500, 6000, "8.4", "XP");
        assertEquals("12", bar.levelText);
        assertEquals("1.500 / 6.000 XP", bar.progressText);
        assertEquals("+8.4", bar.gain);
        assertEquals("25,00 %", bar.percentText());
        assertFalse(bar.justLeveledUp());
        bar.update(13, 0, 7000, "", "XP");
        assertTrue(bar.justLeveledUp());
    }

    @Test
    void progressStaysWithinTheBar() {
        ProgressBar bar = new ProgressBar(ProgressBar.Type.QUEST, "Quête");
        bar.update(-1, 300, 100, null, "");
        assertEquals(1f, bar.target());
        assertEquals("", bar.levelText);
        assertEquals("", bar.gain);
    }
}
