package io.github.alexf6.homestead;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.alexf6.homestead.block.SofaShapeState;
import io.github.alexf6.homestead.core.BlockBox;
import io.github.alexf6.homestead.core.CarpentryBoxes;
import io.github.alexf6.homestead.core.ChairBoxes;
import io.github.alexf6.homestead.core.CarpentryCatalog;
import io.github.alexf6.homestead.core.CurtainBoxes;
import io.github.alexf6.homestead.core.DrawerBoxes;
import io.github.alexf6.homestead.core.SofaBoxes;
import io.github.alexf6.homestead.core.SofaShapeCalculator.SofaShape;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Lo que falte entre blockstate, modelo, textura, receta, loot y traducciones se detecta aquí, no jugando. */
class FurnitureResourcesTest {

    private static String read(String path) throws IOException {
        try (InputStream in = FurnitureResourcesTest.class.getResourceAsStream("/" + path)) {
            assertNotNull(in, "Missing resource: " + path);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    @DisplayName("Chair model boxes match ChairBoxes")
    void chairModelMatchesTheLogic() throws IOException {
        JsonArray elements = JsonParser.parseString(read("assets/homestead/models/block/chair.json"))
                .getAsJsonObject().getAsJsonArray("elements");
        Set<BlockBox> fromModel = new HashSet<>();
        for (JsonElement e : elements) {
            JsonArray from = e.getAsJsonObject().getAsJsonArray("from");
            JsonArray to = e.getAsJsonObject().getAsJsonArray("to");
            fromModel.add(new BlockBox(from.get(0).getAsDouble(), from.get(1).getAsDouble(), from.get(2).getAsDouble(),
                    to.get(0).getAsDouble(), to.get(1).getAsDouble(), to.get(2).getAsDouble()));
        }
        assertEquals(new HashSet<>(ChairBoxes.ALL), fromModel);
    }

    @Test
    @DisplayName("Every chair resource exists and references the ids that exist")
    void chairResourcesAreComplete() throws IOException {
        String blockstate = read("assets/homestead/blockstates/chair.json");
        for (String facing : new String[]{"north", "east", "south", "west"}) {
            assertTrue(blockstate.contains("\"facing=" + facing + "\""), "Missing variant: " + facing);
        }
        assertTrue(blockstate.contains("homestead:block/chair"));

        assertTrue(read("assets/homestead/models/block/chair.json").contains("homestead:block/chair"));
        assertTrue(read("assets/homestead/items/chair.json").contains("homestead:block/chair"));
        read("assets/homestead/textures/block/chair.png");

        assertTrue(read("data/homestead/recipe/chair.json").contains("homestead:chair"));
        assertTrue(read("data/homestead/loot_table/blocks/chair.json").contains("homestead:chair"));
        assertTrue(read("data/minecraft/tags/block/mineable/axe.json").contains("homestead:chair"));
    }

    @Test
    @DisplayName("Every table resource exists and references the ids that exist")
    void tableResourcesAreComplete() throws IOException {
        String blockstate = read("assets/homestead/blockstates/table.json");
        for (String leg : new String[]{"nw", "ne", "sw", "se"}) {
            assertTrue(blockstate.contains("homestead:block/table_leg_" + leg), "Missing leg model: " + leg);
            String inner = "inner_" + (leg.charAt(0) == 'n' ? "north" : "south") + (leg.charAt(1) == 'w' ? "_west" : "_east");
            assertTrue(blockstate.contains("\"" + inner + "\""), "Missing inner corner: " + inner);
            assertTrue(read("assets/homestead/models/block/table_leg_" + leg + ".json").contains("homestead:block/table"));
        }
        assertTrue(blockstate.contains("homestead:block/table_top"));
        assertTrue(read("assets/homestead/models/block/table_top.json").contains("homestead:block/table"));
        assertTrue(read("assets/homestead/models/block/table_inventory.json").contains("homestead:block/table"));
        assertTrue(read("assets/homestead/items/table.json").contains("homestead:block/table_inventory"));
        read("assets/homestead/textures/block/table.png");

        assertTrue(read("data/homestead/recipe/table.json").contains("homestead:table"));
        assertTrue(read("data/homestead/loot_table/blocks/table.json").contains("homestead:table"));
        assertTrue(read("data/minecraft/tags/block/mineable/axe.json").contains("homestead:table"));
    }

    @Test
    @DisplayName("The colonial bed has both halves, drops once and counts as a bed")
    void bedResourcesAreComplete() throws IOException {
        JsonObject variants = JsonParser.parseString(read("assets/homestead/blockstates/cama_colonial.json"))
                .getAsJsonObject().getAsJsonObject("variants");
        for (String facing : new String[]{"north", "east", "south", "west"}) {
            for (String part : new String[]{"head", "foot"}) {
                assertEquals("homestead:block/cama_colonial_" + part, variants.getAsJsonObject(
                        "facing=" + facing + ",part=" + part).get("model").getAsString());
            }
        }
        assertTrue(read("data/homestead/loot_table/blocks/cama_colonial.json").contains("\"part\": \"head\""));
        assertTrue(read("data/homestead/recipe/cama_colonial.json").contains("homestead:cama_colonial"));
        assertTrue(read("data/minecraft/tags/block/mineable/axe.json").contains("homestead:cama_colonial"));
        for (String registry : new String[]{"block", "item"}) {
            assertTrue(read("data/minecraft/tags/" + registry + "/beds.json").contains("homestead:cama_colonial"));
        }
    }

    @Test
    @DisplayName("Every sofa shape has a model whose boxes match SofaBoxes, and a variant per facing")
    void sofaResourcesMatchTheLogic() throws IOException {
        JsonObject blockstate = JsonParser.parseString(read("assets/homestead/blockstates/sofa.json"))
                .getAsJsonObject().getAsJsonObject("variants");
        for (SofaShape shape : SofaShape.values()) {
            String name = shape.name().toLowerCase(Locale.ROOT);
            for (String facing : new String[]{"north", "east", "south", "west"}) {
                String key = "facing=" + facing + ",shape=" + name;
                assertTrue(blockstate.has(key), "Missing variant: " + key);
                assertEquals("homestead:block/sofa_" + name,
                        blockstate.getAsJsonObject(key).get("model").getAsString());
            }

            JsonArray elements = JsonParser.parseString(read("assets/homestead/models/block/sofa_" + name + ".json"))
                    .getAsJsonObject().getAsJsonArray("elements");
            Set<BlockBox> fromModel = new HashSet<>();
            for (JsonElement e : elements) {
                JsonArray from = e.getAsJsonObject().getAsJsonArray("from");
                JsonArray to = e.getAsJsonObject().getAsJsonArray("to");
                fromModel.add(new BlockBox(from.get(0).getAsDouble(), from.get(1).getAsDouble(), from.get(2).getAsDouble(),
                        to.get(0).getAsDouble(), to.get(1).getAsDouble(), to.get(2).getAsDouble()));
            }
            assertEquals(new HashSet<>(SofaBoxes.boxes(shape)), fromModel, "Model boxes differ from SofaBoxes: " + name);
        }
        assertTrue(read("assets/homestead/items/sofa.json").contains("homestead:block/sofa_single"));
        read("assets/homestead/textures/block/sofa.png");
        assertTrue(read("data/homestead/recipe/sofa.json").contains("homestead:sofa"));
        assertTrue(read("data/homestead/loot_table/blocks/sofa.json").contains("homestead:sofa"));
        assertTrue(read("data/minecraft/tags/block/mineable/axe.json").contains("homestead:sofa"));
    }

    @Test
    @DisplayName("Drawer model boxes match DrawerBoxes and every resource exists")
    void drawerResourcesMatchTheLogic() throws IOException {
        JsonArray elements = JsonParser.parseString(read("assets/homestead/models/block/drawer.json"))
                .getAsJsonObject().getAsJsonArray("elements");
        Set<BlockBox> fromModel = new HashSet<>();
        for (JsonElement e : elements) {
            JsonArray from = e.getAsJsonObject().getAsJsonArray("from");
            JsonArray to = e.getAsJsonObject().getAsJsonArray("to");
            fromModel.add(new BlockBox(from.get(0).getAsDouble(), from.get(1).getAsDouble(), from.get(2).getAsDouble(),
                    to.get(0).getAsDouble(), to.get(1).getAsDouble(), to.get(2).getAsDouble()));
        }
        assertEquals(new HashSet<>(DrawerBoxes.ALL), fromModel);

        String blockstate = read("assets/homestead/blockstates/drawer.json");
        for (String facing : new String[]{"north", "east", "south", "west"}) {
            assertTrue(blockstate.contains("\"facing=" + facing + "\""), "Missing variant: " + facing);
        }
        assertTrue(read("assets/homestead/items/drawer.json").contains("homestead:block/drawer"));
        read("assets/homestead/textures/block/drawer.png");
        read("assets/homestead/textures/block/drawer_front.png");
        assertTrue(read("data/homestead/recipe/drawer.json").contains("homestead:drawer"));
        assertTrue(read("data/homestead/loot_table/blocks/drawer.json").contains("homestead:drawer"));
        assertTrue(read("data/minecraft/tags/block/mineable/axe.json").contains("homestead:drawer"));
    }

    @Test
    @DisplayName("Carpentry table and curtain resources exist, and the table model matches CarpentryBoxes")
    void carpentryAndCurtainResources() throws IOException {
        JsonArray elements = JsonParser.parseString(read("assets/homestead/models/block/carpentry_table.json"))
                .getAsJsonObject().getAsJsonArray("elements");
        Set<BlockBox> fromModel = new HashSet<>();
        for (JsonElement e : elements) {
            JsonArray from = e.getAsJsonObject().getAsJsonArray("from");
            JsonArray to = e.getAsJsonObject().getAsJsonArray("to");
            fromModel.add(new BlockBox(from.get(0).getAsDouble(), from.get(1).getAsDouble(), from.get(2).getAsDouble(),
                    to.get(0).getAsDouble(), to.get(1).getAsDouble(), to.get(2).getAsDouble()));
        }
        assertEquals(new HashSet<>(CarpentryBoxes.ALL), fromModel);

        for (boolean open : new boolean[]{false, true}) {
            JsonArray boxes = JsonParser.parseString(read("assets/homestead/models/block/curtain_"
                    + (open ? "open" : "closed") + ".json")).getAsJsonObject().getAsJsonArray("elements");
            Set<BlockBox> curtain = new HashSet<>();
            for (JsonElement e : boxes) {
                JsonArray from = e.getAsJsonObject().getAsJsonArray("from");
                JsonArray to = e.getAsJsonObject().getAsJsonArray("to");
                curtain.add(new BlockBox(from.get(0).getAsDouble(), from.get(1).getAsDouble(), from.get(2).getAsDouble(),
                        to.get(0).getAsDouble(), to.get(1).getAsDouble(), to.get(2).getAsDouble()));
            }
            assertEquals(new HashSet<>(CurtainBoxes.boxes(open)), curtain, "curtain open=" + open);
        }

        String curtainState = read("assets/homestead/blockstates/curtain.json");
        for (String facing : new String[]{"north", "east", "south", "west"}) {
            for (String open : new String[]{"false", "true"}) {
                assertTrue(curtainState.contains("\"facing=" + facing + ",open=" + open + "\""), facing + " " + open);
            }
        }
        assertTrue(read("assets/homestead/blockstates/carpentry_table.json").contains("homestead:block/carpentry_table"));
        for (String id : new String[]{"carpentry_table", "curtain"}) {
            assertTrue(read("assets/homestead/items/" + id + ".json").contains("homestead:block/"));
            assertTrue(read("data/homestead/recipe/" + id + ".json").contains("homestead:" + id));
            assertTrue(read("data/homestead/loot_table/blocks/" + id + ".json").contains("homestead:" + id));
        }
        read("assets/homestead/textures/block/carpentry_table_top.png");
        read("assets/homestead/textures/block/carpentry_table_side.png");
        read("assets/homestead/textures/block/curtain.png");
        assertTrue(read("data/minecraft/tags/block/mineable/axe.json").contains("homestead:carpentry_table"));
    }

    @Test
    @DisplayName("Every carpentry catalog entry has an item definition, a translation and a crafting recipe")
    void catalogEntriesAreComplete() throws IOException {
        for (CarpentryCatalog.Entry entry : CarpentryCatalog.ENTRIES) {
            read("assets/homestead/items/" + entry.id() + ".json");
            read("data/homestead/recipe/" + entry.id() + ".json");
            for (String lang : new String[]{"en_us", "es_es"}) {
                assertTrue(read("assets/homestead/lang/" + lang + ".json").contains("\"block.homestead." + entry.id() + "\""),
                        lang + " lacks " + entry.id());
            }
        }
        for (String lang : new String[]{"en_us", "es_es"}) {
            String json = read("assets/homestead/lang/" + lang + ".json");
            for (CarpentryCatalog.Material material : CarpentryCatalog.Material.values()) {
                assertTrue(json.contains("\"container.homestead.carpentry.material."
                        + material.name().toLowerCase(Locale.ROOT) + "\""), lang + " lacks material " + material);
            }
            assertTrue(json.contains("\"container.homestead.carpentry\""));
            assertTrue(json.contains("\"container.homestead.carpentry.cost\""));
            assertTrue(json.contains("\"block.homestead.carpentry_table\""));
        }
    }

    @Test
    @DisplayName("SofaShapeState mirrors every SofaShape constant, in order")
    void sofaShapeStateMatchesCore() {
        assertEquals(SofaShape.values().length, SofaShapeState.values().length);
        for (SofaShape shape : SofaShape.values()) {
            assertEquals(shape, SofaShapeState.of(shape).shape());
            assertEquals(shape.name(), SofaShapeState.of(shape).name());
        }
    }

    @Test
    @DisplayName("Block and entity names are translated in every language file")
    void translationsPresent() throws IOException {
        for (String lang : new String[]{"en_us", "es_es"}) {
            String json = read("assets/homestead/lang/" + lang + ".json");
            assertTrue(json.contains("\"block.homestead.chair\""), lang + " lacks the chair name");
            assertTrue(json.contains("\"block.homestead.table\""), lang + " lacks the table name");
            assertTrue(json.contains("\"block.homestead.sofa\""), lang + " lacks the sofa name");
            assertTrue(json.contains("\"block.homestead.drawer\""), lang + " lacks the drawer name");
            assertTrue(json.contains("\"container.homestead.drawer\""), lang + " lacks the drawer inventory title");
            assertTrue(json.contains("\"modmenu.descriptionTranslation.homestead\""), lang + " lacks the Mod Menu description");
            assertTrue(json.contains("\"entity.homestead.seat\""), lang + " lacks the seat name");
        }
    }
}
