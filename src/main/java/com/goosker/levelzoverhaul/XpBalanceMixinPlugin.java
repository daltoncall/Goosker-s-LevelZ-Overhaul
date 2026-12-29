package com.goosker.levelzoverhaul;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * LevelZ emits blue XP inside injected handlers rather than vanilla drop methods.
 * In postApply, those handlers have already been merged into the target class.
 * Patch only LevelZ's own orb calls; preserve vanilla XP, configs, and other mods.
 */
public final class XpBalanceMixinPlugin implements IMixinConfigPlugin {
    private static final String MARKER = "com.goosker.levelzoverhaul.mixin.XpBalanceTargets";
    private static final String ORB = "net/levelz/entity/LevelExperienceOrbEntity";
    private static final String ORB_DESC = "(Lnet/minecraft/class_3218;Lnet/minecraft/class_243;I)V";
    private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";

    public void onLoad(String mixinPackage) {}
    public String getRefMapperConfig() { return null; }
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    public List<String> getMixins() { return null; }
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (MARKER.equals(mixinClassName)) patch(targetClassName, targetClass);
        else if (mixinClassName.endsWith(".UtilityMagicTargets") || mixinClassName.endsWith(".UtilityMagicTooltipTarget"))
            patchMagic(targetClassName,targetClass);
    }

    static void patch(String targetClassName, ClassNode targetClass) {
        String owner;
        String scaler;
        int expected;
        switch (targetClassName) {
            case "net.minecraft.class_2248" -> {
                owner = "net.levelz.mixin.block.BlockMixin"; scaler = "mining"; expected = 1;
            }
            case "net.minecraft.class_1309" -> {
                owner = "net.levelz.mixin.entity.LivingEntityMixin"; scaler = "combat"; expected = 1;
            }
            case "net.minecraft.class_1510" -> {
                owner = "net.levelz.mixin.entity.EnderDragonEntityMixin"; scaler = "dragon"; expected = 2;
            }
            case "net.minecraft.class_2609" -> {owner="net.levelz.mixin.block.AbstractFurnaceBlockEntityMixin";scaler="furnace";expected=1;}
            case "net.minecraft.class_1683" -> {owner="net.levelz.mixin.entity.ExperienceBottleEntityMixin";scaler="bottle";expected=1;}
            case "net.minecraft.class_1536" -> {owner="net.levelz.mixin.entity.FishingBobberEntityMixin";scaler="fishing";expected=1;}
            case "net.minecraft.class_1646" -> {owner="net.levelz.mixin.entity.VillagerEntityMixin";scaler="trade";expected=1;}
            case "net.minecraft.class_3989" -> {owner="net.levelz.mixin.entity.WanderingTraderEntityMixin";scaler="trade";expected=1;}
            default -> throw new IllegalStateException("Unexpected LevelZ XP target: " + targetClassName);
        }
        int patched = 0;
        for (MethodNode method : targetClass.methods) {
            if (!mergedFrom(method, owner)) continue;
            for (AbstractInsnNode node : method.instructions.toArray()) {
                if (node instanceof MethodInsnNode call
                        && call.getOpcode() == Opcodes.INVOKESTATIC
                        && ORB.equals(call.owner) && "spawn".equals(call.name)
                        && ORB_DESC.equals(call.desc)) {
                    method.instructions.insertBefore(call, new MethodInsnNode(
                        Opcodes.INVOKESTATIC, "com/goosker/levelzoverhaul/XpBalance", scaler, "(I)I", false));
                    patched++;
                }
            }
        }
        if (patched != expected) {
            throw new IllegalStateException("Expected " + expected + " LevelZ XP calls in "
                + targetClassName + ", found " + patched);
        }
    }

    // Utility 1.0.19 computes base/enchantment damage before adding MagicDamage.bonus(caster).
    // Replace that exact addition, not other arithmetic, for actual attacks and tooltip previews.
    static void patchMagic(String name,ClassNode target){
        for(MethodNode m:target.methods){
            for(AbstractInsnNode n:m.instructions.toArray()){
                if(!(n instanceof MethodInsnNode call) || !call.owner.equals("com/goosker/modpackutility/compat/MagicDamage")
                    || !call.name.equals("bonus") || !call.desc.equals("(Lnet/minecraft/class_1309;)F"))continue;
                AbstractInsnNode next=call.getNext();
                while(next!=null && next.getOpcode()<0)next=next.getNext();
                if(next==null || next.getOpcode()!=Opcodes.FADD)throw new IllegalStateException("Unexpected MagicDamage call in "+name+"."+m.name);
                boolean redirect=m.name.contains("sonorousSpellPower");
                boolean maximum=m.name.equals("sonorousMaximumDamage");
                if(redirect||maximum){
                    // Drop caster + legacy addition, then apply once at the actual argument/return
                    // after the enabled/disabled branches have converged.
                    m.instructions.set(call,new InsnNode(Opcodes.POP));m.instructions.remove(next);
                    for(AbstractInsnNode instruction:m.instructions.toArray()){
                        if((redirect && instruction instanceof MethodInsnNode damage && damage.name.equals("method_5643") &&
                            damage.desc.equals("(Lnet/minecraft/class_1282;F)Z")) ||
                           (maximum && instruction.getOpcode()==Opcodes.FRETURN)){
                            InsnList scale=new InsnList();scale.add(new VarInsnNode(Opcodes.ALOAD,redirect?6:1));
                            scale.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/goosker/levelzoverhaul/DamageScaling","magic","(FLnet/minecraft/class_1309;)F",false));
                            m.instructions.insertBefore(instruction,scale);m.maxStack++;
                        }
                    }
                }else{
                    call.owner="com/goosker/levelzoverhaul/DamageScaling";call.name="magic";call.desc="(FLnet/minecraft/class_1309;)F";
                    m.instructions.remove(next);
                }
            }
        }
        // Without the Utility redirect, or when its spell feature is disabled, ensure the original
        // Sonorous Staff impact is percentage-scaled. Vanilla method local 3 is the caster.
        if(name.equals("com.kyanite.deeperdarker.content.items.SonorousStaffItem")){
            for(MethodNode m:target.methods){
                if(!m.name.equals("method_7840"))continue;
                for(AbstractInsnNode n:m.instructions.toArray()){
                    if(n instanceof MethodInsnNode call && call.name.equals("method_5643") &&
                        call.desc.equals("(Lnet/minecraft/class_1282;F)Z")){
                        InsnList scale=new InsnList();scale.add(new VarInsnNode(Opcodes.ALOAD,3));
                        scale.add(new MethodInsnNode(Opcodes.INVOKESTATIC,"com/goosker/levelzoverhaul/DamageScaling","magic","(FLnet/minecraft/class_1309;)F",false));
                        m.instructions.insertBefore(call,scale);m.maxStack++;
                    }
                }
            }
        }
    }

    private static boolean mergedFrom(MethodNode method, String owner) {
        return hasOwner(method.visibleAnnotations, owner) || hasOwner(method.invisibleAnnotations, owner);
    }

    private static boolean hasOwner(List<AnnotationNode> annotations, String owner) {
        if (annotations == null) return false;
        for (AnnotationNode annotation : annotations) {
            if (!MERGED.equals(annotation.desc) || annotation.values == null) continue;
            for (int i = 0; i < annotation.values.size(); i += 2) {
                if ("mixin".equals(annotation.values.get(i)) && owner.equals(annotation.values.get(i + 1))) return true;
            }
        }
        return false;
    }
}
