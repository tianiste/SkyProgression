package io.github.tianiste.skyprogression.core;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MethodRatesTest {
    private static Model.Item tool(String... lore) {
        Model.Item i = new Model.Item();
        i.id = "TEST_PICKAXE"; i.name = "Test Pickaxe"; i.group = "Tool";
        i.lore = List.of(lore);
        return i;
    }

    /** An ability with neither a Mining Speed boost nor a Fortune stack (Pickobulus, Sheer Force) has no duration. */
    @Test void abilityWithoutBoostOrStack() {
        var a = MethodRates.ability(tool("Ability: Pickobulus  RIGHT CLICK",
                "Throw your pickaxe to create an explosion mining all ores within a 3 block radius.", "Cooldown: 50s"));
        assertNotNull(a);
        assertEquals("Pickobulus", a.name());
        assertNull(a.boostPercent());
        assertNull(a.duration());
        assertEquals(50, a.cooldown());
        assertNull(a.fortunePerBlock());
        assertFalse(a.speedBoost());
    }

    @Test void miningSpeedBoost() {
        var a = MethodRates.ability(tool("Ability: Mining Speed Boost  RIGHT CLICK",
                "Grants +200% ⸕ Mining Speed for 15s.", "Cooldown: 120s"));
        assertEquals(200, a.boostPercent());
        assertEquals(15, a.duration());
        assertEquals(120, a.cooldown());
    }
}
