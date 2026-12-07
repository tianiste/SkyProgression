package io.github.tianiste.skyprogression.core;

import org.junit.jupiter.api.Test;
import java.util.*;
import static io.github.tianiste.skyprogression.core.Model.*;
import static org.junit.jupiter.api.Assertions.*;

class LoadoutTest {
    static final List<String> SLOTS = List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS");

    static Item divan(String slot) {
        Item i = new Item(); i.id = "DIVAN_" + slot; i.name = "Divan " + slot; i.category = slot; i.instance = "divan-" + slot;
        i.location = "wardrobe_contents #" + SLOTS.indexOf(slot);
        i.stats.put(Stat.MINING_FORTUNE, 60.0); i.stats.put(Stat.MINING_SPEED, 120.0); i.stats.put(Stat.GEMSTONE_FORTUNE, 30.0);
        return i;
    }
    static Item glossy(String slot) {
        Item i = new Item(); i.id = "GLOSSY_MINERAL_" + slot; i.name = "Glossy Mineral " + slot; i.category = slot; i.instance = "glossy-" + slot;
        i.location = "wardrobe_contents #" + (9 + SLOTS.indexOf(slot));
        i.stats.put(Stat.MINING_FORTUNE, 15.0); i.stats.put(Stat.MINING_SPEED, 40.0);
        i.lore = List.of("Mining Fortune: +15", "Mining Speed: +40", "",
                "Tiered Bonus: Glossy Mineralworks (0/4)", "Grants +150 Mining Spread when mining ores and blocks.");
        return i;
    }
    static Loadout.Owned owned() {
        Loadout.Owned o = new Loadout.Owned();
        o.inventoryKnown = true;
        for (String slot : SLOTS) { o.items.add(divan(slot)); o.items.add(glossy(slot)); }
        return o;
    }

    @Test void blockMethodsPickGlossyMineralOverDivan() {
        for (MiningMethod m : List.of(MiningMethod.MYCELIUM, MiningMethod.RED_SAND)) {
            Loadout best = Loadout.bestFor(owned(), m, null);
            assertEquals(4, best.armor.size(), m.label);
            assertTrue(best.armor.stream().allMatch(i -> i.id.startsWith("GLOSSY_MINERAL_")), m.label + ": " + best.armor.stream().map(i -> i.id).toList());
        }
    }

    @Test void gemstoneMethodsKeepDivan() {
        Loadout best = Loadout.bestFor(owned(), MiningMethod.MF_GEMS, null);
        assertTrue(best.armor.stream().allMatch(i -> i.id.startsWith("DIVAN_")), best.armor.stream().map(i -> i.id).toList().toString());
    }

    @Test void engineBestOwnedCountsPerPieceSpread() {
        Profile p = new Profile(); p.inventoryEnabled = true;
        for (String slot : SLOTS) {
            String group = slot.charAt(0) + slot.substring(1).toLowerCase(Locale.ROOT);
            Item d = divan(slot), g = glossy(slot);
            d.group = group; g.group = group;
            p.gear.add(d); p.gear.add(g); p.owned.put(d.id, 1); p.owned.put(g.id, 1);
        }
        Map<String, Item> best = new ProgressionEngine(List.of()).bestOwned(p, MiningMethod.MYCELIUM, null);
        assertTrue(best.values().stream().allMatch(i -> i.id.startsWith("GLOSSY_MINERAL_")), best.toString());
    }
}
