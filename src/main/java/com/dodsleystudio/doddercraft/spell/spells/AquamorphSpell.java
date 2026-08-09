package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.ModEffects;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class AquamorphSpell implements Spell {
    private static final int COST = 10;
    private static final int COOLDOWN = 10;
    private static final int CASTING_TIME = 20;
    private static final int EFFECT_DURATION = 2400;
    private static final int MAX_AMPLIFIER = 2;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        applyEffects(player, power);
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        applyEffects(target, power);
    }

    private void applyEffects(LivingEntity target, int power) {
        int durationCalc = EFFECT_DURATION * power;
        int amplifier = Math.min((power-1)/3, MAX_AMPLIFIER);

        target.addEffect(new MobEffectInstance(ModEffects.AQUAMORPHED, durationCalc, amplifier));
    }

    @Override
    public int getCost(int power) {
        return COST * power;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Aquamorph").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.TIDE;
    }
}