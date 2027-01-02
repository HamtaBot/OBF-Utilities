package com.hamtabot.obfutilities.update;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateCheckerTest {

    @ParameterizedTest
    @CsvSource({
            "4.0.14,4.0.13,true", "4.0.13,4.0.13,false", "4.0.9,4.0.13,false", "4.1.0,4.0.13,true", "5.0,4.9.9,true",
            "v4.0.14,4.0.13,true", "4.0.8,4.0.7-BETA,true", "4.0.14,4.0.14-test,false", "nightly,4.0.13,false" })
    void newerVersion(String latest, String current, boolean expected) {
        assertEquals(expected, UpdateChecker.isNewer(latest, current));
    }
}
