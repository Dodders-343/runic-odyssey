package com.dodsleystudio.runicodyssey.event;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.item.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.List;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class ModVillagerTrades {

    @SubscribeEvent
    public static void addCustomTrades(VillagerTradesEvent event) {
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();

        if (event.getType() == VillagerProfession.CLERIC) {
            addClericTrades(trades);
        }

        if (event.getType() == VillagerProfession.FARMER) {
            addFarmerTrades(trades);
        }
    }

    private static void addClericTrades(Int2ObjectMap<List<VillagerTrades.ItemListing>> trades) {
        // Level 1 = novice, up to Level 5 = master
        trades.get(1).add(new BasicItemListing(
                new ItemStack(Items.EMERALD, 5),      // price
                new ItemStack(ModItems.MEDITATION_RUNE.get(), 1), // item sold to player
                12,   // max uses before trade locks
                10,   // XP given to villager
                0.05f // price multiplier
        ));
    }

    private static void addFarmerTrades(Int2ObjectMap<List<VillagerTrades.ItemListing>> trades) {
        trades.get(2).add(new BasicItemListing(
                new ItemStack(Items.EMERALD, 2),
                new ItemStack(ModItems.PLANT_GROWTH_RUNE.get(), 1),
                12,
                10,
                0.05f
        ));
    }
}