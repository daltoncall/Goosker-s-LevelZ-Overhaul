package com.goosker.levelzoverhaul.mixin;
import net.minecraft.*;
import com.goosker.levelzoverhaul.DamageScaling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value=class_1309.class,remap=false)
public abstract class DamageImpactMixin {
    @ModifyVariable(method="method_5643(Lnet/minecraft/class_1282;F)Z",at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private float goosker$percentImpact(float amount,class_1282 source,float original){
        if(((class_1309)(Object)this).method_37908().field_9236)return amount;
        return DamageScaling.impact(amount,source);
    }
}
