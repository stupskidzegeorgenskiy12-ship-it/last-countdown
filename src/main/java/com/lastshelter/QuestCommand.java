package com.lastshelter;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class QuestCommand {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("quests")
                .executes(ctx -> {
                    if (ctx.getSource().getPlayer() instanceof ServerPlayer sp) {
                        sp.sendSystemMessage(Component.literal(
                            "§eОткрой экран заданий на клиенте (позже — клавишей J)."));
                    }
                    return 1;
                })
        );
    }
}
