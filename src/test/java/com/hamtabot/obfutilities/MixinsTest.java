package com.hamtabot.obfutilities;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** A mixin that no longer fits the game crashes it at launch: every class they change is loaded here with them. */
class MixinsTest {

    private static final ClassLoader LOADER = MixinsTest.class.getClassLoader();

    @BeforeAll
    static void registries() {
        SharedConstants.createGameVersion();
        Bootstrap.initialize();
    }

    private static JsonObject json(String path) throws IOException {
        try (InputStream in = LOADER.getResourceAsStream(path)) {
            assertNotNull(in, path);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static List<String> targets(String mixin) throws IOException {
        ClassNode node = new ClassNode();
        try (InputStream in = LOADER.getResourceAsStream("com/hamtabot/obfutilities/mixin/" + mixin + ".class")) {
            assertNotNull(in, mixin + " is declared but does not exist");
            new ClassReader(in).accept(node, ClassReader.SKIP_CODE);
        }
        List<String> targets = new ArrayList<>();
        for (AnnotationNode a : node.invisibleAnnotations) {
            if (!a.desc.endsWith("/Mixin;")) continue;
            for (int i = 0; i < a.values.size(); i += 2) {
                Object key = a.values.get(i);
                if (!key.equals("value") && !key.equals("targets")) continue;
                for (Object t : (List<?>) a.values.get(i + 1)) targets.add(t instanceof Type type ? type.getClassName() : (String) t);
            }
        }
        return targets;
    }

    @TestFactory
    Stream<DynamicTest> everyMixinApplies() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (var e : json("obfutilities.mixins.json").getAsJsonArray("client")) {
            String mixin = e.getAsString();
            tests.add(DynamicTest.dynamicTest(mixin, () -> {
                List<String> targets = targets(mixin);
                assertFalse(targets.isEmpty());
                for (String target : targets) {
                    Class<?> c = Class.forName(target, false, LOADER);
                    if (mixin.endsWith("Accessor") || mixin.endsWith("Invoker")) {
                        assertTrue(Class.forName("com.hamtabot.obfutilities.mixin." + mixin, false, LOADER).isAssignableFrom(c));
                    } else {
                        // the methods of a mixin are merged into its target with an annotation naming the mixin
                        assertTrue(Stream.of(c.getDeclaredMethods()).flatMap(m -> Stream.of(m.getAnnotations()))
                                .anyMatch(a -> a.toString().contains("." + mixin + "\"")), mixin + " was not merged into " + target);
                    }
                }
            }));
        }
        return tests.stream();
    }

    @Test
    void bothLanguagesHaveTheSameKeys() throws IOException {
        Set<String> fr = new TreeSet<>(json("assets/obfutilities/lang/fr_fr.json").keySet());
        assertEquals(fr, new TreeSet<>(json("assets/obfutilities/lang/en_us.json").keySet()));
        for (String key : List.of("toggle_hud", "open_config", "add_waypoint", "open_waypoints")) {
            assertTrue(fr.contains("key.obfutilities." + key), key);
        }
    }
}
