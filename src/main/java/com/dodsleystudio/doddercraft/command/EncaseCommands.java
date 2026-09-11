package com.dodsleystudio.doddercraft.command;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class EncaseCommands {

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("encase")
                        .requires(source -> source.hasPermission(2)) // op-only by default
                        .executes(EncaseCommands::encasePlayer)
        );
    }

    // === /encase ===

    private static int encasePlayer(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        encase(player);

        ctx.getSource().sendSuccess(() -> Component.literal("Encased in ice."), false);
        return 1;
    }

    private static void encase(ServerPlayer player) {
        BlockPos center = player.blockPosition();

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-1, 0, -1), center.offset(1, 1, 1))) {

            player.level().setBlockAndUpdate(pos, ModBlocks.SPELL_ICE.get().defaultBlockState());
        }

        player.addEffect(new MobEffectInstance(ModEffects.FROZEN, 100, 0, false, false, false));
    }
}