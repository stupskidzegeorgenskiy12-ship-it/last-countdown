package com.lastshelter;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public class QuestKeyHandler {
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (QuestKeybind.OPEN_QUESTS.consumeClick()) {
            Minecraft.getInstance().setScreen(new QuestScreen());
        }
    }
}
