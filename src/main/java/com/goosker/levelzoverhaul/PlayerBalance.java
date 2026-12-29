package com.goosker.levelzoverhaul;
import net.minecraft.*;
import net.levelz.stats.Skill;
import java.util.UUID;
import static com.goosker.levelzoverhaul.BalanceConfig.Setting.*;
public final class PlayerBalance {
    public static final UUID MELEE_ID=UUID.fromString("c25c8d76-9f37-4938-81af-dcf1d80c59f1");
    private PlayerBalance(){}
    public static void melee(class_3222 p){
        class_1324 a=p.method_5996(class_5134.field_23721);
        if(a==null)return;
        double ratio=BalanceConfig.fraction(MELEE,SkillUtil.level(p,Skill.STRENGTH));
        class_1322 old=a.method_6199(MELEE_ID);
        if(old!=null && old.method_6186()==ratio)return;
        if(old!=null)a.method_6200(MELEE_ID);
        if(ratio>0)a.method_26835(new class_1322(MELEE_ID,"LevelZ Dexterity",ratio,class_1322.class_1323.field_6331));
    }
    public static void refresh(class_3222 p){
        set(p,class_5134.field_23716,20+2*BalanceConfig.at(HEALTH,SkillUtil.level(p,Skill.HEALTH)));
        set(p,class_5134.field_23724,BalanceConfig.at(ARMOR,SkillUtil.level(p,Skill.DEFENSE)));
        set(p,class_5134.field_23725,BalanceConfig.at(TOUGHNESS,SkillUtil.level(p,Skill.DEFENSE)));
        set(p,class_5134.field_23719,0.1*(1+BalanceConfig.fraction(MOVEMENT,SkillUtil.level(p,Skill.AGILITY))));
        set(p,class_5134.field_23721,1);
        melee(p);
        if(p.method_6032()>p.method_6063())p.method_6033(p.method_6063());
    }
    private static void set(class_3222 p,class_1320 attr,double value){
        var instance=p.method_5996(attr);if(instance!=null)instance.method_6192(value);
    }
}
