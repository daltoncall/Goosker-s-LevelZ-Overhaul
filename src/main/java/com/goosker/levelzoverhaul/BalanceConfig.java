package com.goosker.levelzoverhaul;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/** Server-owned balance, with a synchronized read-only snapshot on remote clients. */
public final class BalanceConfig {
    public enum Setting {
        HEALTH("Vigor","Additional hearts",25,0,100," hearts"),
        MELEE("Dexterity","Melee damage bonus",50,0,500,"%"),
        MOVEMENT("Agility","Movement speed bonus",20,0,200,"%"),
        EXHAUSTION("Agility","Activity exhaustion reduction",100,0,100,"%"),
        SAFE_FALL("Agility","Additional safe fall distance",22,0,100," blocks"),
        ARMOR("Vitality","Additional armor",5,0,30," points"),
        TOUGHNESS("Vitality","Additional armor toughness",10,0,30," points"),
        BOW("Archery","Bow damage bonus",50,0,500,"%"),
        CROSSBOW("Archery","Crossbow damage bonus",50,0,500,"%"),
        TRADE_DISCOUNT("Bartering","Trade discount",95,0,100,"%"),
        TRADE_XP("Bartering","Trade XP bonus",200,0,1000,"%"),
        DURABILITY("Smithing","Durability saved chance",100,0,100,"%"),
        ANVIL("Smithing","Anvil XP discount",50,0,100,"%"),
        FUEL("Smithing","Fuel consumption reduction",50,0,95,"%"),
        SMELTING_XP("Smithing","Smelting XP bonus",100,0,1000,"%"),
        MINING_SPEED("Mining","Mining speed bonus",50,0,500,"%"),
        ORE_YIELD("Mining","Total ore yield",300,100,1000,"%"),
        PRODUCE("Husbandry","Total crop yield",700,100,2000,"%"),
        OFFSPRING("Husbandry","Additional offspring",5,0,20," extra"),
        BREEDING_XP("Husbandry","Breeding XP bonus",100,0,1000,"%"),
        MAGIC("Magicka","Staff/spell damage bonus",50,0,500,"%"),
        POTION("Magicka","Potion boost chance",100,0,100,"%"),
        GLOBAL_MOB_XP("Global XP","Mob LevelZ XP rate",125,0,1000,"%"),
        GLOBAL_MINING_XP("Global XP","Block / ore LevelZ XP rate",25,0,1000,"%"),
        GLOBAL_DRAGON_XP("Global XP","Dragon LevelZ XP rate",125,0,1000,"%"),
        GLOBAL_FISHING_XP("Global XP","Fishing LevelZ XP rate",100,0,1000,"%"),
        GLOBAL_FURNACE_XP("Global XP","Cooking LevelZ XP rate",100,0,1000,"%"),
        GLOBAL_BOTTLE_XP("Global XP","Bottle LevelZ XP rate",100,0,1000,"%"),
        GLOBAL_TRADE_XP("Global XP","Trading LevelZ XP rate",100,0,1000,"%"),
        GLOBAL_BREEDING_XP("Global XP","Breeding LevelZ XP rate",100,0,1000,"%");

        public final String category, label, suffix;
        public final int defaultValue, min, max;
        Setting(String category,String label,int defaultValue,int min,int max,String suffix) {
            this.category=category;this.label=label;this.defaultValue=defaultValue;this.min=min;this.max=max;this.suffix=suffix;
        }
        public int clamp(int value) { return Math.max(min,Math.min(max,value)); }
        public String key(){ return name().toLowerCase(java.util.Locale.ROOT); }
    }
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile Map<Setting,Integer> local = defaults();
    private static volatile Map<Setting,Integer> remote;
    private static volatile boolean loaded;
    private BalanceConfig() {}
    public static Map<Setting,Integer> defaults() {
        var result=new EnumMap<Setting,Integer>(Setting.class);
        for(var s:Setting.values()) result.put(s,s.defaultValue);
        return result;
    }
    public static Map<Setting,Integer> snapshot() { return new EnumMap<>(remote == null ? local : remote); }
    public static Map<Setting,Integer> localSnapshot() { return new EnumMap<>(local); }
    public static int get(Setting s) { Map<Setting,Integer> current=remote; return (current==null?local:current).get(s); }
    public static int serverGet(Setting s) { return local.get(s); }
    public static double at(Setting s,int level) { return get(s)*BalanceValues.level(level)/50.0; }
    public static double fraction(Setting s,int level) { return at(s,level)/100.0; }
    public static void remote(Map<Setting,Integer> values) { remote=Map.copyOf(validated(values)); }
    public static void clearRemote() { remote=null; }
    private static Map<Setting,Integer> validated(Map<Setting,Integer> source) {
        var result=defaults();
        for(var s:Setting.values()) if(source.containsKey(s)) result.put(s,s.clamp(source.get(s)));
        return result;
    }
    public static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("goosker_levelz_balance.json"); }
    public static synchronized void load() {
        if (loaded) return;
        loaded=true;
        Path path=path();
        if (!Files.exists(path)) { save(local); return; }
        try {
            JsonObject obj=GSON.fromJson(Files.readString(path,StandardCharsets.UTF_8),JsonObject.class);
            if(obj==null) throw new IllegalArgumentException("Missing config object");
            var result=defaults();
            for(var s:Setting.values()) if(obj.has(s.key())) result.put(s,s.clamp(obj.get(s.key()).getAsInt()));
            local=Map.copyOf(result);
        }catch(Exception e){LoggerFactory.getLogger("goosker_levelz_overhaul").error("Invalid balance config; retaining defaults without overwriting",e);}
    }
    public static synchronized boolean save(Map<Setting,Integer> values) {
        var checked=validated(values);
        Path p=path();
        try {
            Files.createDirectories(p.getParent());
            JsonObject obj=new JsonObject();
            for(var s:Setting.values()) obj.addProperty(s.key(),checked.get(s));
            Path temp=p.resolveSibling(p.getFileName()+".tmp");
            Files.writeString(temp,GSON.toJson(obj)+"\n",StandardCharsets.UTF_8);
            try { Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
            catch(AtomicMoveNotSupportedException e){Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING);}
            local=Map.copyOf(checked);
            return true;
        }catch(Exception e){LoggerFactory.getLogger("goosker_levelz_overhaul").error("Could not save balance config",e);return false;}
    }
}
