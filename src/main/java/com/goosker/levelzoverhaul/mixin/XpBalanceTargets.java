package com.goosker.levelzoverhaul.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** Post-apply anchor for the three LevelZ XP-producing vanilla classes. */
@Mixin(targets = {"net.minecraft.class_2248", "net.minecraft.class_1309", "net.minecraft.class_1510", "net.minecraft.class_2609", "net.minecraft.class_1683", "net.minecraft.class_1536", "net.minecraft.class_1646", "net.minecraft.class_3989"},
       priority = 900, remap = false)
public abstract class XpBalanceTargets {}
