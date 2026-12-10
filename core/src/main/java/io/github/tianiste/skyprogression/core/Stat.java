package io.github.tianiste.skyprogression.core;

/**
 * Mining stats. The first ten are the Type Stats inputs (InputsScreen reads them by position), so new stats go
 * at the end. {@code percent}: the value is a percentage (powder buffs, ability cooldown reduction).
 */
public enum Stat {
    MINING_SPEED("Mining Speed"), MINING_FORTUNE("Mining Fortune"),
    GEMSTONE_FORTUNE("Gemstone Fortune"), ORE_FORTUNE("Ore Fortune"),
    DWARVEN_METAL_FORTUNE("Dwarven Metal Fortune"), BLOCK_FORTUNE("Block Fortune"),
    MINING_SPREAD("Mining Spread"), GEMSTONE_SPREAD("Gemstone Spread"),
    PRISTINE("Pristine"), COLD_RESISTANCE("Cold Resistance"),
    MINING_WISDOM("Mining Wisdom"), BREAKING_POWER("Breaking Power"),
    PICKAXE_ABILITY_COOLDOWN("Pickaxe Ability Cooldown", true), HEAT_RESISTANCE("Heat Resistance"),
    ALL_POWDER("All Powder", true), MITHRIL_POWDER("Mithril Powder", true),
    GEMSTONE_POWDER("Gemstone Powder", true), GLACITE_POWDER("Glacite Powder", true);
    public final String label;
    public final boolean percent;
    Stat(String label) { this(label, false); }
    Stat(String label, boolean percent) { this.label = label; this.percent = percent; }

    /**
     * The community wiki's theoretical maximum for the whole account (every best item, perk, consumable and conditional
     * source at once), or null where the wiki gives no total. Not tied to a loadout, unlike Breakdown.attainable.
     * Read 2026-12-10 from hypixelskyblock.minecraft.wiki, each stat page's "Theoretical maximum" section: Mining Speed
     * 11,440 flat (45,760 with Mining Speed Boost, which is not part of the stat total), Mining Fortune 3,530.5 (0.27.1),
     * Gemstone Fortune 589, Ore Fortune 370, Dwarven Metal Fortune 150, Mining Spread 1,964.76 (block-specific sources
     * included), Pristine 21.35 (0.28), Cold Resistance 210.65 (Glacite Mineshafts with Mayor Jerry), Breaking Power 12.
     * Gemstone Spread has only a formula (17.6 + 0.5 per 20 Cold Resistance); the other stats have no wiki total.
     */
    public Double wikiMax() {
        return switch (this) {
            case MINING_SPEED -> 11_440.0;
            case MINING_FORTUNE -> 3_530.5;
            case GEMSTONE_FORTUNE -> 589.0;
            case ORE_FORTUNE -> 370.0;
            case DWARVEN_METAL_FORTUNE -> 150.0;
            case MINING_SPREAD -> 1_964.76;
            case PRISTINE -> 21.35;
            case COLD_RESISTANCE -> 210.65;
            case BREAKING_POWER -> 12.0;
            default -> null;
        };
    }
}
