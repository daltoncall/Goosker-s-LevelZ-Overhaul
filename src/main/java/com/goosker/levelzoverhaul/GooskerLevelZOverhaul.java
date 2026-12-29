package com.goosker.levelzoverhaul;

import net.fabricmc.api.ModInitializer;
import net.levelz.config.LevelzConfig;
import net.levelz.init.ConfigInit;
import static com.goosker.levelzoverhaul.BalanceConfig.Setting.*;

/** Mechanical half of Goosker's ten-skill LevelZ overhaul. */
public final class GooskerLevelZOverhaul implements ModInitializer {
    public static final String MOD_ID = "goosker_levelz_overhaul";

    @Override
    public void onInitialize() {
        BlockXpConfig.load();
        BalanceConfig.load();
        BalanceNetworking.initServer();
        applyBonuses();
    }

    /** Also invoked after LevelZ installs its actual config instance. */
    public static void applyBonuses() {
        BalanceConfig.load();
        LevelzConfig c = ConfigInit.CONFIG;
        if (c == null) return;

        // 10 active skills x 50 = 500 total.
        c.maxLevel = 50;
        c.overallMaxLevel = 500;
        c.allowHigherSkillLevel = false;
        c.pointsPerLevel = 1;

        // HEALTH -> Vigor: +1 HP/level = +25 hearts at 50.
        c.healthBase = 20.0D;
        c.healthBonus = BalanceConfig.get(HEALTH)*2.0/50.0;
        c.healthAbsorptionBonus = 0.0F;

        // STRENGTH -> Dexterity: percentage melee damage handled by our temporary attribute modifier.
        c.attackBase = 1.0D;
        c.attackBonus = 0.0D;
        c.attackDoubleDamageChance = 0.0F;
        c.attackCritDmgBonus = 0.0F;

        // AGILITY -> Agility: about +20% movement speed at 50.
        c.movementBase = 0.1D;
        c.movementBonus = BalanceConfig.get(MOVEMENT)*0.1/5000.0;
        c.movementMissChance = 0.0F;
        c.movementFallBonus = 0.0F;

        // DEFENSE -> Vitality: +5 armor at 50; toughness is addon-handled.
        c.defenseBase = 0.0D;
        c.defenseBonus = BalanceConfig.get(ARMOR)/50.0;
        c.defenseReflectChance = 0.0F;

        // Retired skills.
        c.luckBase = 0.0D;
        c.luckBonus = 0.0D;
        c.luckCritBonus = 0.0F;
        c.luckSurviveChance = 0.0F;
        c.staminaBase = 1.0F;
        c.staminaBonus = 0.0F;
        c.staminaHealthBonus = 0.0F;
        c.staminaFoodBonus = 0.0F;

        // ARCHERY -> Archery: percentage arrow damage handled at impact.
        c.archeryInaccuracyBonus = 0.0F;
        c.archeryBowExtraDamage = 0.0F;
        c.archeryCrossbowExtraDamage = 0.0F;
        c.archeryDoubleDamageChance = 0.0F;

        // TRADE -> Bartering: 95% discount at 50 and +200% trade XP (3x total).
        c.tradeBonus = BalanceConfig.get(TRADE_DISCOUNT)/50.0;
        c.tradeXPBonus = BalanceConfig.get(TRADE_XP)/5000.0F;
        c.tradeReputation = true;

        // SMITHING -> Smithing: 100% durability conservation and 50% anvil discount at 50.
        c.smithingToolChance = BalanceConfig.get(DURABILITY)/5000.0F;
        c.smithingCostBonus = BalanceConfig.get(ANVIL)/5000.0F;

        // MINING -> Mining: custom 1x -> 3x ore drops; no Fortune stacking.
        c.miningOreChance = 0.0F;
        c.miningTntBonus = 0.0F;
        c.miningLockedMultiplicator = 0.0F;

        // FARMING -> Husbandry: custom crop yield and progressive extra offspring.
        c.farmingBase = 1;
        c.farmingChanceBonus = 0.0F; // custom crop-yield scaling is addon-handled
        c.farmingTwinChance = 0.0F; // disable native max-level twin; HusbandryBreedingMixin owns extras
        c.breedingXPMultiplier = 0.0F; // custom level-scaled breeding XP in HusbandryBreedingMixin

        // ALCHEMY -> Magicka: native potion amplifier chance; magic damage is addon-handled.
        c.alchemyEnchantmentChance = 0.0F;
        c.alchemyPotionChance = BalanceConfig.get(POTION)/5000.0F;

        // Keep progression additive / Vanilla+ rather than gating vanilla play.
        c.miningProgression = false;
        c.itemProgression = false;
        c.blockProgression = false;
        c.entityProgression = false;
        c.brewingProgression = false;
        c.smithingProgression = false;
    }
}
