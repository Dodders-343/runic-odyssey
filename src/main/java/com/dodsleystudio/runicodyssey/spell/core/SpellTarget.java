package com.dodsleystudio.runicodyssey.spell.core;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public record SpellTarget(@Nullable LivingEntity entity, Vec3 location) {}
