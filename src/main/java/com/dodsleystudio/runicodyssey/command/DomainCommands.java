package com.dodsleystudio.runicodyssey.command;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class DomainCommands {

    private static final SuggestionProvider<CommandSourceStack> DOMAIN_SUGGESTIONS =
            (ctx, builder) -> SharedSuggestionProvider.suggest(
                    Arrays.stream(SpellDomain.values()).map(Enum::name), builder);

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("domain")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("list").executes(DomainCommands::listDomains))
                        .then(Commands.literal("reset").executes(DomainCommands::resetDomains))
                        .then(Commands.literal("add")
                                .then(Commands.argument("domain", StringArgumentType.word())
                                        .suggests(DOMAIN_SUGGESTIONS)
                                        .executes(DomainCommands::addDomain)))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("domain", StringArgumentType.word())
                                        .suggests(DOMAIN_SUGGESTIONS)
                                        .executes(DomainCommands::removeDomain)))
        );
    }

    // === /domain list ===

    private static int listDomains(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        Set<SpellDomain> known = player.getData(ModSpellAttachments.KNOWN_DOMAINS.get());

        ctx.getSource().sendSuccess(() -> Component.literal(
                "Known domains: " + (known.isEmpty() ? "none" : known.toString())
        ), false);

        return known.size();
    }

    // === /domain reset ===

    private static int resetDomains(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.setData(ModSpellAttachments.KNOWN_DOMAINS.get(), EnumSet.noneOf(SpellDomain.class));

        ctx.getSource().sendSuccess(() -> Component.literal("Known domains reset."), true);
        return 1;
    }

    // === /domain add <domain> ===

    private static int addDomain(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpellDomain domain = parseDomain(ctx);

        if (domain == null) {
            ctx.getSource().sendFailure(Component.literal("Unknown domain."));
            return 0;
        }

        ModSpellAttachments.addKnownDomain(player, domain);

        ctx.getSource().sendSuccess(() -> Component.literal("Added domain: " + domain), true);
        return 1;
    }

    // === /domain remove <domain> ===

    private static int removeDomain(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        SpellDomain domain = parseDomain(ctx);

        if (domain == null) {
            ctx.getSource().sendFailure(Component.literal("Unknown domain."));
            return 0;
        }

        Set<SpellDomain> current = new HashSet<>(player.getData(ModSpellAttachments.KNOWN_DOMAINS.get()));
        current.remove(domain);
        player.setData(ModSpellAttachments.KNOWN_DOMAINS.get(), current);

        ctx.getSource().sendSuccess(() -> Component.literal("Removed domain: " + domain), true);
        return 1;
    }

    // === helpers ===

    private static SpellDomain parseDomain(CommandContext<CommandSourceStack> ctx) {
        String raw = StringArgumentType.getString(ctx, "domain");
        try {
            return SpellDomain.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}