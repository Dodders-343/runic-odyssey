package com.dodsleystudio.runicodyssey.item.items;

import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellStatText;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class RuneItem extends AbstractSpellItem {

    public RuneItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Spell spell = spellOf(stack);
        if (spell != null) {
            tooltip.add(spell.getDomain().getDisplayName());
        }
        tooltip.addAll(powerAndSpellLines(stack));

        super.appendHoverText(stack, context, tooltip, flag);
    }

    // The power line and the spell's description and stats at that power, also used by recipe viewers to find and
    // replace them
    public static List<Component> powerAndSpellLines(ItemStack stack) {
        Spell spell = spellOf(stack);
        ChatFormatting displayColour = spell != null ? spell.getDomain().getColor() : ChatFormatting.LIGHT_PURPLE;

        List<Component> lines = new ArrayList<>();
        Integer power = stack.get(ModDataComponents.POWER.get());
        if (power != null) {
            lines.add(Component.translatable("general.runic_odyssey.power_tooltip", power).withStyle(displayColour));
        }
        if (spell != null) {
            lines.addAll(SpellStatText.lines(spell, SpellUtil.determinePower(stack)));
        }
        return lines;
    }

    @Nullable
    private static Spell spellOf(ItemStack stack) {
        ResourceLocation spellId = stack.get(ModDataComponents.SPELL.get());
        return spellId != null ? ModSpells.get(spellId) : null;
    }
}
