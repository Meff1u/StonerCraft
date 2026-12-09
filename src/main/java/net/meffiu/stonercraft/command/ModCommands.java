package net.meffiu.stonercraft.command;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.meffiu.stonercraft.StonerCraft;
import net.meffiu.stonercraft.config.ServerConfig;
import net.meffiu.stonercraft.network.ModNetworking;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ModCommands {
    public static final String RELOAD_SUCCESS_KEY = "commands.stonercraft.reload.success";

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> dispatcher.register(
                Commands.literal(StonerCraft.MOD_ID)
                        .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reload").executes(context -> {
                            ServerConfig.load();
                            ModNetworking.sendServerConfig(context.getSource().getServer());
                            context.getSource().sendSuccess(() -> Component.translatable(RELOAD_SUCCESS_KEY), true);
                            return 1;
                        }))));
    }
}
