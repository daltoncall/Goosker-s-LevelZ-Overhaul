package com.goosker.levelzoverhaul;
import static com.goosker.levelzoverhaul.BalanceConfig.Setting.*;

public final class BalanceValues {
    private BalanceValues() {}
    public static int level(int level) { return Math.max(0, Math.min(50, level)); }
    public static double toughness(int level) { return BalanceConfig.at(TOUGHNESS,level); }
    public static float exhaustionFactor(int level) { return (float)(1.0-BalanceConfig.fraction(EXHAUSTION,level)); }
    public static double tradeDiscount(int level) { return BalanceConfig.at(TRADE_DISCOUNT,level); }
    public static float smeltingXpBonus(int level) { return (float)BalanceConfig.fraction(SMELTING_XP,level); }
    public static float breedingXpBonus(int level) { return (float)BalanceConfig.fraction(BREEDING_XP,level); }
    /** Legacy helper retained for source compatibility: smelting bonus. */
    public static float xpBonus(int level) { return smeltingXpBonus(level); }
    public static float produceExtras(int level) { return (BalanceConfig.get(PRODUCE)-100)*level(level)/5000.0F; }
    public static int oreMultiplier(int level, float roll) {
        int units = (BalanceConfig.get(ORE_YIELD)-100)*level(level);
        return 1+units/5000+(roll<(units%5000)/5000.0F?1:0);
    }
    public static String oreDisplay(int level) {
        int units=(BalanceConfig.get(ORE_YIELD)-100)*level(level);
        int guaranteed=1+units/5000; double percent=(units%5000)/50.0;
        return (percent==0?(units==0?"0% x1":"100% x"+guaranteed):
            String.format(java.util.Locale.ROOT,percent==Math.rint(percent)?"%.0f%% x%d":"%.1f%% x%d",percent,guaranteed+1))+" Ore Drops";
    }
}
