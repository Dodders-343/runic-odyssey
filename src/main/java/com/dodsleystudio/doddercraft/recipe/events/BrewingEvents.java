package com.dodsleystudio.doddercraft.recipe.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class BrewingEvents {

    @SubscribeEvent
    public static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
        Ingredient fireResistance = CompoundIngredient.of(
                DataComponentIngredient.of(false, PotionContents.createItemStack(Items.POTION, Potions.HARMING)),
                DataComponentIngredient.of(false, PotionContents.createItemStack(Items.POTION, Potions.STRONG_HARMING))
        );

        event.getBuilder().addRecipe(
                fireResistance,
                Ingredient.of(Items.CHORUS_FRUIT),
                new ItemStack(ModItems.IMPERFECT_DRAGONS_BREATH.get())
        );
    }
}
