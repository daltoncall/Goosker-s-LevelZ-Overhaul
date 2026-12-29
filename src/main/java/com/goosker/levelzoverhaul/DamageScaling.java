package com.goosker.levelzoverhaul;
import net.levelz.stats.Skill;
import net.minecraft.*;
import static com.goosker.levelzoverhaul.BalanceConfig.Setting.*;

public final class DamageScaling {
    private DamageScaling(){}
    public static double multiplier(BalanceConfig.Setting setting,int level){
        return 1.0+BalanceConfig.fraction(setting,level);
    }
    public static float magic(float base,class_1309 caster){
        return (float)(base*multiplier(MAGIC,SkillUtil.level(caster,Skill.ALCHEMY)));
    }
    public static float archery(float base,class_1657 shooter,boolean crossbow){
        return (float)(base*multiplier(crossbow?CROSSBOW:BOW,SkillUtil.level(shooter,Skill.ARCHERY)));
    }
    public static class_1657 summonOwner(class_1297 entity) {
        if(entity==null)return null;
        String name=entity.getClass().getName();
        if(!name.startsWith("mebahelcreaturesdwarven.")&&!name.startsWith("net.mebahelcreaturesdraugr."))return null;
        try {
            if(!Boolean.TRUE.equals(entity.getClass().getMethod("isSummoned").invoke(entity)))return null;
            Object owner=entity.getClass().getMethod("getOwnerEntity").invoke(entity);
            return owner instanceof class_1657 p?p:null;
        }catch(ReflectiveOperationException ignored){return null;}
    }
    public static float impact(float amount,class_1282 source){
        if(amount<=0||source==null)return amount;
        class_1297 attacker=source.method_5529(), direct=source.method_5526();
        // Dwarven and Atronach staff summons use their owner's Magicka, not Archery.
        class_1657 summoner=summonOwner(attacker);
        if(summoner!=null)return magic(amount,summoner);
        if(!(attacker instanceof class_1657 player))return amount;
        if(direct instanceof class_1665 arrow && (arrow instanceof class_1667 || arrow instanceof class_1679 || arrow.method_7456() || arrow.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT).contains("arrow")))
            return archery(amount,player,arrow.method_7456());
        if(direct instanceof class_1671 rocket && rocket.method_7477())return archery(amount,player,true);
        if(direct!=null){
            String name=direct.getClass().getName();
            if(name.equals("net.mebahelcreaturesdraugr.entity.projectile.FrostbiteProjectileEntity")||
               name.equals("net.mebahelcreaturesdraugr.entity.projectile.FrostSpikeEntity")||
               name.equals("net.mebahelcreaturesdraugr.entity.projectile.FireboltEntity"))
                return magic(amount,player);
        }
        return amount;
    }
}
