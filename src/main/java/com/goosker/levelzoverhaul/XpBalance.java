package com.goosker.levelzoverhaul;
import java.util.concurrent.ThreadLocalRandom;
import static com.goosker.levelzoverhaul.BalanceConfig.Setting.*;
public final class XpBalance {
    private XpBalance(){}
    private static int apply(int amount,BalanceConfig.Setting s){return scalePercent(amount,BalanceConfig.get(s),ThreadLocalRandom.current().nextInt(100));}
    public static int mining(int amount){return apply(amount,GLOBAL_MINING_XP);}
    public static int combat(int amount){return apply(amount,GLOBAL_MOB_XP);}
    public static int dragon(int amount){return apply(amount,GLOBAL_DRAGON_XP);}
    public static int fishing(int amount){return apply(amount,GLOBAL_FISHING_XP);}
    public static int furnace(int amount){return apply(amount,GLOBAL_FURNACE_XP);}
    public static int bottle(int amount){return apply(amount,GLOBAL_BOTTLE_XP);}
    public static int trade(int amount){return apply(amount,GLOBAL_TRADE_XP);}
    public static int breeding(int amount){return apply(amount,GLOBAL_BREEDING_XP);}
    static int scalePercent(int amount,int percent,int roll){
        if(amount<=0)return amount;
        long units=(long)amount*percent;
        return (int)Math.min(Integer.MAX_VALUE,units/100+(roll<units%100?1:0));
    }
    static int scale(int amount,int numerator,int roll){return scalePercent(amount,numerator*25,roll*25);}
}
