package io.github.alexf6.homestead;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración de {@code homestead} ({@code config/homestead.json}). Los valores fuera de rango se corrigen al construirla.
 * <p>
 * Estas opciones vivían en {@code config/puebloyparamo.json}: una clave que falte aquí toma el valor que tuviera allí.
 */
public record HomesteadConfig(boolean enableRimaxExplosionImmunity) {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "homestead.json";
    private static final String LEGACY_FILE_NAME = "puebloyparamo.json";

    public static HomesteadConfig defaults() {
        return new HomesteadConfig(true);
    }

    public static HomesteadConfig get() {
        return Holder.instance;
    }

    public static void load() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        Holder.instance = loadOrCreate(dir.resolve(FILE_NAME), dir.resolve(LEGACY_FILE_NAME));
    }

    /** Lee {@code path} y lo reescribe saneado. Si está dañado, lo guarda como {@code .bak} y lo regenera. */
    static HomesteadConfig loadOrCreate(Path path, Path legacyPath) {
        HomesteadConfig config = defaults();
        try {
            config = read(legacyPath, config);
        } catch (IOException | JsonParseException e) {
            Homestead.LOGGER.warn("No se pudo leer {}; no se migran sus valores.", legacyPath, e);
        }
        try {
            config = read(path, config);
        } catch (IOException | JsonParseException e) {
            Homestead.LOGGER.warn("Configuración dañada en {}; se guarda como .bak y se regenera.", path, e);
            backup(path);
        }
        write(path, config);
        return config;
    }

    private static HomesteadConfig read(Path path, HomesteadConfig fallback) throws IOException {
        if (!Files.exists(path)) {
            return fallback;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            Raw raw = GSON.fromJson(reader, Raw.class);
            return raw == null ? fallback : raw.over(fallback);
        }
    }

    private static void backup(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Homestead.LOGGER.warn("No se pudo respaldar {}", path, e);
        }
    }

    private static void write(Path path, HomesteadConfig config) {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            Homestead.LOGGER.warn("No se pudo guardar {}", path, e);
        }
    }

    private static final class Holder {
        private static volatile HomesteadConfig instance = defaults();
    }

    /** Claves tal como vienen en el JSON; {@code null} si faltan. */
    private static final class Raw {
        Boolean enableRimaxExplosionImmunity;

        HomesteadConfig over(HomesteadConfig base) {
            return new HomesteadConfig(
                    enableRimaxExplosionImmunity != null ? enableRimaxExplosionImmunity : base.enableRimaxExplosionImmunity);
        }
    }
}
