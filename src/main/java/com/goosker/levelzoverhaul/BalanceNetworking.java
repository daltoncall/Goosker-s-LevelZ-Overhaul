package com.goosker.levelzoverhaul;

import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;

public final class BalanceNetworking {
    public static final class_2960 SYNC=new class_2960("goosker_levelz_overhaul","balance_sync");
    public static final class_2960 SAVE=new class_2960("goosker_levelz_overhaul","balance_save");
    public static final int PROTOCOL=1;
    private BalanceNetworking(){}
    public static boolean canEdit(MinecraftServer server,class_3222 player){
        return player.method_5687(2)||server.method_19466(player.method_7334());
    }
    public static void write(class_2540 buf,Map<BalanceConfig.Setting,Integer> values) {
        buf.writeInt(PROTOCOL);
        for(var s:BalanceConfig.Setting.values())buf.writeInt(values.get(s));
    }
    public static Map<BalanceConfig.Setting,Integer> read(class_2540 buf) {
        if(buf.readableBytes()!=4*(1+BalanceConfig.Setting.values().length)||buf.readInt()!=PROTOCOL)return null;
        var values=new EnumMap<BalanceConfig.Setting,Integer>(BalanceConfig.Setting.class);
        for(var s:BalanceConfig.Setting.values()){
            int value=buf.readInt();
            if(value<s.min||value>s.max)return null;
            values.put(s,value);
        }
        return values;
    }
    public static void sync(MinecraftServer server,class_3222 player){
        if(!ServerPlayNetworking.canSend(player,SYNC))return;
        class_2540 payload=PacketByteBufs.create();
        payload.writeBoolean(canEdit(server,player));write(payload,BalanceConfig.localSnapshot());
        ServerPlayNetworking.send(player,SYNC,payload);
    }
    public static void initServer(){
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            PlayerBalance.refresh(handler.field_14140);
            sync(server,handler.field_14140);
        });
        ServerPlayNetworking.registerGlobalReceiver(SAVE,(server,player,handler,buf,sender)->{
            var requested=read(buf);
            if(requested==null)return;
            server.execute(()->{
                if(!canEdit(server,player)){sync(server,player);return;}
                if(BalanceConfig.save(requested)){
                    GooskerLevelZOverhaul.applyBonuses();
                    for(var online:server.method_3760().method_14571()){
                        PlayerBalance.refresh(online);
                        sync(server,online);
                    }
                }else sync(server,player);
            });
        });
    }
}
