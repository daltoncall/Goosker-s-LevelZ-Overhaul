package com.goosker.levelzoverhaul;

import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.class_310;

public final class BalanceClient implements ClientModInitializer {
    private static volatile boolean received, editable;
    public void onInitializeClient(){
        ClientPlayNetworking.registerGlobalReceiver(BalanceNetworking.SYNC,(client,handler,buf,sender)->{
            if(buf.readableBytes()<1)return;
            boolean allowed=buf.readBoolean();var values=BalanceNetworking.read(buf);
            if(values==null)return;
            client.execute(()->{
                if(class_310.method_1551().method_1562()!=handler)return;
                if(client.method_1496())BalanceConfig.clearRemote();
                else BalanceConfig.remote(values);
                received=true;editable=allowed;
                GooskerLevelZOverhaul.applyBonuses();
            });
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{
            received=false;editable=false;BalanceConfig.clearRemote();
            GooskerLevelZOverhaul.applyBonuses();
        });
    }
    public static boolean connected(){return class_310.method_1551().method_1562()!=null;}
    public static boolean canEdit(){return !connected()||(received&&editable&&ClientPlayNetworking.canSend(BalanceNetworking.SAVE));}
    public static void save(Map<BalanceConfig.Setting,Integer> values){
        if(connected()){
            if(!canEdit())return;
            var payload=PacketByteBufs.create();BalanceNetworking.write(payload,values);
            ClientPlayNetworking.send(BalanceNetworking.SAVE,payload);
        }else if(BalanceConfig.save(values))GooskerLevelZOverhaul.applyBonuses();
    }
}
