package com.lastshelter;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(LastShelterMod.MODID)
public class LastShelterMod {
    public static final String MODID = "lastshelter";

    public LastShelterMod(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(QuestEvents.class);
        NeoForge.EVENT_BUS.register(QuestCommand.class);
    }
}
