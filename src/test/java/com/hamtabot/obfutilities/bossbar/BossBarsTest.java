package com.hamtabot.obfutilities.bossbar;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.regex.Matcher;

import static org.junit.jupiter.api.Assertions.*;

/** The texts sent by the plugins of the server. */
class BossBarsTest {

    @ParameterizedTest
    @CsvSource(delimiter = ';', value = {
            "872956.10;872956.10", "1,234.5;1234.5", "1.234,5;1234.5", "1.234.567;1234567", "1.234;1234",
            "2500;2500", "12k;12000", "1.5M;1500000", "1,5k;1500", "abc;0" })
    void numbers(String text, double expected) {
        assertEquals(expected, BossBars.parseNumber(text), 1e-6);
    }

    @ParameterizedTest
    @CsvSource({ "12,12", "XII,12", "IV,4", "XCIX,99", "I,1" })
    void levels(String text, int expected) {
        assertEquals(expected, BossBars.parseLevel(text));
    }

    @Test
    void jobBar() {
        Matcher m = BossBars.JOB.matcher("Chasseur [874/9999] 872956.10/3064244 (+12.5)");
        assertTrue(m.find());
        assertEquals("Chasseur", m.group(1));
        assertEquals("874", m.group(2));
        assertEquals("872956.10", m.group(3));
        assertEquals("3064244", m.group(4));
        assertEquals("+12.5", m.group(5));
    }

    @Test
    void skillBar() {
        Matcher m = BossBars.SKILL.matcher("Skill Minage Niveau XXIV: (1830/4.2k) (+8.4)");
        assertTrue(m.find());
        assertEquals("Minage", m.group(1));
        assertEquals("XXIV", m.group(2));
        assertEquals("1830", m.group(3));
        assertEquals("4.2k", m.group(4));
        assertEquals("+8.4", m.group(5));
    }

    @Test
    void maxedSkillBar() {
        Matcher m = BossBars.SKILL_MAX.matcher("Minage C (MAX)");
        assertTrue(m.find());
        assertEquals("Minage", m.group(1));
        assertEquals("C", m.group(2));
    }

    @Test
    void questBarIsNeitherAJobNorASkill() {
        String quest = "Cassez des bûches - 120/2500 Bûches d'acacia";
        assertFalse(BossBars.JOB.matcher(quest).find());
        assertFalse(BossBars.SKILL.matcher(quest).find());
        assertFalse(BossBars.SKILL_MAX.matcher(quest).find());
    }
}
