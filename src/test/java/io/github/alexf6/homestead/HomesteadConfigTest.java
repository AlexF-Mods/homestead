package io.github.alexf6.homestead;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HomesteadConfigTest {

    @TempDir
    Path dir;

    private HomesteadConfig load() {
        return HomesteadConfig.loadOrCreate(dir.resolve("homestead.json"), dir.resolve("puebloyparamo.json"));
    }

    @Test
    void createsTheFileWithDefaults() {
        assertEquals(HomesteadConfig.defaults(), load());
        assertTrue(Files.exists(dir.resolve("homestead.json")));
    }

    @Test
    void takesTheValuesFromTheOldModOnlyUntilItHasItsOwn() throws IOException {
        Files.writeString(dir.resolve("puebloyparamo.json"), "{\"enableRimaxExplosionImmunity\": false, \"ollaCookTimeTicks\": 200}");
        assertEquals(new HomesteadConfig(false), load());
        Files.writeString(dir.resolve("puebloyparamo.json"), "{}");
        assertEquals(new HomesteadConfig(false), load());
    }

    @Test
    void brokenFileIsBackedUpAndRegenerated() throws IOException {
        Path file = dir.resolve("homestead.json");
        Files.writeString(file, "{no es json");
        assertEquals(HomesteadConfig.defaults(), load());
        assertEquals("{no es json", Files.readString(dir.resolve("homestead.json.bak")));
        assertEquals(HomesteadConfig.defaults(), load());
    }
}
