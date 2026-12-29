package com.goosker.levelzoverhaul;
import java.nio.file.*;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.levelz.access.PlayerStatsManagerAccess;
import net.levelz.stats.Skill;
import net.minecraft.*;
import static com.goosker.levelzoverhaul.BalanceConfig.Setting.*;

public class BalanceRuntimeTest implements ModInitializer {
 static int checks;
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);System.out.println("BALANCE PASS "+msg);checks++;}
 static void eq(double got,double expected,String msg){check(Math.abs(got-expected)<0.0001,msg+" actual="+got);}
 public void onInitialize(){ServerLifecycleEvents.SERVER_STARTED.register(server->{
   var original=BalanceConfig.localSnapshot();
   try{
     var w=server.method_30002();var p=new class_3222(server,w,new GameProfile(UUID.randomUUID(),"DamageTest"));
     var stats=((PlayerStatsManagerAccess)p).getPlayerStatsManager();
     stats.setSkillLevel(Skill.STRENGTH,50);stats.setSkillLevel(Skill.ARCHERY,50);stats.setSkillLevel(Skill.ALCHEMY,50);
     PlayerBalance.refresh(p);
     var a=p.method_5996(class_5134.field_23721);
     var id=UUID.fromString("34dbe064-8853-4217-8e17-592f281d80fd");
     a.method_26835(new class_1322(id,"knife",4,class_1322.class_1323.field_6328));
     eq(a.method_6194(),7.5,"5 damage knife");
     a.method_6200(id);a.method_26835(new class_1322(id,"axe",9,class_1322.class_1323.field_6328));
     eq(a.method_6194(),15,"10 damage axe");
     PlayerBalance.melee(p);eq(a.method_6194(),15,"no stacked melee modifier");
     stats.setSkillLevel(Skill.STRENGTH,25);PlayerBalance.melee(p);eq(a.method_6194(),12.5,"25 skill levels");
     var arrow=new class_1667(w,p);
     var source=w.method_48963().method_48803(arrow,p);
     eq(DamageScaling.impact(5,source),7.5,"bow 5 damage");
     arrow.method_7442(true);eq(DamageScaling.impact(10,source),15,"crossbow 10 damage");
     eq(DamageScaling.magic(10,p),15,"staff 10 damage");
     // Real damage call, before mitigation; use a fresh unarmored stray.
     var target=class_1299.field_6098.method_5883(w);
     target.method_6033(10.0F);
     arrow.method_7442(false);
     target.method_5643(source,4.0F);
     eq(target.method_6032(),4,"actual arrow damage through transformed damage method");
     var changed=BalanceConfig.localSnapshot();
     changed.put(GLOBAL_MINING_XP,0);changed.put(GLOBAL_MOB_XP,0);changed.put(MELEE,80);
     changed.put(BOW,20);changed.put(CROSSBOW,100);changed.put(MAGIC,75);
     changed.put(HEALTH,30);changed.put(ORE_YIELD,500);changed.put(OFFSPRING,2);
     check(BalanceConfig.save(changed),"config persisted");GooskerLevelZOverhaul.applyBonuses();PlayerBalance.refresh(p);
     eq(XpBalance.mining(100),0,"block XP slider disables source");
     eq(XpBalance.combat(100),0,"mob XP slider disables source");
     stats.setSkillLevel(Skill.STRENGTH,50);PlayerBalance.melee(p);eq(a.method_6194(),18,"custom melee 80%");
     arrow.method_7442(false);eq(DamageScaling.impact(10,source),12,"custom bow 20%");
     arrow.method_7442(true);eq(DamageScaling.impact(10,source),20,"custom crossbow 100%");
     eq(DamageScaling.magic(10,p),17.5,"custom magic 75%");
     eq(BalanceValues.oreMultiplier(50,0.5F),5,"custom ore yield");
     eq(BreedingBonus.extraCount(50,0.5F),2,"custom offspring");
     eq(net.levelz.init.ConfigInit.CONFIG.healthBonus,1.2,"custom health config feeds native LevelZ");
     var buf=net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();BalanceNetworking.write(buf,changed);
     check(BalanceNetworking.read(buf).equals(changed),"network settings roundtrip");
     for(String c:new String[]{"net.minecraft.class_1510","net.minecraft.class_2609","net.minecraft.class_1683","net.minecraft.class_1536","net.minecraft.class_1646","net.minecraft.class_3989"}){Class.forName(c);check(true,"source target "+c);}
     Files.writeString(Path.of("BALANCE_PASS"),checks+" checks");
   }catch(Throwable e){e.printStackTrace();try{Files.writeString(Path.of("BALANCE_FAIL"),e.toString());}catch(Exception ignored){}}
   finally{BalanceConfig.save(original);server.method_3747(false);}
 });}
}
