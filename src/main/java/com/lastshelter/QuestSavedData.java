package com.lastshelter;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

public class QuestSavedData extends SavedData {
    public final Map<UUID, Set<String>> completed = new HashMap<>();
    public final Map<UUID, Integer> kills = new HashMap<>();
    public final Map<UUID, Double> walked = new HashMap<>();
    public final Set<UUID> noteDropped = new HashSet<>();
    public final Map<UUID, Set<String>> zombieTypes = new HashMap<>();

    public static QuestSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        QuestSavedData data = new QuestSavedData();

        CompoundTag comp = tag.getCompound("Completed");
        for (String key : comp.getAllKeys()) {
            ListTag list = comp.getList(key, 8);
            Set<String> set = new HashSet<>();
            for (int i = 0; i < list.size(); i++) set.add(list.getString(i));
            data.completed.put(UUID.fromString(key), set);
        }

        CompoundTag killsTag = tag.getCompound("Kills");
        for (String key : killsTag.getAllKeys()) {
            data.kills.put(UUID.fromString(key), killsTag.getInt(key));
        }

        CompoundTag walkedTag = tag.getCompound("Walked");
        for (String key : walkedTag.getAllKeys()) {
            data.walked.put(UUID.fromString(key), walkedTag.getDouble(key));
        }

        ListTag noteList = tag.getList("NoteDropped", 8);
        for (int i = 0; i < noteList.size(); i++) {
            data.noteDropped.add(UUID.fromString(noteList.getString(i)));
        }

        CompoundTag zTag = tag.getCompound("ZombieTypes");
        for (String key : zTag.getAllKeys()) {
            ListTag list = zTag.getList(key, 8);
            Set<String> set = new HashSet<>();
            for (int i = 0; i < list.size(); i++) set.add(list.getString(i));
            data.zombieTypes.put(UUID.fromString(key), set);
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag comp = new CompoundTag();
        for (var e : completed.entrySet()) {
            ListTag list = new ListTag();
            for (String s : e.getValue()) list.add(StringTag.valueOf(s));
            comp.put(e.getKey().toString(), list);
        }
        tag.put("Completed", comp);

        CompoundTag killsTag = new CompoundTag();
        for (var e : kills.entrySet()) killsTag.putInt(e.getKey().toString(), e.getValue());
        tag.put("Kills", killsTag);

        CompoundTag walkedTag = new CompoundTag();
        for (var e : walked.entrySet()) walkedTag.putDouble(e.getKey().toString(), e.getValue());
        tag.put("Walked", walkedTag);

        ListTag noteList = new ListTag();
        for (UUID u : noteDropped) noteList.add(StringTag.valueOf(u.toString()));
        tag.put("NoteDropped", noteList);

        CompoundTag zTag = new CompoundTag();
        for (var e : zombieTypes.entrySet()) {
            ListTag list = new ListTag();
            for (String s : e.getValue()) list.add(StringTag.valueOf(s));
            zTag.put(e.getKey().toString(), list);
        }
        tag.put("ZombieTypes", zTag);

        return tag;
    }
}
