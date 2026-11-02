package com.dodsleystudio.runicodyssey.command;

import com.dodsleystudio.runicodyssey.spell.frost_domain.FrostDomainUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
        FrostDomainUtil.encaseInSpellIce(player);

        ctx.getSource().sendSuccess(() -> Component.literal("Encased in ice."), false);
        return 1;
    }


}