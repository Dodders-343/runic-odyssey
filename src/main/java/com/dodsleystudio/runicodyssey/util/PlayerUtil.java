package com.dodsleystudio.runicodyssey.util;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class PlayerUtil {
    public static boolean isWearingLeather(Player player, EquipmentSlot slot) {
        ItemStack stack = player.getItemBySlot(slot);

        if (stack.isEmpty()) { return false; }

        return stack.is(ItemTags.create(ResourceLocation.withDefaultNamespace("armors/leather")))
                || stack.is(Items.LEATHER_HELMET)
                || stack.is(Items.LEATHER_CHESTPLATE)
                || stack.is(Items.LEATHER_LEGGINGS)
                || stack.is(Items.LEATHER_BOOTS);
    }

    public static boolean isInsideStructure(ServerLevel level, Player player, ResourceKey<Structure> structure) {
        Registry<Structure> structureRegistry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Holder<Structure> monumentHolder = structureRegistry
                .getHolder(structure)
                .orElseThrow();

        StructureStart structureStart = level.structureManager()
                .getStructureWithPieceAt(player.blockPosition(), monumentHolder.value());

        return structureStart.isValid(); // True is player is inside the designated structure.
    }
}
