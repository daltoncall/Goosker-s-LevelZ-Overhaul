package com.goosker.levelzoverhaul.mixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
@Pseudo
@Mixin(targets={"com.goosker.modpackutility.compat.StaffSpellCompat","com.goosker.modpackutility.compat.FireballStaff",
               "com.kyanite.deeperdarker.content.items.SonorousStaffItem"},priority=900,remap=false)
public abstract class UtilityMagicTargets {}
