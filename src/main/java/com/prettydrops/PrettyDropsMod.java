package com.prettydrops;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PrettyDropsMod implements ModInitializer {
    public static final String MOD_ID = "prettydrops";
    public static final String MOD_NAME = "Pretty Drops";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitialize() {
        PrettyDropsConfig.load();
        registerCommand();
        LOGGER.info("{} initialized: realistic item drop physics enabled", MOD_NAME);
    }

    private void registerCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                Commands.literal("prettydrops")
                        .requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_MODERATOR))
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(statusLine()), false);
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.literal("status").executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(statusLine()), false);
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("toggle").executes(context -> {
                            PrettyDropsConfig.enabled = !PrettyDropsConfig.enabled;
                            String message = PrettyDropsConfig.enabled
                                    ? "Pretty Drops: realistic item physics ENABLED"
                                    : "Pretty Drops: realistic item physics DISABLED";
                            context.getSource().sendSuccess(() -> Component.literal(message), false);
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("reload").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_MODERATOR)).executes(context -> {
                            PrettyDropsConfig.load();
                            context.getSource().sendSuccess(() -> Component.literal("Pretty Drops: config reloaded"), false);
                            return Command.SINGLE_SUCCESS;
                        }))));
    }

    private static String statusLine() {
        return PrettyDropsConfig.enabled
                ? String.format(
                        "Pretty Drops: ON (bounce %.2f, air drag %.3f, ground friction %.2f, roll spin %.2f)",
                        PrettyDropsConfig.bounceRestitution,
                        PrettyDropsConfig.airDragHorizontal,
                        PrettyDropsConfig.groundFriction,
                        PrettyDropsConfig.rollingSpin)
                : "Pretty Drops: OFF";
    }
}
