package com.dodsleystudio.doddercraft.item.items;

import com.dodsleystudio.doddercraft.ModDataComponents;
import com.dodsleystudio.doddercraft.item.items.AbstractSpellItem;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import com.dodsleystudio.doddercraft.spell.Spell;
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
            tooltip.add(Component.literal("Power: " + power).withStyle(displayColour));
        }

        super.appendHoverText(stack, context, tooltip, flag);
    }
}
