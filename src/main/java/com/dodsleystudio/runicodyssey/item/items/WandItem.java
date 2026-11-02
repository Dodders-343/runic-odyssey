package com.dodsleystudio.runicodyssey.item.items;

import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class WandItem extends AbstractSpellItem {

    public WandItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ResourceLocation spellId = stack.get(ModDataComponents.SPELL.get());
        Spell spell = spellId != null ? ModSpells.get(spellId) : null;

        ChatFormatting displayColour = ChatFormatting.LIGHT_PURPLE;

        if (spell != null) {
            tooltip.add(spell.getDisplayName());
            tooltip.add(spell.getDomain().getDisplayName());
            displayColour = spell.getDomain().getColor();
        }

        Integer power = stack.get(ModDataComponents.POWER.get());
        if (power != null) {
            tooltip.add(Component.translatable("general.runic_odyssey.power_tooltip", power).withStyle(displayColour));
        }

        super.appendHoverText(stack, context, tooltip, flag);
    }
}
