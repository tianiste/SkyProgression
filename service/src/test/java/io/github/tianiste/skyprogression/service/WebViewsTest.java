package io.github.tianiste.skyprogression.service;

import com.google.gson.*;
import io.github.tianiste.skyprogression.core.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WebViewsTest {
    /** The bundled sample profile (core fixture debotes-zucchini.json, wearing Jaded Divan), as the relay's warm-up reads it. */
    private static PlayerData.Member sample(Consumer<JsonObject> inventory) throws IOException {
        try (var in = WebViewsTest.class.getResourceAsStream("/warmup-profile.json")) {
            assertNotNull(in, "warmup-profile.json is bundled from the core fixture");
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            root.addProperty("success", true);
            String uuid = "0".repeat(32);
            for (JsonElement p : root.getAsJsonArray("profiles")) {
                JsonObject members = p.getAsJsonObject().getAsJsonObject("members");
                JsonObject member = members.entrySet().iterator().next().getValue().getAsJsonObject();
                inventory.accept(member.getAsJsonObject("inventory"));
                members.add(uuid, member);
            }
            return new PlayerData("", uuid, root, "1970-01-01T00:00:00Z").member("");
        }
    }
    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> pieces(Object armor) { return (List<Map<String, Object>>)armor; }
    private static List<String> names(Object armor) { return pieces(armor).stream().map(p -> (String)p.get("name")).toList(); }
    private static final List<String> DIVAN = List.of("Jaded Boots of Divan", "Jaded Leggings of Divan", "Jaded Chestplate of Divan", "Jaded Helmet of Divan");

    /** Wearing the best owned set: usedArmor is the worn armor, marked so the page can say the stats use it. */
    @Test void usedArmorMatchesTheWornSet() throws IOException {
        Map<String, Object> model = WebViews.model(sample(inv -> {}), MiningMethod.MF_GEMS, true, null);
        assertEquals(DIVAN, names(model.get("armor")));
        assertEquals(model.get("armor"), model.get("usedArmor"));
        assertEquals(true, model.get("usedArmorWorn"));
    }

    /**
     * Best set stored elsewhere (Debotes now wears Ancient Hot Crimson; the stats use Jaded Divan): usedArmor is read again
     * from its storage, boots first, in the worn armor's shape.
     */
    @Test void usedArmorIsReadFromStorageWhenTheBestSetIsNotWorn() throws IOException {
        for (String storage : List.of("wardrobe", "backpack")) {
            Map<String, Object> model = WebViews.model(sample(inv -> {
                JsonObject worn = inv.getAsJsonObject("inv_armor");
                if (storage.equals("wardrobe")) inv.add("wardrobe_contents", worn.deepCopy());
                else { JsonObject packs = new JsonObject(); packs.add("2", worn.deepCopy()); inv.add("backpack_contents", packs); }
                worn.addProperty("data", "");
            }), MiningMethod.MF_GEMS, true, null);
            assertEquals(List.of(), model.get("armor"), storage);
            assertEquals(DIVAN, names(model.get("usedArmor")), storage);
            assertEquals(false, model.get("usedArmorWorn"), storage);
            var boots = pieces(model.get("usedArmor")).getFirst();
            assertEquals("boots", boots.get("slot"), storage);
            assertEquals("DIVAN_BOOTS", boots.get("id"), storage);
            assertEquals(Set.of("slot", "id", "name", "material", "color", "texture"), boots.keySet(), storage);
        }
    }

    /** The Gear page set to what is worn evaluates the worn set: no second armor. */
    @Test void wornGearHasNoUsedArmor() throws IOException {
        Map<String, Object> model = WebViews.model(sample(inv -> {}), MiningMethod.MF_GEMS, false, null);
        assertFalse(model.containsKey("usedArmor"));
        assertFalse(model.containsKey("usedArmorWorn"));
    }
}
