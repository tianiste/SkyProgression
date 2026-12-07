package io.github.tianiste.skyprogression.core;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static io.github.tianiste.skyprogression.core.Model.*;
import static org.junit.jupiter.api.Assertions.*;

/** Text the pages show: quote times, item names, rate units and unknown amounts said once. */
class ReadableTextTest {
    @Test void quoteTimesReadAsClockTimes() {
        Instant now = Instant.parse("2026-12-06T19:28:00Z");
        assertEquals("at 19:24 UTC", MethodComparison.time("2026-12-06T19:24:16.847Z", now));
        assertEquals("on 5 Dec, 15:18 UTC", MethodComparison.time("2026-12-05T15:18:26.073Z", now));
        assertEquals("on 31 Dec 2025, 23:59 UTC", MethodComparison.time("2025-12-31T23:59:00Z", now));
        assertEquals("Current lowest BIN", MethodComparison.time("Current lowest BIN", now));
        assertEquals("", MethodComparison.time("", now));
    }
    @Test void priceSourceHasNoIsoStamp() {
        Price p = new Price(100, "Bazaar (Hypixel)");
        p.sell = 90; p.updatedAt = Instant.now().toString(); p.npc = 3; p.npcUpdatedAt = Instant.now().toString();
        String bazaar = MethodComparison.priceSource(Map.of("FLAWLESS_AMBER_GEM", p, "ROUGH_AMBER_GEM", p), MiningMethod.MF_GEMS,
                MethodComparison.PriceMode.INSTANT_SELL);
        assertTrue(bazaar.matches("Bazaar \\(Hypixel\\) at \\d\\d:\\d\\d UTC; before Bazaar tax"), bazaar);
        String npc = MethodComparison.priceSource(Map.of("FLAWLESS_AMBER_GEM", p, "ROUGH_AMBER_GEM", p), MiningMethod.MF_GEMS,
                MethodComparison.PriceMode.NPC_SELL);
        assertTrue(npc.matches("Hypixel items resource, fetched at \\d\\d:\\d\\d UTC; Rough NPC price x 512,000 per Flawless"), npc);
    }
    @Test void namesHaveSingleSpaces() {
        assertEquals("Menacing Bone Necklace", GearReader.clean("§5 Menacing\u00A0 Bone  Necklace "));
        assertEquals("Menacing Bone Necklace", GearReader.clean("\u200B§5§lMenacing Bone Necklace"));
        var piece = new StartWith.Piece("Necklace", "k", "BONE_NECKLACE", " Menacing Bone Necklace", "worn", "", true);
        assertEquals("was Menacing Bone Necklace", "was " + piece.name());
    }
    @Test void rateUnitsUseOneForm() {
        assertEquals("Flawless Amber/h", MethodRates.unit(MiningMethod.MF_GEMS, null));
        assertEquals("Flawless Amber/h", MethodComparison.itemName(MiningMethod.MF_GEMS) + "/h");
    }
    @Test void unknownAmountIsSaidOnce() {
        for (MiningMethod m : MiningMethod.values()) {
            if (!MethodRates.supported(m)) continue;
            Map<Stat, Double> stats = new EnumMap<>(Stat.class);
            stats.put(Stat.MINING_SPEED, 3000.0); stats.put(Stat.MINING_FORTUNE, 1000.0);
            List<MethodRates.Drop> drops;
            try { drops = MethodRates.secondary(m, stats, m.defaultEfficiency(), null, m.defaultZone()); }
            catch (IllegalArgumentException e) { continue; }
            for (var d : drops) {
                if (Double.isFinite(d.perHour())) continue;
                var v = MethodComparison.value(d, Map.of(), MethodComparison.PriceMode.INSTANT_SELL);
                assertEquals("", v.note(), m + " " + d.name());
                assertFalse(d.source().toLowerCase(Locale.ROOT).contains("amount unknown"), d.source());
            }
        }
    }
}
