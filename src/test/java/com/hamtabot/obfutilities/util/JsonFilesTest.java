package com.hamtabot.obfutilities.util;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonFilesTest {

    private static final Gson GSON = new Gson();

    @TempDir Path dir;

    @Test
    void writesThenReads() {
        Path file = dir.resolve("config/a.json");
        JsonFiles.write(file, Map.of("nom", "épée"), GSON);
        assertEquals(Map.of("nom", "épée"), JsonFiles.read(file, Map.class, GSON));
    }

    @Test
    void missingFileIsNull() {
        assertNull(JsonFiles.read(dir.resolve("absent.json"), Map.class, GSON));
    }

    @Test
    void brokenFileIsBackedUp() throws IOException {
        Path file = dir.resolve("a.json");
        Files.writeString(file, "{ pas du json");
        assertNull(JsonFiles.read(file, Map.class, GSON));
        assertEquals("{ pas du json", Files.readString(dir.resolve("a.json.broken")));
    }
}
