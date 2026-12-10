package io.github.tianiste.skyprogression.core;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import static io.github.tianiste.skyprogression.core.ProfileFixtureTest.*;
import static org.junit.jupiter.api.Assertions.*;

/** Mining Fortune / Speed totals for the sanitized Debotes · Zucchini fixture. */
class StatBreakdownTest {
    @Test void fixtureTotals() throws IOException {
        var member = member(fixture());
        var loadout = Loadout.equipped(Loadout.read(member), "TITANIUM_DRILL_4");
        assertEquals((1724.5 + 25) * 1.01, StatBreakdown.compute(member, loadout, StatContext.UNSPECIFIED, Stat.MINING_FORTUNE).total(), 1e-9);
        assertEquals(7250, StatBreakdown.compute(member, loadout, StatContext.in(StatContext.Zone.DWARVEN_MINES), Stat.MINING_SPEED).total(), 1e-9);
    }

    /** Live lore (Dec 2026) carries a second bracket before Polarvoid's: "Mining Speed: +3,120 [+500] [+50] (+60) (+100)". */
    @Test void polarvoidIsFoundAmongSeveralBrackets() throws IOException {
        var member = member(fixture());
        var loadout = Loadout.equipped(Loadout.read(member), "TITANIUM_DRILL_4");
        var before = StatBreakdown.compute(member, loadout, StatContext.in(StatContext.Zone.DWARVEN_MINES), Stat.MINING_SPEED).total();
        loadout.tool.lore.replaceAll(line -> line.startsWith("Mining Speed: ") ? line.replace("[+50]", "[+500] [+50]") : line);
        var b = StatBreakdown.compute(member, loadout, StatContext.in(StatContext.Zone.DWARVEN_MINES), Stat.MINING_SPEED);
        var polarvoid = b.contributions.stream().filter(c -> c.source().endsWith("Polarvoid 5")).findFirst().orElseThrow();
        assertEquals(50.0, polarvoid.value());
        var other = b.contributions.stream().filter(c -> c.source().endsWith("+500 in brackets")).findFirst().orElseThrow();
        assertNull(other.value(), "an unidentified bracket is shown as unknown, never counted");
        assertEquals(before, b.total(), 1e-9);
    }

    /** Divan's Powder Coating (wiki): the drill's "[+500]" Mining Speed bracket is the coating when the item is coated. */
    @Test void coatingBracketCounts() throws IOException {
        var member = member(fixture());
        var loadout = Loadout.equipped(Loadout.read(member), "TITANIUM_DRILL_4");
        var zone = StatContext.in(StatContext.Zone.DWARVEN_MINES);
        var before = StatBreakdown.compute(member, loadout, zone, Stat.MINING_SPEED).total();
        loadout.tool.extra.addProperty("divan_powder_coating", 1);
        var noBracket = StatBreakdown.compute(member, loadout, zone, Stat.MINING_SPEED);
        var unconfirmed = noBracket.contributions.stream().filter(c -> c.source().endsWith("Divan's Powder Coating")).findFirst().orElseThrow();
        assertNull(unconfirmed.value(), "coated but no bracket in the lore: not counted");
        assertEquals(before, noBracket.total(), 1e-9);

        loadout.tool.lore.replaceAll(line -> line.startsWith("Mining Speed: ") ? line.replace("[+50]", "[+500] [+50]") : line);
        var b = StatBreakdown.compute(member, loadout, zone, Stat.MINING_SPEED);
        var coating = b.contributions.stream().filter(c -> c.source().endsWith("Divan's Powder Coating")).findFirst().orElseThrow();
        assertEquals(500.0, coating.value());
        assertEquals(500.0, coating.maximum());
        assertTrue(b.contributions.stream().noneMatch(c -> c.source().endsWith("in brackets")), "no unidentified bracket left");
        assertEquals(50.0, b.contributions.stream().filter(c -> c.source().endsWith("Polarvoid 5")).findFirst().orElseThrow().value());
        assertEquals(before + 500, b.total(), 1e-9);
    }

    /** Ankylosaurus is a combat pet (wiki): no mining stats, so it counts zero instead of unknown. */
    @Test void combatPetCountsZeroForMining() {
        var pet = new Loadout.Pet("ANKYLOSAURUS", "LEGENDARY", 0, 74, "", true);
        var stats = StatBreakdown.petStats(pet, StatContext.UNSPECIFIED, true);
        assertNotNull(stats);
        assertTrue(stats.isEmpty());
    }
}
